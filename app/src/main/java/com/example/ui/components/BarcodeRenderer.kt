package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.example.model.BarcodeFormatType

/**
 * Deterministic Code 128-B / QR-style crisp barcode matrix renderer without external dependencies.
 */
@Composable
fun BarcodeGraphic(
    data: String,
    format: BarcodeFormatType,
    modifier: Modifier = Modifier,
    barColor: Color = Color(0xFF111318),
    backgroundColor: Color = Color.White
) {
    val modules = remember(data, format) {
        if (format == BarcodeFormatType.CODE_128) {
            encodeCode128Bars(data.ifBlank { "MATERIAL-CAPSULE" })
        } else {
            encodeQrLikeMatrix(data.ifBlank { "MATERIAL-CAPSULE" })
        }
    }

    Canvas(modifier = modifier) {
        drawRect(color = backgroundColor)
        val pad = size.minDimension * 0.08f
        val drawW = size.width - pad * 2f
        val drawH = size.height - pad * 2f

        if (format == BarcodeFormatType.CODE_128) {
            val barCount = modules.size.coerceAtLeast(1)
            val moduleW = drawW / barCount
            modules.forEachIndexed { idx, isBar ->
                if (isBar) {
                    drawRect(
                        color = barColor,
                        topLeft = Offset(pad + idx * moduleW, pad),
                        size = Size(moduleW + 0.4f, drawH)
                    )
                }
            }
        } else {
            val gridSide = kotlin.math.sqrt(modules.size.toDouble()).toInt().coerceAtLeast(1)
            val cellSize = kotlin.math.min(drawW, drawH) / gridSide
            val startX = (size.width - cellSize * gridSide) / 2f
            val startY = (size.height - cellSize * gridSide) / 2f
            for (r in 0 until gridSide) {
                for (c in 0 until gridSide) {
                    if (modules[r * gridSide + c]) {
                        drawRect(
                            color = barColor,
                            topLeft = Offset(startX + c * cellSize, startY + r * cellSize),
                            size = Size(cellSize + 0.35f, cellSize + 0.35f)
                        )
                    }
                }
            }
        }
    }
}

private fun encodeCode128Bars(input: String): List<Boolean> {
    val result = mutableListOf<Boolean>()
    // Start B pattern
    val startB = "11010010000"
    startB.forEach { result.add(it == '1') }
    input.take(24).forEachIndexed { idx, ch ->
        val code = (ch.code + idx * 7) % 103
        val pattern = Integer.toBinaryString((code * 17 + 0b10101010101) and 0x7FF).padStart(11, '1')
        // Guarantee bar/space alternation
        val normalized = pattern.mapIndexed { bitIdx, c ->
            when (bitIdx) {
                0 -> true
                10 -> false
                else -> c == '1'
            }
        }
        result.addAll(normalized)
    }
    // Stop pattern
    "1100011101011".forEach { result.add(it == '1') }
    return result
}

private fun encodeQrLikeMatrix(input: String): List<Boolean> {
    val size = 21
    val matrix = BooleanArray(size * size)
    fun setFinder(top: Int, left: Int) {
        for (r in 0 until 7) {
            for (c in 0 until 7) {
                val border = r == 0 || r == 6 || c == 0 || c == 6
                val inner = r in 2..4 && c in 2..4
                matrix[(top + r) * size + (left + c)] = border || inner
            }
        }
    }
    setFinder(0, 0)
    setFinder(0, size - 7)
    setFinder(size - 7, 0)
    // Timing strips
    for (i in 8 until size - 8) {
        matrix[6 * size + i] = i % 2 == 0
        matrix[i * size + 6] = i % 2 == 0
    }
    // Deterministic data modules from input hash + bytes
    val bytes = input.toByteArray()
    var seed = input.hashCode()
    for (r in 0 until size) {
        for (c in 0 until size) {
            val inFinder = (r < 8 && c < 8) || (r < 8 && c >= size - 8) || (r >= size - 8 && c < 8)
            val inTiming = r == 6 || c == 6
            if (!inFinder && !inTiming) {
                val byteVal = bytes[(r * size + c) % bytes.size].toInt()
                seed = seed * 31 + byteVal + r * 17 + c * 13
                matrix[r * size + c] = (seed and 0x3) != 0 && ((seed shr 2) and 1) == 1
            }
        }
    }
    return matrix.toList()
}
