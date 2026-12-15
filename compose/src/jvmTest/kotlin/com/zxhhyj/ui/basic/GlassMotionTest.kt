package com.zxhhyj.ui.basic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.use
import com.zxhhyj.ui.basic.item.ItemCheckbox
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.theme.starLightColorScheme
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalComposeUiApi::class)
class GlassMotionTest {
    @Test
    fun nestedPageCapturesDrawEachWallpaperUpdateOnlyOnce() {
        val wallpaper = mutableStateOf(Color.Red)
        var draws = 0
        ImageComposeScene(128, 64) {
            StarTheme(material = StarMaterial.LiquidGlass) {
                // The outer layer supplies overlays; the inner one supplies controls on the page.
                StarGlassBackdrop(modifier = Modifier.fillMaxSize(), background = {
                    StarGlassBackdrop(modifier = Modifier.fillMaxSize(), background = {
                        Box(Modifier.fillMaxSize().drawBehind {
                            draws++
                            drawRect(wallpaper.value)
                        })
                    }) { Card(Modifier.size(64.dp)) {} }
                }) { Card(Modifier.fillMaxSize()) {} }
            }
        }.use { scene ->
            fun sample() = scene.render().use { it.toComposeImageBitmap().toPixelMap()[96, 32] }
            val red = sample()
            assertEquals(1, draws)
            assertTrue(red.red > red.blue)
            wallpaper.value = Color.Blue
            Snapshot.sendApplyNotifications()
            val blue = sample()
            assertEquals(2, draws)
            assertTrue(blue.blue > blue.red)
        }
    }

    @Test
    fun buttonNeighboursPreserveTieOrderAndStrictReachWhileMoving() {
        val field = GlassButtons()
        val style = DropStyle(Color.White, Offset.Zero, Offset(1f, 1f), null, 0f)
        val drops = List(5) { GlassDrop(field, style) }
        ImageComposeScene(100, 20) {
            Row { drops.forEach { Box(Modifier.size(20.dp).onPlaced(it::place)) } }
        }.use { scene ->
            scene.render().close()
            val center = drops[2]
            fun nearest(reach: Float) = center.withNeighbours(reach) { first, second -> listOfNotNull(first, second) }
            assertEquals(emptyList(), nearest(0f))
            assertEquals(listOf(drops[1], drops[3]), nearest(40f))
            center.style = style.copy(shift = Offset(15f, 0f))
            assertEquals(listOf(drops[3]), nearest(5f))
            assertEquals(listOf(drops[3], drops[4]), nearest(40f))
        }
    }

