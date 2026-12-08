package com.zxhhyj.ui.basic

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zxhhyj.ui.theme.StarTheme

/**
 * 标准确认弹窗，沿用传统描边表单的紧凑布局；由调用方处理按钮和关闭结果。
 * Standard alert dialog with a compact layout. Callers handle action and dismissal results.
 */
@Composable
fun AppAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    shape: Shape = StarTheme.shapes.card,
    properties: DialogProperties = DialogProperties(),
) {
    Dialog(onDismissRequest = onDismissRequest, properties = properties) {
        Surface(modifier = modifier, shape = shape) {
            Column {
                if (title != null || text != null) {
                    AlertDialogBody(Modifier.weight(1f, fill = false), title, text)
                }
                AlertDialogActions(dismissButton, confirmButton)
            }
        }
    }
}

@Composable
private fun AlertDialogBody(
    modifier: Modifier,
    title: (@Composable () -> Unit)?,
    text: (@Composable () -> Unit)?,
) {
    val inset = StarTheme.spacing.xxl
    Layout(
        modifier = modifier,
        content = {
            if (title != null) {
                Box(
                    Modifier.layoutId(AlertPart.Title)
                        .padding(horizontal = inset)
                        .semantics(mergeDescendants = true) { heading() },
                ) { title() }
            }
            if (text != null) {
                Box(Modifier.layoutId(AlertPart.Body).padding(start = inset, end = inset, bottom = 28.dp)) {
                    text()
                }
            }
        },
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val heading = measurables.firstOrNull { it.layoutId == AlertPart.Title }?.measure(loose)
        val titleY = (40.sp.roundToPx() - (heading?.baseline(FirstBaseline) ?: 0)).coerceAtLeast(0)
        val titleBottom = if (heading == null) 0 else titleY + heading.height
        val bodyBaseline = if (heading == null) {
            38.sp.roundToPx()
        } else {
            titleY + (heading.baseline(LastBaseline) ?: heading.height) + 36.sp.roundToPx()
        }
        // 先为标题和间距预留高度，避免长表单遮住操作按钮。 / Reserve heading and gap space so long forms do not obscure the actions.
        val bodyStart = maxOf(titleBottom, bodyBaseline)
        val body = measurables.firstOrNull { it.layoutId == AlertPart.Body }
            ?.measure(loose.offset(vertical = -bodyStart))
        val bodyY = (bodyBaseline - (body?.baseline(FirstBaseline) ?: 0)).coerceAtLeast(titleBottom)
        val width = constraints.constrainWidth(maxOf(heading?.width ?: 0, body?.width ?: 0))
        val height = constraints.constrainHeight(if (body == null) titleBottom else bodyY + body.height)
        layout(width, height) {
            heading?.placeRelative(0, titleY)
            body?.placeRelative(0, bodyY)
        }
    }
}

private fun Placeable.baseline(line: AlignmentLine): Int? = this[line].takeUnless { it == AlignmentLine.Unspecified }

@Composable
private fun AlertDialogActions(
    dismissButton: (@Composable () -> Unit)?,
    confirmButton: @Composable () -> Unit,
) {
    val spacing = StarTheme.spacing
    Layout(
        modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.sm, vertical = spacing.xxs),
        content = {
            if (dismissButton != null) Box { dismissButton() }
            Box { confirmButton() }
        },
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val confirm = measurables.last().measure(loose)
        val dismiss = if (measurables.size == 2) measurables.first().measure(loose) else null
        val gap = if (dismiss == null) 0 else spacing.sm.roundToPx()
        val rowWidth = confirm.width + gap + (dismiss?.width ?: 0)
        val stacked = rowWidth > constraints.maxWidth
        val verticalGap = spacing.md.roundToPx()
        val width = constraints.constrainWidth(rowWidth)
        val height = constraints.constrainHeight(
            if (stacked) confirm.height + verticalGap + (dismiss?.height ?: 0)
            else maxOf(confirm.height, dismiss?.height ?: 0),
        )
        layout(width, height) {
            confirm.placeRelative(width - confirm.width, 0)
            if (dismiss != null) {
                if (stacked) {
                    dismiss.placeRelative(width - dismiss.width, confirm.height + verticalGap)
                } else {
                    dismiss.placeRelative(width - confirm.width - gap - dismiss.width, 0)
                }
            }
        }
    }
}

private enum class AlertPart { Title, Body }
