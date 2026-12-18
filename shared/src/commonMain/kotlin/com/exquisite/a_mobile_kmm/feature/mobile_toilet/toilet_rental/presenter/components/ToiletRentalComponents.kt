package com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.components

import amobilekmm.shared.generated.resources.Res
import amobilekmm.shared.generated.resources.back_arrow
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.exquisite.a_mobile_kmm.core.theme.BrandColors
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold14
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold16
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold20
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsMedium11
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsMedium12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsMedium14
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsRegular12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsRegular13
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold13
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold14
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold16
import com.exquisite.dripp.core.components.CustomSnackbarHost
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToLong
import kotlin.time.Clock
import kotlin.time.Instant

/** Design tokens from the rental redesign. */
object RentalColors {
    val Brand = BrandColors.Primary
    val BrandHover = BrandColors.PrimaryDark
    val BrandBright = BrandColors.PrimaryBright
    val BrandTint = BrandColors.PrimaryTint
    val BrandSoft = BrandColors.PrimarySoft
    val BrandBorder = BrandColors.PrimaryBorder
    val AppBackground = Color(0xFFF8FAFC)
    val Surface = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF0F172A)
    val TextSecondary = Color(0xFF475569)
    val TextMuted = Color(0xFF64748B)
    val Border = Color(0xFFE2E8F0)
    val BorderStrong = Color(0xFFCBD5E1)
    val Neutral = Color(0xFFF1F5F9)
    val Disabled = Color(0xFF94A3B8)
    val SuccessBg = Color(0xFFECFDF5)
    val SuccessText = Color(0xFF047857)
    val SuccessBorder = Color(0xFF6EE7B7)
    val Error = Color(0xFFDC2626)
    val ErrorBg = Color(0xFFFEF2F2)
    val VipDark = Color(0xFF0F172A)
    val VipGold = Color(0xFFFDE68A)
}

const val RENTAL_TOTAL_STEPS = 6

// region Formatting

/** ₦80,000 — drops kobo when it is zero. */
fun Double.toNaira(): String {
    val rounded = (this * 100).roundToLong()
    val whole = kotlin.math.abs(rounded / 100)
    val kobo = kotlin.math.abs(rounded % 100)
    val grouped = whole.toString().reversed().chunked(3).joinToString(",").reversed()
    val sign = if (this < 0) "-" else ""
    return if (kobo == 0L) "$sign₦$grouped" else "$sign₦$grouped.${kobo.toString().padStart(2, '0')}"
}

private val shortMonths = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

/** 17 Dec 2026 */
fun LocalDate.toNiceDate(): String = "$day ${shortMonths[month.ordinal]} $year"

/** Accepts "yyyy-MM-dd" (or an ISO date-time) from the API. */
fun String.toNiceDateOrSelf(): String =
    runCatching { LocalDate.parse(take(10)).toNiceDate() }.getOrDefault(this)

fun dayLabel(days: Int) = if (days == 1) "1 day" else "$days days"

fun today(): LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

// endregion

// region Scaffold

/**
 * Shared frame for every step: header (back, title, "Step x of 6"), progress bar,
 * scrollable body and a sticky footer.
 */
@Composable
fun RentalStepScaffold(
    title: String,
    step: Int,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
    footer: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    totalSteps: Int = RENTAL_TOTAL_STEPS,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RentalColors.AppBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(Modifier.fillMaxSize()) {
            // Header
            Column(Modifier.fillMaxWidth().background(RentalColors.Surface)) {
                Box(
                    Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, top = 10.dp, bottom = 10.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                        Image(painter = painterResource(Res.drawable.back_arrow), contentDescription = "Back")
                    }
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(horizontal = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = title,
                            style = getPoppinsSemiBold16(),
                            color = RentalColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Step $step of $totalSteps",
                            style = getPoppinsMedium11(),
                            color = RentalColors.TextMuted
                        )
                    }
                }
                StepProgressBar(step, totalSteps)
            }

            // Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                content = content
            )

            // Footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RentalColors.Surface)
                    .border(BorderStroke(1.dp, RentalColors.Border))
                    .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 16.dp),
                content = footer
            )
        }

        CustomSnackbarHost(
            snackbarHostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(20.dp)
        )
    }
}

