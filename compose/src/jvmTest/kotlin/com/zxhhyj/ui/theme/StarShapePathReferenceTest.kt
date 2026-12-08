package com.zxhhyj.ui.theme

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.PathSegment
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedCornerStyle
import com.kyant.shapes.RoundedRectangle
import com.kyant.shapes.UnevenRoundedRectangle
import java.io.File
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals

class StarShapePathReferenceTest {
    private data class Case(
        val name: String,
        val width: Float,
        val height: Float,
        val radius: Float? = null,
        val uneven: List<Float>? = null,
        val style: RoundedCornerStyle = RoundedCornerStyle.Continuous,
        val direction: LayoutDirection = LayoutDirection.Ltr,
    ) {
        fun reference(): String {
            val shape = when {
                uneven != null -> UnevenRoundedRectangle(uneven[0].dp, uneven[1].dp, uneven[2].dp, uneven[3].dp, style)
                radius != null -> RoundedRectangle(radius.dp, style)
                else -> Capsule(style)
            }
            val radiusJson = uneven?.joinToString(prefix = "[", postfix = "]") ?: radius?.toString() ?: "null"
            val outline = shape.createOutline(Size(width, height), direction, Density(1f))
            val geometry = when (outline) {
                is Outline.Rectangle -> "\"kind\":\"rectangle\",\"bounds\":${listOf(outline.rect.left, outline.rect.top, outline.rect.right, outline.rect.bottom)}"
                is Outline.Rounded -> {
                    val rect = outline.roundRect
                    val radii = listOf(rect.topLeftCornerRadius.x, rect.topRightCornerRadius.x, rect.bottomRightCornerRadius.x, rect.bottomLeftCornerRadius.x)
                    "\"kind\":\"rounded\",\"bounds\":${listOf(rect.left, rect.top, rect.right, rect.bottom)},\"radii\":$radii"
                }
                is Outline.Generic -> {
                    val path = outline.path.iterator().asSequence().mapNotNull { segment ->
                        when (segment.type) {
                            PathSegment.Type.Move -> "M${segment.points.joinToString(" ")}"
                            PathSegment.Type.Line -> "L${segment.points.drop(2).joinToString(" ")}"
                            PathSegment.Type.Cubic -> "C${segment.points.drop(2).joinToString(" ")}"
                            PathSegment.Type.Close -> "Z"
                            PathSegment.Type.Done -> null
                            else -> error("Unexpected segment ${segment.type}")
                        }
                    }.joinToString(" ")
                    "\"kind\":\"generic\",\"path\":\"$path\""
                }
            }
            return "  {\"name\":\"$name\",\"width\":$width,\"height\":$height,\"radius\":$radiusJson,\"style\":\"${style.name.lowercase()}\",\"direction\":\"${direction.name.lowercase()}\",$geometry}"
        }
    }

    @Test
    fun geometryMatchesWebReferenceFixture() {
        val cases = listOf(
            Case("space for full extension", 160f, 96f, 12f),
            Case("both clamped extensions", 36f, 36f, 12f),
            Case("asymmetric extension x", 35f, 100f, 12f),
            Case("asymmetric extension y", 100f, 35f, 12f),
            Case("two partial unequal extensions", 34.5f, 38.75f, 13.125f),
            Case("both extensions zero through square circle branch", 28f, 28f, 22f),
            Case("radius clamped by height", 108f, 20f, 77f),
            Case("radius clamped by width", 20f, 108f, 77f),
            Case("horizontal capsule", 90f, 38f),
            Case("vertical capsule", 38f, 90f),
            Case("short capsule", 48f, 38f),
            Case("square capsule", 38f, 38f),
            Case("fractional asymmetric rectangle", 108.12975f, 31.23847f, 11.3472f),
            Case("tiny pixel geometry", 0.93f, 0.71f, 0.24f),
            Case("large finite geometry", 130000.125f, 37532.75f, 16777.125f),
            Case("sharp rectangle", 76f, 24f, 0f),
            Case("negative radius", 76f, 24f, -8f),
            Case("uneven all zero", 76f, 24f, uneven = listOf(0f, 0f, 0f, 0f)),
            Case("uneven ltr", 100f, 50f, uneven = listOf(8f, 16f, 12f, 3f)),
            Case("uneven rtl", 100f, 50f, uneven = listOf(8f, 16f, 12f, 3f), direction = LayoutDirection.Rtl),
            Case("uneven with zero corner", 37f, 29f, uneven = listOf(0f, 12f, 3f, 30f)),
            Case("uneven clamped rtl", 39f, 27f, uneven = listOf(12.25f, 11.5f, 30f, -2f), direction = LayoutDirection.Rtl),
            Case("uneven all clamped square", 28f, 28f, uneven = listOf(14f, 15f, 16f, 30f)),
            Case("circular corners", 96f, 48f, 12f, style = RoundedCornerStyle.Circular),
            Case("circular capsule", 90f, 38f, style = RoundedCornerStyle.Circular),
            Case("uneven circular rtl", 42f, 31f, uneven = listOf(0f, 12f, 5f, 43f), style = RoundedCornerStyle.Circular, direction = LayoutDirection.Rtl),
        )
        val actual = cases.joinToString(prefix = "[\n", separator = ",\n", postfix = "\n]\n") { it.reference() }
        val fixture = File("../web/test/fixtures/shape-paths.json")
        // Update deliberately with STAR_WRITE_SHAPE_FIXTURE=1 ./gradlew :compose:jvmTest --rerun --tests '*StarShapePathReferenceTest'.
        if (System.getenv("STAR_WRITE_SHAPE_FIXTURE") == "1") {
            fixture.parentFile.mkdirs()
            fixture.writeText(actual)
        }
        val expected = fixture.readText()
        val number = Regex("-?\\d+(?:\\.\\d+)?(?:[Ee][+-]?\\d+)?")
        assertEquals(number.replace(expected, "#"), number.replace(actual, "#"))
        val expectedCoordinates = number.findAll(expected).map { it.value.toDouble() }.toList()
        val actualCoordinates = number.findAll(actual).map { it.value.toDouble() }.toList()
        assertEquals(expectedCoordinates.size, actualCoordinates.size)
        expectedCoordinates.zip(actualCoordinates).forEach { (expectedValue, actualValue) ->
            assertEquals(expectedValue, actualValue, maxOf(1e-6, abs(expectedValue) * 2e-7))
        }
    }
}
