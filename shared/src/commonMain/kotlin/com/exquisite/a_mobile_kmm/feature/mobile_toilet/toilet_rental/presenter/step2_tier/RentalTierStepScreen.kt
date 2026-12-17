package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.step2_tier

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold16
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold18
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsMedium11
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsMedium12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsRegular12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsRegular13
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold13
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletLevelModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.ToiletRentalViewModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.CheckChip
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.FeatureDetailItem
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.FooterSummary
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.Pill
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RadioIndicator
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalColors
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalDivider
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalPrimaryButton
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalStepScaffold
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.SelectableCard
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.StepHero
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.TextLinkButton
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.toNaira
import com.exquisite.dripp.core.components.rememberSnackBar

private const val CHIPS_ON_CARD = 4

private sealed interface TierSheet {
    data class Features(val level: ToiletLevelModel) : TierSheet
    data object Compare : TierSheet
}

/** Step 2 — Choose a comfort tier (toilet levels endpoint). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentalTierStepScreen(
    viewModel: ToiletRentalViewModel,
    goBack: () -> Unit,
    goToNext: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val (snackBar, snackBarHostState) = rememberSnackBar()
    var sheet by remember { mutableStateOf<TierSheet?>(null) }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackBar.showError(it)
            viewModel.clearError()
        }
    }

    val selected = state.selectedLevel

    RentalStepScaffold(
        title = "Choose a comfort tier",
        step = 2,
        onBack = goBack,
        snackbarHostState = snackBarHostState,
        footer = {
            if (selected != null) {
                FooterSummary(label = "Selected: ${selected.name}", value = "${selected.amount.toNaira()}/day")
            }
            RentalPrimaryButton(text = "Continue to Location", enabled = selected != null, onClick = goToNext)
        }
    ) {
        Pill(text = "Renting • Events & Work Sites")
        Spacer(Modifier.height(10.dp))
        StepHero(
            title = "Choose your toilet",
            subtitle = "Price per unit, per day",
            trailing = if (state.levels.size > 1) {
                { TextLinkButton("Compare all") { sheet = TierSheet.Compare } }
            } else null
        )

        when {
            state.levels.isEmpty() && state.isLoadingOptions -> {
                Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = RentalColors.Brand)
                }
            }
            state.levels.isEmpty() -> {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No toilet options available right now.", style = getPoppinsRegular13(), color = RentalColors.TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    TextLinkButton("Try again") { viewModel.loadRentalOptions() }
                }
            }
            else -> {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    state.levels.forEachIndexed { index, level ->
                        TierCard(
                            level = level,
                            previousLevelName = state.levels.getOrNull(index - 1)?.name,
                            isTopTier = index == state.levels.lastIndex && state.levels.size > 2,
                            selected = level.id == state.form.levelId,
                            onClick = { viewModel.selectLevel(level.id) },
                            onViewFeatures = {
                                viewModel.selectLevel(level.id)
                                sheet = TierSheet.Features(level)
                            }
                        )
                    }
                }
            }
        }
    }

    sheet?.let { current ->
        ModalBottomSheet(
            onDismissRequest = { sheet = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = RentalColors.Surface
        ) {
            when (current) {
                is TierSheet.Features -> TierFeaturesSheet(current.level) { sheet = null }
                TierSheet.Compare -> CompareTiersSheet(state.levels)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TierCard(
    level: ToiletLevelModel,
    previousLevelName: String?,
    isTopTier: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onViewFeatures: () -> Unit
) {
    val enabledFeatures = level.features.filter { it.isEnabled }.sortedBy { it.displayOrder }
    val badge = when {
        level.isPopular -> "Most Popular"
        isTopTier -> "Executive VIP"
        else -> null
    }

    Box {
        SelectableCard(selected = selected, onClick = onClick, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioIndicator(selected)
                        Spacer(Modifier.width(10.dp))
                        Text(level.name, style = getPoppinsBold16(), color = RentalColors.TextPrimary)
                    }
                    val use = level.tagline ?: level.description
                    if (!use.isNullOrBlank()) {
                        Text(
                            text = use,
                            style = getPoppinsRegular12(),
                            color = RentalColors.TextSecondary,
                            modifier = Modifier.padding(start = 31.dp, top = 3.dp)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = level.amount.toNaira(),
                        style = getPoppinsBold16(),
                        color = if (selected) RentalColors.BrandHover else RentalColors.TextPrimary
                    )
                    Text("per day", style = getPoppinsMedium11(), color = RentalColors.TextMuted)
                }
            }

            if (enabledFeatures.isNotEmpty()) {
                RentalDivider()
                Text(
                    text = (if (previousLevelName != null) "All $previousLevelName features, plus" else "Essential features").uppercase(),
                    style = getPoppinsBold12(),
                    color = RentalColors.TextMuted
                )
                Spacer(Modifier.height(7.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    enabledFeatures.take(CHIPS_ON_CARD).forEach { CheckChip(it.name, highlighted = selected) }
                }
            }

            RentalDivider(dashed = true)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${enabledFeatures.size} specs included",
                    style = getPoppinsMedium12(),
                    color = RentalColors.TextMuted,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "View more features ›",
                    style = getPoppinsSemiBold13(),
                    color = RentalColors.Brand,
                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable(onClick = onViewFeatures).padding(4.dp)
                )
            }
        }

        if (badge != null) {
            Text(
                text = badge,
                style = getPoppinsSemiBold12(),
                color = if (level.isPopular) RentalColors.Surface else RentalColors.VipGold,
                modifier = Modifier
                    .offset(x = 16.dp, y = (-10).dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (level.isPopular) RentalColors.Brand else RentalColors.VipDark)
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun TierFeaturesSheet(level: ToiletLevelModel, onDone: () -> Unit) {
    val sorted = level.features.sortedBy { it.displayOrder }
    val included = sorted.filter { it.isEnabled }
    val excluded = sorted.filterNot { it.isEnabled }

    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, bottom = 24.dp)
    ) {
        Text(level.name, style = getPoppinsBold18(), color = RentalColors.TextPrimary)
        val sub = level.description ?: level.tagline
        if (!sub.isNullOrBlank()) {
            Text(sub, style = getPoppinsRegular13(), color = RentalColors.TextSecondary, modifier = Modifier.padding(top = 3.dp))
        }
        Spacer(Modifier.height(6.dp))
        Pill("${level.amount.toNaira()} / day")

        SheetSectionTitle("All included features")
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            included.forEach { FeatureDetailItem(it.name) }
        }

        if (excluded.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Not included in ${level.name}: " + excluded.joinToString(", ") { it.name },
                style = getPoppinsRegular12(),
                color = RentalColors.TextSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(RentalColors.Neutral)
                    .padding(12.dp)
            )
        }
        Spacer(Modifier.height(18.dp))
        RentalPrimaryButton(text = "Selected: ${level.name}", onClick = onDone, showArrow = false)
    }
}

@Composable
private fun CompareTiersSheet(levels: List<ToiletLevelModel>) {
    // Union of all features across tiers, in display order.
    val features = levels.flatMap { it.features }
        .distinctBy { it.featureId }
        .sortedBy { it.displayOrder }
    val firstColWidth = 150.dp
    val colWidth = 84.dp

    Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, bottom = 24.dp)) {
        Text("Compare comfort tiers", style = getPoppinsBold18(), color = RentalColors.TextPrimary)
        Spacer(Modifier.height(12.dp))
        Column(Modifier.horizontalScroll(rememberScrollState()).verticalScroll(rememberScrollState())) {
            Row(Modifier.padding(vertical = 9.dp)) {
                Text("Feature", style = getPoppinsSemiBold12(), color = RentalColors.TextPrimary, modifier = Modifier.width(firstColWidth))
                levels.forEach {
                    Text(it.name, style = getPoppinsSemiBold12(), color = RentalColors.TextPrimary,
                        textAlign = TextAlign.Center, modifier = Modifier.width(colWidth))
                }
            }
            features.forEach { feature ->
                Box(Modifier.width(firstColWidth + colWidth * levels.size).height(1.dp).background(RentalColors.Border))
                Row(Modifier.padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(feature.name, style = getPoppinsMedium12(), color = RentalColors.TextPrimary, modifier = Modifier.width(firstColWidth))
                    levels.forEach { level ->
                        val has = level.features.any { it.featureId == feature.featureId && it.isEnabled }
                        Text(
                            text = if (has) "✓" else "—",
                            style = getPoppinsBold12(),
                            color = if (has) RentalColors.SuccessText else RentalColors.BorderStrong,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(colWidth)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetSectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        style = getPoppinsBold12(),
        color = RentalColors.TextMuted,
        modifier = Modifier.padding(top = 14.dp, bottom = 8.dp)
    )
}
