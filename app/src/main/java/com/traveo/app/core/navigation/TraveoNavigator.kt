package com.traveo.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList

@Stable
class TraveoNavigator(
    initialDestination: TraveoDestination = TraveoDestination.Welcome
) {
    val backStack: SnapshotStateList<TraveoDestination> = mutableStateListOf(initialDestination)

    val currentDestination: TraveoDestination
        get() = backStack.last()

    val canNavigateBack: Boolean
        get() = backStack.size > 1

    fun navigateTo(destination: TraveoDestination) {
        backStack.add(destination)
    }

    fun popBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    fun resetTo(destination: TraveoDestination) {
        backStack.clear()
        backStack.add(destination)
    }
}

@Composable
fun rememberTraveoNavigator(
    initialDestination: TraveoDestination = TraveoDestination.Welcome
): TraveoNavigator = remember { TraveoNavigator(initialDestination) }
