// Modified for Star UI: text role sizes and weights come from shared tokens.
package com.zxhhyj.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.zxhhyj.starui.tokens.StarTextStyle as TokenTextStyle
import com.zxhhyj.starui.tokens.StarTypography as TokenTypography
import com.zxhhyj.ui.resources.Res
import com.zxhhyj.ui.resources.harmonyos_sans_sc_variable
import org.jetbrains.compose.resources.Font

/** 字级继承各自的基础样式及其字体。 / Type roles inherit their respective base styles and font families. */
@Immutable
data class StarTextStyles(
    val body: TextStyle,
    val caption: TextStyle,
    val paragraph: TextStyle,
) {
    val bodyMedium: TextStyle get() = body.copy(fontWeight = FontWeight(TokenTypography.bodyMedium.weight))
    val bodySmall: TextStyle get() = body.copy(fontSize = TokenTypography.bodySmall.sizeSp.sp)
    val micro: TextStyle get() = caption.copy(fontSize = TokenTypography.micro.sizeSp.sp)
    val label: TextStyle get() = body.copy(fontSize = TokenTypography.label.sizeSp.sp)
    val labelStrong: TextStyle get() = label.copy(fontWeight = FontWeight(TokenTypography.labelStrong.weight))
    val navigationTitle: TextStyle get() = body.withRole(TokenTypography.navigationTitle)
    val sectionTitle: TextStyle get() = body.withRole(TokenTypography.sectionTitle)
    val detailTitle: TextStyle get() = body.withRole(TokenTypography.detailTitle)
    val emptyTitle: TextStyle get() = body.withRole(TokenTypography.emptyTitle)
    val emptyTitleStrong: TextStyle get() = body.withRole(TokenTypography.emptyTitleStrong)
    val pageTitleCompact: TextStyle get() = body.withRole(TokenTypography.pageTitleCompact)
    val pageTitle: TextStyle get() = body.withRole(TokenTypography.pageTitle)
    val display: TextStyle get() = body.withRole(TokenTypography.display)
    val hero: TextStyle get() = body.withRole(TokenTypography.hero)
    val brand: TextStyle get() = body.withRole(TokenTypography.brand)
    val navigationRailLabel: TextStyle get() = caption.copy(fontSize = TokenTypography.navigationRailLabel.sizeSp.sp)
}

private fun TextStyle.withRole(role: TokenTextStyle) = copy(
    fontSize = role.sizeSp.sp,
    fontWeight = FontWeight(role.weight),
)

private fun TokenTextStyle.toComposeTextStyle(fontFamily: FontFamily?) = TextStyle(
    fontSize = sizeSp.sp,
    fontWeight = FontWeight(weight),
    lineHeight = lineHeight?.em ?: TextUnit.Unspecified,
    fontFamily = fontFamily,
)

/** 创建应用排版；未指定的字体在 StarTheme 中继承。 / Creates app typography; unspecified fonts inherit from StarTheme. */
fun starTextStyles(fontFamily: FontFamily? = null): StarTextStyles = StarTextStyles(
    body = TokenTypography.body.toComposeTextStyle(fontFamily),
    caption = TokenTypography.caption.toComposeTextStyle(fontFamily),
    paragraph = TokenTypography.paragraph.toComposeTextStyle(fontFamily),
)

internal val defaultStarFontWeights = listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)

@Composable
internal expect fun defaultStarTextStyles(): StarTextStyles

@Composable
internal fun resourceStarTextStyles(): StarTextStyles {
    val fonts = defaultStarFontWeights.map { weight ->
        Font(
            resource = Res.font.harmonyos_sans_sc_variable,
            weight = weight,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
        )
    }
    return remember(fonts) { starTextStyles(FontFamily(fonts)) }
}

internal fun StarTextStyles.withFallbackFontFamilies(fallback: StarTextStyles) = copy(
    body = body.copy(fontFamily = body.fontFamily ?: fallback.body.fontFamily),
    caption = caption.copy(fontFamily = caption.fontFamily ?: fallback.caption.fontFamily),
    paragraph = paragraph.copy(fontFamily = paragraph.fontFamily ?: fallback.paragraph.fontFamily),
)
