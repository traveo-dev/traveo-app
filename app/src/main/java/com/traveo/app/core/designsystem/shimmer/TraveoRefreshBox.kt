package com.traveo.app.core.designsystem.shimmer

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Ambient loading signal provided by [TraveoRefreshBox] so nested composables can use
 * [Modifier.shimmerPlaceholder] without prop-drilling `isLoading`.
 */
val LocalTraveoLoading = compositionLocalOf { false }

/**
 * Single centralized configuration for simulated shimmer loading and pull-to-refresh across Traveo.
 * Flip [SimulateInitialLoad] to false once ViewModels drive loading state.
 */
object TraveoRefreshConfig {
    const val SimulateInitialLoad: Boolean = true
    const val SimulatedDelayMillis: Long = 1350L
}

/**
 * Centralized pull-to-refresh + simulated shimmer container.
 *
 * - When [isLoading] is null (UI prototype mode), automatically runs the centralized initial load
 *   simulation (if [simulateInitialLoad] is true) and simulated pull-to-refresh delay.
 * - When [isLoading] is non-null, behaves as a controlled container for ViewModels or previews.
 *
 * During initial load, only shimmer is shown (no top spinner). During a user pull-to-refresh,
 * both the Material 3 indicator and shimmer run for [simulatedDelayMillis].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TraveoRefreshBox(
    modifier: Modifier = Modifier,
    isLoading: Boolean? = null,
    onRefresh: (() -> Unit)? = null,
    simulateInitialLoad: Boolean = TraveoRefreshConfig.SimulateInitialLoad,
    simulatedDelayMillis: Long = TraveoRefreshConfig.SimulatedDelayMillis,
    indicatorModifier: Modifier = Modifier.statusBarsPadding(),
    content: @Composable BoxScope.(isLoading: Boolean) -> Unit
) {
    val isInspection = LocalInspectionMode.current
    val scope = rememberCoroutineScope()
    val pullState = rememberPullToRefreshState()

    var initialSimulating by remember(simulateInitialLoad, isLoading) {
        mutableStateOf(isLoading == null && simulateInitialLoad && !isInspection)
    }
    var pullSimulating by remember { mutableStateOf(false) }
    var userPulled by remember { mutableStateOf(false) }

    LaunchedEffect(simulateInitialLoad, isLoading) {
        if (isLoading == null && simulateInitialLoad && !isInspection) {
            initialSimulating = true
            delay(simulatedDelayMillis)
            initialSimulating = false
        }
    }

    LaunchedEffect(isLoading) {
        if (isLoading == false) {
            userPulled = false
        }
    }

    val effectiveLoading = isLoading ?: (initialSimulating || pullSimulating)
    val isPullRefreshing = if (isLoading != null) {
        isLoading && userPulled
    } else {
        pullSimulating
    }

    val handleRefresh: () -> Unit = {
        if (isLoading != null && onRefresh != null) {
            userPulled = true
            onRefresh()
        } else if (!pullSimulating) {
            onRefresh?.invoke()
            scope.launch {
                pullSimulating = true
                delay(simulatedDelayMillis)
                pullSimulating = false
            }
        }
    }

    CompositionLocalProvider(LocalTraveoLoading provides effectiveLoading) {
        PullToRefreshBox(
            isRefreshing = isPullRefreshing,
            onRefresh = handleRefresh,
            state = pullState,
            modifier = modifier,
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = pullState,
                    isRefreshing = isPullRefreshing,
                    containerColor = MaterialTheme.colorScheme.surface,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .then(indicatorModifier)
                )
            }
        ) {
            content(effectiveLoading)
        }
    }
}
