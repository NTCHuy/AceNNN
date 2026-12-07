package org.acennn.android.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun CuteRewardArt(
    rewardId: String,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF131110))
            .fillMaxSize(),
    ) {
        when (rewardId) {
            "animal_shiba" -> drawSunnyShiba()
            "animal_red_panda" -> drawCozyRedPanda()
            "animal_otter" -> drawFloatingOtter()
            "animal_duckling" -> drawRaincoatDuckling()
            "animal_bunny" -> drawMochiBunny()
            "animal_cat_loaf" -> drawMatchaCatLoaf()
            "rare_meme_monk_frog" -> drawZenFrog()
            "rare_meme_pixel_hero" -> drawPixelHero()
            "rare_meme_tea_dragon" -> drawTeaDragon()
            else -> drawStarWhale()
        }
    }
}

private fun DrawScope.rx(v: Float): Float = v / 640f * size.width
private fun DrawScope.ry(v: Float): Float = v / 360f * size.height

private fun DrawScope.drawSunnyShiba() {
    drawRect(Brush.linearGradient(listOf(Color(0xFF221C16), Color(0xFF382A1E))), size = size)
    drawCircle(Color(0x28F2B872), radius = rx(146f), center = Offset(rx(320f), ry(180f)))
    drawCircle(Color(0x1E5CC995), radius = rx(102f), center = Offset(rx(320f), ry(180f)))

    // Ears
    val leftEar = Path().apply {
        moveTo(rx(214f), ry(146f))
        lineTo(rx(232f), ry(68f))
        lineTo(rx(286f), ry(114f))
        close()
    }
    val rightEar = Path().apply {
        moveTo(rx(426f), ry(146f))
        lineTo(rx(408f), ry(68f))
        lineTo(rx(354f), ry(114f))
        close()
    }
    drawPath(leftEar, Color(0xFFD97736))
    drawPath(rightEar, Color(0xFFD97736))

    // Head
    drawOval(Color(0xFFE68A3E), Offset(rx(212f), ry(102f)), Size(rx(216f), ry(180f)))
    drawOval(Color(0xFFFFF4E6), Offset(rx(224f), ry(186f)), Size(rx(192f), ry(94f)))
    drawOval(Color(0xFFFFF4E6), Offset(rx(264f), ry(142f)), Size(rx(28f), ry(16f)))
    drawOval(Color(0xFFFFF4E6), Offset(rx(348f), ry(142f)), Size(rx(28f), ry(16f)))

    // Happy eyes
    val eyeL = Path().apply {
        moveTo(rx(262f), ry(176f))
        quadraticBezierTo(rx(278f), ry(158f), rx(294f), ry(176f))
    }
    val eyeR = Path().apply {
        moveTo(rx(346f), ry(176f))
        quadraticBezierTo(rx(362f), ry(158f), rx(378f), ry(176f))
    }
    drawPath(eyeL, Color(0xFF241B14), style = Stroke(rx(6f), cap = StrokeCap.Round))
    drawPath(eyeR, Color(0xFF241B14), style = Stroke(rx(6f), cap = StrokeCap.Round))
    drawOval(Color(0x88F2798B), Offset(rx(234f), ry(193f)), Size(rx(32f), ry(18f)))
    drawOval(Color(0x88F2798B), Offset(rx(374f), ry(193f)), Size(rx(32f), ry(18f)))
    drawOval(Color(0xFF241B14), Offset(rx(308f), ry(187f)), Size(rx(24f), ry(18f)))
    drawRoundRect(Color(0xFF2A855E), Offset(rx(250f), ry(266f)), Size(rx(140f), ry(32f)), CornerRadius(rx(16f)))
    drawCircle(Color(0xFFF2B872), radius = rx(10f), center = Offset(rx(320f), ry(282f)))
}

