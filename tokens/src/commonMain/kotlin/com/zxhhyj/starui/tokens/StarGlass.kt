package com.zxhhyj.starui.tokens

/** 玻璃只改变绘制层，不修改语义配色。 / Glass changes the paint layer, never the semantic palette. */
public object StarGlass {
    public const val surfaceAlpha: Float = 0.64f
    // 保持强调色上小字号文字的对比度。 / Preserve contrast for small labels on accent fills.
    public const val tintAlpha: Float = 0.96f
    public const val shineAlpha: Float = 0.20f
    public const val rimAlpha: Float = 0.66f
    public const val shadeAlpha: Float = 0.10f
}
