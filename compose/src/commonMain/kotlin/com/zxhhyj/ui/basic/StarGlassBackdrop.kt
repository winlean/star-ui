package com.zxhhyj.ui.basic

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme

/**
 * 只录制独立的背景插槽，前景控件可共享采样，不会将自身递归录入。容器由前景和 modifier 决定大小。
 * Records only the background slot, so foreground controls can share it without sampling themselves.
 * The foreground and modifier determine the size of the box.
 */
@Composable
public fun StarGlassBackdrop(
    background: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    StarGlassBackdrop(null, background, modifier, content)
}

/**
 * 静态壁纸可在 Wasm 上复用大面板的滤镜结果。动画、视频或滚动背景请传 null。
 * Opt in to reusing filtered panels over a stable wallpaper on Wasm. Change [backgroundKey] whenever
 * the background changes, or pass null for live content (video, animations or scrolling).
 */
@Composable
public fun StarGlassBackdrop(
    backgroundKey: Any?,
    background: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val layer = rememberGlassLayer()
    val size = if (backgroundKey != null && layer != null) remember { mutableStateOf(IntSize.Zero) } else null
    val capture = layer?.capture ?: Modifier
    Box(modifier) {
        Box(Modifier.matchParentSize().then(if (size == null) capture else capture.onSizeChanged { size.value = it }), content = background)
        val wallpaper = if (size != null && layer != null && backgroundKey != null) {
            Wallpaper(layer, backgroundKey, size.value)
        } else null
        CompositionLocalProvider(LocalGlassLayer provides layer, LocalWallpaper provides wallpaper) { content() }
    }
}

internal data class Wallpaper(val source: GlassLayer, val key: Any, val size: IntSize)
internal val LocalWallpaper = compositionLocalOf<Wallpaper?> { null }

internal interface GlassLayer {
    val capture: Modifier
    @Composable
    fun sample(shape: Shape, clear: Boolean = false, overlay: Boolean = false): Modifier
}

internal val LocalGlassLayer = compositionLocalOf<GlassLayer?> { null }

/** Include the underlying page only for overlapping panels; self-contained lenses sample just their own slot. */
@Composable
internal fun rememberGlassLayer(includePage: Boolean = false): GlassLayer? =
    if (StarTheme.material == StarMaterial.LiquidGlass) rememberPlatformGlassLayer(includePage) else null

@Composable
internal expect fun rememberPlatformGlassLayer(includePage: Boolean): GlassLayer?
