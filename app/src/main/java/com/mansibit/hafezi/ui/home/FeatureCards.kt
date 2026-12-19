package com.mansibit.hafezi.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mansibit.hafezi.util.tr
import kotlin.math.cos
import kotlin.math.sin

/** The eight home feature artworks. */
enum class FeatureArt { QURAN_REHAL, QURAN_PARA, SEARCH, BOOKMARK, TASBIH, DUA, QIBLA, AUDIO }

/** Qibla bearing from Dhaka, measured clockwise from true north (about 278 degrees). */
private const val QIBLA_DEGREES = 278f

/** Artwork for one feature, drawn on a 100 x 100 design grid and scaled to the given size. */
@Composable
fun FeatureArtIcon(art: FeatureArt, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val k = size.minDimension / 100f
        withTransform({ scale(k, k, Offset.Zero) }) {
            drawArt(art)
        }
    }
}

/** Reusable feature button: white card, soft shadow, mint icon circle, title and chevron. */
@Composable
fun FeatureCard(label: String, art: FeatureArt, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    val emerald = MaterialTheme.colorScheme.primary
    Box(
        modifier
            .height(96.dp)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                clip = false,
                ambientColor = Color(0x33063B25),
                spotColor = Color(0x33063B25)
            )
            .clip(shape)
            .background(Color.White)
            .drawBehind {
                // Emerald curve glowing from the bottom-left corner.
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(emerald.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(0f, size.height),
                        radius = size.height * 1.1f
                    )
                )
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp)
    ) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFFEFFAF4), Color(0xFFC9EBDA)),
                            center = Offset(24f, 20f),
                            radius = 80f
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                FeatureArtIcon(art, Modifier.size(48.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text(
                tr(label),
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                lineHeight = 19.sp,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = emerald,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

private fun polar(angleDeg: Float, r: Float, cx: Float = 50f, cy: Float = 50f): Offset {
    val rad = Math.toRadians(angleDeg.toDouble())
    return Offset(cx + r * sin(rad).toFloat(), cy - r * cos(rad).toFloat())
}

private fun DrawScope.groundShadow(cx: Float, cy: Float, rx: Float, ry: Float) {
    drawOval(
        brush = Brush.radialGradient(listOf(Color(0x40000000), Color.Transparent), center = Offset(cx, cy), radius = rx),
        topLeft = Offset(cx - rx, cy - ry),
        size = Size(rx * 2f, ry * 2f)
    )
}

private fun DrawScope.drawArt(art: FeatureArt) {
    when (art) {
        FeatureArt.QURAN_REHAL -> drawQuranRehal()
        FeatureArt.QURAN_PARA -> drawQuranPara()
        FeatureArt.SEARCH -> drawSearch()
        FeatureArt.BOOKMARK -> drawBookmark()
        FeatureArt.TASBIH -> drawTasbih()
        FeatureArt.DUA -> drawDuaHands()
        FeatureArt.QIBLA -> drawQibla()
        FeatureArt.AUDIO -> drawHeadphones()
    }
}

private fun DrawScope.drawQuranRehal() {
    groundShadow(50f, 90f, 40f, 7f)
    // Wooden rehal stand.
    val stand = Path().apply {
        moveTo(12f, 88f); lineTo(88f, 88f); lineTo(72f, 58f); lineTo(28f, 58f); close()
    }
    drawPath(stand, Brush.linearGradient(listOf(Color(0xFFB7814D), Color(0xFF6E4320)), Offset(50f, 58f), Offset(50f, 88f)))
    drawLine(Color(0x55FFFFFF), Offset(30f, 64f), Offset(70f, 64f), strokeWidth = 1.5f)
    // Open Quran: two cream pages meeting at the spine.
    val left = Path().apply { moveTo(50f, 50f); lineTo(14f, 44f); lineTo(14f, 66f); lineTo(50f, 72f); close() }
    val right = Path().apply { moveTo(50f, 50f); lineTo(86f, 44f); lineTo(86f, 66f); lineTo(50f, 72f); close() }
    drawPath(left, Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE6DCC4)), Offset(14f, 44f), Offset(50f, 72f)))
    drawPath(right, Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE6DCC4)), Offset(86f, 44f), Offset(50f, 72f)))
    // Emerald cover edges and text lines.
    val edge = Brush.linearGradient(listOf(Color(0xFF1E9E66), Color(0xFF0A4F30)))
    drawLine(edge, Offset(14f, 66f), Offset(50f, 72f), strokeWidth = 3f)
    drawLine(edge, Offset(50f, 72f), Offset(86f, 66f), strokeWidth = 3f)
    for (i in 0..2) {
        drawLine(Color(0x33000000), Offset(20f, 52f + i * 5f), Offset(44f, 55f + i * 5f), strokeWidth = 1f)
        drawLine(Color(0x33000000), Offset(56f, 55f + i * 5f), Offset(80f, 52f + i * 5f), strokeWidth = 1f)
    }
}