@Composable
private fun StepProgressBar(step: Int, totalSteps: Int) {
    val progress by animateFloatAsState(step / totalSteps.toFloat())
    Box(Modifier.fillMaxWidth().height(3.dp).background(RentalColors.Border)) {
        Box(
            Modifier
                .fillMaxWidth(progress)
                .fillMaxHeight()
                .clip(RoundedCornerShape(topEnd = 99.dp, bottomEnd = 99.dp))
                .background(Brush.horizontalGradient(listOf(RentalColors.Brand, RentalColors.BrandBright)))
        )
    }
}

@Composable
fun RentalPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showArrow: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = RentalColors.Brand,
            contentColor = Color.White,
            disabledContainerColor = RentalColors.Disabled,
            disabledContentColor = Color.White
        ),
        modifier = modifier.fillMaxWidth().height(54.dp)
    ) {
        Text(text = text, style = getPoppinsSemiBold16())
        if (showArrow) {
            Spacer(Modifier.width(8.dp))
            Text(text = "→", style = getPoppinsSemiBold16())
        }
    }
}

/** "Selected: Classic Comfort ........ ₦80,000/day" row above the CTA. */
@Composable
fun FooterSummary(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = getPoppinsRegular13(),
            color = RentalColors.TextSecondary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.width(8.dp))
        Text(text = value, style = getPoppinsBold14(), color = RentalColors.BrandHover)
    }
}

// endregion

// region Typography helpers

@Composable
fun StepHero(title: String, subtitle: String? = null, trailing: (@Composable () -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Column(Modifier.weight(1f)) {
            Text(text = title, style = getPoppinsBold20(), color = RentalColors.TextPrimary)
            if (subtitle != null) {
                Spacer(Modifier.height(4.dp))
                Text(text = subtitle, style = getPoppinsRegular13(), color = RentalColors.TextSecondary)
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun SectionLabel(
    text: String,
    required: Boolean = false,
    optional: Boolean = false,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = text, style = getPoppinsSemiBold13(), color = RentalColors.TextPrimary)
        if (required) Text(text = " *", style = getPoppinsSemiBold13(), color = RentalColors.Brand)
        if (optional) Text(text = " (Optional)", style = getPoppinsRegular12(), color = RentalColors.TextMuted)
        Spacer(Modifier.weight(1f))
        trailing?.invoke()
    }
}

@Composable
fun TextLinkButton(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        style = getPoppinsSemiBold13().copy(textDecoration = TextDecoration.Underline),
        color = RentalColors.Brand,
        modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable(onClick = onClick).padding(4.dp)
    )
}

@Composable
fun Pill(
    text: String,
    background: Color = RentalColors.BrandSoft,
    color: Color = RentalColors.BrandHover,
    style: TextStyle = getPoppinsSemiBold12()
) {
    Text(
        text = text,
        style = style,
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(background)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
fun ErrorText(message: String?) {
    if (message != null) {
        Text(
            text = message,
            style = getPoppinsMedium12(),
            color = RentalColors.Error,
            modifier = Modifier.padding(top = 5.dp)
        )
    }
}

// endregion

// region Cards & indicators

/** White card with a border that turns brand-orange + tinted when selected. */
@Composable
fun SelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Int = 18,
    contentPadding: Int = 16,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (selected) RentalColors.BrandTint else RentalColors.Surface)
            .border(1.5.dp, if (selected) RentalColors.Brand else RentalColors.Border, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(contentPadding.dp),
        content = content
    )
}

@Composable
fun PlainCard(
    modifier: Modifier = Modifier,
    background: Color = RentalColors.Surface,
    borderColor: Color = RentalColors.Border,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background)
            .border(1.5.dp, borderColor, shape)
            .padding(16.dp),
        content = content
    )
}