private fun DrawScope.drawCozyRedPanda() {
    drawRect(Brush.linearGradient(listOf(Color(0xFF17241D), Color(0xFF22382B))), size = size)
    drawCircle(Color(0x245CC995), radius = rx(150f), center = Offset(rx(320f), ry(176f)))
    drawOval(Color(0xFFC8532B), Offset(rx(364f), ry(210f)), Size(rx(160f), ry(72f)))
    drawCircle(Color(0xFFC8532B), radius = rx(36f), center = Offset(rx(232f), ry(110f)))
    drawCircle(Color(0xFFFFF4E6), radius = rx(23f), center = Offset(rx(232f), ry(110f)))
    drawCircle(Color(0xFFC8532B), radius = rx(36f), center = Offset(rx(408f), ry(110f)))
    drawCircle(Color(0xFFFFF4E6), radius = rx(23f), center = Offset(rx(408f), ry(110f)))

    drawOval(Color(0xFFD95E32), Offset(rx(212f), ry(98f)), Size(rx(216f), ry(172f)))
    drawOval(Color(0xFFFFF4E6), Offset(rx(226f), ry(164f)), Size(rx(84f), ry(68f)))
    drawOval(Color(0xFFFFF4E6), Offset(rx(330f), ry(164f)), Size(rx(84f), ry(68f)))
    drawOval(Color(0xFF4B2216), Offset(rx(260f), ry(148f)), Size(rx(44f), ry(52f)))
    drawOval(Color(0xFF4B2216), Offset(rx(336f), ry(148f)), Size(rx(44f), ry(52f)))
    drawCircle(Color(0xFF181210), radius = rx(9f), center = Offset(rx(282f), ry(172f)))
    drawCircle(Color(0xFF181210), radius = rx(9f), center = Offset(rx(358f), ry(172f)))
    drawCircle(Color.White, radius = rx(3.5f), center = Offset(rx(285f), ry(168f)))
    drawCircle(Color.White, radius = rx(3.5f), center = Offset(rx(361f), ry(168f)))
    drawOval(Color(0xFFFFF4E6), Offset(rx(286f), ry(186f)), Size(rx(68f), ry(52f)))
    drawOval(Color(0xFF1F1715), Offset(rx(309f), ry(196f)), Size(rx(22f), ry(16f)))
    drawRoundRect(Color(0xFF74D9A8), Offset(rx(290f), ry(260f)), Size(rx(60f), ry(44f)), CornerRadius(rx(14f)))
}

private fun DrawScope.drawFloatingOtter() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF132533), Color(0xFF1A455C))), size = size)
    drawOval(Color(0x702A7B9B), Offset(rx(100f), ry(208f)), Size(rx(440f), ry(88f)))
    drawOval(Color(0xFF8C5B3E), Offset(rx(222f), ry(160f)), Size(rx(196f), ry(124f)))
    drawCircle(Color(0xFF6E442C), radius = rx(18f), center = Offset(rx(242f), ry(144f)))
    drawCircle(Color(0xFF6E442C), radius = rx(18f), center = Offset(rx(398f), ry(144f)))
    drawOval(Color(0xFFB5825E), Offset(rx(236f), ry(98f)), Size(rx(168f), ry(132f)))
    drawOval(Color(0xFFF3DFC8), Offset(rx(256f), ry(126f)), Size(rx(128f), ry(96f)))
    drawCircle(Color(0xFF1C1917), radius = rx(9.5f), center = Offset(rx(290f), ry(154f)))
    drawCircle(Color(0xFF1C1917), radius = rx(9.5f), center = Offset(rx(350f), ry(154f)))
    drawCircle(Color.White, radius = rx(3.2f), center = Offset(rx(293f), ry(150f)))
    drawCircle(Color.White, radius = rx(3.2f), center = Offset(rx(353f), ry(150f)))
    drawOval(Color(0x78F2798B), Offset(rx(255f), ry(169f)), Size(rx(26f), ry(14f)))
    drawOval(Color(0x78F2798B), Offset(rx(359f), ry(169f)), Size(rx(26f), ry(14f)))
    drawOval(Color(0xFF74D9A8), Offset(rx(290f), ry(222f)), Size(rx(60f), ry(40f)))
}

