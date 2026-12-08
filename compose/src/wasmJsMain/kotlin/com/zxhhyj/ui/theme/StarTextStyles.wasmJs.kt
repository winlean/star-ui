@file:OptIn(ExperimentalWasmJsInterop::class)

package com.zxhhyj.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.platform.Font
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny

private var startupTextStyles: StarTextStyles? = null

fun installStarUiStartupFont() {
    if (startupTextStyles == null) startupTextStyles = loadStartupTextStyles()
}

@Composable
internal actual fun defaultStarTextStyles(): StarTextStyles = checkNotNull(startupTextStyles) {
    "Call installStarUiStartupFont() before composing StarTheme on Wasm."
}

internal fun loadStartupTextStyles(): StarTextStyles {
    val bytes = checkNotNull(startupFontBytes()) {
        "Star UI startup font is missing. Load the startup font script before calling installStarUiStartupFont()."
    }
    val view = checkNotNull(fontDataView(bytes)) {
        "Star UI startup font script must return a Uint8Array."
    }
    val size = fontDataSize(view)
    check(size > 0) { "Star UI startup font data is empty." }
    val data = ByteArray(size)
    // Read four bytes per JS round trip rather than crossing the Wasm boundary for every byte.
    var offset = 0
    while (offset <= size - 4) {
        val word = fontDataWord(view, offset)
        data[offset++] = word.toByte()
        data[offset++] = (word ushr 8).toByte()
        data[offset++] = (word ushr 16).toByte()
        data[offset++] = (word ushr 24).toByte()
    }
    while (offset < size) {
        data[offset] = fontDataByte(view, offset).toByte()
        offset++
    }
    val family = FontFamily(defaultStarFontWeights.map { weight ->
        Font(
            identity = "harmonyos_sans_sc_variable",
            data = data,
            weight = weight,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
        )
    })
    clearStartupFontBytes()
    return starTextStyles(family)
}

@JsFun("() => typeof globalThis.__starUiStartupFont === 'function' ? globalThis.__starUiStartupFont() : null")
private external fun startupFontBytes(): JsAny?

@JsFun("(bytes) => bytes instanceof Uint8Array ? new DataView(bytes.buffer, bytes.byteOffset, bytes.byteLength) : null")
private external fun fontDataView(bytes: JsAny): JsAny?

@JsFun("(view) => view.byteLength")
private external fun fontDataSize(view: JsAny): Int

@JsFun("(view, offset) => view.getInt32(offset, true)")
private external fun fontDataWord(view: JsAny, offset: Int): Int

@JsFun("(view, offset) => view.getUint8(offset)")
private external fun fontDataByte(view: JsAny, offset: Int): Int

@JsFun("() => { delete globalThis.__starUiStartupFont; }")
private external fun clearStartupFontBytes()
