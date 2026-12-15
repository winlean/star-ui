package com.zxhhyj.ui.basic.item

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.zxhhyj.starui.tokens.StarGlass
import com.zxhhyj.ui.basic.Icon
import com.zxhhyj.ui.basic.glassLens
import com.zxhhyj.ui.resources.Res
import com.zxhhyj.ui.resources.ic_material_check
import com.zxhhyj.ui.theme.StarMaterial
import com.zxhhyj.ui.theme.StarTheme
import org.jetbrains.compose.resources.vectorResource

@Composable
fun ItemCheckbox(
    icon: (@Composable () -> Unit)? = null,
    text: @Composable () -> Unit,
    subText: @Composable () -> Unit,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit),
) {
    Item(icon = icon, text = text, subText = subText, actions = {
        if (StarTheme.material == StarMaterial.LiquidGlass) {
            val colors = StarTheme.colors
            val shape = StarTheme.shapes.card
            val progress by animateFloatAsState(if (checked) 1f else 0f, spring(.58f, 490f), label = "glassCheck")
            val fraction = progress.coerceIn(0f, 1f)
            val fill = lerp(colors.surface.copy(.32f), colors.primary.copy(StarGlass.tintAlpha), fraction)
            // 整行仍是唯一的点击目标。 / The row remains the sole click target.
            Box(
                Modifier.size(StarTheme.sizes.iconDefault)
                    .semantics { role = Role.Checkbox; toggleableState = ToggleableState(checked) }
                    .graphicsLayer { scaleX = 1f + .3f * (progress - fraction); scaleY = scaleX }
                    .shadow((1f + fraction).dp, shape, clip = false)
                    .border(StarTheme.sizes.border, colors.onSurface.copy(.22f * (1f - fraction)), shape)
                    .glassLens(shape, fill, opacity = 1f),
                contentAlignment = Alignment.Center,
            ) {
                if (fraction > 0f) Icon(
                    imageVector = vectorResource(Res.drawable.ic_material_check),
                    contentDescription = null,
                    modifier = Modifier.size(StarTheme.sizes.iconSmall).graphicsLayer {
                        alpha = fraction
                        scaleX = .4f + .6f * progress
                        scaleY = scaleX
                    },
                    tint = colors.onPrimary,
                )
            }
        } else if (checked) {
            Icon(
                imageVector = vectorResource(Res.drawable.ic_material_check),
                contentDescription = null,
                tint = StarTheme.colors.primary,
            )
        }
    }) {
        onCheckedChange.invoke(!checked)
    }
}