private fun DrawScope.drawRaincoatDuckling() {
    drawRect(Brush.linearGradient(listOf(Color(0xFF19232E), Color(0xFF223B40))), size = size)
    drawCircle(Color(0xFF5CC995), radius = rx(98f), center = Offset(rx(320f), ry(170f)))
    drawCircle(Color(0xFFFACC15), radius = rx(76f), center = Offset(rx(320f), ry(176f)))
    drawCircle(Color(0xFF1C1917), radius = rx(10f), center = Offset(rx(288f), ry(166f)))
    drawCircle(Color(0xFF1C1917), radius = rx(10f), center = Offset(rx(352f), ry(166f)))
    drawCircle(Color.White, radius = rx(3.5f), center = Offset(rx(291f), ry(162f)))
    drawCircle(Color.White, radius = rx(3.5f), center = Offset(rx(355f), ry(162f)))
    drawOval(Color(0xFFF97316), Offset(rx(294f), ry(180f)), Size(rx(52f), ry(28f)))
    drawRoundRect(Color(0xFF39A874), Offset(rx(236f), ry(236f)), Size(rx(168f), ry(76f)), CornerRadius(rx(26f)))
}

private fun DrawScope.drawMochiBunny() {
    drawRect(Brush.linearGradient(listOf(Color(0xFF22192A), Color(0xFF2E223A))), size = size)
    drawOval(Color(0xFFFFFDF9), Offset(rx(246f), ry(44f)), Size(rx(52f), ry(128f)))
    drawOval(Color(0xFFF9A8D4), Offset(rx(259f), ry(68f)), Size(rx(26f), ry(88f)))
    drawOval(Color(0xFFFFFDF9), Offset(rx(342f), ry(44f)), Size(rx(52f), ry(128f)))
    drawOval(Color(0xFFF9A8D4), Offset(rx(355f), ry(68f)), Size(rx(26f), ry(88f)))
    drawOval(Color(0xFFFFFDF9), Offset(rx(212f), ry(128f)), Size(rx(216f), ry(168f)))
    drawCircle(Color(0xFF2A1F33), radius = rx(9f), center = Offset(rx(282f), ry(204f)))
    drawCircle(Color(0xFF2A1F33), radius = rx(9f), center = Offset(rx(358f), ry(204f)))
    drawOval(Color(0x70F472B6), Offset(rx(240f), ry(215f)), Size(rx(32f), ry(18f)))
    drawOval(Color(0x70F472B6), Offset(rx(368f), ry(215f)), Size(rx(32f), ry(18f)))
    drawCircle(Color(0xFF5CC995), radius = rx(10f), center = Offset(rx(404f), ry(160f)))
    drawCircle(Color(0xFF74D9A8), radius = rx(10f), center = Offset(rx(418f), ry(170f)))
}

private fun DrawScope.drawMatchaCatLoaf() {
    drawRect(Brush.linearGradient(listOf(Color(0xFF132620), Color(0xFF1E3A2F))), size = size)
    drawOval(Color(0xFF6B4F3B), Offset(rx(144f), ry(246f)), Size(rx(352f), ry(60f)))
    val earL = Path().apply {
        moveTo(rx(236f), ry(122f))
        lineTo(rx(256f), ry(76f))
        lineTo(rx(292f), ry(114f))
        close()
    }
    val earR = Path().apply {
        moveTo(rx(404f), ry(122f))
        lineTo(rx(384f), ry(76f))
        lineTo(rx(348f), ry(114f))
        close()
    }
    drawPath(earL, Color(0xFFFDE68A))
    drawPath(earR, Color(0xFFFDE68A))
    drawRoundRect(Color(0xFFFEF3C7), Offset(rx(190f), ry(114f)), Size(rx(260f), ry(156f)), CornerRadius(rx(74f)))
    drawOval(Color(0xDF5CC995), Offset(rx(204f), ry(118f)), Size(rx(232f), ry(62f)))
    drawOval(Color(0x98FDA4AF), Offset(rx(236f), ry(204f)), Size(rx(28f), ry(16f)))
    drawOval(Color(0x98FDA4AF), Offset(rx(376f), ry(204f)), Size(rx(28f), ry(16f)))
    val eyeL = Path().apply {
        moveTo(rx(266f), ry(198f))
        quadraticBezierTo(rx(282f), ry(184f), rx(298f), ry(198f))
    }
    val eyeR = Path().apply {
        moveTo(rx(342f), ry(198f))
        quadraticBezierTo(rx(358f), ry(184f), rx(374f), ry(198f))
    }
    drawPath(eyeL, Color(0xFF1E1B18), style = Stroke(rx(5f), cap = StrokeCap.Round))
    drawPath(eyeR, Color(0xFF1E1B18), style = Stroke(rx(5f), cap = StrokeCap.Round))
}

