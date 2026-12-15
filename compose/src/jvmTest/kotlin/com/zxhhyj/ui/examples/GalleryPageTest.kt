package com.zxhhyj.ui.examples

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.use
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalComposeUiApi::class)
class GalleryPageTest {
    @Test
    fun settingsAndDetailsArePagesAndBackRestoresTheParent() {
        assertEquals(GalleryPage.entries.size, GalleryPage.entries.map { it.path }.toSet().size)
        ImageComposeScene(375, 840) { ComponentGallery() }.use { scene ->
            var time = 0L
            fun render(frames: Int = 2) = repeat(frames) {
                scene.render(time * 1_000_000L).close()
                time += 16L
            }
            fun nodes() = scene.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = false) }
            fun labels(name: String) = nodes().filter { node ->
                node.config.getOrNull(SemanticsProperties.Text)?.any { it.text == name } == true
            }
            fun tap(point: Offset) {
                scene.sendPointerEvent(PointerEventType.Press, point, timeMillis = time)
                scene.sendPointerEvent(PointerEventType.Release, point, timeMillis = time + 8L)
                time += 8L
                render()
            }
            fun back() = tap(nodes().single {
                it.config.getOrNull(SemanticsProperties.ContentDescription)?.contains("Back") == true
            }.boundsInRoot.center)
            render()
            tap(labels("Settings").last().boundsInRoot.center)
            assertTrue(labels("Actions").isEmpty())
            tap(labels("Privacy").single().boundsInRoot.center)
            assertTrue(labels("General").isEmpty())
            tap(labels("Show display name").single().boundsInRoot.center)
            back()
            assertTrue(labels("Private").isNotEmpty())
            assertFalse(labels("General").isEmpty())
            tap(labels("Details").single().boundsInRoot.center)
            assertTrue(labels("Privacy").isEmpty())
            tap(labels("Shapes").single().boundsInRoot.center)
            assertTrue(labels("Pill track").isNotEmpty())
            back()
            assertTrue(labels("Containers").isNotEmpty())
            // Rapid taps above interrupt each transition. The final page must still finish its entrance.
            val entering = labels("Containers").single().boundsInRoot.left
            render(22)
            assertTrue(entering < labels("Containers").single().boundsInRoot.left)
            assertTrue(labels("Pill track").isEmpty())
        }
    }
}
