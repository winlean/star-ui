package com.zxhhyj.ui.theme

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import com.kyant.shapes.RoundedCornerStyle
import com.kyant.shapes.RoundedRectangle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.zxhhyj.starui.tokens.StarAdaptiveLayouts
import com.zxhhyj.starui.tokens.StarMaterialWindowBreakpoints
import com.zxhhyj.starui.tokens.StarNavigationMode
import com.zxhhyj.starui.tokens.StarColor
import com.zxhhyj.starui.tokens.StarColorScheme as TokenColorScheme
import com.zxhhyj.starui.tokens.StarShapeCornerStyle
import com.zxhhyj.starui.tokens.StarShapes as TokenShapes
import com.zxhhyj.starui.tokens.StarSizes as TokenSizes
import com.zxhhyj.starui.tokens.StarSpacing as TokenSpacing
import com.zxhhyj.starui.tokens.StarTypography as TokenTypography
import com.zxhhyj.starui.tokens.starDarkColorScheme as tokenDarkColorScheme
import com.zxhhyj.starui.tokens.starLightColorScheme as tokenLightColorScheme
import kotlin.test.Test
import kotlin.test.assertEquals

class TokenAdapterTest {
    @Test
    fun defaultColorSchemesMatchTokens() {
        assertScheme(tokenLightColorScheme(), starLightColorScheme())
        assertScheme(tokenDarkColorScheme(), starDarkColorScheme())
    }

    @Test
    fun customAndCopiedColorsDeriveNewSemanticRoles() {
        val customPrimary = Color(0xFFFFFF00)
        val customSurface = Color(0x80FFFFFF)
        val actual = starDarkColorScheme(customPrimary).copy(surface = customSurface)
        val expected = tokenDarkColorScheme(StarColor.of(0xFFFFFF00)).copy(surface = StarColor.of(0x80FFFFFF))
        assertScheme(expected, actual)
        assertEquals(customPrimary, actual.primary)
        assertEquals(Color.Black, actual.onPrimary)
        assertEquals(actual.onPrimary, actual.contentColorFor(actual.primary))
        assertEquals(actual.onSurface, actual.contentColorFor(customSurface))
    }

    @Test
    fun geometryAndTypographyAdaptSharedNumbers() {
        assertEquals(TokenSpacing.md.dp, StarSpacing.md)
        assertEquals(TokenSizes.inputHeight.dp, StarSizes.inputHeight)
        assertEquals(TokenSizes.switchWidth.dp, StarSizes.switchWidth)
        assertEquals(TokenSizes.switchHeight.dp, StarSizes.switchHeight)
        assertEquals(TokenShapes.card.dp, StarShapes().cornerRadius)
        assertEquals(20.dp, StarShapes(20.dp).cornerRadius)

        val actual = starTextStyles(FontFamily.Monospace)
        assertEquals(TokenTypography.body.sizeSp.sp, actual.body.fontSize)
        assertEquals(FontWeight(TokenTypography.bodyMedium.weight), actual.bodyMedium.fontWeight)
        assertEquals(TokenTypography.paragraph.lineHeight?.em, actual.paragraph.lineHeight)
        assertEquals(TokenTypography.navigationRailLabel.sizeSp.sp, actual.navigationRailLabel.fontSize)
        assertEquals(FontFamily.Monospace, actual.detailTitle.fontFamily)
        assertEquals(TokenTypography.pageTitle.sizeSp.sp, actual.pageTitle.fontSize)
    }

    @Test
    fun fixedRadiusPresetsUseContinuousCornersIndependentOfBaseRadius() {
        for (shapes in listOf(StarShapes(), StarShapes(20.dp))) {
            val presets = listOf(
                shapes.card to shapes.cornerRadius,
                shapes.button to TokenShapes.button.dp,
                shapes.input to TokenShapes.input.dp,
                shapes.segmentTrack to TokenShapes.segmentTrack.dp,
                shapes.segment to TokenShapes.segment.dp,
                shapes.iconBadge to TokenShapes.iconBadge.dp,
                shapes.navigationItem to TokenShapes.navigationItem.dp,
                shapes.navigationRailItem to TokenShapes.navigationRailItem.dp,
                shapes.brand to TokenShapes.brand.dp,
            )
            for ((shape, radius) in presets) {
                assertEquals(RoundedRectangle(radius, RoundedCornerStyle.Continuous), shape)
            }
            val compactCorners = shapes.input.corners(Size(80f, 12f), LayoutDirection.Ltr, Density(1f))
            assertEquals(6f, compactCorners.topLeft)
            assertEquals(6f, compactCorners.bottomRight)
        }
    }

