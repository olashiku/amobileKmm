package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.step1_service

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsRegular12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsRegular13
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold13
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold16
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.RentalServiceType
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.ToiletRentalViewModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.buy.PURCHASE_TOTAL_STEPS
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.Pill
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RENTAL_TOTAL_STEPS
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RadioIndicator
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalColors
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalPrimaryButton
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalStepScaffold
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.SelectableCard
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.StepHero
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.toNaira
import com.exquisite.dripp.core.components.rememberSnackBar

/** Step 1 — Rent or buy. */
@Composable
fun RentalServiceStepScreen(
    viewModel: ToiletRentalViewModel,
    goBack: () -> Unit,
    goToNext: () -> Unit,
    goToBuy: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val (snackBar, snackBarHostState) = rememberSnackBar()
    val fromPrice = state.levels.minOfOrNull { it.amount }
    val isBuy = state.form.serviceType == RentalServiceType.BUY

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackBar.showError(it)
            viewModel.clearError()
        }
    }

    RentalStepScaffold(
        title = "Mobile Toilet Service",
        step = 1,
        totalSteps = if (isBuy) PURCHASE_TOTAL_STEPS else RENTAL_TOTAL_STEPS,
        onBack = goBack,
        snackbarHostState = snackBarHostState,
        footer = {
            RentalPrimaryButton(text = "Continue", onClick = { if (isBuy) goToBuy() else goToNext() })
        }
    ) {
        StepHero(
            title = "What do you need today?",
            subtitle = "Select whether you want to rent or buy a portable toilet unit."
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ServiceOptionCard(
                icon = Icons.Default.DateRange,
                title = "Rent a toilet",
                description = "For events and work sites",
                tags = listOfNotNull(fromPrice?.let { "From ${it.toNaira()}/day" }, "Servicing included"),
                selected = state.form.serviceType == RentalServiceType.RENT,
                onClick = { viewModel.selectServiceType(RentalServiceType.RENT) }
            )
            ServiceOptionCard(
                icon = Icons.Default.ShoppingCart,
                title = "Buy a toilet",
                description = "Choose a new or refurbished unit",
                tags = listOf("Browse gallery", "Warranty included"),
                selected = isBuy,
                onClick = { viewModel.selectServiceType(RentalServiceType.BUY) }
            )
        }

        Spacer(Modifier.height(18.dp))
        TrustBanner()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ServiceOptionCard(
    icon: ImageVector,
    title: String,
    description: String,
    tags: List<String>,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    SelectableCard(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.6f)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (selected) RentalColors.BrandSoft else RentalColors.Neutral),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = if (selected) RentalColors.Brand else RentalColors.TextSecondary)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(text = title, style = getPoppinsSemiBold16(), color = RentalColors.TextPrimary)
                Text(text = description, style = getPoppinsRegular13(), color = RentalColors.TextSecondary)
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    tags.forEach { tag ->
                        Pill(
                            text = tag,
                            background = if (selected) RentalColors.Brand.copy(alpha = 0.1f) else RentalColors.Neutral,
                            color = if (selected) RentalColors.BrandHover else RentalColors.TextSecondary,
                            style = getPoppinsRegular12()
                        )
                    }
                }
            }
            if (enabled) RadioIndicator(selected)
        }
    }
}

@Composable
private fun TrustBanner() {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(RentalColors.Surface)
            .border(1.dp, RentalColors.Border, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(RentalColors.SuccessBg),
            contentAlignment = Alignment.Center
        ) {
            Text("✓", style = getPoppinsSemiBold16(), color = RentalColors.SuccessText)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text("Sanitized & inspected", style = getPoppinsSemiBold13(), color = RentalColors.TextPrimary)
            Text(
                "Before every dispatch, with prompt delivery and setup.",
                style = getPoppinsRegular12(),
                color = RentalColors.TextSecondary
            )
        }
    }
}
