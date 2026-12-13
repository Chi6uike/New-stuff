package com.example.ui.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.model.CapsuleShapeType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

fun CapsuleShapeType.toComposeShape(): Shape = when (this) {
    CapsuleShapeType.NONE -> RectangleShape
    CapsuleShapeType.CIRCLE -> CircleShape
    CapsuleShapeType.ROUNDED_SQUARE -> RoundedCornerShape(28)
    CapsuleShapeType.SCALLOPED_12 -> ScallopPolygonShape(points = 10, depthRatio = 0.14f)
    CapsuleShapeType.STARBURST -> ScallopPolygonShape(points = 8, depthRatio = 0.22f)
    CapsuleShapeType.HEXAGON -> RoundedPolygonShape(sides = 6, rotationDeg = -30f)
    CapsuleShapeType.TRIANGLE -> RoundedPolygonShape(sides = 3, rotationDeg = -90f)
    CapsuleShapeType.CLOVER -> CloverShape
    CapsuleShapeType.HEART -> HeartShape
}

private fun ScallopPolygonShape(points: Int, depthRatio: Float): Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val rOuter = min(cx, cy)
    val rInner = rOuter * (1f - depthRatio)
    val totalSteps = points * 2
    for (i in 0 until totalSteps) {
        val angle = (i * 2.0 * PI / totalSteps) - PI / 2.0
        val nextAngle = ((i + 1) * 2.0 * PI / totalSteps) - PI / 2.0
        val midAngle = (angle + nextAngle) / 2.0
        val r = if (i % 2 == 0) rOuter else rInner
        val rCtrl = rOuter * (1f - depthRatio * 0.25f)
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y)
        val nx = cx + ((if ((i + 1) % 2 == 0) rOuter else rInner) * cos(nextAngle)).toFloat()
        val ny = cy + ((if ((i + 1) % 2 == 0) rOuter else rInner) * sin(nextAngle)).toFloat()
        val ctrlX = cx + (rCtrl * cos(midAngle)).toFloat()
        val ctrlY = cy + (rCtrl * sin(midAngle)).toFloat()
        quadraticTo(ctrlX, ctrlY, nx, ny)
    }
    close()
}

private fun RoundedPolygonShape(sides: Int, rotationDeg: Float): Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val radius = min(cx, cy) * 0.94f
    val rotRad = Math.toRadians(rotationDeg.toDouble())
    val vertices = (0 until sides).map { idx ->
        val angle = rotRad + idx * (2.0 * PI / sides)
        Pair(
            cx + (radius * cos(angle)).toFloat(),
            cy + (radius * sin(angle)).toFloat()
        )
    }
    val cornerFraction = 0.24f
    for (i in vertices.indices) {
        val prev = vertices[(i - 1 + sides) % sides]
        val curr = vertices[i]
        val next = vertices[(i + 1) % sides]
        val startX = curr.first + (prev.first - curr.first) * cornerFraction
        val startY = curr.second + (prev.second - curr.second) * cornerFraction
        val endX = curr.first + (next.first - curr.first) * cornerFraction
        val endY = curr.second + (next.second - curr.second) * cornerFraction
        if (i == 0) moveTo(startX, startY) else lineTo(startX, startY)
        quadraticTo(curr.first, curr.second, endX, endY)
    }
    close()
}

private val CloverShape: Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val lobeR = min(w, h) * 0.27f
    val offset = min(w, h) * 0.21f
    addOval(androidx.compose.ui.geometry.Rect(cx - offset - lobeR, cy - offset - lobeR, cx - offset + lobeR, cy - offset + lobeR))
    addOval(androidx.compose.ui.geometry.Rect(cx + offset - lobeR, cy - offset - lobeR, cx + offset + lobeR, cy - offset + lobeR))
    addOval(androidx.compose.ui.geometry.Rect(cx - offset - lobeR, cy + offset - lobeR, cx - offset + lobeR, cy + offset + lobeR))
    addOval(androidx.compose.ui.geometry.Rect(cx + offset - lobeR, cy + offset - lobeR, cx + offset + lobeR, cy + offset + lobeR))
    addRect(androidx.compose.ui.geometry.Rect(cx - offset, cy - offset, cx + offset, cy + offset))
}

private val HeartShape: Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, h * 0.88f)
    cubicTo(w * 0.1f, h * 0.62f, w * 0.05f, h * 0.25f, w * 0.28f, h * 0.16f)
    cubicTo(w * 0.41f, h * 0.11f, w * 0.5f, h * 0.22f, w * 0.5f, h * 0.29f)
    cubicTo(w * 0.5f, h * 0.22f, w * 0.59f, h * 0.11f, w * 0.72f, h * 0.16f)
    cubicTo(w * 0.95f, h * 0.25f, w * 0.9f, h * 0.62f, w * 0.5f, h * 0.88f)
    close()
}