    @Test
    fun pillPresetUsesCircularEndsInWideAndTallBounds() {
        assertEquals(StarShapeCornerStyle.Circular, TokenShapes.presets.getValue("pill").style)
        assertEquals(TokenShapes.pill, TokenShapes.presets.getValue("pill").radius)
        val density = Density(2f)
        for (size in listOf(Size(200f, 12f), Size(12f, 200f), Size(40f, 40f))) {
            val expectedRadius = size.minDimension / 2f
            val outline = StarShapes().pill.createOutline(size, LayoutDirection.Ltr, density) as Outline.Rounded
            for (corner in listOf(outline.roundRect.topLeftCornerRadius, outline.roundRect.topRightCornerRadius,
                outline.roundRect.bottomRightCornerRadius, outline.roundRect.bottomLeftCornerRadius)) {
                assertEquals(expectedRadius, corner.x, 0.001f)
                assertEquals(expectedRadius, corner.y, 0.001f)
            }
        }
    }

    @Test
    fun customizedBaseStylesStillInheritCallerFontAndFlags() {
        val custom = starTextStyles().copy(body = TextStyle(fontSize = 19.sp, fontFamily = FontFamily.Serif))
        assertEquals(19.sp, custom.bodyMedium.fontSize)
        assertEquals(FontFamily.Serif, custom.labelStrong.fontFamily)
        assertEquals(TokenTypography.sectionTitle.sizeSp.sp, custom.sectionTitle.fontSize)
    }

    @Test
    fun unspecifiedFamiliesInheritWithoutReplacingExplicitBaseFamilies() {
        val inherited = starTextStyles(FontFamily.SansSerif)
        val custom = starTextStyles().copy(
            body = TextStyle(fontSize = 19.sp, fontFamily = FontFamily.Serif),
        )
        val resolved = custom.withFallbackFontFamilies(inherited)
        assertEquals(FontFamily.Serif, resolved.body.fontFamily)
        assertEquals(FontFamily.Serif, resolved.sectionTitle.fontFamily)
        assertEquals(FontFamily.SansSerif, resolved.caption.fontFamily)
        assertEquals(FontFamily.SansSerif, resolved.micro.fontFamily)
        assertEquals(FontFamily.SansSerif, resolved.paragraph.fontFamily)
        assertEquals(19.sp, resolved.body.fontSize)
    }

    @Test
    fun adaptiveWindowClassesUseSharedProfilesAtBoundaries() {
        val cases = listOf(
            390f to AppWindowWidthSizeClass.Compact,
            599.99f to AppWindowWidthSizeClass.Compact,
            600f to AppWindowWidthSizeClass.Medium,
            840f to AppWindowWidthSizeClass.Medium,
            959.99f to AppWindowWidthSizeClass.Medium,
            960f to AppWindowWidthSizeClass.Expanded,
            1600f to AppWindowWidthSizeClass.Expanded,
        )
        cases.forEach { (width, expected) ->
            val window = AppWindowSize(width.dp, 800.dp)
            assertEquals(expected, window.widthSizeClass)
            assertEquals(expected == AppWindowWidthSizeClass.Compact, window.isCompact)
            assertEquals(expected == AppWindowWidthSizeClass.Expanded, window.isExpanded)
            assertEquals(StarAdaptiveLayouts.resolve(width), window.adaptiveLayout)
        }
        assertEquals(StarNavigationMode.Bottom, AppWindowSize(599.dp).adaptiveLayout.navigation)
        assertEquals(StarNavigationMode.Rail, AppWindowSize(600.dp).adaptiveLayout.navigation)
        assertEquals(StarNavigationMode.Sidebar, AppWindowSize(960.dp).adaptiveLayout.navigation)
        assertEquals(StarSizes.bottomNavigationHeight, AppWindowSize(390.dp).adaptiveLayout.navigationHeight.dp)
        assertEquals(StarLayout.gutterMedium, AppWindowSize(840.dp).adaptiveLayout.gutter.dp)
        assertEquals(StarSizes.toolbar, AppWindowSize(960.dp).adaptiveLayout.toolbarHeight.dp)
    }

