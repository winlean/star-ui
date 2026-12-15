package com.zxhhyj.ui.basic

import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.asComposeCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Paint
import org.jetbrains.skia.PictureRecorder
import org.jetbrains.skia.Rect
import org.jetbrains.skia.impl.use

/**
 * Record only the filtered layer between Kyant's behind and surface hooks. Skia can reuse
 * the picture shader's tile when nested lenses sample the same face repeatedly. The
 * foreground and live lenses never enter the picture. No readback or frame cache.
 */
internal actual fun replayFace(): FaceReplay? {
    var recorder: PictureRecorder? = null
    lateinit var destination: Canvas
    return FaceReplay(
        begin = {
            // Avoid an extra raster boundary on small, edge-dominated controls.
            if (size.minDimension >= 160.dp.toPx()) {
                destination = drawContext.canvas
                val picture = PictureRecorder()
                recorder = picture
                drawContext.canvas = picture.beginRecording(Rect.makeWH(size.width, size.height)).asComposeCanvas()
            }
        },
        finish = {
            recorder?.use { recording ->
                recorder = null
                drawContext.canvas = destination
                recording.finishRecordingAsPicture().use { picture ->
                    val decal = FilterTileMode.DECAL
                    picture.makeShader(decal, decal, FilterMode.NEAREST).use { tile ->
                        Paint().use { paint ->
                            paint.shader = tile
                            destination.nativeCanvas.drawRect(Rect.makeWH(size.width, size.height), paint)
                        }
                    }
                }
            }
        },
    )
}
