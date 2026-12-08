package com.zxhhyj.starui.tokens

import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * 8 位 sRGB 通道 + 浮点 alpha。
 *
 * alpha 保留浮点是为了避免「不透明度」在过桥时被压成 8 位：
 * Compose 的 `Color.copy(alpha = 0.08f)` 是浮点，CSS 侧要输出同样的 0.08，
 * 存成 8 位会变成 0.078，两端颜色就不再逐位相同。
 */
class StarColor private constructor(
    val red: Int,
    val green: Int,
    val blue: Int,
    val alpha: Float,
) {
    val isOpaque: Boolean get() = alpha >= 1f

    /** Compose 的 `Color(0xAARRGGBB)` 字面量。 */
    val argb: Long
        get() = (argbAlpha().toLong() shl 24) or (red.toLong() shl 16) or (green.toLong() shl 8) or blue.toLong()

    fun withAlpha(value: Float): StarColor = StarColor(red, green, blue, value)

    fun compositeOver(background: StarColor): StarColor {
        val backgroundContribution = background.alpha * (1f - alpha)
        val resultAlpha = alpha + backgroundContribution
        if (resultAlpha == 0f) return StarColor(0, 0, 0, 0f)

        fun blend(foreground: Int, behind: Int): Int =
            ((foreground * alpha + behind * backgroundContribution) / resultAlpha)
                .roundToInt().coerceIn(0, 255)

        return StarColor(
            red = blend(red, background.red),
            green = blend(green, background.green),
            blue = blend(blue, background.blue),
            alpha = resultAlpha,
        )
    }

    /** WCAG 相对亮度，与 Compose 的 `Color.luminance()` 使用同一公式。 */
    fun luminance(): Float =
        0.2126f * linearize(red) + 0.7152f * linearize(green) + 0.0722f * linearize(blue)

    val css: String
        get() = if (isOpaque) {
            "#" + hex(red) + hex(green) + hex(blue)
        } else {
            "rgb($red $green $blue / ${formatAlpha(alpha)})"
        }

    override fun equals(other: Any?): Boolean =
        this === other || (other is StarColor && red == other.red && green == other.green && blue == other.blue && alpha == other.alpha)

    override fun hashCode(): Int = ((red * 31 + green) * 31 + blue) * 31 + alpha.hashCode()

    override fun toString(): String = css

    private fun argbAlpha(): Int = (alpha * 255f).roundToInt().coerceIn(0, 255)

    companion object {
        fun of(argb: Long): StarColor = StarColor(
            red = ((argb shr 16) and 0xFF).toInt(),
            green = ((argb shr 8) and 0xFF).toInt(),
            blue = (argb and 0xFF).toInt(),
            alpha = ((argb shr 24) and 0xFF).toInt() / 255f,
        )

        /** 背景与前景显式配对：按对比度更强的那个选黑或白。 */
        fun contrastingContent(background: StarColor): StarColor {
            val luminance = background.luminance()
            val whiteContrast = 1.05f / (luminance + 0.05f)
            val blackContrast = (luminance + 0.05f) / 0.05f
            return if (whiteContrast >= blackContrast) of(0xFFFFFFFF) else of(0xFF000000)
        }

        private fun linearize(channel: Int): Float {
            val srgb = channel / 255f
            return if (srgb <= 0.04045f) srgb / 12.92f else ((srgb + 0.055f) / 1.055f).pow(2.4f)
        }

        private fun hex(channel: Int): String = channel.toString(16).padStart(2, '0')

        private fun formatAlpha(alpha: Float): String {
            val rounded = (alpha * 1000f).roundToInt() / 1000f
            val text = rounded.toString()
            return if (text.endsWith(".0")) text.dropLast(2) else text
        }
    }
}