@Composable
fun RadioIndicator(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(21.dp)
            .clip(CircleShape)
            .background(RentalColors.Surface)
            .border(2.dp, if (selected) RentalColors.Brand else RentalColors.BorderStrong, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (selected) Box(Modifier.size(10.dp).clip(CircleShape).background(RentalColors.Brand))
    }
}

@Composable
fun CheckboxIndicator(checked: Boolean, checkedColor: Color = RentalColors.Brand) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .size(21.dp)
            .clip(shape)
            .background(if (checked) checkedColor else RentalColors.Surface)
            .border(2.dp, if (checked) checkedColor else RentalColors.BorderStrong, shape),
        contentAlignment = Alignment.Center
    ) {
        if (checked) Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
    }
}

@Composable
fun CheckChip(text: String, highlighted: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (highlighted) RentalColors.Surface else RentalColors.Neutral)
            .then(
                if (highlighted) Modifier.border(1.dp, RentalColors.Brand.copy(alpha = 0.18f), RoundedCornerShape(8.dp))
                else Modifier
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Check, contentDescription = null, tint = RentalColors.SuccessText, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(4.dp))
        Text(text = text, style = getPoppinsMedium12(), color = RentalColors.TextPrimary)
    }
}

/** Banner for notes / warnings. */
@Composable
fun NoticeBanner(
    title: String?,
    message: String,
    background: Color = RentalColors.BrandTint,
    borderColor: Color = RentalColors.BrandBorder,
    accent: Color = RentalColors.BrandHover
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        if (title != null) {
            Text(text = title, style = getPoppinsSemiBold13(), color = accent)
            Spacer(Modifier.height(2.dp))
        }
        Text(text = message, style = getPoppinsRegular12(), color = RentalColors.TextSecondary)
    }
}

// endregion

// region Cost rows

@Composable
fun CostRow(
    label: String,
    value: String,
    sub: String? = null,
    valueColor: Color = RentalColors.TextPrimary,
    labelColor: Color = RentalColors.TextSecondary,
    valueStyle: TextStyle = getPoppinsSemiBold14()
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) {
            Text(text = label, style = getPoppinsRegular13(), color = labelColor)
            if (sub != null) Text(text = sub, style = getPoppinsRegular12(), color = RentalColors.TextMuted)
        }
        Spacer(Modifier.width(12.dp))
        Text(text = value, style = valueStyle, color = valueColor)
    }
}

@Composable
fun RentalDivider(dashed: Boolean = false) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp)
            .height(if (dashed) 1.5.dp else 1.dp)
            .background(if (dashed) RentalColors.BorderStrong else RentalColors.Border)
    )
}

// endregion

// region Inputs

@Composable
fun RentalTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, style = getPoppinsRegular13(), color = RentalColors.TextMuted) },
        textStyle = getPoppinsMedium14().copy(color = RentalColors.TextPrimary),
        singleLine = singleLine,
        minLines = minLines,
        isError = isError,
        keyboardOptions = keyboardOptions,
        shape = RoundedCornerShape(13.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = RentalColors.Brand,
            unfocusedBorderColor = RentalColors.Border,
            errorBorderColor = RentalColors.Error,
            focusedContainerColor = RentalColors.Surface,
            unfocusedContainerColor = RentalColors.Surface,
            errorContainerColor = RentalColors.ErrorBg,
            cursorColor = RentalColors.Brand
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/** Select-style field that opens a dropdown menu. */
@Composable
fun <T> RentalDropdown(
    items: List<T>,
    selected: T?,
    itemLabel: (T) -> String,
    placeholder: String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(13.dp)
    Box(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(shape)
                .background(if (isError) RentalColors.ErrorBg else RentalColors.Surface)
                .border(1.5.dp, if (isError) RentalColors.Error else RentalColors.Border, shape)
                .clickable(enabled = enabled && items.isNotEmpty()) { expanded = true }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selected?.let(itemLabel) ?: placeholder,
                style = getPoppinsMedium14(),
                color = if (selected == null) RentalColors.TextMuted else RentalColors.TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = RentalColors.TextMuted)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = RentalColors.Surface
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = itemLabel(item),
                            style = if (item == selected) getPoppinsSemiBold14() else getPoppinsRegular13(),
                            color = if (item == selected) RentalColors.Brand else RentalColors.TextPrimary
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(item)
                    }
                )
            }
        }
    }
}

