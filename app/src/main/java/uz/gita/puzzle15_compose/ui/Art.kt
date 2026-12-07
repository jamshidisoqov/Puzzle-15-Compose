package uz.gita.puzzle15_compose.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** Picture styles, all drawn in code so the app ships no image assets. */
enum class Art { Classic, Sunset, Ocean, Aurora, Mosaic }

fun DrawScope.drawArt(art: Art, s: Size) {
    when (art) {
        Art.Classic -> drawRect(Clay, size = s)
        Art.Sunset -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF2E1F47), Color(0xFFE0607E), Color(0xFFFFB46B)), 0f, s.height * 0.75f), size = s)
            drawCircle(Color(0xFFFFE3A3), s.width * 0.17f, Offset(s.width * 0.62f, s.height * 0.5f))
            ridge(s, 0.58f, 0.08f, 2.0, Color(0xFF8E3B5E))
            ridge(s, 0.70f, 0.06f, 3.0, Color(0xFF5B2A4E))
            ridge(s, 0.82f, 0.05f, 4.5, Color(0xFF2B1834))
        }
        Art.Ocean -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFFBFE9FF), Color(0xFF7CC6F2)), 0f, s.height * 0.45f), size = s)
            drawCircle(Color.White.copy(alpha = 0.9f), s.width * 0.09f, Offset(s.width * 0.25f, s.height * 0.2f))
            val waves = listOf(0xFF3FA3D8, 0xFF2B86BF, 0xFF1C6AA0, 0xFF124F7E, 0xFF0B3557)
            waves.forEachIndexed { i, c -> ridge(s, 0.42f + i * 0.12f, 0.03f, 3.0 + i, Color(c)) }
        }
        Art.Aurora -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF07101F), Color(0xFF122B3A))), size = s)
            val rnd = Random(7)
            repeat(60) { drawCircle(Color.White.copy(alpha = 0.3f + rnd.nextFloat() * 0.6f), 1f + rnd.nextFloat() * 2.2f, Offset(rnd.nextFloat() * s.width, rnd.nextFloat() * s.height * 0.7f)) }
            listOf(Color(0xFF3DF5A8) to 0.35f, Color(0xFF9B6BFF) to 0.5f, Color(0xFF34D3F0) to 0.62f).forEach { (c, y) ->
                val path = Path()
                path.moveTo(0f, s.height * y)
                for (x in 0..40) {
                    val fx = x / 40f
                    path.lineTo(s.width * fx, s.height * (y + 0.06f * sin(fx * 2 * PI * 1.3 + y * 10).toFloat()))
                }
                for (x in 40 downTo 0) {
                    val fx = x / 40f
                    path.lineTo(s.width * fx, s.height * (y - 0.18f + 0.05f * sin(fx * 2 * PI * 1.1 + y * 6).toFloat()))
                }
                path.close()
                drawPath(path, Brush.verticalGradient(listOf(Color.Transparent, c.copy(alpha = 0.75f)), s.height * (y - 0.2f), s.height * (y + 0.05f)))
            }
            ridge(s, 0.86f, 0.04f, 5.0, Color(0xFF040A12))
        }
        Art.Mosaic -> {
            val palette = listOf(Clay, Mustard, Sage, Color(0xFF2F4858), Color(0xFFF2C6A0), Color(0xFF86615C))
            val n = 6
            val cw = s.width / n; val ch = s.height / n
            val rnd = Random(42)
            for (r in 0 until n) for (c in 0 until n) {
                val x = c * cw; val y = r * ch
                drawRect(palette[rnd.nextInt(palette.size)], Offset(x, y), Size(cw + 1, ch + 1))
                val tri = Path().apply {
                    if (rnd.nextBoolean()) { moveTo(x, y); lineTo(x + cw, y); lineTo(x, y + ch) } else { moveTo(x + cw, y); lineTo(x + cw, y + ch); lineTo(x, y + ch) }
                    close()
                }
                drawPath(tri, palette[rnd.nextInt(palette.size)])
                if (rnd.nextInt(4) == 0) drawCircle(Paper, cw * 0.22f, Offset(x + cw / 2, y + ch / 2))
            }
        }
    }
}

/** A wavy silhouette band filled to the bottom: mountains or waves. */
private fun DrawScope.ridge(s: Size, y: Float, amp: Float, freq: Double, color: Color) {
    val path = Path()
    path.moveTo(0f, s.height)
    for (x in 0..48) {
        val fx = x / 48f
        val wave = sin(fx * 2 * PI * freq / 2 + y * 13) * 0.6 + sin(fx * 2 * PI * freq + y * 3) * 0.4
        path.lineTo(s.width * fx, s.height * (y + amp * wave.toFloat()))
    }
    path.lineTo(s.width, s.height)
    path.close()
    drawPath(path, color)
}
