package com.zxhhyj.ui.basic

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest

private const val ScrollbarHideDelayMillis = 1100L

/**
 * 首次静默不显示；收到滚动/拖动活动时显示，静默达到延时后再将可见性设为 false（由界面淡出）。
 * Initially hidden when idle; reveal upon activity and then hide after an idle interval (the UI fades out).
 *
 * Each emission represents a change in the activity snapshot; repeated false values are significant:
 * the position/gesture may have changed without observing an intervening true value.
 */
internal suspend fun Flow<Boolean>.collectScrollbarVisibility(
    awaitIdleTimeout: suspend () -> Unit = { delay(ScrollbarHideDelayMillis) },
    onVisibilityChanged: (Boolean) -> Unit,
) {
    var hasObservedInitialState = false
    collectLatest { active ->
        val reveal = active || hasObservedInitialState
        hasObservedInitialState = true
        onVisibilityChanged(reveal)
        if (reveal && !active) {
            awaitIdleTimeout()
            onVisibilityChanged(false)
        }
    }
}
