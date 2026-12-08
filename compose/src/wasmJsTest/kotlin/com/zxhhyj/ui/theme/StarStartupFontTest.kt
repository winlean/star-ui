@file:OptIn(ExperimentalWasmJsInterop::class)

package com.zxhhyj.ui.theme

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontListFontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.platform.LoadedFont
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue

class StarStartupFontTest {
    @OptIn(InternalComposeUiApi::class, ExperimentalTextApi::class)
    @Test
    fun synchronousFontFacesShareExactBytesAndWeightVariations() {
        val expected = byteArrayOf(0x12, 0x80.toByte(), 0xa5.toByte(), 0xff.toByte(), 0x37, 0x01, 0x00)
        try {
            for (size in 4..7) {
                setStartupFontMock(size)
                val styles = loadStartupTextStyles()
                assertFalse(hasStartupFontMock())
                val family = assertIs<FontListFontFamily>(styles.body.fontFamily)
                assertSame(family, styles.caption.fontFamily)
                assertSame(family, styles.paragraph.fontFamily)
                assertEquals(defaultStarFontWeights, family.fonts.map { it.weight })
                val sharedBytes = assertIs<LoadedFont>(family.fonts.first()).data
                assertContentEquals(expected.copyOf(size), sharedBytes)
                family.fonts.forEach { font ->
                    val loaded = assertIs<LoadedFont>(font)
                    assertSame(sharedBytes, loaded.data)
                    assertEquals(FontLoadingStrategy.Blocking, loaded.loadingStrategy)
                    assertEquals(FontStyle.Normal, loaded.style)
                    val axis = loaded.variationSettings.settings.single()
                    assertEquals("wght", axis.axisName)
                    assertEquals(font.weight.weight.toFloat(), axis.toVariationValue(null))
                }
            }
        } finally {
            clearStartupFontMock()
        }
    }

    @Test
    fun missingWrongTypeAndEmptyStartupBytesFailClearly() {
        clearStartupFontMock()
        try {
            assertTrue(assertFailsWith<IllegalStateException> { loadStartupTextStyles() }.message!!.contains("missing"))
            setInvalidStartupFontMock()
            assertTrue(assertFailsWith<IllegalStateException> { loadStartupTextStyles() }.message!!.contains("Uint8Array"))
            setStartupFontMock(0)
            assertTrue(assertFailsWith<IllegalStateException> { loadStartupTextStyles() }.message!!.contains("empty"))
        } finally {
            clearStartupFontMock()
        }
    }
}

@JsFun("""(size) => {
    const bytes = new Uint8Array([0x31, 0x12, 0x80, 0xa5, 0xff, 0x37, 0x01, 0x00, 0x42]);
    globalThis.__starUiStartupFont = () => bytes.subarray(1, 1 + size);
}""")
private external fun setStartupFontMock(size: Int)

@JsFun("() => { globalThis.__starUiStartupFont = () => ({}); }")
private external fun setInvalidStartupFontMock()

@JsFun("() => typeof globalThis.__starUiStartupFont !== 'undefined'")
private external fun hasStartupFontMock(): Boolean

@JsFun("() => { delete globalThis.__starUiStartupFont; }")
private external fun clearStartupFontMock()