    @Test
    fun materialWindowSizeClassRetainsItsSeparateThresholds() {
        assertEquals(StarMaterialWindowBreakpoints.widthMedium.dp, WindowSizeClass.WIDTH_MEDIUM)
        assertEquals(StarMaterialWindowBreakpoints.widthExpanded.dp, WindowSizeClass.WIDTH_EXPANDED)
        assertEquals(StarMaterialWindowBreakpoints.heightMedium.dp, WindowSizeClass.HEIGHT_MEDIUM)
        assertEquals(StarMaterialWindowBreakpoints.heightExpanded.dp, WindowSizeClass.HEIGHT_EXPANDED)
        val compact = WindowSizeClass.calculateFromSize(DpSize(599.99.dp, 479.99.dp))
        val medium = WindowSizeClass.calculateFromSize(DpSize(600.dp, 480.dp))
        val upperMedium = WindowSizeClass.calculateFromSize(DpSize(839.99.dp, 899.99.dp))
        val expanded = WindowSizeClass.calculateFromSize(DpSize(840.dp, 900.dp))
        assertEquals(WindowWidthSizeClass.Compact, compact.widthSizeClass)
        assertEquals(WindowHeightSizeClass.Compact, compact.heightSizeClass)
        assertEquals(WindowWidthSizeClass.Medium, medium.widthSizeClass)
        assertEquals(WindowHeightSizeClass.Medium, medium.heightSizeClass)
        assertEquals(medium, upperMedium)
        assertEquals(WindowWidthSizeClass.Expanded, expanded.widthSizeClass)
        assertEquals(WindowHeightSizeClass.Expanded, expanded.heightSizeClass)
        assertEquals(AppWindowWidthSizeClass.Medium, AppWindowSize(840.dp).widthSizeClass)
    }

    private fun assertScheme(expected: TokenColorScheme, actual: StarColorScheme) {
        assertEquals(Color(expected.primary.argb), actual.primary)
        assertEquals(Color(expected.background.argb), actual.background)
        assertEquals(Color(expected.surface.argb), actual.surface)
        assertEquals(Color(expected.onSurface.argb), actual.onSurface)
        assertEquals(Color(expected.onSurfaceVariant.argb), actual.onSurfaceVariant)
        assertEquals(Color(expected.outline.argb), actual.outline)
        assertEquals(Color(expected.onSurfaceDisabled.argb), actual.onSurfaceDisabled)
        assertEquals(Color(expected.onPrimary.argb), actual.onPrimary)
        assertEquals(Color(expected.primaryContainer.argb), actual.primaryContainer)
        assertEquals(Color(expected.selectedContainer.argb), actual.selectedContainer)
        assertEquals(Color(expected.focusRing.argb), actual.focusRing)
        assertEquals(Color(expected.disabledContainer.argb), actual.disabledContainer)
        assertEquals(Color(expected.error.argb), actual.error)
        assertEquals(Color(expected.errorContainer.argb), actual.errorContainer)
        assertEquals(Color(expected.onError.argb), actual.onError)
        assertEquals(Color(expected.scrim.argb), actual.scrim)
        assertEquals(Color(expected.toastContainer.argb), actual.toastContainer)
        assertEquals(Color(expected.onToast.argb), actual.onToast)
        assertEquals(Color(expected.onArtwork.argb), actual.onArtwork)
        assertEquals(Color(expected.onArtworkSecondary.argb), actual.onArtworkSecondary)
        assertEquals(expected.isDark, actual.isDark)
    }
}
