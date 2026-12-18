package com.exquisite.a_mobile_kmm.feature.profile_and_settings.presenter.feedback

import com.exquisite.a_mobile_kmm.core.theme.BrandColors
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold20
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsMedium13
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsMedium14
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsRegular14
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold14
import com.exquisite.a_mobile_kmm.feature.profile_and_settings.domain.model.FeedbackCategory
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

private val Accent = BrandColors.Primary
private val AccentSoft = Color(0xFFFFF4E5)
private val TitleColor = Color(0xFF000000)
private val BodyColor = Color(0xFF444447)
private val MutedColor = Color(0xFF9CA3AF)
private val BorderColor = Color(0xFFE5E7EB)
private val ErrorColor = Color(0xFFEF4444)

private const val MAX_MESSAGE_LENGTH = 500

private val ratingLabels = mapOf(
    1 to "Very poor",
    2 to "Poor",
    3 to "Okay",
    4 to "Good",
    5 to "Excellent"
)

/**
 * Bottom sheet that collects a star rating, category and message and submits it
 * via [FeedbackViewModel.submitFeedback].
 *
 * Usage:
 * ```
 * var showFeedback by remember { mutableStateOf(false) }
 * if (showFeedback) {
 *     FeedbackBottomSheet(
 *         onDismiss = { showFeedback = false },
 *         onSubmitted = { message -> snackBar.showSuccess(message) }
 *     )
 * }
 * ```
 *
 * @param onDismiss called when the sheet is closed (swipe, scrim tap, or after a successful submit).
 * @param onSubmitted called with the server message after feedback is submitted successfully.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FeedbackBottomSheet(
    onDismiss: () -> Unit,
    onSubmitted: (message: String) -> Unit = {},
    viewModel: FeedbackViewModel = koinViewModel<FeedbackViewModel>()
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val state by viewModel.feedbackState.collectAsState()

    var rating by remember { mutableIntStateOf(0) }
    var category by remember { mutableStateOf(FeedbackCategory.GENERAL) }
    var message by remember { mutableStateOf("") }
    var showValidation by remember { mutableStateOf(false) }

    val isLoading = state is FeedbackState.Loading
    val errorMessage = (state as? FeedbackState.Error)?.message
    val isRatingValid = rating in 1..5
    val isMessageValid = message.isNotBlank()

    fun closeSheet(afterClose: () -> Unit = {}) {
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            viewModel.resetState()
            afterClose()
            onDismiss()
        }
    }

    LaunchedEffect(state) {
        val current = state
        if (current is FeedbackState.Success) {
            val serverMessage = current.data.message.ifBlank { "Thanks for your feedback!" }
            closeSheet { onSubmitted(serverMessage) }
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            viewModel.resetState()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = Color.White,
        contentColor = TitleColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Share your feedback",
                style = getPoppinsBold20(),
                color = TitleColor
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tell us how we're doing so we can keep improving.",
                style = getPoppinsRegular14(),
                color = BodyColor
            )

            // Rating
            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel("How would you rate your experience?")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                (1..5).forEach { star ->
                    IconButton(
                        onClick = { rating = star },
                        enabled = !isLoading,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (star <= rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = "Rate $star of 5",
                            tint = if (star <= rating) Accent else MutedColor,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }
            Text(
                text = when {
                    isRatingValid -> ratingLabels.getValue(rating)
                    showValidation -> "Please select a rating"
                    else -> "Tap a star to rate"
                },
                style = getPoppinsMedium13(),
                color = if (!isRatingValid && showValidation) ErrorColor else MutedColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Category
            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel("What is it about?")
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FeedbackCategory.entries.forEach { option ->
                    CategoryChip(
                        label = option.displayName,
                        selected = option == category,
                        enabled = !isLoading,
                        onClick = { category = option }
                    )
                }
            }

            // Message
            Spacer(modifier = Modifier.height(24.dp))
            SectionLabel("Your message")
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = message,
                onValueChange = { if (it.length <= MAX_MESSAGE_LENGTH) message = it },
                enabled = !isLoading,
                placeholder = {
                    Text(
                        text = "Tell us more about your experience…",
                        style = getPoppinsRegular14(),
                        color = MutedColor
                    )
                },
                textStyle = getPoppinsRegular14().copy(color = TitleColor),
                isError = showValidation && !isMessageValid,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Accent,
                    unfocusedBorderColor = BorderColor,
                    errorBorderColor = ErrorColor,
                    cursorColor = Accent,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (showValidation && !isMessageValid) "Please enter a message" else "",
                    style = getPoppinsMedium13(),
                    color = ErrorColor
                )
                Text(
                    text = "${message.length}/$MAX_MESSAGE_LENGTH",
                    style = getPoppinsMedium13(),
                    color = MutedColor
                )
            }

            // Server error
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage,
                    style = getPoppinsMedium14(),
                    color = ErrorColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFFF1F2))
                        .padding(12.dp)
                )
            }

            // Actions
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    showValidation = true
                    if (isRatingValid && isMessageValid) {
                        viewModel.submitFeedback(rating, category, message)
                    }
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Accent,
                    disabledContainerColor = Accent.copy(alpha = 0.6f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(text = "Submit Feedback", style = getPoppinsSemiBold14(), color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { closeSheet() },
                enabled = !isLoading,
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(1.5.dp, Color(0xFF2D2D2D), RoundedCornerShape(25.dp))
            ) {
                Text(text = "Cancel", style = getPoppinsSemiBold14(), color = Color(0xFF2D2D2D))
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text = text, style = getPoppinsSemiBold14(), color = TitleColor)
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Text(
        text = label,
        style = getPoppinsMedium13(),
        color = if (selected) Accent else BodyColor,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) AccentSoft else Color.White)
            .border(1.dp, if (selected) Accent else BorderColor, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    )
}
