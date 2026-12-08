package com.zxhhyj.ui.basic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.dp
import androidx.compose.ui.use
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalComposeUiApi::class)
class StarImageTest {
    private val widePainter = object : Painter() {
        override val intrinsicSize = Size(80f, 40f)
        override fun DrawScope.onDraw() = drawRect(Color.Red)
    }

    @Test
    fun painterIsClippedAndDefaultsToCropWithImageDescription() {
        ImageComposeScene(96, 96) {
            StarImage(widePainter, "Cover artwork", Modifier.fillMaxSize())
        }.use { scene ->
            scene.render().use { image ->
                val pixels = image.toComposeImageBitmap().toPixelMap()
                assertEquals(Color.Red, pixels[48, 8])
                assertEquals(Color.Red, pixels[48, 48])
                assertEquals(0f, pixels[0, 0].alpha)
            }
            val descriptions = scene.semanticsOwners
                .flatMap { it.getAllSemanticsNodes(mergingEnabled = false) }
                .mapNotNull { it.config.getOrNull(SemanticsProperties.ContentDescription) }
                .flatten()
            assertEquals(listOf("Cover artwork"), descriptions)
        }
    }

    @Test
    fun fitPreservesAspectRatioAndDecorativeImagesHaveNoDescription() {
        ImageComposeScene(96, 96) {
            StarImage(widePainter, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        }.use { scene ->
            scene.render().use { image ->
                val pixels = image.toComposeImageBitmap().toPixelMap()
                assertEquals(0f, pixels[48, 8].alpha)
                assertEquals(Color.Red, pixels[48, 48])
            }
            val descriptions = scene.semanticsOwners
                .flatMap { it.getAllSemanticsNodes(mergingEnabled = false) }
                .mapNotNull { it.config.getOrNull(SemanticsProperties.ContentDescription) }
            assertEquals(emptyList(), descriptions)
        }
    }

    @Test
    fun customSurfaceContentInheritsConstraintsAndIsShapeClipped() {
        ImageComposeScene(96, 96) {
            StarImageSurface(Modifier.size(64.dp)) {
                Box(Modifier.background(Color.Blue))
            }
        }.use { scene ->
            scene.render().use { image ->
                val pixels = image.toComposeImageBitmap().toPixelMap()
                assertEquals(Color.Blue, pixels[32, 32])
                assertEquals(0f, pixels[0, 0].alpha)
                assertEquals(0f, pixels[80, 80].alpha)
            }
        }
    }
}
