package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.buy

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsRegular12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold13
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.ErrorText
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalColors

/** Small orange-tinted info strip used under the buy screens. */
@Composable
internal fun DisclaimerPill(text: String, icon: ImageVector = Icons.Default.Info, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(RentalColors.BrandTint)
            .border(1.dp, RentalColors.Brand.copy(alpha = 0.16f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = RentalColors.Brand, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = getPoppinsRegular12(), color = RentalColors.TextSecondary)
    }
}

/** "Name *" / "Message · optional" label above a form field, plus its error line. */
@Composable
internal fun PurchaseField(
    label: String,
    required: Boolean,
    error: String?,
    content: @Composable () -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        Row(Modifier.padding(bottom = 6.dp)) {
            Text(label, style = getPoppinsSemiBold13(), color = RentalColors.TextPrimary)
            if (required) Text(" *", style = getPoppinsSemiBold13(), color = RentalColors.Brand)
            else Text(" · optional", style = getPoppinsRegular12(), color = RentalColors.TextMuted)
        }
        content()
        ErrorText(error)
    }
}

/**
 * Illustrative pair of portable toilet cabins (ported from the design's inline SVG).
 * Drawn in a 310×188 design box and scaled to the available width.
 */
@Composable
internal fun ToiletCabinsIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(170.dp)) {
        val scale = minOf(size.width / 310f, size.height / 188f)
        val dx = (size.width - 310f * scale) / 2f
        val dy = (size.height - 188f * scale) / 2f
        fun x(v: Float) = dx + v * scale
        fun y(v: Float) = dy + v * scale
        listOf(0f, 130f).forEach { offset -> drawCabin(offset, scale, ::x, ::y) }
    }
}

private val Orange = Color(0xFFEA580C)
private val Slate700 = Color(0xFF334155)
private val Slate800 = Color(0xFF1E293B)
private val Slate600 = Color(0xFF475569)

private fun DrawScope.drawCabin(o: Float, s: Float, x: (Float) -> Float, y: (Float) -> Float) {
    fun rect(l: Float, t: Float, w: Float, h: Float, color: Color, r: Float = 0f) =
        drawRoundRect(color, Offset(x(l + o), y(t)), Size(w * s, h * s), CornerRadius(r * s))

    // Shadow
    drawOval(RentalColors.BorderStrong.copy(alpha = 0.8f), Offset(x(36f + o), y(166f)), Size(108f * s, 16f * s))
    // Skid base
    rect(44f, 160f, 92f, 12f, Slate700, 2.5f)
    rect(52f, 164f, 16f, 5f, Slate800, 1f)
    rect(112f, 164f, 16f, 5f, Slate800, 1f)
    // Body with domed top
    val body = Path().apply {
        moveTo(x(46f + o), y(32f))
        cubicTo(x(46f + o), y(18f), x(134f + o), y(18f), x(134f + o), y(32f))
        lineTo(x(134f + o), y(160f)); lineTo(x(46f + o), y(160f)); close()
    }
    drawPath(body, Color.White)
    drawPath(body, RentalColors.BorderStrong, style = Stroke(1.2f * s))
    // Side panel + vents
    rect(46f, 34f, 24f, 126f, RentalColors.Neutral)
    rect(51f, 42f, 14f, 9f, RentalColors.Border, 1.5f)
    listOf(64f, 94f, 124f).forEach { rect(50f, it, 16f, 22f, RentalColors.Border.copy(alpha = 0.6f), 2f) }
    // Door
    val door = Path().apply {
        moveTo(x(74f + o), y(38f))
        cubicTo(x(74f + o), y(31f), x(128f + o), y(31f), x(128f + o), y(38f))
        lineTo(x(128f + o), y(156f)); lineTo(x(74f + o), y(156f)); close()
    }
    drawPath(door, Color.White)
    drawPath(door, RentalColors.BorderStrong, style = Stroke(1.3f * s))
    rect(80f, 44f, 42f, 48f, RentalColors.AppBackground, 4f)
    rect(80f, 102f, 42f, 44f, RentalColors.AppBackground, 2f)
    // Hinges + latch
    listOf(48f, 94f, 138f).forEach { rect(72f, it, 4f, 7f, Slate600, 1f) }
    rect(118f, 90f, 7f, 14f, Slate800, 1.5f)
    rect(120f, 93f, 3f, 8f, Orange, 0.8f)
    // Orange roof trim
    val roof = Path().apply {
        moveTo(x(44f + o), y(33f))
        cubicTo(x(44f + o), y(15f), x(136f + o), y(15f), x(136f + o), y(33f))
        lineTo(x(131f + o), y(35f))
        cubicTo(x(128f + o), y(22f), x(52f + o), y(22f), x(49f + o), y(35f))
        close()
    }
    drawPath(roof, Orange)
    rect(44f, 149f, 11f, 11f, Orange, 2f)
    rect(65f, 152f, 7f, 8f, Orange, 1.5f)
}
