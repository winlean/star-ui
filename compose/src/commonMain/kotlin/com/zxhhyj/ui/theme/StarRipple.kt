package com.zxhhyj.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.unit.dp
import kotlin.math.hypot
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** 使用 Foundation 绘制有边界的水波与状态层，保留原先的按压反馈。 / Draws bounded press ripples and state layers using Foundation. */
internal data class StarRipple(private val dark: Boolean) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = StarRippleNode(interactionSource, dark)
}

private class StarRippleNode(
    private val source: InteractionSource,
    private val dark: Boolean,
) : Modifier.Node(), DrawModifierNode, CompositionLocalConsumerModifierNode {
    private class Wave(val origin: Offset) {
        val size = Animatable(0f)
        val alpha = Animatable(0f)
        val finished = CompletableDeferred<Unit>()
    }

    private val waves = mutableStateMapOf<PressInteraction.Press, Wave>()
    private val states = mutableStateListOf<Interaction>()

    override fun onAttach() {
        coroutineScope.launch {
            source.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> enter(interaction)
                    is PressInteraction.Release -> waves[interaction.press]?.finished?.complete(Unit)
                    is PressInteraction.Cancel -> waves[interaction.press]?.finished?.complete(Unit)
                    is HoverInteraction.Enter, is FocusInteraction.Focus, is DragInteraction.Start -> states.add(interaction)
                    is HoverInteraction.Exit -> states.remove(interaction.enter)
                    is FocusInteraction.Unfocus -> states.remove(interaction.focus)
                    is DragInteraction.Stop -> states.remove(interaction.start)
                    is DragInteraction.Cancel -> states.remove(interaction.start)
                }
            }
        }
    }

    override fun onDetach() {
        waves.clear()
        states.clear()
    }

    private fun enter(press: PressInteraction.Press) {
        val wave = Wave(press.pressPosition)
        waves[press] = wave
        coroutineScope.launch {
            try {
                coroutineScope {
                    launch { wave.size.animateTo(1f, tween(225, easing = FastOutSlowInEasing)) }
                    wave.alpha.animateTo(1f, tween(75, easing = LinearEasing))
                    wave.finished.await()
                    wave.alpha.animateTo(0f, tween(150, easing = LinearEasing))
                }
            } finally {
                waves.remove(press)
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val lastState = states.lastOrNull()
        if (lastState == null && waves.isEmpty()) return
        val content = currentValueOf(LocalContentColor)
        val brightContent = content.luminance() > 0.5f
        val color = if (dark && !brightContent) Color.White else content
        val highContrast = !dark && brightContent
        val stateAlpha = when (lastState) {
            is HoverInteraction.Enter -> if (highContrast) 0.08f else 0.04f
            is FocusInteraction.Focus -> if (highContrast) 0.24f else 0.12f
            is DragInteraction.Start -> if (highContrast) 0.16f else 0.08f
            else -> 0f
        }
        if (stateAlpha > 0f) drawRect(color.copy(alpha = stateAlpha))
        val pressAlpha = when {
            dark -> 0.10f
            brightContent -> 0.24f
            else -> 0.12f
        }
        val startRadius = size.maxDimension * 0.3f
        val endRadius = hypot(size.width, size.height) / 2 + 10.dp.toPx()
        clipRect {
            for (wave in waves.values) {
                val progress = wave.size.value
                val origin = if (wave.origin.isSpecified) wave.origin else center
                drawCircle(
                    color = color.copy(alpha = pressAlpha * wave.alpha.value),
                    radius = startRadius + (endRadius - startRadius) * progress,
                    center = origin + (center - origin) * progress,
                )
            }
        }
    }
}