private fun DrawScope.drawZenFrog() {
    drawRect(Color(0xFF10241E), size = size)
    drawCircle(Color(0x285CC995), radius = rx(144f), center = Offset(rx(320f), ry(176f)))
    drawOval(Color(0x992A855E), Offset(rx(156f), ry(256f)), Size(rx(328f), ry(56f)))
    drawCircle(Color(0xFF74D9A8), radius = rx(32f), center = Offset(rx(272f), ry(128f)))
    drawCircle(Color(0xFF74D9A8), radius = rx(32f), center = Offset(rx(368f), ry(128f)))
    drawOval(Color(0xFF5CC995), Offset(rx(212f), ry(122f)), Size(rx(216f), ry(148f)))
    drawOval(Color(0xFFD1FAE5), Offset(rx(246f), ry(170f)), Size(rx(148f), ry(88f)))
    drawLine(Color(0xFF10241E), Offset(rx(256f), ry(128f)), Offset(rx(288f), ry(128f)), rx(5f), StrokeCap.Round)
    drawLine(Color(0xFF10241E), Offset(rx(352f), ry(128f)), Offset(rx(384f), ry(128f)), rx(5f), StrokeCap.Round)
}

private fun DrawScope.drawPixelHero() {
    drawRect(Color(0xFF181826), size = size)
    drawRoundRect(Color(0xFF5CC995), Offset(rx(190f), ry(64f)), Size(rx(60f), ry(60f)), CornerRadius(rx(12f)))
    drawRoundRect(Color(0xFF5CC995), Offset(rx(260f), ry(64f)), Size(rx(60f), ry(60f)), CornerRadius(rx(12f)))
    drawRoundRect(Color(0xFF74D9A8), Offset(rx(260f), ry(134f)), Size(rx(60f), ry(60f)), CornerRadius(rx(12f)))
    drawRoundRect(Color(0xFFF2B872), Offset(rx(330f), ry(134f)), Size(rx(60f), ry(60f)), CornerRadius(rx(12f)))
    drawRoundRect(Color(0xFFD97757), Offset(rx(260f), ry(204f)), Size(rx(60f), ry(60f)), CornerRadius(rx(12f)))
    drawRoundRect(Color(0xFFD97757), Offset(rx(330f), ry(204f)), Size(rx(60f), ry(60f)), CornerRadius(rx(12f)))
    drawRoundRect(Color(0xFFF2B872), Offset(rx(400f), ry(204f)), Size(rx(60f), ry(60f)), CornerRadius(rx(12f)))
}

private fun DrawScope.drawTeaDragon() {
    drawRect(Color(0xFF171E2E), size = size)
    drawCircle(Color(0x2474D9A8), radius = rx(140f), center = Offset(rx(320f), ry(180f)))
    drawOval(Color(0xFF2A855E), Offset(rx(232f), ry(112f)), Size(rx(176f), ry(152f)))
    drawOval(Color(0xFFA7F3D0), Offset(rx(264f), ry(166f)), Size(rx(112f), ry(88f)))
    drawCircle(Color(0xFF171E2E), radius = rx(11f), center = Offset(rx(288f), ry(166f)))
    drawCircle(Color(0xFF171E2E), radius = rx(11f), center = Offset(rx(352f), ry(166f)))
    drawCircle(Color(0xFFFDE047), radius = rx(3.5f), center = Offset(rx(291f), ry(162f)))
    drawCircle(Color(0xFFFDE047), radius = rx(3.5f), center = Offset(rx(355f), ry(162f)))
}

private fun DrawScope.drawStarWhale() {
    drawRect(Color(0xFF11162B), size = size)
    drawCircle(Color(0xFFFDE047), radius = rx(4f), center = Offset(rx(128f), ry(82f)))
    drawCircle(Color(0xFF74D9A8), radius = rx(5f), center = Offset(rx(496f), ry(94f)))
    drawOval(Color(0xFF38BDF8), Offset(rx(166f), ry(124f)), Size(rx(268f), ry(144f)))
    drawCircle(Color(0xFF11162B), radius = rx(8f), center = Offset(rx(234f), ry(186f)))
    drawCircle(Color.White, radius = rx(3f), center = Offset(rx(237f), ry(183f)))
}
