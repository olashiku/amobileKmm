package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.buy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold11
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold13
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsRegular12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold13
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.FooterSummary
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RadioIndicator
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalColors
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalPrimaryButton
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalStepScaffold
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.SectionLabel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.SelectableCard
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.StepHero
import com.exquisite.dripp.core.components.rememberSnackBar

/** Buy step 2 — browse the available toilets. */
@Composable
fun PurchaseGalleryStepScreen(
    viewModel: ToiletPurchaseViewModel,
    goBack: () -> Unit,
    goToNext: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val (_, snackBarHostState) = rememberSnackBar()
    val unit = state.form.unit

    RentalStepScaffold(
        title = "Toilet gallery",
        step = 2,
        totalSteps = PURCHASE_TOTAL_STEPS,
        onBack = goBack,
        snackbarHostState = snackBarHostState,
        footer = {
            FooterSummary(label = "Model: ${unit.title}", value = unit.warrantyShort)
            RentalPrimaryButton(text = "Continue to buy", onClick = goToNext)
        }
    ) {
        StepHero(title = "See the available toilets", subtitle = "Browse before you buy")

        GalleryStage(unit)
        Spacer(Modifier.height(18.dp))

        SectionLabel("Available models")
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PurchaseUnit.entries.forEach { option ->
                SelectableCard(
                    selected = option == unit,
                    onClick = { viewModel.selectUnit(option) },
                    cornerRadius = 14,
                    contentPadding = 12,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            option.shortName,
                            style = getPoppinsBold13(),
                            color = RentalColors.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(6.dp))
                        RadioIndicator(option == unit)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(option.subtitle, style = getPoppinsRegular12(), color = RentalColors.TextSecondary)
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        val shape = RoundedCornerShape(14.dp)
        Column(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(RentalColors.Surface)
                .border(1.dp, RentalColors.Border, shape)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(unit.specTitle, style = getPoppinsSemiBold13(), color = RentalColors.TextPrimary)
            Spacer(Modifier.height(4.dp))
            Text(unit.specBody, style = getPoppinsRegular12(), color = RentalColors.TextSecondary)
        }
        Spacer(Modifier.height(14.dp))

        DisclaimerPill("Illustrative image. Actual units may vary.")
    }
}

@Composable
private fun GalleryStage(unit: PurchaseUnit) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(RentalColors.Neutral, RentalColors.Border)))
            .border(1.5.dp, RentalColors.Border, shape)
            .padding(start = 12.dp, end = 12.dp, top = 26.dp, bottom = 10.dp)
    ) {
        ToiletCabinsIllustration()
        Row(
            Modifier
                .align(Alignment.TopStart)
                .padding(top = 0.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(RentalColors.TextPrimary.copy(alpha = 0.84f))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val dot = if (unit == PurchaseUnit.REFURBISHED) Color(0xFF4ADE80) else Color(0xFFFB923C)
            Box(Modifier.size(7.dp).clip(CircleShape).background(dot))
            Spacer(Modifier.width(5.dp))
            Text(unit.galleryBadge, style = getPoppinsBold11(), color = Color.White)
        }
    }
}
