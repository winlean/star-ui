package com.zxhhyj.ui.basic

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Backdrop 尚无鸿蒙制品，保留通用玻璃绘制。 / Keep the common glass finish without an OHOS Backdrop artifact. */
@Composable
internal actual fun rememberPlatformGlassLayer(includePage: Boolean): GlassLayer? = null

internal actual fun platformButtonOptics(layer: GlassLayer?, drop: GlassDrop): Modifier? = null
