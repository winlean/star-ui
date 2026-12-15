package com.zxhhyj.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.use
import com.kyant.shapes.RoundedRectangle
import com.kyant.shapes.UnevenRoundedRectangle
import com.zxhhyj.starui.tokens.StarGlass
import com.zxhhyj.ui.basic.AppAlertDialog
import com.zxhhyj.ui.basic.AppCenterTopBar
import com.zxhhyj.ui.basic.AppOutlinedTextField
import com.zxhhyj.ui.basic.AppScaffold
import com.zxhhyj.ui.basic.AppSearchTextField
import com.zxhhyj.ui.basic.AppSlider
import com.zxhhyj.ui.basic.AppTextField
import com.zxhhyj.ui.basic.Button
import com.zxhhyj.ui.basic.ButtonDefaults
import com.zxhhyj.ui.basic.Card
import com.zxhhyj.ui.basic.DetailStats
import com.zxhhyj.ui.basic.EmptyContent
import com.zxhhyj.ui.basic.LocalAppBackHandler
import com.zxhhyj.ui.basic.LocalAppBackLabel
import com.zxhhyj.ui.basic.LocalGlassLayer
import com.zxhhyj.ui.basic.RoundColumn
import com.zxhhyj.ui.basic.SettingsChoiceRow
import com.zxhhyj.ui.basic.StarGlassBackdrop
import com.zxhhyj.ui.basic.StarSegmentedControl
import com.zxhhyj.ui.basic.Surface
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalComposeUiApi::class)
class StarMaterialTest {
    @Test
    fun legacyPositionalContentInheritsGlassAcrossColorSchemes() {
        val dark = starDarkColorScheme()
        val shapes = StarShapes(18.dp)
        ImageComposeScene(1, 1) {
            StarTheme {
                assertEquals(StarMaterial.Classic, StarTheme.material)
                StarTheme(material = StarMaterial.LiquidGlass, shapes = shapes) {
                    val content: @Composable () -> Unit = {
                        assertEquals(StarMaterial.LiquidGlass, StarTheme.material)
                        StarTheme(material = StarMaterial.Classic) {
                            assertEquals(StarMaterial.Classic, StarTheme.material)
                            assertEquals(dark, StarTheme.colors)
                            assertEquals(shapes, StarTheme.shapes)
                        }
                        assertEquals(StarMaterial.LiquidGlass, StarTheme.material)
                    }
                    StarTheme(dark, StarTheme.typography, StarTheme.shapes, content)
                }
            }
        }.use { it.render().close() }
    }

