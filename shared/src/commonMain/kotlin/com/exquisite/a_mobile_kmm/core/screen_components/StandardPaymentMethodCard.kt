package com.exquisite.a_mobile_kmm.core.screen_components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.exquisite.a_mobile_kmm.core.theme.BrandColors
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold14
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsRegular12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold14

/**
 * Read-only "Payment method" section shown on checkouts. Standard payment
 * (card, transfer, USSD through the payment page) is the only method, so there is
 * nothing to choose.
 */
@Composable
fun StandardPaymentMethodCard(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Payment Method",
            style = getPoppinsSemiBold14(),
            color = Color(0xFF252525)
        )
        Spacer(Modifier.height(12.dp))
        val shape = RoundedCornerShape(14.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(BrandColors.PrimaryTint)
                .border(1.5.dp, BrandColors.PrimaryBorder, shape)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(BrandColors.PrimarySoft),
                contentAlignment = Alignment.Center
            ) {
                Text("₦", style = getPoppinsBold14(), color = BrandColors.Primary)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Card · Bank Transfer · USSD", style = getPoppinsSemiBold14(), color = Color(0xFF0F172A))
                Text("Instant confirmation", style = getPoppinsRegular12(), color = Color(0xFF475569))
            }
        }
    }
}