    @Test
    fun tabLensTravelsBetweenUnequalTargetsInBothDirections() {
        for (direction in LayoutDirection.entries) {
            val selected = mutableStateOf(0)
            ImageComposeScene(340, 72) {
                StarTheme(starLightColorScheme(primary = Color.Blue), material = StarMaterial.LiquidGlass) {
                    CompositionLocalProvider(LocalLayoutDirection provides direction) {
                        StarGlassBackdrop(background = { Box(Modifier.fillMaxSize().background(Color.White)) }) {
                            AppTabRow {
                                listOf(62, 84, 110).forEachIndexed { i, width ->
                                    AppTab(selected.value == i, { selected.value = i }, Modifier.width(width.dp), enabled = i != 1) {}
                                }
                            }
                        }
                    }
                }
            }.use { scene ->
                var tick = 0L
                fun frame() = scene.render(tick++ * 16_000_000L)
                fun tabs() = scene.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = false) }
                    .filter { it.config.getOrNull(SemanticsProperties.Role) == Role.Tab }
                repeat(4) { frame().close() }
                val nodes = tabs().sortedBy { it.boundsInRoot.width }
                assertEquals(3, nodes.size)
                assertTrue(SemanticsProperties.Disabled in nodes[1].config)
                val start = nodes[0].boundsInRoot.center
                val end = nodes[2].boundsInRoot.center
                // The label-free blue selection moves beneath the tabs. A crossfade would leave two separate patches.
                fun lensCenter(): Float = frame().use { image ->
                    val pixels = image.toComposeImageBitmap().toPixelMap()
                    val tinted = (0 until pixels.width).filter { x ->
                        val pixel = pixels[x, start.y.toInt()]
                        pixel.blue - pixel.red > .055f
                    }
                    assertTrue(tinted.isNotEmpty(), "missing $direction lens")
                    assertTrue(tinted.last() - tinted.first() < 120, "a second lens appeared")
                    tinted.average().toFloat()
                }
                assertEquals(start.x, lensCenter(), 3f)
                scene.sendPointerEvent(PointerEventType.Press, end)
                scene.sendPointerEvent(PointerEventType.Release, end)
                val positions = List(32) { lensCenter() }
                assertTrue(positions.any { abs(it - start.x) > 20f && abs(it - end.x) > 20f }, "$direction: $positions")
                assertEquals(end.x, positions.last(), 3f)
                assertEquals(2, selected.value)
                assertEquals(1, tabs().count { it.config[SemanticsProperties.Selected] })
            }
        }
    }

    @Test
    fun progressHasIntermediateFramesButSemanticsAndTransparentCenterStayAccurate() {
        val target = mutableStateOf(.1f)
        ImageComposeScene(280, 48) {
            StarTheme(material = StarMaterial.LiquidGlass) {
                StarGlassBackdrop(background = { Box(Modifier.fillMaxSize().background(Color.White)) }) {
                    Column {
                        LinearProgressIndicator(target.value, color = Color.Blue, strokeWidth = 8.dp)
                        CircularProgressIndicator(target.value, color = Color.Blue)
                    }
                }
            }
        }.use { scene ->
            var tick = 0L
            fun width(): Int = scene.render(16_000_000L * tick++).use { frame ->
                val pixels = frame.toComposeImageBitmap().toPixelMap()
                assertEquals(Color.White, pixels[20, 28])
                (0 until 280).count { x -> pixels[x, 4].blue - pixels[x, 4].red > .45f }
            }
            assertTrue(width() in 22..32)
            target.value = .9f
            Snapshot.sendApplyNotifications()
            val widths = List(8) { width() }
            assertTrue(widths.any { it in 36..240 }, "$widths")
            val semantics = scene.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = false) }
                .mapNotNull { it.config.getOrNull(SemanticsProperties.ProgressBarRangeInfo)?.current }
            assertEquals(listOf(.9f, .9f), semantics)
            repeat(12) { width() }
            assertTrue(width() in 248..256)
        }
    }

    @Test
    fun nestedCheckboxSamplesTheCardAndCheckmarkEasesIn() {
        val checked = mutableStateOf(false)
        ImageComposeScene(280, 56) {
            StarTheme(starLightColorScheme(primary = Color.Blue), material = StarMaterial.LiquidGlass) {
                StarGlassBackdrop(background = { Box(Modifier.fillMaxSize().background(Color.White)) }) {
                    val original = LocalGlassLayer.current
                    Card(Modifier.size(280.dp, 56.dp)) {
                        val face = LocalGlassLayer.current
                        assertTrue(face != null && face !== original)
                        ItemCheckbox(text = {}, subText = {}, checked = checked.value, onCheckedChange = { checked.value = it })
                    }
                }
            }
        }.use { scene ->
            var tick = 0L
            fun shade() = scene.render(16_000_000L * tick++).use { frame ->
                val pixels = frame.toComposeImageBitmap().toPixelMap()
                pixels[252, 21].red
            }
            val off = shade()
            checked.value = true
            Snapshot.sendApplyNotifications()
            val frames = List(28) { shade() }
            assertTrue(frames.last() < off - .5f && frames.any { it > frames.last() + .1f && it < off - .1f }, "$frames")
        }
    }
}
