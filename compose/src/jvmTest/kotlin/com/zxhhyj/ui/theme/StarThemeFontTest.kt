package com.zxhhyj.ui.theme

import androidx.compose.runtime.AbstractApplier
import androidx.compose.runtime.Composition
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Recomposer
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.LocalSystemTheme
import androidx.compose.ui.SystemTheme
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontListFontFamily
import androidx.compose.ui.text.platform.LoadedFont
import androidx.compose.ui.unit.Density
import com.zxhhyj.starui.tokens.StarTypography as TokenTypography
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class StarThemeFontTest {
    @OptIn(InternalComposeUiApi::class)
    @Suppress("DEPRECATION")
    @Test
    fun defaultFamiliesAndWeightsPropagateThroughNestedThemes() = runBlocking {
        val recomposer = Recomposer(coroutineContext)
        val composition = Composition(object : AbstractApplier<Unit>(Unit) {
            override fun insertTopDown(index: Int, instance: Unit) = Unit
            override fun insertBottomUp(index: Int, instance: Unit) = Unit
            override fun remove(index: Int, count: Int) = Unit
            override fun move(from: Int, to: Int, count: Int) = Unit
            override fun onClear() = Unit
        }, recomposer)
        try {
            composition.setContent {
                CompositionLocalProvider(
                    LocalDensity provides Density(1f),
                    LocalSystemTheme provides SystemTheme.Light,
                ) {
                    val defaults = StarTheme.typography
                    val family = assertIs<FontListFontFamily>(defaults.body.fontFamily)
                    assertEquals(TokenTypography.all.values.map { it.weight }.toSet(), family.fonts.map { it.weight.weight }.toSet())
                    family.fonts.forEach { font ->
                        val loadedFont = assertIs<LoadedFont>(font)
                        val axis = loadedFont.variationSettings.settings.single()
                        assertEquals("wght", axis.axisName)
                        assertEquals(font.weight.weight.toFloat(), axis.toVariationValue(null))
                    }
                    assertFamily(defaults, family)
                    StarTheme {
                        assertEquals(defaults, StarTheme.typography)
                        assertEquals(family, LocalTextStyle.current.fontFamily)
                        StarTheme(colorScheme = starDarkColorScheme()) {
                            assertFamily(StarTheme.typography, family)
                        }
                        StarTheme(typography = starTextStyles(FontFamily.Monospace)) {
                            assertFamily(StarTheme.typography, FontFamily.Monospace)
                            StarTheme(typography = starTextStyles()) {
                                assertFamily(StarTheme.typography, FontFamily.Monospace)
                                assertEquals(FontFamily.Monospace, LocalTextStyle.current.fontFamily)
                            }
                        }
                    }
                }
            }
        } finally {
            composition.dispose()
            recomposer.cancel()
        }
    }

    private fun assertFamily(styles: StarTextStyles, family: FontFamily) {
        val roles = listOf(
            styles.body, styles.bodyMedium, styles.bodySmall, styles.caption, styles.paragraph,
            styles.micro, styles.label, styles.labelStrong, styles.navigationTitle, styles.sectionTitle,
            styles.detailTitle, styles.emptyTitle, styles.emptyTitleStrong, styles.pageTitleCompact,
            styles.pageTitle, styles.display, styles.hero, styles.brand, styles.navigationRailLabel,
        )
        roles.forEach { assertEquals(family, it.fontFamily) }
    }
}
