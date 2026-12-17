package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.step3_location

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold14
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold18
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsRegular12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold13
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold14
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.RentalLocationScope
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.ToiletRentalUiState
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.ToiletRentalViewModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.CostRow
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.ErrorText
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.FooterSummary
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.NoticeBanner
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.Pill
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.PlainCard
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RadioIndicator
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalColors
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalDivider
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalDropdown
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalPrimaryButton
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalStepScaffold
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalTextField
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.SectionLabel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.SelectableCard
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.StepHero
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.toNaira
import com.exquisite.dripp.core.components.rememberSnackBar

/** Step 3 — Where is the service? (zones / outside-Lagos destinations endpoints). */
@Composable
fun RentalLocationStepScreen(
    viewModel: ToiletRentalViewModel,
    goBack: () -> Unit,
    goToNext: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val form = state.form
    val (snackBar, snackBarHostState) = rememberSnackBar()
    var showErrors by remember { mutableStateOf(false) }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackBar.showError(it)
            viewModel.clearError()
        }
    }

    val zoneMissing = showErrors && form.withinLagos && form.zoneId == null
    val areaMissing = showErrors && form.withinLagos && state.selectedZone?.areas?.isNotEmpty() == true && form.area.isNullOrBlank()
    val destinationMissing = showErrors && !form.withinLagos && form.destinationId == null
    val addressMissing = showErrors && form.address.isBlank()
    val nameMissing = showErrors && form.recipientName.isBlank()
    val phoneInvalid = showErrors && form.recipientPhone.length < 10

    RentalStepScaffold(
        title = "Location & Service Cost",
        step = 3,
        onBack = goBack,
        snackbarHostState = snackBarHostState,
        footer = {
            val (label, value) = footerSummary(state)
            FooterSummary(label = label, value = value)
            RentalPrimaryButton(text = "Continue to Dates & Units", onClick = {
                val error = viewModel.validateLocation()
                if (error == null) goToNext()
                else {
                    showErrors = true
                    snackBar.showWarning(error)
                }
            })
        }
    ) {
        StepHero(
            title = "Where is the service?",
            subtitle = "Choose within or outside Lagos to calculate logistics & accommodation costs."
        )

        // Scope
        SectionLabel("Delivery location", required = true)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ScopeCard(
                icon = Icons.Default.LocationOn,
                title = "Within Lagos",
                subtitle = "Select from available Lagos zones",
                selected = form.scope == RentalLocationScope.WITHIN_LAGOS,
                onClick = { viewModel.selectScope(RentalLocationScope.WITHIN_LAGOS) },
                modifier = Modifier.weight(1f)
            )
            ScopeCard(
                icon = Icons.Default.Place,
                title = "Outside Lagos",
                subtitle = "Interstate haulage & crew stay",
                selected = form.scope == RentalLocationScope.OUTSIDE_LAGOS,
                onClick = { viewModel.selectScope(RentalLocationScope.OUTSIDE_LAGOS) },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(18.dp))

        // Zone / destination
        if (form.withinLagos) {
            SectionLabel("Select available Lagos zone", required = true)
            RentalDropdown(
                items = state.zones,
                selected = state.selectedZone,
                itemLabel = { zone ->
                    val areas = zone.areas.take(4).joinToString(" · ") { it.name }
                    if (areas.isBlank()) zone.name else "${zone.name} · $areas"
                },
                placeholder = if (state.zones.isEmpty()) "Loading zones…" else "Select a Lagos zone",
                onSelect = { viewModel.selectZone(it.id) },
                isError = zoneMissing
            )
            ErrorText(if (zoneMissing) "Please select a delivery zone." else null)

            val areas = state.selectedZone?.areas.orEmpty()
            if (areas.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                SectionLabel("Select your area", required = true)
                RentalDropdown(
                    items = areas,
                    selected = areas.firstOrNull { it.name == form.area },
                    itemLabel = { it.name },
                    placeholder = "Select area",
                    onSelect = { viewModel.selectArea(it.name) },
                    isError = areaMissing
                )
                ErrorText(if (areaMissing) "Please select your area." else null)
            }
        } else {
            SectionLabel("Select destination state", required = true)
            RentalDropdown(
                items = state.outsideLagosDestinations,
                selected = state.selectedDestination,
                itemLabel = { it.destination },
                placeholder = if (state.outsideLagosDestinations.isEmpty()) "Loading destinations…" else "Select destination state",
                onSelect = { viewModel.selectDestination(it.destinationId) },
                isError = destinationMissing
            )
            ErrorText(if (destinationMissing) "Please select a destination state." else null)
        }
        Spacer(Modifier.height(18.dp))

        // Cost breakdown
        SectionLabel("Logistics & service cost breakdown")
        CostBreakdownCard(state)
        Spacer(Modifier.height(18.dp))

        // Address
        SectionLabel("Service address", required = true)
        RentalTextField(
            value = form.address,
            onValueChange = viewModel::updateAddress,
            placeholder = "Enter street number, street name, estate or venue name...",
            singleLine = false,
            minLines = 3,
            isError = addressMissing
        )
        ErrorText(if (addressMissing) "Please enter the exact service address." else null)
        Spacer(Modifier.height(12.dp))
        SectionLabel("Nearest landmark / gate instructions", optional = true)
        RentalTextField(
            value = form.landmark,
            onValueChange = viewModel::updateLandmark,
            placeholder = "e.g., Opposite Zenith Bank, call Mr. Tunde on arrival"
        )
        Spacer(Modifier.height(18.dp))

        // On-site contact (required by the quote endpoint)
        SectionLabel("On-site contact", required = true)
        RentalTextField(
            value = form.recipientName,
            onValueChange = viewModel::updateRecipientName,
            placeholder = "Contact person's full name",
            isError = nameMissing
        )
        ErrorText(if (nameMissing) "Please enter the contact name." else null)
        Spacer(Modifier.height(10.dp))
        RentalTextField(
            value = form.recipientPhone,
            onValueChange = viewModel::updateRecipientPhone,
            placeholder = "Phone number, e.g. 08030000000",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            isError = phoneInvalid
        )
        ErrorText(if (phoneInvalid) "Please enter a valid phone number." else null)
    }
}

