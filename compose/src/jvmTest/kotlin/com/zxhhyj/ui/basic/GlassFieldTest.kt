package com.zxhhyj.ui.basic

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.use
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.theme.starLightColorScheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalComposeUiApi::class)
class GlassFieldTest {
    @Test
    fun disabledValueFieldFrostsOnlyItsBackdrop() {
        ImageComposeScene(320, 56) {
            StarTheme(material = StarMaterial.LiquidGlass) {
                StarGlassBackdrop(background = {
                    Box(Modifier.fillMaxSize().drawBehind {
                        drawRect(Color.Blue)
                        drawRect(Color.Red, size = Size(160f, size.height))
                    })
                }) {
                    AppTextField(TextFieldValue("Value"), {}, Modifier.fillMaxSize(), enabled = false, isError = true,
                        trailingIcon = { Box(Modifier.size(12.dp).background(Color.Green)) })
                }
            }
        }.use { scene ->
            val image = scene.render().use { it.toComposeImageBitmap().toPixelMap() }
            assertTrue(image[160, 28].red > image[224, 28].red)
            assertTrue(image[159, 28].blue > image[96, 28].blue)
            assertEquals(144, (0 until 56).sumOf { y -> (0 until 320).count { x -> image[x, y] == Color.Green } })
            val editor = scene.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = false) }
                .single { SemanticsProperties.EditableText in it.config }
            assertTrue(SemanticsProperties.Disabled in editor.config)
        }
    }

    @Test
    fun focusPressureAndValidationTransitionOnTheFaceNotTheEditor() {
        val source = MutableInteractionSource()
        val error = mutableStateOf(false)
        ImageComposeScene(320, 56) {
            StarTheme(starLightColorScheme(primary = Color.Blue), material = StarMaterial.LiquidGlass) {
                AppOutlinedTextField("", {}, Modifier.fillMaxSize(), interactionSource = source, isError = error.value)
            }
        }.use { scene ->
            var tick = 0L
            fun frame() = scene.render(tick++ * 16_000_000L)
            fun after(frames: Int) = run {
                repeat(frames - 1) { frame().close() }
                frame().use { it.toComposeImageBitmap().toPixelMap() }
            }
            val idle = after(2)[160, 28]
            source.tryEmit(FocusInteraction.Focus())
            val moving = after(7)[160, 28]
            val focused = after(16)
            assertTrue(idle.alpha < moving.alpha && moving.alpha < focused[160, 28].alpha)
            assertTrue(focused[160, 0].blue > focused[160, 0].red)
            val press = PressInteraction.Press(Offset(160f, 28f))
            source.tryEmit(press)
            assertTrue(after(10)[160, 28].alpha < focused[160, 28].alpha)
            source.tryEmit(PressInteraction.Release(press))
            error.value = true
            Snapshot.sendApplyNotifications()
            val invalid = after(20)
            assertTrue(invalid[160, 0].red > invalid[160, 0].blue)
            assertTrue(invalid[160, 28].red > invalid[160, 28].blue)
        }
    }

    @Test
    fun bothSwitchTracksRespectDisabledStateAndCommitDragOnlyOnRelease() {
        for (style in AppSwitchStyle.entries) {
            val enabled = mutableStateOf(false)
            val changes = mutableListOf<Boolean>()
            ImageComposeScene(96, 64) {
                StarTheme(material = StarMaterial.LiquidGlass) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        AppSwitch(checked = false, onCheckedChange = { changes += it }, enabled = enabled.value, style = style)
                    }
                }
            }.use { scene ->
                // The compact style uses release velocity. A real millisecond clock can coalesce
                // several events here and make its velocity estimator see a backwards fling.
                fun drag(start: Long) {
                    scene.sendPointerEvent(PointerEventType.Press, Offset(30f, 32f), timeMillis = start)
                    scene.sendPointerEvent(PointerEventType.Move, Offset(42f, 32f), timeMillis = start + 16)
                    scene.sendPointerEvent(PointerEventType.Move, Offset(54f, 32f), timeMillis = start + 32)
                    scene.sendPointerEvent(PointerEventType.Move, Offset(66f, 32f), timeMillis = start + 48)
                    scene.render().close()
                    assertTrue(changes.isEmpty(), "$style changed before release")
                    scene.sendPointerEvent(PointerEventType.Release, Offset(68f, 32f), timeMillis = start + 51)
                    scene.render().close()
                }
                scene.render().close()
                val disabled = scene.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = false) }
                    .single { it.config.getOrNull(SemanticsProperties.Role) == Role.Switch }
                assertTrue(SemanticsProperties.Disabled in disabled.config)
                drag(100L)
                assertTrue(changes.isEmpty(), "$style ignored disabled state")
                enabled.value = true
                Snapshot.sendApplyNotifications()
                scene.render().close()
                drag(300L)
                assertEquals(listOf(true), changes, style.toString())
            }
        }
    }
}
