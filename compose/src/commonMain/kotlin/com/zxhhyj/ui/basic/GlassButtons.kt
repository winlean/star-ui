package com.zxhhyj.ui.basic

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.unit.toSize
import kotlin.math.abs

/** Only siblings in the same layout share an optical field; each keeps its own input and semantics. */
internal class GlassButtons {
    private val groups = mutableMapOf<LayoutCoordinates, MutableList<GlassDrop>>()

    fun add(parent: LayoutCoordinates, drop: GlassDrop) =
        groups.getOrPut(parent) { mutableStateListOf() }.also { it.add(drop) }

    fun remove(parent: LayoutCoordinates, drop: GlassDrop) {
        val group = groups[parent] ?: return
        group.remove(drop)
        if (group.isEmpty()) groups.remove(parent)
    }
}

internal val LocalGlassButtons = compositionLocalOf<GlassButtons?> { null }

internal data class DropStyle(
    val fill: Color,
    val shift: Offset,
    val scale: Offset,
    val light: Offset?,
    val pressure: Float,
)

internal class GlassDrop(private val field: GlassButtons, initial: DropStyle) {
    private var parent: LayoutCoordinates? = null
    private var siblings by mutableStateOf<List<GlassDrop>>(emptyList())
    var bounds by mutableStateOf(Rect.Zero)
        private set
    var style by mutableStateOf(initial)
    val center get() = bounds.center + style.shift
    val halfWidth get() = bounds.width * style.scale.x * .5f
    val halfHeight get() = bounds.height * style.scale.y * .5f

    fun place(coordinates: LayoutCoordinates) {
        val owner = coordinates.parentLayoutCoordinates ?: return
        if (owner !== parent) {
            dispose()
            parent = owner
            siblings = field.add(owner, this)
        }
        bounds = Rect(owner.localPositionOf(coordinates), coordinates.size.toSize())
    }

    fun dispose() {
        parent?.let { field.remove(it, this) }
        parent = null
    }

    private fun gap(other: GlassDrop): Float {
        val delta = center - other.center
        return maxOf(abs(delta.x) - halfWidth - other.halfWidth, abs(delta.y) - halfHeight - other.halfHeight)
    }

    // The shader has only two neighbour slots. Strict comparisons preserve sibling order on ties.
    inline fun <T> withNeighbours(reach: Float, draw: (GlassDrop?, GlassDrop?) -> T): T {
        var first: GlassDrop? = null
        var second: GlassDrop? = null
        var firstGap = reach
        var secondGap = reach
        val group = siblings
        for (i in group.indices) {
            val other = group[i]
            if (other === this || other.bounds.isEmpty) continue
            val distance = gap(other)
            if (distance < firstGap) {
                second = first
                secondGap = firstGap
                first = other
                firstGap = distance
            } else if (distance < secondGap) {
                second = other
                secondGap = distance
            }
        }
        return draw(first, second)
    }
}

@Composable
internal fun buttonField(style: DropStyle): Modifier? {
    val field = LocalGlassButtons.current ?: return null
    val drop = remember(field) { GlassDrop(field, style) }
    val layer = LocalGlassLayer.current
    // The effect observes drop.style directly; don't rebuild its layout and shader on every spring tick.
    val optics = remember(layer, drop) {
        platformButtonOptics(layer, drop)?.let { Modifier.onPlaced(drop::place).then(it) }
    } ?: return null
    SideEffect { drop.style = style }
    DisposableEffect(drop) { onDispose(drop::dispose) }
    return optics
}

internal expect fun platformButtonOptics(layer: GlassLayer?, drop: GlassDrop): Modifier?
