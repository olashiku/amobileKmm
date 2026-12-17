package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.step5_quote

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold16
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold20
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsMedium11
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsRegular12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsRegular13
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold13
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold14
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.model.ToiletQuoteModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.ToiletRentalViewModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.CostRow
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.NoticeBanner
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.PlainCard
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalColors
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalDivider
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalPrimaryButton
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalStepScaffold
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.TextLinkButton
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.dayLabel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.toNaira
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.toNiceDateOrSelf
import com.exquisite.dripp.core.components.rememberSnackBar
import kotlinx.coroutines.delay

/** Step 5 — Your rental quote (rendered from the get_toilet_quote response). */
@Composable
fun RentalQuoteStepScreen(
    viewModel: ToiletRentalViewModel,
    goBack: () -> Unit,
    editDates: () -> Unit,
    editLocation: () -> Unit,
    goToContactUs: () -> Unit,
    goToNext: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val (snackBar, snackBarHostState) = rememberSnackBar()
    val quote = state.quote

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackBar.showError(it)
            viewModel.clearError()
        }
    }

    RentalStepScaffold(
        title = "Your rental quote",
        step = 5,
        onBack = goBack,
        snackbarHostState = snackBarHostState,
        footer = {
            when {
                quote == null -> RentalPrimaryButton(text = "Get a new quote", onClick = editDates)
                quote.expired -> RentalPrimaryButton(text = "Quote expired — refresh", onClick = editDates)
                quote.requiresContact -> RentalPrimaryButton(text = "Contact our team", onClick = goToContactUs)
                else -> {
                    RentalPrimaryButton(text = "Continue to checkout", onClick = goToNext)
                    Text(
                        text = "Quote includes pre-delivery sanitization & unit setup",
                        style = getPoppinsRegular12(),
                        color = RentalColors.TextMuted,
                        modifier = Modifier.fillMaxWidth().padding(top = 9.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    ) {
        if (quote == null) {
            NoticeBanner(title = "No quote yet", message = "Go back to Dates & Units and tap \"Get instant quote\".")
        } else {
            QuoteBody(quote, editDates, editLocation)
        }
    }
}

@Composable
private fun QuoteBody(quote: ToiletQuoteModel, editDates: () -> Unit, editLocation: () -> Unit) {
    Column {
        TicketSummary(quote, editDates = editDates, editLocation = editLocation)
        Spacer(Modifier.height(16.dp))
        PriceBreakdown(quote)

        if (quote.requiresContact || !quote.note.isNullOrBlank()) {
            Spacer(Modifier.height(16.dp))
            NoticeBanner(
                title = if (quote.requiresContact) "Our team will confirm this booking" else "Note",
                message = quote.note ?: "This destination needs a quick confirmation from our team before payment."
            )
        }
        quote.expiresAt?.takeIf { it.isNotBlank() }?.let {
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (quote.expired) "This quote has expired." else "Quote valid until ${it.toNiceDateOrSelf()}",
                style = getPoppinsRegular12(),
                color = if (quote.expired) RentalColors.Error else RentalColors.TextMuted,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun TicketSummary(quote: ToiletQuoteModel, editDates: () -> Unit, editLocation: () -> Unit) {
    val start = quote.eventStartDate.toNiceDateOrSelf()
    val end = quote.eventEndDate.toNiceDateOrSelf()
    val dates = if (start == end) start else "$start – $end"
    val location = quote.lagos?.let { listOf(it.zone, it.area).filter(String::isNotBlank).joinToString(" · ") }
        ?: quote.outsideLagos?.destination.orEmpty()

    val shape = RoundedCornerShape(14.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(RentalColors.Surface)
            .border(1.dp, RentalColors.Border, shape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        TicketRow(Icons.Default.DateRange, dates, " · ${dayLabel(quote.eventDays)}", onEdit = editDates)
        TicketRow(Icons.Default.LocationOn, location, if (quote.address.isNotBlank()) " · ${quote.address}" else "", onEdit = editLocation)
    }
}

@Composable
private fun TicketRow(icon: ImageVector, strong: String, rest: String, onEdit: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = RentalColors.Brand, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = androidx.compose.ui.text.buildAnnotatedString {
                pushStyle(getPoppinsSemiBold13().toSpanStyle().copy(color = RentalColors.TextPrimary))
                append(strong)
                pop()
                append(rest)
            },
            style = getPoppinsRegular13(),
            color = RentalColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        TextLinkButton("Edit", onEdit)
    }
}

@Composable
private fun PriceBreakdown(quote: ToiletQuoteModel) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(1600)
            copied = false
        }
    }

    PlainCard {
        Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Price breakdown", style = getPoppinsSemiBold14(), color = RentalColors.TextPrimary, modifier = Modifier.weight(1f))
            Text(
                text = if (copied) "✓ Copied" else "Copy quote",
                style = getPoppinsSemiBold12(),
                color = RentalColors.TextSecondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(RentalColors.AppBackground)
                    .border(1.dp, RentalColors.Border, RoundedCornerShape(999.dp))
                    .clickable {
                        clipboard.setText(AnnotatedString(quote.toShareText()))
                        copied = true
                    }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CostRow(
                label = "${quote.units} × ${quote.levelName} · ${dayLabel(quote.eventDays)}",
                sub = "${quote.unitPrice.toNaira()} per unit/day",
                value = quote.toiletsTotal.toNaira()
            )

            quote.lagos?.let { lagos ->
                CostRow(label = "${lagos.zone} logistics", value = (lagos.logisticsFee ?: 0.0).toNaira())
            }
            quote.outsideLagos?.let { o ->
                o.logisticsFee?.let { CostRow(label = "${o.destination} logistics", value = it.toNaira()) }
                o.emptyingFee?.let { CostRow(label = "Waste emptying", value = it.toNaira()) }
                o.lodgingFee?.let { CostRow(label = "Crew accommodation", value = it.toNaira()) }
                o.wagesFee?.let { CostRow(label = "Crew wages", value = it.toNaira()) }
            }

            quote.addons.forEach { addon ->
                val qty = addon.quantity?.takeIf { it > 1 }?.let { " × $it" }.orEmpty()
                CostRow(
                    label = (addon.name ?: "Add-on") + qty,
                    value = addon.total?.toNaira() ?: "Quote on request",
                    valueColor = if (addon.total == null) RentalColors.TextMuted else RentalColors.TextPrimary
                )
            }
        }

        RentalDivider(dashed = true)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CostRow(label = "Subtotal", value = quote.subtotal.toNaira(), labelColor = RentalColors.TextPrimary)
            CostRow(label = "VAT · ${quote.vatRate.asPercent()}", value = quote.vat.toNaira())
        }

        Spacer(Modifier.height(12.dp))
        val shape = RoundedCornerShape(13.dp)
        Row(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(RentalColors.BrandTint)
                .border(1.5.dp, RentalColors.BrandBorder, shape)
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Total", style = getPoppinsBold16(), color = RentalColors.TextPrimary)
                if (quote.addons.any { it.total == null }) {
                    Text("Excludes add-on quotes", style = getPoppinsMedium11(), color = RentalColors.TextSecondary)
                }
            }
            Text(quote.total.toNaira(), style = getPoppinsBold20(), color = RentalColors.Brand)
        }
    }
}

/** vatRate may arrive as 0.075 or 7.5 — show "7.5%" either way. */
internal fun Double.asPercent(): String {
    val pct = if (this <= 1.0) this * 100 else this
    val rounded = kotlin.math.round(pct * 100) / 100
    val text = if (rounded % 1.0 == 0.0) rounded.toLong().toString() else rounded.toString()
    return "$text%"
}

private fun ToiletQuoteModel.toShareText(): String = buildString {
    appendLine("Mobile Toilet Rental Quote #$quoteId")
    appendLine("• $units × $levelName (${dayLabel(eventDays)}): ${toiletsTotal.toNaira()}")
    if (deliveryTotal > 0) appendLine("• Logistics: ${deliveryTotal.toNaira()}")
    if (addonsTotal > 0) appendLine("• Add-ons: ${addonsTotal.toNaira()}")
    appendLine("• Subtotal: ${subtotal.toNaira()}")
    appendLine("• VAT (${vatRate.asPercent()}): ${vat.toNaira()}")
    append("• Total: ${total.toNaira()}")
}