private fun footerSummary(state: ToiletRentalUiState): Pair<String, String> {
    val tier = state.selectedLevel?.name.orEmpty()
    return if (state.form.withinLagos) {
        val zone = state.selectedZone ?: return "Tier: $tier" to "Select zone"
        "Logistics (${zone.name})" to (zone.logisticsFee?.toNaira() ?: "In quote")
    } else {
        val dest = state.selectedDestination ?: return "Tier: $tier" to "Select state"
        "Logistics (${dest.destination})" to "In quote"
    }
}

@Composable
private fun ScopeCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SelectableCard(selected = selected, onClick = onClick, modifier = modifier, cornerRadius = 14, contentPadding = 13) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(32.dp).clip(RoundedCornerShape(9.dp))
                    .background(if (selected) RentalColors.BrandSoft else RentalColors.Neutral),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = if (selected) RentalColors.Brand else RentalColors.TextSecondary,
                    modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.weight(1f))
            RadioIndicator(selected)
        }
        Spacer(Modifier.height(6.dp))
        Text(title, style = getPoppinsBold14(), color = RentalColors.TextPrimary)
        Text(subtitle, style = getPoppinsRegular12(), color = RentalColors.TextSecondary)
    }
}

@Composable
private fun CostBreakdownCard(state: ToiletRentalUiState) {
    val form = state.form
    PlainCard {
        val zone = state.selectedZone
        val destination = state.selectedDestination
        val hasSelection = if (form.withinLagos) zone != null else destination != null

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (hasSelection) "Location & service fees" else "Estimated costs",
                style = getPoppinsSemiBold14(),
                color = RentalColors.TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Pill(
                text = when {
                    !hasSelection -> "Awaiting selection"
                    form.withinLagos -> "Within Lagos"
                    else -> "Outside Lagos"
                },
                background = RentalColors.Neutral,
                color = RentalColors.TextSecondary
            )
        }
        Spacer(Modifier.height(12.dp))

        when {
            !hasSelection -> EmptySelectionBox(
                "No location selected yet",
                "Select ${if (form.withinLagos) "a Lagos zone" else "a destination state"} above to view logistics and service costs."
            )

            form.withinLagos && zone != null -> {
                CostRow(
                    label = "${zone.name} logistics",
                    sub = "Delivery, setup & pick-up",
                    value = zone.logisticsFee?.toNaira() ?: "Calculated in quote"
                )
                Spacer(Modifier.height(10.dp))
                CostRow(label = "Minimum order", value = "${zone.minUnits.coerceAtLeast(1)} units")
                Spacer(Modifier.height(10.dp))
                InlineInfo("Crew accommodation: none needed (same-day Lagos dispatch)")
                RentalDivider()
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Logistics subtotal", style = getPoppinsBold14(), color = RentalColors.TextPrimary, modifier = Modifier.weight(1f))
                    Text(zone.logisticsFee?.toNaira() ?: "—", style = getPoppinsBold18(), color = RentalColors.BrandHover)
                }
            }

            destination != null -> {
                CostRow(
                    label = "${destination.destination} logistics",
                    sub = "Haulage, emptying, crew lodging & wages",
                    value = "Calculated in quote",
                    valueStyle = getPoppinsSemiBold12(),
                    valueColor = RentalColors.TextMuted
                )
                destination.minUnits?.takeIf { it > 0 }?.let {
                    Spacer(Modifier.height(10.dp))
                    CostRow(label = "Minimum order", value = "$it units")
                }
                if (destination.requiresContact || !destination.note.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    NoticeBanner(
                        title = if (destination.requiresContact) "Our team will contact you" else null,
                        message = destination.note
                            ?: "Pricing for this destination is confirmed by our team before delivery."
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptySelectionBox(title: String, message: String) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(RentalColors.AppBackground)
            .border(1.5.dp, RentalColors.BorderStrong, shape)
            .padding(horizontal = 14.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.LocationOn, contentDescription = null, tint = RentalColors.TextMuted)
        Spacer(Modifier.height(8.dp))
        Text(title, style = getPoppinsSemiBold13(), color = RentalColors.TextPrimary)
        Text(message, style = getPoppinsRegular12(), color = RentalColors.TextMuted,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun InlineInfo(text: String) {
    Text(
        text = "ⓘ  $text",
        style = getPoppinsRegular12(),
        color = RentalColors.TextMuted,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(RentalColors.AppBackground)
            .border(1.dp, RentalColors.BorderStrong, RoundedCornerShape(10.dp))
            .padding(horizontal = 11.dp, vertical = 9.dp)
    )
}
