package com.zxhhyj.ui.basic

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ScrollbarVisibilityTest {
    @Test
    fun idleHidesOnlyAfterActivityStopsAndDelayFinishes() = withVisibilityProbe {
        activity.send(false)
        assertFalse(visibility.receive())
        assertTrue(timeouts.tryReceive().isFailure)

        activity.send(true)
        assertTrue(visibility.receive())
        assertTrue(timeouts.tryReceive().isFailure)

        activity.send(false)
        assertTrue(visibility.receive())
        val timeout = timeouts.receive()
        assertTrue(visibility.tryReceive().isFailure)

        timeout.complete(Unit)
        assertFalse(visibility.receive())
    }

    @Test
    fun resumedScrollOrDragCancelsOldHideAndRestartsDelayOnRelease() = withVisibilityProbe {
        activity.send(true)
        assertTrue(visibility.receive())
        activity.send(false)
        assertTrue(visibility.receive())
        val oldTimeout = timeouts.receive()

        activity.send(true)
        assertTrue(visibility.receive())
        assertTrue(oldTimeout.isCancelled)
        assertFalse(oldTimeout.complete(Unit))
        assertTrue(visibility.tryReceive().isFailure)

        activity.send(false)
        assertTrue(visibility.receive())
        timeouts.receive().complete(Unit)
        assertFalse(visibility.receive())
    }

    @Test
    fun transientScrollOrQuickPressAlsoRevealsAndRestartsIdleDelay() = withVisibilityProbe {
        activity.send(false)
        assertFalse(visibility.receive())

        // A position or gesture-sequence update may be observed only after the activity ends.
        activity.send(false)
        assertTrue(visibility.receive())
        val oldTimeout = timeouts.receive()
        activity.send(false)
        assertTrue(visibility.receive())
        assertTrue(oldTimeout.isCancelled)
        assertTrue(visibility.tryReceive().isFailure)

        timeouts.receive().complete(Unit)
        assertFalse(visibility.receive())
    }

    private class VisibilityProbe {
        val activity = Channel<Boolean>(Channel.UNLIMITED)
        val visibility = Channel<Boolean>(Channel.UNLIMITED)
        val timeouts = Channel<CompletableDeferred<Unit>>(Channel.UNLIMITED)

        suspend fun awaitIdleTimeout() {
            val timeout = CompletableDeferred<Unit>()
            timeouts.send(timeout)
            try {
                timeout.await()
            } finally {
                timeout.cancel()
            }
        }
    }

    /** A controllable timeout tests cancellation and expiry without sleeps or a real UI runtime. */
    private fun withVisibilityProbe(assertions: suspend VisibilityProbe.() -> Unit) = runBlocking {
        withTimeout(5_000L) {
            val probe = VisibilityProbe()
            val observer = launch {
                probe.activity.receiveAsFlow().collectScrollbarVisibility(
                    awaitIdleTimeout = probe::awaitIdleTimeout,
                    onVisibilityChanged = { probe.visibility.trySend(it).getOrThrow() },
                )
            }
            try {
                probe.assertions()
            } finally {
                observer.cancelAndJoin()
            }
        }
    }
}
