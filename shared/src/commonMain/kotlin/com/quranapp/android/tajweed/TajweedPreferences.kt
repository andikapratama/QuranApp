package com.quranapp.android.tajweed

import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.quranapp.android.preferences.DataStoreManager
import com.quranapp.android.preferences.PrefKey

object TajweedPreferences {
    val KEY_COMPLETED_LESSONS = PrefKey(
        stringSetPreferencesKey("tajweed.completed_lessons"),
        emptySet(),
    )

    val KEY_QUIZZES_COMPLETED = PrefKey(
        intPreferencesKey("tajweed.quizzes_completed"),
        0,
    )

    @Composable
    fun observeCompletedLessonIds(): Set<String> =
        DataStoreManager.observe(KEY_COMPLETED_LESSONS)

    @Composable
    fun observeQuizzesCompleted(): Int =
        DataStoreManager.observe(KEY_QUIZZES_COMPLETED)

    suspend fun toggleLessonCompleted(lessonId: String) {
        DataStoreManager.edit {
            val current = this[KEY_COMPLETED_LESSONS.key] ?: emptySet()
            this[KEY_COMPLETED_LESSONS.key] = if (lessonId in current) {
                current - lessonId
            } else {
                current + lessonId
            }
        }
    }

    suspend fun markLessonCompleted(lessonId: String) {
        DataStoreManager.edit {
            val current = this[KEY_COMPLETED_LESSONS.key] ?: emptySet()
            this[KEY_COMPLETED_LESSONS.key] = current + lessonId
        }
    }

    suspend fun recordQuizCompleted() {
        DataStoreManager.edit {
            val current = this[KEY_QUIZZES_COMPLETED.key] ?: 0
            this[KEY_QUIZZES_COMPLETED.key] = current + 1
        }
    }

    suspend fun getCompletedLessonIds(): Set<String> =
        DataStoreManager.readFirst(KEY_COMPLETED_LESSONS)

    suspend fun getQuizzesCompleted(): Int =
        DataStoreManager.readFirst(KEY_QUIZZES_COMPLETED)

    suspend fun applySyncedProgress(
        completedLessonIds: Set<String>,
        quizzesCompleted: Int,
    ) {
        DataStoreManager.edit {
            val mergedLessons = (this[KEY_COMPLETED_LESSONS.key] ?: emptySet()) + completedLessonIds
            val mergedQuizzes = maxOf(this[KEY_QUIZZES_COMPLETED.key] ?: 0, quizzesCompleted)
            this[KEY_COMPLETED_LESSONS.key] = mergedLessons
            this[KEY_QUIZZES_COMPLETED.key] = mergedQuizzes
        }
    }
}