private fun DrawScope.drawQuranPara() {
    groundShadow(50f, 90f, 34f, 6f)
    // Emerald book body with a soft spine highlight.
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF0F7A4F), Color(0xFF052E1D)), Offset(24f, 12f), Offset(76f, 90f)),
        topLeft = Offset(24f, 12f), size = Size(52f, 78f), cornerRadius = CornerRadius(7f)
    )
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0x55FFFFFF), Color.Transparent)),
        topLeft = Offset(24f, 12f), size = Size(10f, 78f), cornerRadius = CornerRadius(6f)
    )
    // Cream page edge.
    drawRoundRect(color = Color(0xFFF4EEDC), topLeft = Offset(72f, 16f), size = Size(4f, 70f), cornerRadius = CornerRadius(2f))
    // Gold ornamental frame, medallion and rule.
    drawRoundRect(
        color = Color(0xFFD4AF37), topLeft = Offset(36f, 20f), size = Size(32f, 60f),
        cornerRadius = CornerRadius(4f), style = Stroke(width = 2f)
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFE9A6), Color(0xFFB8860B)), center = Offset(49f, 42f), radius = 11f),
        radius = 10f, center = Offset(52f, 46f)
    )
    drawCircle(color = Color(0xFF0F6B45), radius = 4f, center = Offset(52f, 46f))
    drawLine(Color(0xFFD4AF37), Offset(42f, 66f), Offset(62f, 66f), strokeWidth = 2f, cap = StrokeCap.Round)
}

private fun DrawScope.drawSearch() {
    groundShadow(58f, 92f, 26f, 5f)
    val teal = Brush.linearGradient(listOf(Color(0xFF5FD3C6), Color(0xFF0E7C7B)), Offset(18f, 18f), Offset(68f, 68f))
    // Lens rim, glass and a glossy highlight.
    drawCircle(brush = teal, radius = 26f, center = Offset(42f, 42f), style = Stroke(width = 10f))
    drawCircle(color = Color(0x33FFFFFF), radius = 20f, center = Offset(42f, 42f))
    drawCircle(color = Color(0x88FFFFFF), radius = 6f, center = Offset(34f, 34f))
    // Handle.
    drawLine(
        brush = Brush.linearGradient(listOf(Color(0xFF0E7C7B), Color(0xFF0A4F4F))),
        start = Offset(60f, 60f), end = Offset(86f, 86f), strokeWidth = 13f, cap = StrokeCap.Round
    )
}

private fun DrawScope.drawBookmark() {
    groundShadow(50f, 92f, 26f, 5f)
    val ribbon = Path().apply {
        moveTo(28f, 10f); lineTo(72f, 10f); lineTo(72f, 90f); lineTo(50f, 72f); lineTo(28f, 90f); close()
    }
    drawPath(ribbon, Brush.linearGradient(listOf(Color(0xFF1E9E66), Color(0xFF063B25)), Offset(28f, 10f), Offset(72f, 90f)))
    val highlight = Path().apply {
        moveTo(32f, 14f); lineTo(40f, 14f); lineTo(40f, 78f); lineTo(32f, 86f); close()
    }
    drawPath(highlight, Color(0x44FFFFFF))
}

private fun DrawScope.drawTasbih() {
    groundShadow(50f, 94f, 30f, 4f)
    // Tassel at the top.
    drawLine(Color(0xFF0F6B45), Offset(50f, 6f), Offset(50f, 14f), strokeWidth = 2.5f, cap = StrokeCap.Round)
    drawCircle(color = Color(0xFF0F6B45), radius = 3f, center = Offset(50f, 5f))
    // Ring of polished wooden beads.
    for (i in 0 until 12) {
        val c = polar(i * 30f, 34f)
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFD69A62), Color(0xFF5A3218)), center = Offset(c.x - 2.5f, c.y - 2.5f), radius = 9f),
            radius = 7.5f, center = c
        )
        drawCircle(color = Color(0x88FFFFFF), radius = 1.8f, center = Offset(c.x - 2.5f, c.y - 2.5f))
    }
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFD69A62), Color(0xFF5A3218)), center = Offset(48f, 46f), radius = 9f),
        radius = 6f, center = Offset(50f, 50f)
    )
}

private fun DrawScope.drawDuaHands() {
    groundShadow(50f, 93f, 34f, 4f)
    val skin = Brush.linearGradient(listOf(Color(0xFFF2CFA0), Color(0xFFB9783F)), Offset(50f, 34f), Offset(50f, 86f))
    for (sign in listOf(-1f, 1f)) {
        val cx = 50f + sign * 18f
        rotate(degrees = -sign * 14f, pivot = Offset(cx, 72f)) {
            // Palm.
            drawRoundRect(brush = skin, topLeft = Offset(cx - 12f, 56f), size = Size(24f, 30f), cornerRadius = CornerRadius(12f))
            // Fingers raised towards the sky.
            for (j in 0..3) {
                val x = cx - 9f + j * 6f
                drawRoundRect(brush = skin, topLeft = Offset(x - 2.5f, 34f), size = Size(5f, 26f), cornerRadius = CornerRadius(2.5f))
            }
            // Thumb on the inner side.
            val thumbX = if (sign > 0f) cx - 15f else cx + 9f
            drawRoundRect(brush = skin, topLeft = Offset(thumbX, 60f), size = Size(6f, 14f), cornerRadius = CornerRadius(3f))
        }
    }
}

