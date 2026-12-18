package com.quranapp.android.task

import com.quranapp.android.utils.app.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Coroutine-backed [TaskManager] for JVM Desktop.
 */
class DesktopTaskManager : TaskManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private data class ManagedTask(
        val id: TaskId,
        val uniqueName: String?,
        val tags: Set<String>,
        val state: TaskState,
        val progress: TaskProgress? = null,
    )

    private val tasksFlow = MutableStateFlow<Map<TaskId, ManagedTask>>(emptyMap())
    private val jobs = ConcurrentHashMap<TaskId, Job>()
    private val uniqueIndex = ConcurrentHashMap<String, TaskId>()

    override fun enqueue(request: TaskRequest): TaskId {
        return launchTask(uniqueName = null, request = request)
    }

    override fun enqueueUnique(
        uniqueName: String,
        policy: ExistingTaskPolicy,
        request: TaskRequest,
    ): TaskId {
        val existingId = uniqueIndex[uniqueName]
        val existing = existingId?.let { tasksFlow.value[it] }
        if (existing != null && !existing.state.isFinished) {
            when (policy) {
                ExistingTaskPolicy.KEEP -> return existing.id
                ExistingTaskPolicy.REPLACE -> cancel(existing.id)
                ExistingTaskPolicy.APPEND, ExistingTaskPolicy.APPEND_OR_REPLACE -> {
                    val prevJob = jobs[existing.id]
                    return launchTask(uniqueName = uniqueName, request = request, afterJob = prevJob)
                }
            }
        }
        return launchTask(uniqueName = uniqueName, request = request)
    }

    override fun enqueuePeriodic(
        uniqueName: String,
        policy: ExistingPeriodicTaskPolicy,
        request: TaskRequest,
    ): TaskId {
        val existingId = uniqueIndex[uniqueName]
        val existing = existingId?.let { tasksFlow.value[it] }
        if (existing != null && !existing.state.isFinished) {
            when (policy) {
                ExistingPeriodicTaskPolicy.KEEP -> return existing.id
                ExistingPeriodicTaskPolicy.REPLACE,
                ExistingPeriodicTaskPolicy.CANCEL_AND_REENQUEUE,
                ExistingPeriodicTaskPolicy.UPDATE -> cancel(existing.id)
            }
        }
        return launchTask(uniqueName = uniqueName, request = request)
    }

    override fun cancel(id: TaskId) {
        jobs.remove(id)?.cancel()
        tasksFlow.update { current ->
            val task = current[id] ?: return@update current
            if (task.state.isFinished) current
            else current + (id to task.copy(state = TaskState.Cancelled, progress = null))
        }
    }

    override fun cancelByTag(tag: String) {
        val ids = tasksFlow.value.values.filter { tag in it.tags }.map { it.id }
        ids.forEach(::cancel)
    }

    override fun cancelUnique(uniqueName: String) {
        uniqueIndex[uniqueName]?.let(::cancel)
    }

    override fun cancelAll() {
        val ids = jobs.keys.toList()
        ids.forEach(::cancel)
    }

    override fun stateOf(id: TaskId): Flow<TaskState> =
        tasksFlow.map { it[id]?.state ?: TaskState.Unknown }.distinctUntilChanged()

    override fun infosByTag(tag: String): Flow<List<TaskInfo>> =
        tasksFlow.map { map ->
            map.values
                .filter { tag in it.tags }
                .map { TaskInfo(id = it.id, tags = it.tags, state = it.state) }
        }.distinctUntilChanged()

    override fun progressOf(id: TaskId): Flow<TaskProgress?> =
        tasksFlow.map { it[id]?.progress }.distinctUntilChanged()

    override fun isRunningByTag(tag: String): Flow<Boolean> =
        tasksFlow.map { map ->
            map.values.any { tag in it.tags && (it.state.isRunning || it.state.isEnqueued) }
        }.distinctUntilChanged()

    private fun launchTask(
        uniqueName: String?,
        request: TaskRequest,
        afterJob: Job? = null,
    ): TaskId {
        val id = TaskId(UUID.randomUUID().toString())
        val allTags = request.tags + listOfNotNull(uniqueName, request.workerClass.qualifiedName)
        tasksFlow.update {
            it + (id to ManagedTask(id = id, uniqueName = uniqueName, tags = allTags, state = TaskState.Enqueued))
        }
        if (uniqueName != null) {
            uniqueIndex[uniqueName] = id
        }

        val job = scope.launch {
            try {
                afterJob?.join()
                if (request.initialDelay.isPositive()) {
                    delay(request.initialDelay)
                }

                val worker = createDefaultTaskWorker(
                    request.workerClass.qualifiedName ?: request.workerClass.java.name,
                ) ?: run {
                    updateState(id, TaskState.Failed("Cannot instantiate worker ${request.workerClass}"))
                    return@launch
                }

                when (val schedule = request.schedule) {
                    TaskSchedule.OneTime -> runOnceWithRetry(id, worker, request)
                    is TaskSchedule.Periodic -> {
                        while (isActive) {
                            runOnceWithRetry(id, worker, request)
                            updateState(id, TaskState.Enqueued, progress = null)
                            delay(schedule.interval)
                        }
                    }
                }
            } catch (_: CancellationException) {
                updateState(id, TaskState.Cancelled, progress = null)
            } catch (t: Throwable) {
                Logger.saveError(t, "DesktopTaskManager(${request.workerClass.simpleName})")
                updateState(id, TaskState.Failed(t.message), progress = null)
            } finally {
                jobs.remove(id)
            }
        }
        jobs[id] = job
        return id
    }

    private suspend fun CoroutineScope.runOnceWithRetry(
        id: TaskId,
        worker: TaskWorker,
        request: TaskRequest,
    ) {
        var attempt = 0
        while (isActive) {
            attempt++
            updateState(id, TaskState.Running())

            val context = object : TaskContext {
                override val params: TaskParams = request.params
                override val coroutineScope: CoroutineScope = this@runOnceWithRetry
                override val isCancelled: Boolean get() = !isActive

                override suspend fun setProgress(progress: TaskProgress) {
                    updateState(id, TaskState.Running(progress), progress = progress)
                }

                override suspend fun setForeground(info: ForegroundTaskInfo) = Unit
            }

            when (val result = worker.doWork(context)) {
                is TaskResult.Success -> {
                    updateState(id, TaskState.Succeeded(result.output), progress = null)
                    return
                }

                TaskResult.Cancelled -> {
                    updateState(id, TaskState.Cancelled, progress = null)
                    return
                }

                is TaskResult.Failure -> {
                    if (result.retry && attempt < 3) {
                        val multiplier = when (request.backoffPolicy) {
                            TaskBackoffPolicy.LINEAR -> attempt
                            TaskBackoffPolicy.EXPONENTIAL -> 1 shl (attempt - 1)
                        }
                        delay(request.backoffDelay * multiplier)
                    } else {
                        updateState(id, TaskState.Failed(result.message, result.output), progress = null)
                        return
                    }
                }
            }
        }
    }

    private fun updateState(
        id: TaskId,
        state: TaskState,
        progress: TaskProgress? = null,
    ) {
        tasksFlow.update { current ->
            val existing = current[id] ?: return@update current
            current + (id to existing.copy(state = state, progress = progress))
        }
    }
}
