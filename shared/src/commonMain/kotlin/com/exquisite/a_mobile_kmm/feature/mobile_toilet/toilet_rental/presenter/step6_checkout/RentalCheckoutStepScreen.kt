package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.step6_checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold14
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold20
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsMedium12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsRegular12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold13
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold14
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.ToiletRentalEvent
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.ToiletRentalViewModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.CheckboxIndicator
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.Pill
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RadioIndicator
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalColors
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalPrimaryButton
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalStepScaffold
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.SectionLabel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.SelectableCard
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.StepHero
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.toNaira
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.step5_quote.asPercent
import com.exquisite.dripp.core.components.LoadingDialog
import com.exquisite.dripp.core.components.rememberSnackBar

private const val TRANSACTION_ID_KEY = "transaction_id"

/**
 * Step 6 — Gate-fee policy + payment.
 * init_toilet_rental_payment → WebView (sets "transaction_id" on this entry) → complete_toilet_rental_payment.
 */
@Composable
fun RentalCheckoutStepScreen(
    viewModel: ToiletRentalViewModel,
    savedStateHandle: SavedStateHandle,
    goBack: () -> Unit,
    goToWebView: (String) -> Unit,
    goToSuccess: (title: String, message: String, buttonText: String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val (snackBar, snackBarHostState) = rememberSnackBar()
    val quote = state.quote
    val accepted = state.form.gatePolicyAccepted

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ToiletRentalEvent.OpenPaymentLink -> goToWebView(event.url)
                is ToiletRentalEvent.PaymentCompleted -> {
                    val reference = event.reference?.let { " Your booking reference is #$it." }.orEmpty()
                    goToSuccess(
                        "Booking Confirmed! ✅",
                        event.message.ifBlank { "Thank you for your booking. A confirmation email has been sent to your mailbox." } +
                            reference + " We'll confirm any estate gate fees 24 hrs before delivery.",
                        "Done"
                    )
                }
                ToiletRentalEvent.QuoteReady -> Unit
            }
        }
    }
    // Result from the payment WebView.
    LaunchedEffect(Unit) {
        savedStateHandle.getStateFlow<String?>(TRANSACTION_ID_KEY, null).collect { transactionId ->
            if (transactionId != null) {
                savedStateHandle[TRANSACTION_ID_KEY] = null
                viewModel.completePayment(transactionId)
            }
        }
    }
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackBar.showError(it)
            viewModel.clearError()
        }
    }
    LoadingDialog(state.isLoading)

    val totalText = quote?.total?.toNaira().orEmpty()

    RentalStepScaffold(
        title = "Checkout",
        step = 6,
        onBack = goBack,
        snackbarHostState = snackBarHostState,
        footer = {
            if (!accepted) {
                Text(
                    text = "Accept the gate fee policy to continue",
                    style = getPoppinsMedium12(),
                    color = RentalColors.TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
            }
            RentalPrimaryButton(
                text = "Confirm and pay $totalText",
                enabled = accepted && quote != null && !quote.expired && !state.isLoading,
                showArrow = false,
                onClick = viewModel::initPayment
            )
        }
    ) {
        StepHero(
            title = "Confirm and pay",
            subtitle = "Review the gate fee policy and choose your payment method."
        )

        GateFeePolicyCard(accepted = accepted, onToggle = { viewModel.setGatePolicyAccepted(!accepted) })
        Spacer(Modifier.height(20.dp))

        SectionLabel("Payment method")
        SelectableCard(selected = true, onClick = {}, cornerRadius = 14, contentPadding = 14, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(RentalColors.BrandSoft),
                    contentAlignment = Alignment.Center
                ) { Text("₦", style = getPoppinsBold14(), color = RentalColors.Brand) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Card · Transfer · USSD", style = getPoppinsSemiBold14(), color = RentalColors.TextPrimary)
                    Text("Instant confirmation", style = getPoppinsRegular12(), color = RentalColors.TextSecondary)
                }
                RadioIndicator(true)
            }
        }
        Spacer(Modifier.height(18.dp))

        // Total
        val shape = RoundedCornerShape(14.dp)
        Row(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(RentalColors.Surface)
                .border(1.5.dp, RentalColors.Border, shape)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Total", style = getPoppinsBold14(), color = RentalColors.TextPrimary)
                Text(
                    text = quote?.let { "Includes ${it.vatRate.asPercent()} VAT" } ?: "Includes VAT",
                    style = getPoppinsRegular12(),
                    color = RentalColors.TextMuted
                )
            }
            Text(totalText, style = getPoppinsBold20(), color = RentalColors.Brand)
        }
    }
}

@Composable
private fun GateFeePolicyCard(accepted: Boolean, onToggle: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    val accent = if (accepted) RentalColors.SuccessText else RentalColors.Brand
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (accepted) RentalColors.SuccessBg else RentalColors.BrandTint)
            .border(1.5.dp, if (accepted) RentalColors.SuccessBorder else RentalColors.BrandBorder, shape)
            .padding(horizontal = 16.dp, vertical = 15.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Info, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Estate gate fees", style = getPoppinsSemiBold14(), color = RentalColors.TextPrimary, modifier = Modifier.weight(1f))
            Pill(
                text = if (accepted) "Accepted ✓" else "Required",
                background = if (accepted) RentalColors.SuccessBg else RentalColors.BrandSoft,
                color = if (accepted) RentalColors.SuccessText else RentalColors.BrandHover
            )
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            PolicyPoint("Gated estate, market or car park?", " Entry fees are paid by you.", accent)
            PolicyPoint("Advance confirmation:", " We'll confirm the exact amount a day before delivery.", accent)
            PolicyPoint("Avoid delays:", " Pay on time — orders returned for unpaid fees are non-refundable.", accent)
        }
        Spacer(Modifier.height(12.dp))
        val rowShape = RoundedCornerShape(12.dp)
        Row(
            Modifier
                .fillMaxWidth()
                .clip(rowShape)
                .background(RentalColors.Surface)
                .border(1.5.dp, if (accepted) RentalColors.SuccessBorder else RentalColors.Brand.copy(alpha = 0.25f), rowShape)
                .clickable(onClick = onToggle)
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CheckboxIndicator(accepted, checkedColor = RentalColors.SuccessText)
            Spacer(Modifier.width(10.dp))
            Text("I accept the gate fee policy", style = getPoppinsSemiBold13(), color = RentalColors.TextPrimary)
        }
    }
}

@Composable
private fun PolicyPoint(strong: String, rest: String, bulletColor: androidx.compose.ui.graphics.Color) {
    Row {
        Text("•", style = getPoppinsBold14(), color = bulletColor, modifier = Modifier.width(14.dp))
        Text(
            text = buildAnnotatedString {
                pushStyle(getPoppinsSemiBold13().toSpanStyle().copy(color = RentalColors.TextPrimary))
                append(strong)
                pop()
                append(rest)
            },
            style = getPoppinsRegular12(),
            color = RentalColors.TextSecondary
        )
    }
}
