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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * Crisp vector-drawn 16:9 Canvas illustrations matching AceNNN's 8 offline built-in memes.
 * Scales smoothly with aspectRatio(16f/9f) so nothing ever crops.
 */
@Composable
fun BuiltInMemeArt(
    memeId: String,
    modifier: Modifier = Modifier,
) {
    if (memeId.startsWith("animal_") || memeId.startsWith("rare_meme_")) {
        CuteRewardArt(rewardId = memeId, modifier = modifier)
        return
    }
    Canvas(
        modifier = modifier
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF131110))
            .fillMaxSize(),
    ) {
        when (memeId) {
            "autopilot-caught" -> drawAutopilotBot()
            "capybara-surf" -> drawCapybaraSurf()
            "cat-on-keyboard" -> drawCatOnKeyboard()
            "dopamine-upgrade" -> drawDopamineUpgrade()
            "side-quest" -> drawSideQuest()
            "sleepy-owl" -> drawSleepyOwl()
            "sprout-win" -> drawSproutWin()
            else -> drawFriendlyBouncer()
        }
    }
}

private fun DrawScope.sx(v: Float): Float = v / 640f * size.width
private fun DrawScope.sy(v: Float): Float = v / 360f * size.height

private fun DrawScope.drawAutopilotBot() {
    drawRect(
        brush = Brush.linearGradient(listOf(Color(0xFF0D2624), Color(0xFF173D38))),
        size = size,
    )
    drawCircle(Color(0x405CC995), radius = sx(170f), center = Offset(sx(320f), sy(168f)))
    drawCircle(Color(0x332A855E), radius = sx(46f), center = Offset(sx(96f), sy(76f)))
    drawCircle(Color(0x20F2B872), radius = sx(64f), center = Offset(sx(548f), sy(288f)))

    // Antenna
    drawLine(
        color = Color(0xFF74D9A8),
        start = Offset(sx(320f), sy(100f)),
        end = Offset(sx(320f), sy(64f)),
        strokeWidth = sx(6f),
        cap = StrokeCap.Round,
    )
    drawCircle(Color(0xFFF2B872), radius = sx(11f), center = Offset(sx(320f), sy(56f)))

    // Ears & Head
    drawRoundRect(Color(0xFF39A874), Offset(sx(212f), sy(142f)), Size(sx(22f), sy(54f)), CornerRadius(sx(11f)))
    drawRoundRect(Color(0xFF39A874), Offset(sx(406f), sy(142f)), Size(sx(22f), sy(54f)), CornerRadius(sx(11f)))
    drawRoundRect(Color(0xFF2A855E), Offset(sx(238f), sy(100f)), Size(sx(164f), sy(134f)), CornerRadius(sx(36f)))
    drawRoundRect(
        Color(0xFF74D9A8),
        Offset(sx(238f), sy(100f)),
        Size(sx(164f), sy(134f)),
        CornerRadius(sx(36f)),
        style = Stroke(sx(3f)),
    )
    drawRoundRect(Color(0xFF0B1F1C), Offset(sx(260f), sy(124f)), Size(sx(120f), sy(62f)), CornerRadius(sx(18f)))
    drawCircle(Color(0xFFF2B872), radius = sx(9.5f), center = Offset(sx(296f), sy(155f)))
    drawCircle(Color(0xFFF2B872), radius = sx(9.5f), center = Offset(sx(344f), sy(155f)))
    drawCircle(Color(0xFFFFFDF9), radius = sx(3f), center = Offset(sx(299f), sy(152f)))
    drawCircle(Color(0xFFFFFDF9), radius = sx(3f), center = Offset(sx(347f), sy(152f)))

    val smile = Path().apply {
        moveTo(sx(296f), sy(204f))
        quadraticBezierTo(sx(320f), sy(222f), sx(344f), sy(204f))
    }
    drawPath(smile, Color(0xFF0B1F1C), style = Stroke(sx(6f), cap = StrokeCap.Round))

    // Bottom cockpit badge bar
    drawRoundRect(Color(0xFF0B1F1C), Offset(sx(200f), sy(262f)), Size(sx(240f), sy(32f)), CornerRadius(sx(16f)))
    drawRoundRect(
        Color(0x885CC995),
        Offset(sx(200f), sy(262f)),
        Size(sx(240f), sy(32f)),
        CornerRadius(sx(16f)),
        style = Stroke(sx(2f)),
    )
    drawCircle(Color(0xFF5CC995), radius = sx(6f), center = Offset(sx(224f), sy(278f)))
    drawLine(Color(0xFFA7F3D0), Offset(sx(244f), sy(278f)), Offset(sx(414f), sy(278f)), strokeWidth = sx(5f), cap = StrokeCap.Round)
}

