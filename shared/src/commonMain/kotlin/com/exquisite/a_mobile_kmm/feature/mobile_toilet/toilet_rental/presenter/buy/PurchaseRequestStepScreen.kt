package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.buy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold11
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold15
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalColors
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalPrimaryButton
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalStepScaffold
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.RentalTextField
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.StepHero
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components.TextLinkButton
import com.exquisite.dripp.core.components.LoadingDialog
import com.exquisite.dripp.core.components.rememberSnackBar

/** Buy step 4 — contact details, then send the purchase inquiry. */
@Composable
fun PurchaseRequestStepScreen(
    viewModel: ToiletPurchaseViewModel,
    goBack: () -> Unit,
    changeUnit: () -> Unit,
    goToSuccess: (title: String, message: String, buttonText: String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val (snackBar, snackBarHostState) = rememberSnackBar()
    val form = state.form
    val errors = if (state.showErrors) state.fieldErrors else ToiletPurchaseErrors()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ToiletPurchaseEvent.InquirySent -> {
                    val reference = event.reference?.let { " Reference #$it." }.orEmpty()
                    val body = event.message.ifBlank {
                        "Our sales team has been notified about your ${event.unit.title} request."
                    }
                    goToSuccess(
                        "Inquiry Sent! ✅",
                        "$body$reference We’ll contact you shortly to confirm stock, specs and pricing.",
                        "Done"
                    )
                }
            }
        }
    }
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackBar.showError(it)
            viewModel.clearError()
        }
    }
    LoadingDialog(state.isLoading, message = "Sending your inquiry…")

    RentalStepScaffold(
        title = "Request a purchase",
        step = 4,
        totalSteps = PURCHASE_TOTAL_STEPS,
        onBack = goBack,
        snackbarHostState = snackBarHostState,
        footer = {
            RentalPrimaryButton(
                text = "Send inquiry",
                enabled = !state.isLoading,
                onClick = viewModel::submitInquiry
            )
        }
    ) {
        StepHero(
            title = "Your details",
            subtitle = "Share where you need the unit and how our sales team can reach you."
        )

        SelectedUnitBanner(unit = form.unit, onChange = changeUnit)
        Spacer(Modifier.height(18.dp))

        PurchaseField(label = "Name", required = true, error = errors.name) {
            RentalTextField(
                value = form.name,
                onValueChange = viewModel::updateName,
                placeholder = "Enter your name",
                isError = errors.name != null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                )
            )
        }
        PurchaseField(label = "Phone number", required = true, error = errors.phone) {
            RentalTextField(
                value = form.phone,
                onValueChange = viewModel::updatePhone,
                placeholder = "Enter your phone number",
                isError = errors.phone != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next)
            )
        }
        PurchaseField(label = "Delivery area", required = true, error = errors.deliveryArea) {
            RentalTextField(
                value = form.deliveryArea,
                onValueChange = viewModel::updateDeliveryArea,
                placeholder = "Enter city or estate",
                isError = errors.deliveryArea != null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                )
            )
        }
        PurchaseField(label = "Message", required = false, error = null) {
            RentalTextField(
                value = form.message,
                onValueChange = viewModel::updateMessage,
                placeholder = "Add a note (e.g., quantity needed, preferred delivery timeline)",
                singleLine = false,
                minLines = 3,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )
        }

        DisclaimerPill(text = "We’ll contact you with price and availability.", icon = Icons.Default.Phone)
    }
}

@Composable
private fun SelectedUnitBanner(unit: PurchaseUnit, onChange: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(RentalColors.BrandTint)
            .border(1.5.dp, RentalColors.BrandBorder, shape)
            .padding(horizontal = 15.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("SELECTED UNIT", style = getPoppinsBold11(), color = RentalColors.BrandHover)
            Text(unit.title, style = getPoppinsBold15(), color = RentalColors.TextPrimary)
        }
        TextLinkButton(text = "Change", onClick = onChange)
    }
}
