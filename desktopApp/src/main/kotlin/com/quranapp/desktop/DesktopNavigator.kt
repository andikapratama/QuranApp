package com.quranapp.desktop

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import com.quranapp.android.navigation.AppNavigator
import com.quranapp.android.navigation.AppRoute
import com.quranapp.android.navigation.AppRoutes
import java.util.concurrent.atomic.AtomicLong
import javax.swing.SwingUtilities

class DesktopNavEntry(
    val id: Long,
    val route: AppRoute,
) : ViewModelStoreOwner {
    override val viewModelStore: ViewModelStore = ViewModelStore()

    fun clear() {
        viewModelStore.clear()
    }
}

class DesktopAppNavigator : AppNavigator {
    private val nextId = AtomicLong(1L)

    val backStack = mutableStateListOf<DesktopNavEntry>(
        DesktopNavEntry(nextId.getAndIncrement(), AppRoute.Screen(AppRoutes.MAIN)),
    )

    val currentEntry: DesktopNavEntry
        get() = backStack.last()

    val canPop: Boolean
        get() = backStack.size > 1

    override fun navigate(route: AppRoute) {
        runOnUiThread {
            if (route is AppRoute.Screen && route.screen == AppRoutes.MAIN) {
                restartMainInternal()
                return@runOnUiThread
            }
            backStack.add(DesktopNavEntry(nextId.getAndIncrement(), route))
        }
    }

    fun popBack(): Boolean {
        if (backStack.size <= 1) return false
        val removed = backStack.removeAt(backStack.lastIndex)
        removed.clear()
        return true
    }

    override fun restartMain() {
        runOnUiThread {
            restartMainInternal()
        }
    }

    fun clearAll() {
        backStack.forEach { it.clear() }
        backStack.clear()
    }

    private fun restartMainInternal() {
        backStack.forEach { it.clear() }
        backStack.clear()
        backStack.add(DesktopNavEntry(nextId.getAndIncrement(), AppRoute.Screen(AppRoutes.MAIN)))
    }

    private fun runOnUiThread(block: () -> Unit) {
        if (SwingUtilities.isEventDispatchThread()) {
            block()
        } else {
            SwingUtilities.invokeLater(block)
        }
    }
}
