package com.zxhhyj.ui.basic

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.backdrops.rememberCanvasBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.drawPlainBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.runtimeShaderEffect
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.isRenderEffectSupported
import com.kyant.backdrop.isRuntimeShaderSupported
import com.kyant.shapes.RoundedRectangle
import com.kyant.shapes.RoundedRectangularShape
import com.zxhhyj.ui.theme.StarSpacing
import com.zxhhyj.ui.theme.StarTheme

@Composable
internal actual fun rememberPlatformGlassLayer(includePage: Boolean): GlassLayer? {
    if (!isRenderEffectSupported()) return null
    val layer = rememberGraphicsLayer()
    val capture = remember(layer) { SharedBackdrop(layer) }
    // Blur a complete scene. Otherwise transparent gaps in the blurred list reveal the sharp text underneath.
    val source = if (includePage) {
        val base = StarTheme.colors.background
        val page = (LocalGlassLayer.current as? KyantGlassLayer)?.backdrop ?: rememberCanvasBackdrop { drawRect(base) }
        rememberCombinedBackdrop(page, capture)
    } else capture
    return remember(capture, source) { KyantGlassLayer(capture.modifier, source) }
}

/** Reuse the displayed layer, rather than drawing the subtree once to screen and again for each capture. */
private class SharedBackdrop(private val layer: GraphicsLayer) : Backdrop {
    override val isCoordinatesDependent = true
    private var source by mutableStateOf<LayoutCoordinates?>(null)

    val modifier = Modifier.onGloballyPositioned { source = it }.layout { measurable, constraints ->
        val child = measurable.measure(constraints)
        layout(child.width, child.height) { child.placeWithLayer(0, 0, layer) }
    }

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?,
    ) {
        val from = source ?: return
        if (coordinates == null || !coordinates.isAttached || !from.isAttached) return
        // All Star lenses sample in layout space (no layerBlock). A same-window dialog can have its own root.
        val offset = if (from.findRootCoordinates() === coordinates.findRootCoordinates()) {
            from.localPositionOf(coordinates)
        } else {
            coordinates.positionInWindow() - from.positionInWindow()
        }
        translate(-offset.x, -offset.y) { drawLayer(layer) }
    }
}

internal class FaceReplay(val begin: DrawScope.() -> Unit, val finish: DrawScope.() -> Unit)
internal expect fun replayFace(): FaceReplay?

internal class KyantGlassLayer(override val capture: Modifier, val backdrop: Backdrop) : GlassLayer {
    // Share the immutable filter prefix, never its pixels or the mutable lens uniforms.
    private val panelFrost = FrostFilter()
    private val overlayFrost = FrostFilter()

    @Composable
    override fun sample(shape: Shape, clear: Boolean, overlay: Boolean): Modifier {
        val wallpaper = if (!clear && !overlay && shape is RoundedCornerShape) {
            LocalWallpaper.current?.takeIf { it.source === this }
        } else null
        return remember(this, shape, clear, overlay, wallpaper) {
            optics(shape, clear, overlay, if (wallpaper != null) replayFace() else null)
        }
    }

    private fun optics(shape: Shape, clear: Boolean, overlay: Boolean, pass: FaceReplay?) = Modifier.drawPlainBackdrop(
        onDrawBehind = pass?.begin,
        onDrawSurface = pass?.finish,
        backdrop = backdrop,
        shape = { shape },
        effects = {
            // 文字和轨道需要清晰的采样，不能先磨砂。 / Keep tracks, grid lines and labels sharp in moving lenses.
            if (!clear) {
                if (overlay || shape == RectangleShape) overlayFrost.applyTo(this, StarSpacing.md.toPx())
                else panelFrost.applyTo(this, 3.dp.toPx())
            }
            if (size.isSpecified && size.minDimension > 0f && (shape is RoundedRectangularShape || shape is CornerBasedShape)) {
                val height = if (clear) size.minDimension * 0.34f else minOf(StarSpacing.md.toPx(), size.minDimension / 4f)
                if (!clear && shape is RoundedRectangle && isRuntimeShaderSupported()) {
                    panelLens(height, shape.corners(size, layoutDirection, this).topLeft)
                } else lens(
                    refractionHeight = height,
                    refractionAmount = height * if (clear) 1.12f else 2f,
                    depthEffect = clear,
                    chromaticAberration = clear,
                )
            }
        },
    )
}

// A uniform frosted panel has no dispersion or depth term. Its flat interior needs only
// the already blurred pixel, including when a child replays a small patch of this panel.
private fun BackdropEffectScope.panelLens(height: Float, radius: Float) {
    padding = (padding - height).coerceAtLeast(0f)
    runtimeShaderEffect("Star.Panel", PanelShader, "content") {
        setFloatUniform("halfSize", size.width * .5f, size.height * .5f)
        setFloatUniform("padding", padding)
        setFloatUniform("radius", radius)
        setFloatUniform("refractionHeight", height)
    }
}

private const val PanelShader = """
uniform shader content;
uniform float2 halfSize;
uniform float padding, radius, refractionHeight;

half4 main(float2 p) {
    float2 v = (p - padding) - halfSize;
    float2 inset = halfSize - abs(v);
    if (min(inset.x, inset.y) > max(radius, refractionHeight)) return content.eval(p);

    float2 corner = abs(v) - (halfSize - radius);
    float sd = length(max(corner, 0.0)) - radius + min(max(corner.x, corner.y), 0.0);
    if (-sd >= refractionHeight) return content.eval(p);
    float q = 1.0 + min(sd, 0.0) / refractionHeight;
    float bend = (1.0 - sqrt(1.0 - q*q)) * (-2.0 * refractionHeight);
    float2 edge = abs(v) - (halfSize - min(radius * 1.5, min(halfSize.x, halfSize.y)));
    float2 normal = max(edge.x, edge.y) >= 0.0 ? normalize(max(edge, 0.0)) :
        (edge.x >= edge.y ? float2(1.0, 0.0) : float2(0.0, 1.0));
    return content.eval(p + bend * normalize(sign(v) * normal));
}
"""

private class FrostFilter {
    private var radius = Float.NaN
    private var padding = 0f
    private var effect: RenderEffect? = null

    fun applyTo(scope: BackdropEffectScope, pixels: Float) {
        if (radius != pixels) {
            scope.vibrancy()
            scope.blur(pixels)
            radius = pixels
            effect = scope.renderEffect
            padding = scope.padding
        } else {
            scope.renderEffect = effect
            scope.padding = padding // lens() adjusts this per shape, after restoring the blur outset.
        }
    }
}