/** − count + stepper. */
@Composable
fun QuantityStepper(
    count: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    minusEnabled: Boolean,
    plusEnabled: Boolean = true,
    compact: Boolean = false,
    center: @Composable () -> Unit = {
        Text(text = "$count", style = if (compact) getPoppinsBold16() else getPoppinsBold20(), color = RentalColors.TextPrimary)
    }
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
        modifier = if (compact) Modifier else Modifier.fillMaxWidth()) {
        StepperButton("−", onMinus, minusEnabled, compact)
        Box(
            modifier = if (compact) Modifier.width(36.dp) else Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) { center() }
        StepperButton("+", onPlus, plusEnabled, compact)
    }
}

@Composable
private fun StepperButton(symbol: String, onClick: () -> Unit, enabled: Boolean, compact: Boolean) {
    val shape = RoundedCornerShape(if (compact) 9.dp else 12.dp)
    Box(
        modifier = Modifier
            .size(if (compact) 32.dp else 44.dp)
            .clip(shape)
            .background(if (enabled) RentalColors.BrandTint else RentalColors.Neutral)
            .border(1.5.dp, if (enabled) RentalColors.Brand else RentalColors.Border, shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            style = if (compact) getPoppinsBold16() else getPoppinsBold20(),
            color = if (enabled) RentalColors.Brand else RentalColors.Disabled,
            textAlign = TextAlign.Center
        )
    }
}

/** Date card that opens a Material date picker limited to [minDate] and later. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateFieldCard(
    label: String,
    date: LocalDate?,
    minDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    var showPicker by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (isError) RentalColors.ErrorBg else RentalColors.Surface)
            .border(1.5.dp, if (isError) RentalColors.Error else RentalColors.Border, shape)
            .clickable { showPicker = true }
            .padding(horizontal = 13.dp, vertical = 11.dp)
    ) {
        Text(text = label.uppercase(), style = getPoppinsBold12(), color = RentalColors.TextMuted)
        Spacer(Modifier.height(4.dp))
        Text(
            text = date?.toNiceDate() ?: "Select date",
            style = getPoppinsSemiBold14(),
            color = if (date == null) RentalColors.TextMuted else RentalColors.TextPrimary
        )
    }

    if (showPicker) {
        val minMillis = minDate.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = (date ?: minDate).atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= minMillis
                override fun isSelectableYear(year: Int): Boolean = year >= minDate.year
            }
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        onDateSelected(Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date)
                    }
                    showPicker = false
                }) { Text("OK", color = RentalColors.Brand) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel", color = RentalColors.TextSecondary) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

// endregion

/** Small row used inside sheets: green check + title + description. */
@Composable
fun FeatureDetailItem(title: String, description: String? = null, included: Boolean = true) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(RentalColors.AppBackground)
            .border(1.dp, RentalColors.Border, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(22.dp).clip(CircleShape)
                .background(if (included) RentalColors.SuccessBg else RentalColors.Neutral),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (included) "✓" else "—",
                style = getPoppinsBold12(),
                color = if (included) RentalColors.SuccessText else RentalColors.Disabled
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = getPoppinsSemiBold13().copy(fontWeight = if (included) FontWeight.SemiBold else FontWeight.Normal),
                color = if (included) RentalColors.TextPrimary else RentalColors.TextMuted
            )
            if (!description.isNullOrBlank()) {
                Text(text = description, style = getPoppinsRegular12(), color = RentalColors.TextSecondary)
            }
        }
    }
}