private fun DrawScope.drawCapybaraSurf() {
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF1A2639), Color(0xFF22435E), Color(0xFF1E5F74))),
        size = size,
    )
    drawCircle(Color(0x38F2B872), radius = sx(54f), center = Offset(sx(496f), sy(84f)))
    drawCircle(Color(0xE6F2B872), radius = sx(36f), center = Offset(sx(496f), sy(84f)))
    drawOval(Color(0x1AF6F1E9), Offset(sx(94f), sy(72f)), Size(sx(108f), sy(32f)))

    val backWave = Path().apply {
        moveTo(0f, sy(246f))
        quadraticBezierTo(sx(160f), sy(210f), sx(320f), sy(242f))
        quadraticBezierTo(sx(480f), sy(268f), size.width, sy(238f))
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(backWave, Color(0xB32A7B9B))

    val frontWave = Path().apply {
        moveTo(0f, sy(280f))
        quadraticBezierTo(sx(180f), sy(250f), sx(360f), sy(278f))
        quadraticBezierTo(sx(510f), sy(300f), size.width, sy(272f))
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(frontWave, Color(0xD946A6C4))

    // Surfboard
    drawOval(Color(0xFFE9B44C), Offset(sx(204f), sy(224f)), Size(sx(232f), sy(36f)))
    drawOval(Color(0x70D97757), Offset(sx(228f), sy(233f)), Size(sx(184f), sy(18f)))

    // Capybara body & head
    drawOval(Color(0xFFA86523), Offset(sx(228f), sy(140f)), Size(sx(152f), sy(104f)))
    drawRoundRect(Color(0xFFC47D34), Offset(sx(336f), sy(138f)), Size(sx(76f), sy(62f)), CornerRadius(sx(28f)))
    drawCircle(Color(0xFF8C5119), radius = sx(12f), center = Offset(sx(348f), sy(136f)))
    drawLine(Color(0xFF1E1B18), Offset(sx(366f), sy(164f)), Offset(sx(386f), sy(164f)), strokeWidth = sx(5f), cap = StrokeCap.Round)
    drawCircle(Color(0xFF1E1B18), radius = sx(5f), center = Offset(sx(400f), sy(172f)))

    // Yuzu on head
    drawCircle(Color(0xFFF59E0B), radius = sx(18f), center = Offset(sx(372f), sy(112f)))
    drawLine(Color(0xFF5CC995), Offset(sx(372f), sy(94f)), Offset(sx(384f), sy(86f)), strokeWidth = sx(4.5f), cap = StrokeCap.Round)
}

private fun DrawScope.drawCatOnKeyboard() {
    drawRect(
        brush = Brush.linearGradient(listOf(Color(0xFF22192E), Color(0xFF352547))),
        size = size,
    )
    drawCircle(Color(0x1AEA9072), radius = sx(150f), center = Offset(sx(320f), sy(175f)))
    drawRect(Color(0xFF1B1424), Offset(0f, sy(276f)), Size(size.width, sy(84f)))
    drawRoundRect(Color(0xFF473360), Offset(sx(130f), sy(246f)), Size(sx(380f), sy(44f)), CornerRadius(sx(12f)))
    drawRoundRect(Color(0xFFA78BFA), Offset(sx(154f), sy(258f)), Size(sx(42f), sy(16f)), CornerRadius(sx(4f)))
    drawRoundRect(Color(0xFFA78BFA), Offset(sx(206f), sy(258f)), Size(sx(42f), sy(16f)), CornerRadius(sx(4f)))
    drawRoundRect(Color(0xFFDDD6FE), Offset(sx(258f), sy(258f)), Size(sx(124f), sy(16f)), CornerRadius(sx(4f)))
    drawRoundRect(Color(0xFFA78BFA), Offset(sx(392f), sy(258f)), Size(sx(42f), sy(16f)), CornerRadius(sx(4f)))
    drawRoundRect(Color(0xFFA78BFA), Offset(sx(444f), sy(258f)), Size(sx(42f), sy(16f)), CornerRadius(sx(4f)))

    // Cat ears
    val leftEar = Path().apply {
        moveTo(sx(238f), sy(118f))
        lineTo(sx(262f), sy(66f))
        lineTo(sx(296f), sy(112f))
        close()
    }
    val rightEar = Path().apply {
        moveTo(sx(402f), sy(118f))
        lineTo(sx(378f), sy(66f))
        lineTo(sx(344f), sy(112f))
        close()
    }
    drawPath(leftEar, Color(0xFFFDBA74))
    drawPath(rightEar, Color(0xFFFDBA74))

    drawOval(Color(0xFFFB923C), Offset(sx(232f), sy(112f)), Size(sx(176f), sy(140f)))
    drawOval(Color(0x73FED7AA), Offset(sx(262f), sy(152f)), Size(sx(116f), sy(88f)))
    drawCircle(Color(0xFF1E1B18), radius = sx(10f), center = Offset(sx(286f), sy(162f)))
    drawCircle(Color(0xFF1E1B18), radius = sx(10f), center = Offset(sx(354f), sy(162f)))
    drawCircle(Color.White, radius = sx(3.5f), center = Offset(sx(289f), sy(158f)))
    drawCircle(Color.White, radius = sx(3.5f), center = Offset(sx(357f), sy(158f)))

    val nose = Path().apply {
        moveTo(sx(320f), sy(178f))
        lineTo(sx(310f), sy(190f))
        lineTo(sx(330f), sy(190f))
        close()
    }
    drawPath(nose, Color(0xFFF43F5E))

    val mouth = Path().apply {
        moveTo(sx(302f), sy(198f))
        quadraticBezierTo(sx(320f), sy(214f), sx(338f), sy(198f))
    }
    drawPath(mouth, Color(0xFF1E1B18), style = Stroke(sx(5f), cap = StrokeCap.Round))

    // Paws firmly on keyboard
    drawOval(Color(0xFFFED7AA), Offset(sx(238f), sy(227f)), Size(sx(52f), sy(30f)))
    drawOval(Color(0xFFFED7AA), Offset(sx(350f), sy(227f)), Size(sx(52f), sy(30f)))
}

private fun DrawScope.drawDopamineUpgrade() {
    drawRect(
        brush = Brush.linearGradient(listOf(Color(0xFF191B24), Color(0xFF1B2A29))),
        size = size,
    )
    // Meh card
    drawRoundRect(Color(0xFF262936), Offset(sx(72f), sy(88f)), Size(sx(190f), sy(184f)), CornerRadius(sx(26f)))
    drawRoundRect(
        Color(0xFF52586E),
        Offset(sx(72f), sy(88f)),
        Size(sx(190f), sy(184f)),
        CornerRadius(sx(26f)),
        style = Stroke(sx(3f)),
    )
    drawCircle(Color(0xFF373B4D), radius = sx(34f), center = Offset(sx(167f), sy(180f)))
    drawLine(Color(0xFF9CA3AF), Offset(sx(150f), sy(176f)), Offset(sx(162f), sy(176f)), strokeWidth = sx(4.5f), cap = StrokeCap.Round)
    drawLine(Color(0xFF9CA3AF), Offset(sx(172f), sy(176f)), Offset(sx(184f), sy(176f)), strokeWidth = sx(4.5f), cap = StrokeCap.Round)
    drawOval(Color(0xFF9CA3AF), Offset(sx(161f), sy(190f)), Size(sx(12f), sy(15f)))

    // Swap arrow
    drawLine(Color(0xFF5CC995), Offset(sx(288f), sy(180f)), Offset(sx(348f), sy(180f)), strokeWidth = sx(8f), cap = StrokeCap.Round)
    val arrow = Path().apply {
        moveTo(sx(332f), sy(162f))
        lineTo(sx(352f), sy(180f))
        lineTo(sx(332f), sy(198f))
    }
    drawPath(arrow, Color(0xFF5CC995), style = Stroke(sx(8f), cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Real Spark card
    drawRoundRect(Color(0xFF174938), Offset(sx(378f), sy(64f)), Size(sx(198f), sy(232f)), CornerRadius(sx(28f)))
    drawRoundRect(
        Color(0xFF5CC995),
        Offset(sx(378f), sy(64f)),
        Size(sx(198f), sy(232f)),
        CornerRadius(sx(28f)),
        style = Stroke(sx(4f)),
    )
    drawCircle(Color(0x295CC995), radius = sx(58f), center = Offset(sx(477f), sy(180f)))
    val bolt = Path().apply {
        moveTo(sx(488f), sy(124f))
        lineTo(sx(452f), sy(186f))
        lineTo(sx(478f), sy(186f))
        lineTo(sx(468f), sy(238f))
        lineTo(sx(510f), sy(172f))
        lineTo(sx(482f), sy(172f))
        close()
    }
    drawPath(bolt, Color(0xFFF2B872))
}

private fun DrawScope.drawSideQuest() {
    drawRect(
        brush = Brush.linearGradient(listOf(Color(0xFF1B1F2E), Color(0xFF272D45))),
        size = size,
    )
    drawCircle(Color(0x14F2B872), radius = sx(185f), center = Offset(sx(320f), sy(180f)))
    drawRoundRect(Color(0xFF22283B), Offset(sx(96f), sy(54f)), Size(sx(448f), sy(252f)), CornerRadius(sx(28f)))
    drawRoundRect(
        Color(0xFFF2B872),
        Offset(sx(96f), sy(54f)),
        Size(sx(448f), sy(252f)),
        CornerRadius(sx(28f)),
        style = Stroke(sx(3.5f)),
    )
    drawCircle(Color(0xFFF2B872), radius = sx(38f), center = Offset(sx(320f), sy(128f)))
    // Exclamation mark inside badge
    drawLine(Color(0xFF1B1F2E), Offset(sx(320f), sy(108f)), Offset(sx(320f), sy(132f)), strokeWidth = sx(8f), cap = StrokeCap.Round)
    drawCircle(Color(0xFF1B1F2E), radius = sx(5f), center = Offset(sx(320f), sy(146f)))

    // Quest progress bar
    drawRoundRect(Color(0xFF141824), Offset(sx(180f), sy(232f)), Size(sx(280f), sy(24f)), CornerRadius(sx(12f)))
    drawRoundRect(Color(0xFF5CC995), Offset(sx(180f), sy(232f)), Size(sx(214f), sy(24f)), CornerRadius(sx(12f)))
}

private fun DrawScope.drawSleepyOwl() {
    drawRect(
        brush = Brush.linearGradient(listOf(Color(0xFF14192B), Color(0xFF1E2744))),
        size = size,
    )
    drawCircle(Color(0xCCF6F1E9), radius = sx(5f), center = Offset(sx(110f), sy(76f)))
    drawCircle(Color(0xFFA89F94), radius = sx(3.5f), center = Offset(sx(180f), sy(134f)))
    drawCircle(Color(0xD9F2B872), radius = sx(28f), center = Offset(sx(514f), sy(72f)))
    drawCircle(Color(0xFF1A223B), radius = sx(24f), center = Offset(sx(526f), sy(64f)))

    // Branch
    val branch = Path().apply {
        moveTo(sx(130f), sy(290f))
        quadraticBezierTo(sx(320f), sy(264f), sx(510f), sy(290f))
    }
    drawPath(branch, Color(0xFF6B4F3B), style = Stroke(sx(14f), cap = StrokeCap.Round))

    // Owl ears
    drawPath(
        Path().apply {
            moveTo(sx(240f), sy(118f))
            lineTo(sx(266f), sy(84f))
            lineTo(sx(282f), sy(118f))
            close()
        },
        Color(0xFF4F46E5),
    )
    drawPath(
        Path().apply {
            moveTo(sx(400f), sy(118f))
            lineTo(sx(374f), sy(84f))
            lineTo(sx(358f), sy(118f))
            close()
        },
        Color(0xFF4F46E5),
    )

    drawOval(Color(0xFF6366F1), Offset(sx(240f), sy(96f)), Size(sx(160f), sy(184f)))
    drawOval(Color(0xFFC7D2FE), Offset(sx(268f), sy(152f)), Size(sx(104f), sy(120f)))
    drawCircle(Color.White, radius = sx(26f), center = Offset(sx(288f), sy(150f)))
    drawCircle(Color.White, radius = sx(26f), center = Offset(sx(352f), sy(150f)))
    drawCircle(Color(0xFF14192B), radius = sx(11f), center = Offset(sx(288f), sy(150f)))
    drawCircle(Color(0xFF14192B), radius = sx(11f), center = Offset(sx(352f), sy(150f)))

    drawPath(
        Path().apply {
            moveTo(sx(320f), sy(164f))
            lineTo(sx(308f), sy(186f))
            lineTo(sx(332f), sy(186f))
            close()
        },
        Color(0xFFF59E0B),
    )

    // Water glass
    drawRoundRect(Color(0xD938BDF8), Offset(sx(438f), sy(198f)), Size(sx(50f), sy(68f)), CornerRadius(sx(9f)))
    drawRoundRect(Color(0xFFBAE6FD), Offset(sx(438f), sy(192f)), Size(sx(50f), sy(12f)), CornerRadius(sx(5f)))
}

private fun DrawScope.drawSproutWin() {
    drawRect(
        brush = Brush.linearGradient(listOf(Color(0xFF112A22), Color(0xFF194435))),
        size = size,
    )
    drawCircle(Color(0x245CC995), radius = sx(145f), center = Offset(sx(320f), sy(176f)))
    drawCircle(Color(0x1AF2B872), radius = sx(92f), center = Offset(sx(320f), sy(176f)))
    drawOval(Color(0xA62A855E), Offset(sx(174f), sy(258f)), Size(sx(292f), sy(52f)))
    drawLine(Color(0xFF5CC995), Offset(sx(320f), sy(280f)), Offset(sx(320f), sy(148f)), strokeWidth = sx(12f), cap = StrokeCap.Round)

    val leftLeaf = Path().apply {
        moveTo(sx(320f), sy(198f))
        cubicTo(sx(254f), sy(190f), sx(236f), sy(140f), sx(262f), sy(110f))
        cubicTo(sx(296f), sy(112f), sx(320f), sy(148f), sx(320f), sy(198f))
        close()
    }
    val rightLeaf = Path().apply {
        moveTo(sx(320f), sy(176f))
        cubicTo(sx(386f), sy(168f), sx(404f), sy(118f), sx(378f), sy(88f))
        cubicTo(sx(344f), sy(90f), sx(320f), sy(126f), sx(320f), sy(176f))
        close()
    }
    drawPath(leftLeaf, Color(0xFF74D9A8))
    drawPath(rightLeaf, Color(0xFFA7F3D0))
    drawCircle(Color(0xFFF2B872), radius = sx(14f), center = Offset(sx(320f), sy(76f)))
    drawCircle(Color(0xB3F2B872), radius = sx(6f), center = Offset(sx(222f), sy(96f)))
    drawCircle(Color(0xB3F2B872), radius = sx(6f), center = Offset(sx(418f), sy(84f)))
}

private fun DrawScope.drawFriendlyBouncer() {
    drawRect(
        brush = Brush.linearGradient(listOf(Color(0xFF1E1A2E), Color(0xFF162928))),
        size = size,
    )
    // Wrong door
    drawRoundRect(Color(0xFF2A243F), Offset(sx(136f), sy(74f)), Size(sx(132f), sy(212f)), CornerRadius(sx(18f)))
    drawRoundRect(
        Color(0xBF6366F1),
        Offset(sx(136f), sy(74f)),
        Size(sx(132f), sy(212f)),
        CornerRadius(sx(18f)),
        style = Stroke(sx(3f)),
    )
    drawLine(Color(0xFFF2798B), Offset(sx(172f), sy(138f)), Offset(sx(232f), sy(198f)), strokeWidth = sx(8f), cap = StrokeCap.Round)
    drawLine(Color(0xFFF2798B), Offset(sx(232f), sy(138f)), Offset(sx(172f), sy(198f)), strokeWidth = sx(8f), cap = StrokeCap.Round)

    // Arrow
    drawLine(Color(0xFFF2B872), Offset(sx(292f), sy(180f)), Offset(sx(340f), sy(180f)), strokeWidth = sx(7f), cap = StrokeCap.Round)
    drawPath(
        Path().apply {
            moveTo(sx(326f), sy(164f))
            lineTo(sx(344f), sy(180f))
            lineTo(sx(326f), sy(196f))
        },
        Color(0xFFF2B872),
        style = Stroke(sx(7f), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )

    // VIP Hobby door
    drawRoundRect(Color(0xFF1F6B50), Offset(sx(366f), sy(56f)), Size(sx(148f), sy(248f)), CornerRadius(sx(22f)))
    drawRoundRect(
        Color(0xFF74D9A8),
        Offset(sx(366f), sy(56f)),
        Size(sx(148f), sy(248f)),
        CornerRadius(sx(22f)),
        style = Stroke(sx(4f)),
    )
    drawCircle(Color(0xFFF2B872), radius = sx(9f), center = Offset(sx(486f), sy(180f)))
    drawPath(
        Path().apply {
            moveTo(sx(406f), sy(172f))
            lineTo(sx(430f), sy(196f))
            lineTo(sx(468f), sy(144f))
        },
        Color.White,
        style = Stroke(sx(10f), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}
