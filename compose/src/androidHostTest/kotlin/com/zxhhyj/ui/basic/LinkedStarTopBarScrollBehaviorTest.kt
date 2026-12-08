package com.zxhhyj.ui.basic

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import kotlin.test.Test
import kotlin.test.assertEquals

class LinkedStarTopBarScrollBehaviorTest {
    private val drag = NestedScrollSource.UserInput

    @Test
    fun linkedBarFollowsListWithoutConsumingScrollTwice() {
        val listState = LazyListState()
        val behavior = StarTopBarScrollBehavior.followingList(listState)
        val bar = behavior.state
        bar.expandedHeight = 128
        bar.collapsedHeight = 64

        assertEquals(128, bar.currentHeight)
        assertEquals(Offset.Zero, behavior.onPreScroll(Offset(0f, -24f), drag))
        listState.requestScrollToItem(0, 24)
        assertEquals(-24f, bar.heightOffset)
        assertEquals(104, bar.currentHeight)

        listState.requestScrollToItem(0, 80)
        assertEquals(-64f, bar.heightOffset)
        listState.requestScrollToItem(2, 0)
        assertEquals(1f, bar.progress)
        assertEquals(Offset.Zero, behavior.onPostScroll(Offset.Zero, Offset(0f, 24f), drag))
        assertEquals(64, bar.currentHeight)

        // Programmatic scroll-to-top and scrollbar seeks do not dispatch nested scroll.
        listState.requestScrollToItem(0, 12)
        assertEquals(116, bar.currentHeight)
        listState.requestScrollToItem(0)
        assertEquals(0f, bar.progress)
        assertEquals(128, bar.currentHeight)
    }

    @Test
    fun linkedBarRecoversFromRetainedListPositionAndHeightChanges() {
        val listState = LazyListState(firstVisibleItemIndex = 7, firstVisibleItemScrollOffset = 24)
        val bar = StarTopBarScrollBehavior.followingList(listState).state
        // The collapsed child can be measured before the expanded parent.
        bar.collapsedHeight = 64
        assertEquals(0, bar.currentHeight)
        bar.expandedHeight = 128
        assertEquals(64, bar.currentHeight)

        listState.requestScrollToItem(0, 40)
        assertEquals(88, bar.currentHeight)
        // A stale saved top-bar progress must not override the retained list position.
        bar.heightOffset = 0f
        assertEquals(-40f, bar.heightOffset)
        bar.expandedHeight = 112
        bar.collapsedHeight = 56
        assertEquals(72, bar.currentHeight)
        listState.requestScrollToItem(0)
        assertEquals(112, bar.currentHeight)
    }

    @Test
    fun unlinkedBarStillConsumesNestedScroll() {
        val behavior = StarTopBarScrollBehavior()
        val bar = behavior.state
        bar.expandedHeight = 128
        bar.collapsedHeight = 64
        assertEquals(-64f, behavior.onPreScroll(Offset(0f, -80f), drag).y)
        assertEquals(64, bar.currentHeight)
        assertEquals(0f, behavior.onPreScroll(Offset(0f, 32f), drag).y)
        assertEquals(32f, behavior.onPostScroll(Offset.Zero, Offset(0f, 32f), drag).y)
        assertEquals(96, bar.currentHeight)
    }
}
