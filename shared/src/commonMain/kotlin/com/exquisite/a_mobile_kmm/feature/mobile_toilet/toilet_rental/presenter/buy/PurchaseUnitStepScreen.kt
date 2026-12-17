package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.buy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold13
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold16
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsRegular13
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold13
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.FooterSummary
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.Pill
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RadioIndicator
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalColors
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalDivider
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalPrimaryButton
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalStepScaffold
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.SelectableCard
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.StepHero
import com.exquisite.dripp.core.components.rememberSnackBar

/** Buy step 3 — pick the unit type sales should confirm. */
@Composable
fun PurchaseUnitStepScreen(
    viewModel: ToiletPurchaseViewModel,
    goBack: () -> Unit,
    goToNext: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val (_, snackBarHostState) = rememberSnackBar()
    val selected = state.form.unit

    RentalStepScaffold(
        title = "Buy a toilet",
        step = 3,
        totalSteps = PURCHASE_TOTAL_STEPS,
        onBack = goBack,
        snackbarHostState = snackBarHostState,
        footer = {
            FooterSummary(label = "Unit: ${selected.title}", value = "Price on request")
            RentalPrimaryButton(text = "Request availability", onClick = goToNext)
        }
    ) {
        StepHero(title = "Choose a unit", subtitle = "Select the unit type you’d like us to confirm for purchase.")

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            PurchaseUnit.entries.forEach { unit ->
                val isSelected = unit == selected
                SelectableCard(
                    selected = isSelected,
                    onClick = { viewModel.selectUnit(unit) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            unit.title,
                            style = getPoppinsBold16(),
                            color = RentalColors.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        RadioIndicator(isSelected)
                    }
                    Spacer(Modifier.height(10.dp))
                    Pill(
                        text = unit.pill,
                        background = if (isSelected) RentalColors.BrandSoft else RentalColors.Neutral,
                        color = if (isSelected) RentalColors.BrandHover else RentalColors.TextSecondary,
                        style = getPoppinsBold12()
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(unit.metaLine, style = getPoppinsRegular13(), color = RentalColors.TextSecondary)
                    Spacer(Modifier.height(12.dp))
                    RentalDivider()
                    Row(Modifier.fillMaxWidth().padding(top = 10.dp)) {
                        Text(
                            unit.footRowLabel,
                            style = getPoppinsSemiBold13(),
                            color = RentalColors.TextMuted,
                            modifier = Modifier.weight(1f)
                        )
                        Text(unit.footRowValue, style = getPoppinsBold13(), color = RentalColors.TextPrimary)
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))

        DisclaimerPill(
            text = "We’ll confirm price and availability before you decide.",
            icon = Icons.Default.CheckCircle
        )
    }
}
