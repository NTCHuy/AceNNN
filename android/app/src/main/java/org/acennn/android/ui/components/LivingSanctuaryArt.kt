package org.acennn.android.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import org.acennn.android.data.getPaletteOrDefault

@Composable
fun LivingSanctuaryArt(
    stage: Int,
    paletteId: String,
    modifier: Modifier = Modifier,
) {
    val palette = getPaletteOrDefault(paletteId)
    val s = stage.coerceIn(0, 6)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(2f / 1f)
            .clip(RoundedCornerShape(18.dp)),
    ) {
        val sx = { v: Float -> v / 640f * size.width }
        val sy = { v: Float -> v / 320f * size.height }

        drawRect(
            brush = Brush.verticalGradient(listOf(palette.skyTop, palette.skyBottom)),
            size = size,
        )

        if (s >= 6) {
            val aurora = Path().apply {
                moveTo(0f, sy(78f))
                quadraticBezierTo(sx(170f), sy(28f), sx(320f), sy(74f))
                quadraticBezierTo(sx(480f), sy(110f), sx(640f), sy(58f))
                lineTo(sx(640f), sy(124f))
                quadraticBezierTo(sx(470f), sy(86f), sx(320f), sy(120f))
                quadraticBezierTo(sx(160f), sy(140f), 0f, sy(112f))
                close()
            }
            drawPath(aurora, palette.accent.copy(alpha = 0.24f))
            drawCircle(Color(0xFFFFFDF9), radius = sx(3f), center = Offset(sx(96f), sy(52f)))
            drawCircle(Color(0xFFFFFDF9), radius = sx(2.5f), center = Offset(sx(212f), sy(40f)))
            drawCircle(palette.glow, radius = sx(3f), center = Offset(sx(448f), sy(48f)))
        } else {
            drawCircle(Color(0x88FFFDF9), radius = sx(2.5f), center = Offset(sx(140f), sy(66f)))
            drawCircle(Color(0x88FFFDF9), radius = sx(2.5f), center = Offset(sx(490f), sy(54f)))
        }

        // Moon & ground mound
        drawCircle(palette.glow.copy(alpha = 0.86f), radius = sx(34f), center = Offset(sx(520f), sy(86f)))
        drawOval(Color(0xFF1F3A2C), Offset(sx(-20f), sy(222f)), Size(sx(680f), sy(128f)))
        drawOval(Color(0xFF44403C), Offset(sx(204f), sy(224f)), Size(sx(232f), sy(68f)))
        drawOval(palette.accent.copy(alpha = 0.45f), Offset(sx(228f), sy(230f)), Size(sx(184f), sy(44f)))

        if (s >= 5) {
            drawOval(Color(0xB82A7B9B), Offset(sx(344f), sy(238f)), Size(sx(252f), sy(68f)))
            drawOval(Color(0x487DD3FC), Offset(sx(378f), sy(252f)), Size(sx(184f), sy(36f)))
        }

        if (s >= 3) {
            drawOval(Color(0xFF78716C), Offset(sx(114f), sy(264f)), Size(sx(68f), sy(24f)))
            drawOval(Color(0xFF57534E), Offset(sx(180f), sy(279f)), Size(sx(76f), sy(26f)))
            drawOval(Color(0xFF78716C), Offset(sx(264f), sy(274f)), Size(sx(60f), sy(20f)))
        }

        if (s >= 1) {
            drawLine(
                color = Color(0xFF8C6239),
                start = Offset(sx(128f), sy(254f)),
                end = Offset(sx(128f), sy(174f)),
                strokeWidth = sx(8f),
                cap = StrokeCap.Round,
            )
            drawCircle(palette.glow.copy(alpha = 0.2f), radius = sx(46f), center = Offset(sx(128f), sy(158f)))
            drawRoundRect(
                color = palette.glow.copy(alpha = 0.92f),
                topLeft = Offset(sx(108f), sy(136f)),
                size = Size(sx(40f), sy(44f)),
                cornerRadius = CornerRadius(sx(12f)),
            )
        }

        if (s >= 2) {
            drawLine(
                color = Color(0xFF78513A),
                start = Offset(sx(320f), sy(250f)),
                end = Offset(sx(326f), sy(154f)),
                strokeWidth = sx(15f),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color(0xFF78513A),
                start = Offset(sx(324f), sy(198f)),
                end = Offset(sx(264f), sy(156f)),
                strokeWidth = sx(10f),
                cap = StrokeCap.Round,
            )
            drawOval(palette.accent, Offset(sx(260f), sy(104f)), Size(sx(132f), sy(68f)))
            drawOval(palette.accentSoft.copy(alpha = 0.9f), Offset(sx(218f), sy(128f)), Size(sx(88f), sy(52f)))
            drawOval(palette.accent.copy(alpha = 0.88f), Offset(sx(338f), sy(136f)), Size(sx(80f), sy(44f)))
        }

        if (s >= 4) {
            drawCircle(palette.glow.copy(alpha = 0.22f), radius = sx(14f), center = Offset(sx(214f), sy(126f)))
            drawCircle(palette.glow, radius = sx(5f), center = Offset(sx(214f), sy(126f)))
            drawCircle(palette.accentSoft.copy(alpha = 0.22f), radius = sx(14f), center = Offset(sx(422f), sy(132f)))
            drawCircle(palette.accentSoft, radius = sx(5f), center = Offset(sx(422f), sy(132f)))
            drawCircle(palette.glow, radius = sx(4.5f), center = Offset(sx(364f), sy(96f)))
        }
    }
}
