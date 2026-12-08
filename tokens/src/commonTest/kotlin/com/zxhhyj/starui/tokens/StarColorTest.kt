package com.zxhhyj.starui.tokens

import kotlin.test.Test
import kotlin.test.assertEquals

class StarColorTest {
    @Test
    fun compositeOverOpaqueSurface() {
        val result = StarPalette.black.withAlpha(0.12f).compositeOver(StarPalette.white)
        assertEquals(StarColor.of(0xFFE0E0E0), result)
    }

    @Test
    fun compositeOverTranslucentSurface() {
        val foreground = StarColor.of(0xFFFF0000).withAlpha(0.5f)
        val background = StarColor.of(0xFF0000FF).withAlpha(0.5f)
        val result = foreground.compositeOver(background)
        assertEquals(170, result.red)
        assertEquals(0, result.green)
        assertEquals(85, result.blue)
        assertEquals(0.75f, result.alpha)
    }

    @Test
    fun compositeOverTransparentSurface() {
        val foreground = StarPalette.brand.withAlpha(0.3f)
        assertEquals(foreground, foreground.compositeOver(StarPalette.black.withAlpha(0f)))
        assertEquals(0f, foreground.withAlpha(0f).compositeOver(StarPalette.white.withAlpha(0f)).alpha)
    }
}
