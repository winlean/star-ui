package com.zxhhyj.ui.basic

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.kyant.shapes.Rectangle
import com.kyant.shapes.UnevenRoundedRectangle
import com.zxhhyj.ui.theme.StarTheme
import com.zxhhyj.ui.theme.adaptiveContentHorizontalPadding
import com.zxhhyj.ui.basic.item.ItemDivider

@Composable
fun RoundColumn(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = StarTheme.shapes.card,
    content: @Composable () -> Unit
) {
    AppCard(
        backgroundColor = StarTheme.colors.surface,
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = adaptiveContentHorizontalPadding)
    ) {
        Column(modifier = modifier) {
            content.invoke()
        }
    }
}

fun LazyListScope.roundColumn(content: RoundColumnLazyListScope.() -> Unit) {
    content.invoke(RoundColumnLazyListScope(this))
}

/**
 * 分组卡片形状：只有首行与末行保留圆角，中间行用直角。
 * Grouped-card shape: only the first and last rows keep rounded corners; middle rows are square.
 */
@Composable
fun groupCardShape(first: Boolean, last: Boolean): Shape {
    val card = StarTheme.shapes.card
    return UnevenRoundedRectangle(
        topStart = if (first) card.cornerRadius else 0.dp,
        topEnd = if (first) card.cornerRadius else 0.dp,
        bottomStart = if (last) card.cornerRadius else 0.dp,
        bottomEnd = if (last) card.cornerRadius else 0.dp,
        style = card.style,
    )
}

/**
 * 把一段列表渲染成一张分组卡片：每行复用同一张卡片的背景，首尾圆角、中间直角，行间自动加分隔线。
 * Renders a list as one grouped card: rows share the same card background with rounded outer corners,
 * square inner corners, and automatic dividers between rows.
 */
fun <T> LazyListScope.groupedRoundColumn(
    items: List<T>,
    key: ((T) -> Any?)? = null,
    content: @Composable (index: Int, item: T) -> Unit,
) {
    items.forEachIndexed { index, item ->
        item(key = key?.invoke(item) ?: index) {
            RoundColumn(
                shape = groupCardShape(
                    first = index == 0,
                    last = index == items.lastIndex,
                )
            ) {
                content(index, item)
                if (index != items.lastIndex) ItemDivider()
            }
        }
    }
}

class RoundColumnLazyListScope(private val lazyListScope: LazyListScope) : LazyListScope {

    @ExperimentalFoundationApi
    override fun stickyHeader(
        key: Any?,
        contentType: Any?,
        content: @Composable (LazyItemScope.() -> Unit)
    ) {
        lazyListScope.stickyHeader(key, contentType) {
            RoundColumn {
                content()
            }
        }
    }

    override fun item(
        key: Any?,
        contentType: Any?,
        content: @Composable (LazyItemScope.() -> Unit)
    ) {
        lazyListScope.item(key, contentType) {
            RoundColumn {
                content()
            }
        }
    }

    override fun items(
        count: Int,
        key: ((index: Int) -> Any)?,
        contentType: (index: Int) -> Any?,
        itemContent: @Composable (LazyItemScope.(index: Int) -> Unit)
    ) {
        lazyListScope.items(count, key, contentType) {
            when {

                count == 1 -> {
                    RoundColumn {
                        itemContent(this, it)
                    }
                }

                it == 0 -> {
                    AppCard(
                        backgroundColor = StarTheme.colors.surface,
                        shape = groupCardShape(first = true, last = false),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = adaptiveContentHorizontalPadding)
                    ) {
                        itemContent(this, it)
                    }
                }

                it == (count - 1) -> {
                    AppCard(
                        backgroundColor = StarTheme.colors.surface,
                        shape = groupCardShape(first = false, last = true),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = adaptiveContentHorizontalPadding)
                    ) {
                        itemContent(this, it)
                    }
                }

                else -> {
                    AppCard(
                        backgroundColor = StarTheme.colors.surface,
                        shape = Rectangle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = adaptiveContentHorizontalPadding)
                    ) {
                        itemContent(this, it)
                    }
                }

            }
        }
    }

}