private fun DrawScope.drawQibla() {
    groundShadow(50f, 93f, 34f, 4f)
    // Premium emerald bezel and cream face. No letters or cardinal labels.
    drawCircle(brush = Brush.linearGradient(listOf(Color(0xFF1E9E66), Color(0xFF063B25)), Offset(10f, 10f), Offset(90f, 90f)), radius = 46f, center = Offset(50f, 50f))
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE6F1EA)), center = Offset(46f, 42f), radius = 40f),
        radius = 40f, center = Offset(50f, 50f)
    )
    // Degree ticks.
    for (i in 0 until 36) {
        val a = i * 10f
        val inner = if (i % 9 == 0) 30f else 35f
        drawLine(Color(0x88063B25), polar(a, inner), polar(a, 40f), strokeWidth = if (i % 9 == 0) 2.5f else 1.2f)
    }
    // Kaaba marker on the Qibla bearing.
    val kaaba = polar(QIBLA_DEGREES, 30f)
    drawRoundRect(color = Color(0xFF1B1B1B), topLeft = Offset(kaaba.x - 4.5f, kaaba.y - 4.5f), size = Size(9f, 9f), cornerRadius = CornerRadius(1.5f))
    drawLine(Color(0xFFD4AF37), Offset(kaaba.x - 4.5f, kaaba.y - 2.5f), Offset(kaaba.x + 4.5f, kaaba.y - 2.5f), strokeWidth = 1.8f)
    // Needle pointing at the Kaaba, with its tail in the opposite direction.
    val needle = Path().apply {
        val tip = polar(QIBLA_DEGREES, 26f)
        val p1 = polar(QIBLA_DEGREES + 90f, 3.5f)
        val tail = polar(QIBLA_DEGREES + 180f, 14f)
        val p2 = polar(QIBLA_DEGREES - 90f, 3.5f)
        moveTo(tip.x, tip.y); lineTo(p1.x, p1.y); lineTo(tail.x, tail.y); lineTo(p2.x, p2.y); close()
    }
    drawPath(needle, Brush.linearGradient(listOf(Color(0xFFE35D5D), Color(0xFFA52222)), Offset(30f, 30f), Offset(70f, 70f)))
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFFE9A6), Color(0xFFB8860B)), center = Offset(48f, 48f), radius = 6f),
        radius = 4.5f, center = Offset(50f, 50f)
    )
}

private fun DrawScope.drawHeadphones() {
    groundShadow(50f, 92f, 32f, 4f)
    // Headband.
    val band = Path().apply {
        moveTo(20f, 58f)
        cubicTo(20f, 18f, 80f, 18f, 80f, 58f)
    }
    drawPath(
        band,
        Brush.linearGradient(listOf(Color(0xFF0B0B0B), Color(0xFF1E9E66)), Offset(20f, 18f), Offset(80f, 58f)),
        style = Stroke(width = 9f, cap = StrokeCap.Round)
    )
    // Ear cups: black with emerald rim.
    val cup = Brush.linearGradient(listOf(Color(0xFF2A2A2A), Color(0xFF000000)), Offset(12f, 52f), Offset(34f, 82f))
    drawRoundRect(brush = cup, topLeft = Offset(12f, 52f), size = Size(22f, 30f), cornerRadius = CornerRadius(9f))
    drawRoundRect(brush = cup, topLeft = Offset(66f, 52f), size = Size(22f, 30f), cornerRadius = CornerRadius(9f))
    drawRoundRect(color = Color(0xFF1E9E66), topLeft = Offset(12f, 52f), size = Size(22f, 30f), cornerRadius = CornerRadius(9f), style = Stroke(width = 2.5f))
    drawRoundRect(color = Color(0xFF1E9E66), topLeft = Offset(66f, 52f), size = Size(22f, 30f), cornerRadius = CornerRadius(9f), style = Stroke(width = 2.5f))
    // Subtle green audio waveform between the cups.
    val heights = listOf(8f, 16f, 22f, 12f, 18f)
    for (i in heights.indices) {
        val x = 38f + i * 6f
        val h = heights[i]
        drawLine(Color(0xFF2ED08A), Offset(x, 70f - h / 2f), Offset(x, 70f + h / 2f), strokeWidth = 3f, cap = StrokeCap.Round)
    }
}
