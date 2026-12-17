package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.step4_dates

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold14
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold20
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsMedium12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsRegular12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold14
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletAddonModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.ToiletRentalEvent
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.ToiletRentalUiState
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.ToiletRentalViewModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.CheckboxIndicator
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.DateFieldCard
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.ErrorText
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.FooterSummary
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.Pill
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.PlainCard
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.QuantityStepper
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalColors
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalPrimaryButton
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalStepScaffold
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.SectionLabel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.dayLabel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.toNaira
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.today
import com.exquisite.dripp.core.components.LoadingDialog
import com.exquisite.dripp.core.components.rememberSnackBar

/** Step 4 — Units, rental dates and optional add-ons. Continue requests the quote. */
@Composable
fun RentalDatesStepScreen(
    viewModel: ToiletRentalViewModel,
    goBack: () -> Unit,
    goToTier: () -> Unit,
    goToNext: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val form = state.form
    val (snackBar, snackBarHostState) = rememberSnackBar()
    var showErrors by remember { mutableStateOf(false) }
    val minDate = remember { today() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is ToiletRentalEvent.QuoteReady) goToNext()
        }
    }
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackBar.showError(it)
            viewModel.clearError()
        }
    }
    LoadingDialog(state.isLoading, message = "Getting your quote…")

    val level = state.selectedLevel
    val unitPrice = level?.amount ?: 0.0
    val days = form.rentalDays
    val dateError = when {
        !showErrors -> null
        form.startDate == null || form.endDate == null -> "Please select both start and end dates."
        days == null -> "End date cannot be earlier than start date."
        else -> null
    }

    RentalStepScaffold(
        title = "Dates and units",
        step = 4,
        onBack = goBack,
        snackbarHostState = snackBarHostState,
        footer = {
            val (label, value) = footerEstimate(state)
            FooterSummary(label = label, value = value)
            RentalPrimaryButton(text = "Get instant quote", enabled = !state.isLoading, onClick = {
                val error = viewModel.validateDates()
                if (error == null) viewModel.requestQuote()
                else {
                    showErrors = true
                    snackBar.showWarning(error)
                }
            })
        }
    ) {
        // Summary strip
        val shape = RoundedCornerShape(14.dp)
        Row(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(RentalColors.BrandTint)
                .border(1.dp, RentalColors.Brand.copy(alpha = 0.22f), shape)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(level?.name ?: "No tier selected", style = getPoppinsBold14(), color = RentalColors.TextPrimary)
                Text(state.locationLabel ?: "Select location", style = getPoppinsSemiBold12(), color = RentalColors.BrandHover)
            }
            Text(
                text = "Change",
                style = getPoppinsSemiBold12(),
                color = RentalColors.TextSecondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(RentalColors.Surface)
                    .border(1.dp, RentalColors.Border, RoundedCornerShape(999.dp))
                    .clickable(onClick = goToTier)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
        Spacer(Modifier.height(20.dp))

        // Units
        SectionLabel("Toilets")
        PlainCard {
            QuantityStepper(
                count = form.units,
                onMinus = { viewModel.changeUnits(-1) },
                onPlus = { viewModel.changeUnits(1) },
                minusEnabled = form.units > state.minUnits,
                center = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${form.units}", style = getPoppinsBold20(), color = RentalColors.TextPrimary)
                        Text(
                            "${(unitPrice * form.units).toNaira()} / day total",
                            style = getPoppinsMedium12(),
                            color = RentalColors.TextMuted
                        )
                    }
                }
            )
        }
        Row(Modifier.fillMaxWidth().padding(top = 7.dp)) {
            Text(
                "Minimum order: ${state.minUnits} ${if (state.minUnits == 1) "unit" else "units"}",
                style = getPoppinsRegular12(),
                color = RentalColors.TextMuted,
                modifier = Modifier.weight(1f)
            )
            Text("${unitPrice.toNaira()} per unit/day", style = getPoppinsRegular12(), color = RentalColors.TextMuted)
        }
        Spacer(Modifier.height(18.dp))

        // Dates
        SectionLabel(
            text = "Rental dates",
            required = true,
            trailing = days?.let { { Pill(dayLabel(it), RentalColors.SuccessBg, RentalColors.SuccessText) } }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DateFieldCard(
                label = "Start date",
                date = form.startDate,
                minDate = minDate,
                onDateSelected = viewModel::setStartDate,
                isError = showErrors && form.startDate == null,
                modifier = Modifier.weight(1f)
            )
            DateFieldCard(
                label = "End date",
                date = form.endDate,
                minDate = form.startDate ?: minDate,
                onDateSelected = viewModel::setEndDate,
                isError = showErrors && (form.endDate == null || days == null),
                modifier = Modifier.weight(1f)
            )
        }
        ErrorText(dateError)
        Spacer(Modifier.height(18.dp))

        // Add-ons
        val addons = state.activeAddons
        if (addons.isNotEmpty()) {
            SectionLabel("Need extra support?", optional = true)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                addons.forEach { addon ->
                    AddonCard(
                        addon = addon,
                        quantity = form.addons[addon.id] ?: 0,
                        onToggle = { viewModel.toggleAddon(addon.id) },
                        onQuantityChange = { delta -> viewModel.changeAddonQuantity(addon.id, delta) }
                    )
                }
            }
        }
    }
}

/** Pre-VAT estimate shown above the CTA; the real numbers come from the quote. */
private fun footerEstimate(state: ToiletRentalUiState): Pair<String, String> {
    val form = state.form
    val unitPrice = state.selectedLevel?.amount ?: 0.0
    val days = form.rentalDays ?: 1
    val logistics = if (form.withinLagos) state.selectedZone?.logisticsFee ?: 0.0 else 0.0
    val addons = state.activeAddons.sumOf { (it.price ?: 0.0) * (form.addons[it.id] ?: 0) }
    val total = unitPrice * form.units * days + logistics + addons
    val suffix = if (logistics > 0) " + logistics" else ""
    return "${form.units} units × ${days}d$suffix" to total.toNaira()
}

@Composable
private fun AddonCard(
    addon: ToiletAddonModel,
    quantity: Int,
    onToggle: () -> Unit,
    onQuantityChange: (Int) -> Unit
) {
    val checked = quantity > 0
    val shape = RoundedCornerShape(14.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (checked) RentalColors.BrandTint else RentalColors.Surface)
            .border(1.5.dp, if (checked) RentalColors.Brand else RentalColors.Border, shape)
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CheckboxIndicator(checked)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(addon.name, style = getPoppinsSemiBold14(), color = RentalColors.TextPrimary)
                if (!addon.description.isNullOrBlank()) {
                    Text(addon.description, style = getPoppinsRegular12(), color = RentalColors.TextSecondary)
                }
            }
            Spacer(Modifier.width(8.dp))
            Pill(
                text = addon.price?.let { it.toNaira() } ?: "Quote on request",
                background = if (checked) RentalColors.BrandSoft else RentalColors.Neutral,
                color = if (checked) RentalColors.BrandHover else RentalColors.TextMuted
            )
        }
        if (checked) {
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Quantity", style = getPoppinsMedium12(), color = RentalColors.TextSecondary, modifier = Modifier.weight(1f))
                QuantityStepper(
                    count = quantity,
                    onMinus = { onQuantityChange(-1) },
                    onPlus = { onQuantityChange(1) },
                    minusEnabled = true,
                    compact = true
                )
            }
        }
    }
}