    @Test
    fun switchingMaterialRepaintsCardWithoutFilteringContent() {
        val material = mutableStateOf(StarMaterial.Classic)
        val colors = starDarkColorScheme()
        ImageComposeScene(96, 64) {
            StarTheme(colorScheme = colors, material = material.value) {
                StarTheme {
                    Card(Modifier.fillMaxSize()) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(Modifier.size(8.dp).background(Color.Green))
                        }
                    }
                }
            }
        }.use { scene ->
            fun pixels() = scene.render().use { it.toComposeImageBitmap().toPixelMap() }
            assertEquals(colors.surface, pixels()[48, 0])
            material.value = StarMaterial.LiquidGlass
            Snapshot.sendApplyNotifications()
            val glass = pixels()
            assertEquals(0f, glass[0, 0].alpha)
            assertTrue(glass[48, 0].alpha > glass[48, 2].alpha)
            assertTrue(glass[48, 0].red > glass[48, 2].red)
            assertNotEquals(glass[16, 16], glass[80, 48])
            // 同一处检查内容的硬边与紧邻的透光底色。 / Check the sharp content edge and the translucent pixel next to it.
            assertEquals(Color.Green, glass[44, 32])
            assertEquals(StarGlass.surfaceAlpha, glass[43, 32].alpha, 0.04f)
            material.value = StarMaterial.Classic
            Snapshot.sendApplyNotifications()
            assertEquals(colors.surface, pixels()[48, 0])
        }
    }

    @Test
    fun lensSamplesOnlyTheBackgroundAndReleasesItOnSwitch() {
        val material = mutableStateOf(StarMaterial.Classic)
        val field = mutableStateOf(Color.Blue)
        ImageComposeScene(128, 80) {
            StarTheme(material = material.value) {
                StarGlassBackdrop(background = {
                    Box(Modifier.fillMaxSize().drawBehind {
                        drawRect(field.value)
                        drawRect(Color.Red, size = Size(15f, size.height))
                    })
                }) {
                    Card(Modifier.fillMaxSize().padding(8.dp)) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Box(Modifier.size(8.dp).background(Color.Green))
                        }
                    }
                }
            }
        }.use { scene ->
            fun draw() = scene.render().use { it.toComposeImageBitmap().toPixelMap() }
            val classic = draw()[10, 40]
            material.value = StarMaterial.LiquidGlass
            Snapshot.sendApplyNotifications()
            val glass = draw()
            // 左边缘位于红条上，折射后采到右侧蓝色；前景的绿色方块不参与滤镜。
            // The left edge sits over red but refracts blue from the right. The green foreground stays sharp.
            assertEquals(Color.Red, glass[6, 40])
            assertEquals(Color.Red, glass[8, 8])
            assertTrue(glass[10, 40].blue > glass[10, 40].red, glass[10, 40].toString())
            assertEquals(Color.Green, glass[60, 40])
            field.value = Color.Green
            Snapshot.sendApplyNotifications()
            val updated = draw()[10, 40]
            assertTrue(updated.green > updated.red && updated.green > updated.blue, updated.toString())
            material.value = StarMaterial.Classic
            Snapshot.sendApplyNotifications()
            assertEquals(classic, draw()[10, 40])
        }
    }

    @Test
    fun statsAndEmptyMessageUseCompactPlatesNotAFullScreenTint() {
        val material = mutableStateOf(StarMaterial.Classic)
        ImageComposeScene(300, 200) {
            StarTheme(material = material.value) {
                Box(Modifier.fillMaxSize().background(Color.Blue)) {
                    DetailStats("12" to "Items", "3" to "Groups")
                    EmptyContent("Empty")
                }
            }
        }.use { scene ->
            fun pixels() = scene.render().use { it.toComposeImageBitmap().toPixelMap() }
            val classic = pixels()
            assertEquals(Color.Blue, classic[150, 14])
            assertEquals(Color.Blue, classic[116, 100])
            material.value = StarMaterial.LiquidGlass
            Snapshot.sendApplyNotifications()
            val glass = pixels()
            assertTrue(glass[150, 14].red > .5f)
            assertTrue(glass[116, 100].red > .5f)
            assertEquals(Color.Blue, glass[30, 100])
        }
    }

    @Test
    fun glassEditorsFrostTheBackgroundWithoutChangingDisabledSemanticsOrEditorCount() {
        val material = mutableStateOf(StarMaterial.Classic)
        val tint = mutableStateOf(Color.Blue)
        ImageComposeScene(320, 280) {
            StarTheme(material = material.value) {
                StarGlassBackdrop(modifier = Modifier.fillMaxSize(), background = {
                    Box(Modifier.fillMaxSize().drawBehind {
                        drawRect(tint.value)
                        drawRect(Color.Red, size = Size(160f, size.height))
                    })
                }) {
                    Column {
                        val field = Modifier.size(320.dp, 56.dp)
                        AppSearchTextField("", {}, field)
                        AppTextField("", {}, field)
                        AppOutlinedTextField("", {}, field)
                        AppSearchTextField("", {}, field, enabled = false)
                        AppOutlinedTextField("", {}, field, enabled = false)
                    }
                }
            }
        }.use { scene ->
            fun render() = scene.render().use { it.toComposeImageBitmap().toPixelMap() }
            val original = render()
            assertEquals(Color.Blue, original[160, 140])
            material.value = StarMaterial.LiquidGlass
            Snapshot.sendApplyNotifications()
            val glass = render()
            val rows = listOf(28, 84, 140, 196, 252)
            for (y in rows) {
                // Both neighbours contribute at the split; the tint alone cannot satisfy these inequalities.
                assertTrue(glass[160, y].red > glass[235, y].red, "right half: y=$y")
                assertTrue(glass[159, y].blue > glass[85, y].blue, "left half: y=$y")
            }
            tint.value = Color.Green
            Snapshot.sendApplyNotifications()
            val updated = render()
            for (y in rows) assertTrue(updated[235, y].green > glass[235, y].green)
            val editors = scene.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = false) }
                .filter { SemanticsProperties.EditableText in it.config }
            assertEquals(5, editors.size)
            assertEquals(2, editors.count { SemanticsProperties.Disabled in it.config })
        }
    }

    @Test
    fun uniformPanelMatchesGeneralLensWithBothBlurRadii() {
        val general = mutableStateOf(false)
        val radius = 14.dp
        ImageComposeScene(128, 120) {
            StarTheme(material = StarMaterial.LiquidGlass) {
                StarGlassBackdrop(modifier = Modifier.fillMaxSize(), background = {
                    Box(Modifier.fillMaxSize().drawBehind {
                        drawRect(Color.Blue)
                        for (x in 0..128 step 9) drawRect(Color.Red, Offset(x.toFloat(), 0f), Size(4f, size.height))
                    })
                }) {
                    val shape = if (general.value) UnevenRoundedRectangle(radius, radius, radius, radius)
                        else RoundedRectangle(radius)
                    val layer = checkNotNull(LocalGlassLayer.current)
                    Column {
                        for (overlay in listOf(false, true)) {
                            Spacer(Modifier.size(128.dp, 60.dp).then(layer.sample(shape, overlay = overlay)))
                        }
                    }
                }
            }
        }.use { scene ->
            fun pixels() = scene.render().use { it.toComposeImageBitmap().toPixelMap() }
            scene.render().close()
            val panel = pixels()
            assertTrue(panel[64, 30].red > 0f && panel[64, 30].blue > 0f)
            assertNotEquals(panel[64, 30], panel[64, 90])
            general.value = true
            Snapshot.sendApplyNotifications()
            scene.render().close()
            val reference = pixels()
            for (y in 0 until 120) for (x in 0 until 128) assertEquals(reference[x, y], panel[x, y], "$x, $y")
        }
    }

    @Test
    fun nestedSettingsAndToolbarLensesSampleOnlyTheirOwnFrostedFaces() {
        val material = mutableStateOf(StarMaterial.LiquidGlass)
        var backs = 0
        ImageComposeScene(320, 160) {
            StarTheme(material = material.value) {
                StarGlassBackdrop(background = { Box(Modifier.fillMaxSize().background(Color.Blue)) }, modifier = Modifier.fillMaxSize()) {
                    val wallpaper = LocalGlassLayer.current
                    AppScaffold(Modifier.fillMaxSize(), topBar = {
                        val body = LocalGlassLayer.current
                        CompositionLocalProvider(LocalAppBackHandler provides { backs++ }, LocalAppBackLabel provides "Return") {
                            AppCenterTopBar(title = {
                                val face = LocalGlassLayer.current
                                assertEquals(material.value == StarMaterial.LiquidGlass, face != null)
                                assertTrue(face == null || (face !== body && face !== wallpaper))
                            })
                        }
                    }) { insets ->
                        Box(Modifier.fillMaxSize().drawBehind { drawRect(Color.Red, Offset(36f, 0f), Size(1f, size.height)) })
                        Box(Modifier.padding(insets)) {
                            RoundColumn {
                                val face = LocalGlassLayer.current
                                assertEquals(material.value == StarMaterial.LiquidGlass, face != null)
                                assertTrue(face == null || face !== wallpaper)
                                AppTextField("", {}, Modifier.size(280.dp, 60.dp))
                            }
                        }
                    }
                }
            }
        }.use { scene ->
            fun draw() = scene.render().use { it.toComposeImageBitmap().toPixelMap() }
            val glass = draw()
            assertEquals(Color.Red, glass[36, 150])
            assertEquals(glass[35, 19].blue, glass[36, 19].blue, .05f)
            val back = scene.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = false) }
                .single { it.config.getOrNull(SemanticsProperties.ContentDescription)?.contains("Return") == true }
            val point = back.boundsInRoot.center
            scene.sendPointerEvent(PointerEventType.Press, point)
            scene.sendPointerEvent(PointerEventType.Release, point)
            assertEquals(1, backs)
            material.value = StarMaterial.Classic
            Snapshot.sendApplyNotifications()
            assertEquals(starLightColorScheme().background, draw()[155, 24])
        }
    }

    @Test
    fun dialogFrostsThePageAndKeepsItsOwnContentSharp() {
        val background = mutableStateOf(Color.Blue)
        val material = mutableStateOf(StarMaterial.LiquidGlass)
        val open = mutableStateOf(true)
        ImageComposeScene(400, 220) {
            StarTheme(material = material.value) {
                StarGlassBackdrop(modifier = Modifier.fillMaxSize(), background = {
                    Box(Modifier.fillMaxSize().drawBehind {
                        drawRect(background.value)
                        drawRect(Color.Green, Offset(200f, 0f), Size(1f, size.height))
                    })
                }) {
                    if (open.value) AppAlertDialog(
                        onDismissRequest = { open.value = false },
                        modifier = Modifier.size(260.dp, 96.dp),
                        confirmButton = {},
                        text = { Box(Modifier.size(16.dp).background(Color.Black)) },
                    )
                }
            }
        }.use { scene ->
            var tick = 0L
            fun draw() = run {
                Snapshot.sendApplyNotifications()
                // Wait for the native dialog's fade-in/out; the first frames still show the page underneath.
                repeat(12) { scene.render(tick++ * 32_000_000L).close() }
                scene.render(tick++ * 32_000_000L).use { it.toComposeImageBitmap().toPixelMap() }
            }
            val glass = draw()
            // The scrim alone must not blur the page; the one-pixel stripe disappears only inside the panel.
            assertTrue(glass[200, 20].green - glass[199, 20].green > .3f)
            assertEquals(glass[199, 110].green, glass[200, 110].green, .025f)
            assertTrue(glass[200, 110].blue - glass[200, 110].red > .25f)
            // The black square in the dialog body still has a sharp edge, not a blurred halo.
            assertTrue((70 until 160).any { x -> glass[x, 108] == Color.Black && glass[x - 1, 108].blue > .8f })
            background.value = Color.Red
            val updated = draw()
            assertTrue(updated[200, 110].red - updated[200, 110].blue > .25f)
            material.value = StarMaterial.Classic
            assertEquals(starLightColorScheme().surface, draw()[200, 110])
            scene.sendPointerEvent(PointerEventType.Press, Offset(10f, 10f))
            scene.sendPointerEvent(PointerEventType.Release, Offset(10f, 10f))
            assertEquals(Color.Green, draw()[200, 110])
        }
    }

    @Test
    fun choicesStayInteractiveOnGlass() {
        val selected = mutableStateOf(0)
        ImageComposeScene(248, 64) {
            StarTheme(colorScheme = starDarkColorScheme(), material = StarMaterial.LiquidGlass) {
                StarGlassBackdrop(background = { Box(Modifier.fillMaxSize().background(Color.Blue)) }) {
                    SettingsChoiceRow(listOf(0 to "A", 1 to "B"), selected.value, { selected.value = it }, Modifier.size(248.dp, 64.dp))
                }
            }
        }.use { scene ->
            scene.render().close()
            val p = Offset(182f, 22f)
            scene.sendPointerEvent(PointerEventType.Press, p)
            scene.sendPointerEvent(PointerEventType.Release, p)
            scene.render().close()
            assertEquals(1, selected.value)
            val options = scene.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = false) }
                .filter { it.config.getOrNull(SemanticsProperties.Role) == Role.RadioButton }
            assertEquals(2, options.size)
            assertEquals(1, options.count { it.config[SemanticsProperties.Selected] })
        }
    }

    @Test
    fun clearButtonBendsGridAtRimWithoutFrostingCenter() {
        ImageComposeScene(180, 80) {
            StarTheme(material = StarMaterial.LiquidGlass) {
                StarGlassBackdrop(background = {
                    Box(Modifier.fillMaxSize().drawBehind {
                        drawRect(Color.Blue)
                        drawRect(Color.Red, size = Size(21f, size.height))
                        drawRect(Color.Green, Offset(90f, 0f), Size(1f, size.height))
                    })
                }) {
                    Button(onClick = {}, modifier = Modifier.size(180.dp, 80.dp).padding(8.dp),
                        colors = ButtonDefaults.clearButtonColors(tint = 0f)) {}
                }
            }
        }.use { scene ->
            scene.render().use { frame ->
                val image = frame.toComposeImageBitmap().toPixelMap()
                assertTrue(image[10, 40].blue > image[10, 40].red, image[10, 40].toString())
                assertEquals(Color.Green, image[90, 40])
                assertEquals(Color.Blue, image[91, 40])
            }
        }
    }

    @Test
    fun adjacentButtonsJoinAcrossLayoutBoundsWithoutMergingActions() {
        val gap = mutableStateOf(10)
        val clicks = mutableListOf<Int>()
        ImageComposeScene(260, 96) {
            StarTheme(material = StarMaterial.LiquidGlass) {
                StarGlassBackdrop(modifier = Modifier.fillMaxSize(), background = { Box(Modifier.fillMaxSize().background(Color.White)) }) {
                    Row(Modifier.align(Alignment.Center)) {
                        repeat(2) { i ->
                            if (i == 1) Spacer(Modifier.width(gap.value.dp))
                            Button(onClick = { clicks += i }, Modifier.size(86.dp, 60.dp),
                                colors = ButtonDefaults.buttonColors(Color.Blue)) {}
                        }
                    }
                }
            }
        }.use { scene ->
            fun at(g: Int) = run {
                gap.value = g
                Snapshot.sendApplyNotifications()
                scene.render().close()
                scene.render().use { it.toComposeImageBitmap().toPixelMap() }
            }
            assertTrue(at(10)[130, 48].red > .7f)
            assertTrue(at(4)[130, 48].red > .6f)
            val joined = at(0)
            for (x in 125..134) {
                assertTrue(joined[x, 48].red < .35f, "seam at $x: ${joined[x, 48]}")
                assertTrue(joined[x, 48].blue > .72f)
            }
            assertTrue(joined[130, 26].red > .7f, "concave neck should not become a rectangle")
            val buttons = scene.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = false) }
                .filter { it.config.getOrNull(SemanticsProperties.Role) == Role.Button }
            assertEquals(2, buttons.size)
            for (x in listOf(87f, 173f)) {
                scene.sendPointerEvent(PointerEventType.Press, Offset(x, 48f))
                scene.sendPointerEvent(PointerEventType.Release, Offset(x, 48f))
            }
            assertEquals(listOf(0, 1), clicks)
            assertTrue(at(10)[130, 48].red > .7f)
        }
    }

    @Test
    fun mirrorTracksTheNeighbourAndTheBackdropWithoutTintingTheCenter() {
        val ink = mutableStateOf(Color.Blue)
        val outside = mutableStateOf(Color.Red)
        val enabled = mutableStateOf(true)
        ImageComposeScene(280, 120) {
            StarTheme(material = StarMaterial.LiquidGlass) {
                StarGlassBackdrop(modifier = Modifier.fillMaxSize(), background = {
                    Box(Modifier.fillMaxSize().drawBehind {
                        drawRect(Color.White)
                        drawRect(outside.value, size = Size(size.width, 30f))
                    })
                }) {
                    Row(Modifier.align(Alignment.Center)) {
                        Button({}, Modifier.size(130.dp, 60.dp), colors = ButtonDefaults.clearButtonColors(0f)) {}
                        Spacer(Modifier.width(10.dp))
                        Button({}, Modifier.size(60.dp), enabled = enabled.value, colors = ButtonDefaults.buttonColors(ink.value)) {}
                    }
                }
            }
        }.use { scene ->
            fun pixels() = run {
                Snapshot.sendApplyNotifications()
                scene.render().close()
                scene.render().use { it.toComposeImageBitmap().toPixelMap() }
            }
            val blue = pixels()
            assertTrue(blue[165, 60].blue - blue[165, 60].red > .1f, blue[165, 60].toString())
            assertTrue(blue[105, 34].red - blue[105, 34].blue > .15f)
            ink.value = Color.Red
            outside.value = Color.Green
            val red = pixels()
            assertTrue(red[165, 60].red - red[165, 60].blue > .1f)
            assertTrue(red[105, 34].green - red[105, 34].red > .15f)
            assertEquals(blue[105, 60], red[105, 60])
            enabled.value = false
            val muted = pixels()[165, 60]
            assertEquals(muted.red, muted.blue, .04f)
        }
    }

    @Test
    fun holdingGlassSliderRevealsTrackAndReleasingRestoresWhiteThumb() {
        ImageComposeScene(240, 48) {
            StarTheme(material = StarMaterial.LiquidGlass) {
                AppSlider(.5f, {}, thumbSize = 20.dp, activeTrackColor = Color.Red)
            }
        }.use { scene ->
            fun pixel(ms: Long) = scene.render(ms * 1_000_000L).use { it.toComposeImageBitmap().toPixelMap()[116, 24] }
            val center = Offset(120f, 24f)
            assertEquals(Color.White, pixel(0))
            scene.sendPointerEvent(PointerEventType.Press, center)
            repeat(25) { pixel(16L * (it + 1)) }
            val glass = pixel(416)
            assertTrue(glass.red > .8f && glass.blue < .25f, glass.toString())
            scene.sendPointerEvent(PointerEventType.Release, center)
            repeat(45) { pixel(432L + 16L * it) }
            assertEquals(Color.White, pixel(1184))
        }
    }

    @Test
    fun segmentedDragMaintainsOneSetOfTabsAndOnlyCommitsOnRelease() {
        val selected = mutableStateOf(0)
        val commits = mutableListOf<Int>()
        ImageComposeScene(300, 48) {
            StarTheme(material = StarMaterial.LiquidGlass) {
                StarSegmentedControl(listOf(0, 1, 2), selected.value, { selected.value = it; commits += it },
                    Modifier.fillMaxSize(), enabled = { it != 1 }) { "Item $it" }
            }
        }.use { scene ->
            fun frame(ms: Long) = scene.render(ms * 1_000_000L).close()
            fun tabs() = scene.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = false) }
                .filter { it.config.getOrNull(SemanticsProperties.Role) == Role.Tab }
            frame(0)
            scene.sendPointerEvent(PointerEventType.Press, Offset(50f, 24f))
            scene.sendPointerEvent(PointerEventType.Move, Offset(150f, 24f))
            frame(16)
            frame(166)
            assertEquals(3, tabs().size)
            assertEquals(1, tabs().count { SemanticsProperties.Disabled in it.config })
            scene.sendPointerEvent(PointerEventType.Move, Offset(250f, 24f))
            frame(200)
            assertTrue(commits.isEmpty())
            scene.sendPointerEvent(PointerEventType.Release, Offset(250f, 24f))
            frame(216)
            assertEquals(listOf(2), commits)
        }
    }

    @Test
    fun translucentListUnderToolbarDoesNotLeaveASharpSecondImage() {
        ImageComposeScene(256, 128) {
            StarTheme(material = StarMaterial.LiquidGlass) {
                StarGlassBackdrop(background = { Box(Modifier.fillMaxSize().background(Color.Blue)) }) {
                    AppScaffold(Modifier.fillMaxSize(), topBar = { AppCenterTopBar(title = {}) }) {
                        Box(Modifier.fillMaxSize().drawBehind {
                            drawRect(Color.Red, Offset(128f, 0f), Size(1f, size.height))
                        })
                    }
                }
            }
        }.use { scene ->
            val image = scene.render().use { it.toComposeImageBitmap().toPixelMap() }
            assertEquals(Color.Red, image[128, 96])
            assertEquals(image[127, 24].blue, image[128, 24].blue, .02f)
            assertTrue(image[128, 24].blue > image[128, 24].red + .08f)
        }
    }

    @Test
    fun scaffoldBlursTheBodyOnlyUnderTheGlassToolbar() {
        val material = mutableStateOf(StarMaterial.Classic)
        ImageComposeScene(256, 128) {
            StarTheme(material = material.value) {
                AppScaffold(Modifier.fillMaxSize(), topBar = { AppCenterTopBar(title = {}) }) {
                    Box(Modifier.fillMaxSize().drawBehind {
                        drawRect(Color.Blue)
                        drawRect(Color.Red, size = Size(128f, size.height))
                    })
                }
            }
        }.use { scene ->
            fun draw() = scene.render().use { it.toComposeImageBitmap().toPixelMap() }
            assertEquals(starLightColorScheme().background, draw()[128, 24])
            material.value = StarMaterial.LiquidGlass
            Snapshot.sendApplyNotifications()
            val image = draw()
            assertTrue(image[128, 24].red > image[192, 24].red)
            assertTrue(image[127, 24].blue > image[64, 24].blue)
            assertEquals(Color.Red, image[127, 96])
            assertEquals(Color.Blue, image[128, 96])
        }
    }

    @Test
    fun glassKeepsExplicitBordersTransparentFillsAndDisabledButtons() {
        val colors = starLightColorScheme()
        ImageComposeScene(96, 192) {
            StarTheme(colorScheme = colors, material = StarMaterial.LiquidGlass) {
                val size = Modifier.size(96.dp, 48.dp)
                Column {
                    Button(onClick = {}, modifier = size) {}
                    Button(onClick = {}, modifier = size, enabled = false) {}
                    Button(onClick = {}, modifier = size, colors = ButtonDefaults.buttonColors(Color.Transparent)) {}
                    Surface(size, color = Color.Transparent, border = BorderStroke(StarSizes.border, Color.Blue)) {}
                }
            }
        }.use { scene ->
            scene.render().use { image ->
                val pixels = image.toComposeImageBitmap().toPixelMap()
                assertEquals(StarGlass.tintAlpha, pixels[48, 24].alpha, 0.02f)
                assertEquals(colors.disabledContainer, pixels[48, 72])
                assertEquals(0f, pixels[48, 96].alpha)
                assertEquals(0f, pixels[48, 120].alpha)
                assertEquals(Color.Blue, pixels[48, 144])
                assertEquals(0f, pixels[48, 168].alpha)
            }
            val buttons = scene.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = false) }
                .filter { it.config.getOrNull(SemanticsProperties.Role) == Role.Button }
            assertEquals(3, buttons.size)
            assertEquals(1, buttons.count { SemanticsProperties.Disabled in it.config })
        }
    }
}
