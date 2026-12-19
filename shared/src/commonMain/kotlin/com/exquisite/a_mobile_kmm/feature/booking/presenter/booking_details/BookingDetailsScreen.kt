package com.exquisite.a_mobile_kmm.feature.booking.presenter.booking_details

import com.exquisite.a_mobile_kmm.core.theme.BrandColors
import amobilekmm.shared.generated.resources.Res
import amobilekmm.shared.generated.resources.success_icon
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.exquisite.a_mobile_kmm.core.screenUtils.capitalizeWords
import com.exquisite.a_mobile_kmm.core.screenUtils.formatBalance
import com.exquisite.a_mobile_kmm.core.screenUtils.formatTime
import com.exquisite.a_mobile_kmm.core.screenUtils.formatToReadableDate
import com.exquisite.a_mobile_kmm.core.screen_components.GenericAlertModal
import com.exquisite.a_mobile_kmm.core.screen_components.ModalButton
import com.exquisite.a_mobile_kmm.core.screen_components.ModalType
import com.exquisite.a_mobile_kmm.core.theme.LocalColorsPalette
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold14
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsBold18
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsExtraBold12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsMedium10
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsMedium12
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsMedium13
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsMedium14
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold14
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold16
import com.exquisite.a_mobile_kmm.core.utils.dialNumber
import com.exquisite.a_mobile_kmm.core.utils.sendMessage
import com.exquisite.a_mobile_kmm.feature.booking.domain.model.CleaningBookingModel
import com.exquisite.a_mobile_kmm.feature.booking.domain.model.CustomerBooking
import com.exquisite.a_mobile_kmm.feature.booking.domain.model.PestControlBookingModel
import com.exquisite.a_mobile_kmm.feature.booking.domain.model.SepticBookingModel
import com.exquisite.a_mobile_kmm.feature.booking.domain.model.ToiletBookingModel
import com.exquisite.a_mobile_kmm.feature.booking.domain.model.ToiletRentalBookingModel
import com.exquisite.a_mobile_kmm.feature.employee.domain.model.AgentBooking
import com.exquisite.dripp.core.components.LoadingDialog
import com.exquisite.dripp.core.components.rememberSnackBar
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun BookingDetailsScreen(
    customerBooking: CustomerBooking,
    goBack: () -> Unit = {},
    viewModel: BookingDetailsViewModel = koinViewModel<BookingDetailsViewModel>()) {

    val colorsPalette = LocalColorsPalette.current
    val state = viewModel.bookingDetailsState.collectAsStateWithLifecycle()
    val rateReviewState = viewModel.rateReviewState.collectAsStateWithLifecycle()
    val (snackBar, snackBarHostState) = rememberSnackBar()
    var showSuccessModal by remember { mutableStateOf(false) }
    var showRatingAndReview by remember { mutableStateOf(false) }
    var showReceipt by remember { mutableStateOf(false) }


    LaunchedEffect(customerBooking.bookingType) {
        println("BookingTypee: ${customerBooking.bookingType}")
        when (customerBooking.bookingType) {
            "TOILET" -> viewModel.loadToiletBooking(customerBooking.bookingId)
            "SEPTIC_REQUEST" -> viewModel.loadSepticBooking(customerBooking.bookingId)
            "PEST_CONTROL" -> viewModel.loadPestControlBooking(customerBooking.bookingId)
            "BASIC_CLEANING", "DEEP_CLEANING" -> viewModel.loadCleaningBooking(customerBooking.bookingId)
            "TOILET_RENTAL" -> viewModel.loadToiletRentalBooking(customerBooking.bookingId)
        }
    }

    when (val result = rateReviewState.value) {
        is RateReviewState.Idle -> {}
        is RateReviewState.Loading -> {
            LoadingDialog(true)

        }

        is RateReviewState.RateReviewSuccess -> {
            showSuccessModal = true
            GenericAlertModal(
                modalType = ModalType.Success(iconRes = Res.drawable.success_icon),
                title = "Thank You!",
                message = "Your feedback means so much to us",
                primaryButton = ModalButton(
                    text = "Continue to bookings",
                    backgroundColor = Color(0xFF10B981), // Green
                    action = {
                        showSuccessModal = false
                        goBack.invoke()
                    }
                )
            )
        }

        is RateReviewState.Error -> {
            snackBar.showError(result.message)
        }
    }

    Scaffold(
        bottomBar = {
            val rentalData = (state.value as? BookingDetailsState.ToiletRentalBookingSuccess)?.data
            println("RentalData: ${rentalData?.serviceStatus}")
            if (rentalData != null) {
                ToiletRentalFooter(
                    agentPhone = rentalData.agentPhone?.takeIf { it.isNotBlank() } ?: customerBooking.assignedAgent?.phone,
                    showReview = customerBooking.serviceStatus.equals("AGENT_DEPLOYED"),
                    onReceipt = { showReceipt = true },
                    onReview = { showRatingAndReview = true }
                )
            } else if (customerBooking.serviceStatus.equals("AGENT_DEPLOYED")) {
                Button(
                    onClick = { showRatingAndReview = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Primary)
                ) {
                    Text(
                        "Write a review",
                        style = getPoppinsSemiBold16(),
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }

        }
    ) { paddingValues ->
        when (val result = state.value) {
            is BookingDetailsState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = colorsPalette.captionColor)
                }
            }

            is BookingDetailsState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text(result.message, style = getPoppinsMedium12(), color = Color.Red)
                }
            }

            is BookingDetailsState.ToiletBookingSuccess -> {
                ToiletBookingDetailsContent(
                    customerBooking = customerBooking,
                    toiletBooking = result.data,
                    viewModel = viewModel,
                    goBack = goBack,
                    modifier = Modifier.padding(paddingValues)
                )
            }

            is BookingDetailsState.ToiletRentalBookingSuccess -> {
                ToiletRentalBookingDetailsContent(
                    customerBooking = customerBooking,
                    rental = result.data,
                    goBack = goBack,
                    modifier = Modifier.padding(paddingValues)
                )
            }

            is BookingDetailsState.CleaningBookingSuccess -> {
                if (result.data.serviceType.equals("BASIC_CLEANING")) {
                    CleaningBookingDetailsContent(
                        customerBooking = customerBooking,
                        cleaningBooking = result.data,
                        viewModel = viewModel,
                        goBack = goBack,
                        modifier = Modifier.padding(paddingValues)
                    )
                } else {
                    DeepCleaningBookingDetailsContent(
                        customerBooking = customerBooking,
                        cleaningBooking = result.data,
                        viewModel = viewModel,
                        goBack = goBack,
                        modifier = Modifier.padding(paddingValues)
                    )
                }
            }

            is BookingDetailsState.SepticBookingSuccess -> {
                 SepticBookingDetailsContent(
                    customerBooking = customerBooking,
                    septicBooking = result.data,
                    viewModel = viewModel,
                    goBack = goBack,
                    modifier = Modifier.padding(paddingValues)
                )
            }

            is BookingDetailsState.PestControlBookingSuccess -> {
                PestControlBookingDetailsContent(
                    customerBooking = customerBooking,
                    pestControlBooking = result.data,
                    viewModel = viewModel,
                    goBack = goBack,
                    modifier = Modifier.padding(paddingValues)
                )
            }

            else -> {}

        }
    }

    // Toilet rental receipt
    val currentState = state.value
    if (showReceipt && currentState is BookingDetailsState.ToiletRentalBookingSuccess) {
        ToiletRentalReceiptSheet(
            rental = currentState.data,
            onDismiss = { showReceipt = false }
        )
    }

    // Rating and Review Modal
    if (showRatingAndReview) {
        ShowRatingAndReview(
            customerBooking = customerBooking,
            viewModel = viewModel,
            onDismiss = {
                showRatingAndReview = false
            }
        )
    }
}

@Composable
private fun CleaningBookingDetailsContent(
    customerBooking: CustomerBooking,
    cleaningBooking: CleaningBookingModel,
    viewModel: BookingDetailsViewModel,
    goBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Determine primary color based on cleaning type
    val primaryColor = when {
        cleaningBooking.cleaningType.name.contains(
            "Basic",
            ignoreCase = true
        ) -> Color(0xFF3498DB) // Blue
        cleaningBooking.cleaningType.name.contains(
            "Deep",
            ignoreCase = true
        ) -> Color(0xFF8B5CF6) // Purple
        else -> Color(0xFF3498DB)
    }

    // Header status color based on service status
    val statusColor = when (customerBooking.serviceStatus) {
        "REQUEST_PENDING", "REQUEST_RECEIVED" -> Color(0xFF94A3B8) // Gray - Pending
        "REQUEST_CONFIRMED" -> Color(0xFF3498DB) // Blue - Confirmed
        "AGENT_DEPLOYED" -> BrandColors.Primary // Orange - In Progress
        "JOB_COMPLETED" -> Color(0xFF10B981) // Green - Completed
        else -> Color(0xFF94A3B8) // Default gray
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFCBD5E0))
    ) {
        // Dynamic Header - Searching State
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(statusColor)
                .padding(top = 55.dp, start = 24.dp, end = 24.dp, bottom = 35.dp)
        ) {
            // Back button
            androidx.compose.material3.IconButton(
                onClick = goBack,
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Text(
                    "‹",
                    style = getPoppinsSemiBold16().copy(fontSize = 24.sp),
                    color = Color.White
                )
            }

            Column(
                modifier = Modifier.align(Alignment.Center).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Pulse Box with Icon
                Box(
                    modifier = Modifier
                        .size(85.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .border(
                            width = 2.dp,
                            color = Color.White.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(24.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    customerBooking.assignedAgent?.profilePictureUrl?.let { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = "Agent Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } ?: run {
                        Text("🧹", style = getPoppinsSemiBold16().copy(fontSize = 32.sp))
                    }
                }

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    if (customerBooking.assignedAgent != null)
                        "${customerBooking.assignedAgent.firstName} ${customerBooking.assignedAgent.lastName}"
                    else
                        "Request Confirmed",
                    style = getPoppinsBold18(),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    if (customerBooking.assignedAgent != null)
                        "Cleaning Specialist"
                    else
                        "Matching you with a trusted pro...",
                    style = getPoppinsMedium12().copy(fontSize = 13.sp),
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Scrollable Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // 1. Subscription Plan Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Plan Badge
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (cleaningBooking.cleaningType.name.contains(
                                        "Basic",
                                        ignoreCase = true
                                    )
                                )
                                    Color(0xFFEBF8FF)
                                else
                                    Color(0xFFF3E8FF),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (cleaningBooking.cleaningType.name.contains(
                                        "Basic",
                                        ignoreCase = true
                                    )
                                )
                                    Color(0xFFBEE3F8)
                                else
                                    Color(0xFFE9D5FF),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            "${cleaningBooking.cleaningType.name.uppercase()} PLAN",
                            style = getPoppinsExtraBold12().copy(
                                fontSize = 11.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = primaryColor
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Title
                    Text(
                        "${cleaningBooking.apartmentType.name} • ${cleaningBooking.location.name}",
                        style = getPoppinsSemiBold14().copy(fontSize = 16.sp),
                        color = Color(0xFF0F172A)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Parse cleaning dates
                    val datesList = cleaningBooking.cleaningDates.split(",").map { it.trim() }
                    val startDate = datesList.firstOrNull()?.formatToReadableDate() ?: "N/A"
                    val endDate = datesList.lastOrNull()?.formatToReadableDate() ?: "N/A"

                    // Subscription Summary Grid
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            // Start Date
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color.White)
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "START DATE",
                                    style = getPoppinsBold14().copy(
                                        fontSize = 9.sp,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = Color(0xFF64748B)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    startDate,
                                    style = getPoppinsBold14().copy(fontSize = 13.sp),
                                    color = Color(0xFF0F172A)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(55.dp)
                                    .background(Color(0xFFE2E8F0))
                            )

                            // End Date
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color.White)
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "END DATE",
                                    style = getPoppinsBold14().copy(
                                        fontSize = 9.sp,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = Color(0xFF64748B)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    endDate,
                                    style = getPoppinsBold14().copy(fontSize = 13.sp),
                                    color = Color(0xFF0F172A)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color(0xFFE2E8F0))
                        )

                        // Schedule Info (full width)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White)
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "TOTAL SCHEDULE",
                                style = getPoppinsBold14().copy(
                                    fontSize = 9.sp,
                                    letterSpacing = 0.5.sp
                                ),
                                color = Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "${datesList.size} ${if (datesList.size > 1) "Sessions" else "Session"} • ${cleaningBooking.cleaningTime.formatTime()}",
                                style = getPoppinsBold14().copy(fontSize = 13.sp),
                                color = Color(0xFF0F172A)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Location Details Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        "LOCATION DETAILS",
                        style = getPoppinsExtraBold12().copy(
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color(0xFF64748B)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Column {
                        Text(
                            "ADDRESS",
                            style = getPoppinsExtraBold12().copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.3.sp
                            ),
                            color = Color(0xFF64748B)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            cleaningBooking.address,
                            style = getPoppinsSemiBold14().copy(fontSize = 13.sp),
                            color = Color(0xFF0F172A),
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Property Photos Card
            if (cleaningBooking.customerImages.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            "PROPERTY PHOTOS",
                            style = getPoppinsExtraBold12().copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = Color(0xFF64748B)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(cleaningBooking.customerImages) { imageUrl ->
                                Box(
                                    modifier = Modifier
                                        .size(70.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF3F3F5))
                                ) {
                                    AsyncImage(
                                        model = imageUrl,
                                        contentDescription = "Property Photo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // 3. Property Photos Card
            if (cleaningBooking.employeeImages.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            "JOB DONE IMAGES",
                            style = getPoppinsExtraBold12().copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = Color(0xFF64748B)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(cleaningBooking.employeeImages) { imageUrl ->
                                Box(
                                    modifier = Modifier
                                        .size(70.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF3F3F5))
                                ) {
                                    AsyncImage(
                                        model = imageUrl,
                                        contentDescription = "Property Photo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // 4. Total Billing Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 15.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    "PAYMENT STATUS",
                                    style = getPoppinsExtraBold12().copy(
                                        fontSize = 10.sp,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = Color(0xFF64748B)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    if (cleaningBooking.paymentStatus == "PAYMENT_COMPLETED")
                                        "✓ PAID IN FULL"
                                    else
                                        cleaningBooking.paymentStatus.replace("_", " "),
                                    style = getPoppinsBold14().copy(fontSize = 12.sp),
                                    color = Color(0xFF10B981)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "PLAN AMOUNT",
                                    style = getPoppinsExtraBold12().copy(
                                        fontSize = 10.sp,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = Color(0xFF64748B)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "₦${cleaningBooking.amount.formatBalance()}",
                                    style = getPoppinsBold18().copy(fontSize = 20.sp),
                                    color = Color(0xFF0F172A)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
private fun DeepCleaningBookingDetailsContent(
    customerBooking: CustomerBooking,
    cleaningBooking: CleaningBookingModel,
    viewModel: BookingDetailsViewModel,
    goBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Primary color for deep cleaning
    val primaryColor = BrandColors.Primary

    // Header status color based on service status
    val statusColor = when (customerBooking.serviceStatus) {
        "REQUEST_PENDING", "REQUEST_RECEIVED" -> Color(0xFF94A3B8) // Gray - Pending
        "REQUEST_CONFIRMED" -> Color(0xFF8B5CF6) // Purple - Confirmed (Deep Cleaning)
        "AGENT_DEPLOYED" -> BrandColors.Primary // Orange - In Progress
        "JOB_COMPLETED" -> Color(0xFF10B981) // Green - Completed
        else -> Color(0xFF94A3B8) // Default gray
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE5E7EB))
    ) {
        // Dynamic Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(statusColor)
                .padding(top = 50.dp, start = 24.dp, end = 24.dp, bottom = 30.dp)
        ) {
            // Back button
            androidx.compose.material3.IconButton(
                onClick = goBack,
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Text(
                    "‹",
                    style = getPoppinsSemiBold16().copy(fontSize = 24.sp),
                    color = Color.White
                )
            }

            Column(
                modifier = Modifier.align(Alignment.Center).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Agent Avatar
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(4.dp, Color.White, RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    customerBooking.assignedAgent?.profilePictureUrl?.let { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = "Agent Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } ?: run {
                        Text("👤", style = getPoppinsSemiBold16().copy(fontSize = 32.sp))
                    }
                }

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    when (customerBooking.serviceStatus) {
                        "REQUEST_PENDING", "REQUEST_RECEIVED" -> "Request Received"
                        "REQUEST_CONFIRMED" -> "Request Confirmed"
                        "AGENT_DEPLOYED" -> "In Progress"
                        "JOB_COMPLETED" -> "Job Completed!"
                        else -> "Request Received"
                    },
                    style = getPoppinsBold18(),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(4.dp))

                customerBooking.assignedAgent?.let { agent ->
                    Text(
                        when (customerBooking.serviceStatus) {
                            "REQUEST_PENDING", "REQUEST_RECEIVED" -> "Finding your cleaning specialist"
                            "REQUEST_CONFIRMED" -> "Agent assigned to your booking"
                            "AGENT_DEPLOYED" -> "${agent.firstName} ${agent.lastName} is on the way"
                            "JOB_COMPLETED" -> "${agent.firstName} ${agent.lastName} finished the service"
                            else -> "Finding your cleaning specialist"
                        },
                        style = getPoppinsMedium12().copy(fontSize = 13.sp),
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                } ?: run {
                    Text(
                        "Matching you with a trusted pro...",
                        style = getPoppinsMedium12().copy(fontSize = 13.sp),
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        // Scrollable Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // 1. Property Overview Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Type Badge
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFFF7ED), RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "${cleaningBooking.cleaningType.name.uppercase()} • ${
                                cleaningBooking.serviceType.replace(
                                    "_",
                                    " "
                                )
                            }",
                            style = getPoppinsExtraBold12().copy(
                                fontSize = 11.sp,
                                letterSpacing = 0.3.sp
                            ),
                            color = primaryColor
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Property Main
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            cleaningBooking.apartmentType.name,
                            style = getPoppinsBold18().copy(fontSize = 16.sp),
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            cleaningBooking.location.name,
                            style = getPoppinsMedium12().copy(fontSize = 13.sp),
                            color = Color(0xFF64748B)
                        )
                    }

                    Spacer(modifier = Modifier.height(15.dp))

                    // Grid with full address
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "FULL ADDRESS",
                            style = getPoppinsBold14().copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = Color(0xFF64748B)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            cleaningBooking.address,
                            style = getPoppinsSemiBold14().copy(fontSize = 13.sp),
                            color = Color(0xFF0F172A),
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Schedule Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        "SCHEDULED TIMING",
                        style = getPoppinsBold14().copy(fontSize = 10.sp, letterSpacing = 0.5.sp),
                        color = Color(0xFF64748B)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Parse cleaning dates
                    val datesList = cleaningBooking.cleaningDates.split(",").map { it.trim() }
                    val cleaningDate = datesList.firstOrNull()?.formatToReadableDate() ?: "N/A"

                    // Schedule Display
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(14.dp))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📅", style = getPoppinsSemiBold16().copy(fontSize = 20.sp))

                            Column {
                                Text(
                                    "$cleaningDate • ${cleaningBooking.cleaningTime.formatTime()}",
                                    style = getPoppinsBold14().copy(fontSize = 13.sp),
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    "Single Session Service",
                                    style = getPoppinsMedium12().copy(fontSize = 11.sp),
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Customer Images Card
            if (cleaningBooking.customerImages.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            "PROPERTY PHOTOS (${cleaningBooking.customerImages.size})",
                            style = getPoppinsBold14().copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = Color(0xFF64748B)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(cleaningBooking.customerImages) { imageUrl ->
                                Box(
                                    modifier = Modifier
                                        .size(75.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF3F3F5))
                                ) {
                                    AsyncImage(
                                        model = imageUrl,
                                        contentDescription = "Property Photo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // 3. Customer Images Card
            if (cleaningBooking.employeeImages.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            "PROPERTY PHOTOS (${cleaningBooking.customerImages.size})",
                            style = getPoppinsBold14().copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = Color(0xFF64748B)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(cleaningBooking.employeeImages) { imageUrl ->
                                Box(
                                    modifier = Modifier
                                        .size(75.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF3F3F5))
                                ) {
                                    AsyncImage(
                                        model = imageUrl,
                                        contentDescription = "Property Photo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // 4. Payment Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 15.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "PAYMENT STATUS",
                                    style = getPoppinsBold14().copy(
                                        fontSize = 10.sp,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = Color(0xFF64748B)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    if (cleaningBooking.paymentStatus == "PAYMENT_COMPLETED")
                                        "✓ PAYMENT_COMPLETED"
                                    else
                                        cleaningBooking.paymentStatus.replace("_", " "),
                                    style = getPoppinsBold14().copy(fontSize = 12.sp),
                                    color = Color(0xFF10B981)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "TOTAL AMOUNT",
                                    style = getPoppinsBold14().copy(
                                        fontSize = 10.sp,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = Color(0xFF64748B)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "₦${cleaningBooking.amount.formatBalance()}",
                                    style = getPoppinsBold18(),
                                    color = Color(0xFF0F172A)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
private fun ToiletBookingDetailsContent(
    customerBooking: CustomerBooking,
    toiletBooking: ToiletBookingModel,
    viewModel: BookingDetailsViewModel,
    goBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Determine status color based on service status
    val statusColor = when (customerBooking.serviceStatus) {
        "REQUEST_PENDING", "REQUEST_RECEIVED" -> Color(0xFF94A3B8) // Gray - Pending
        "REQUEST_CONFIRMED" -> Color(0xFF3498DB) // Blue - Confirmed
        "AGENT_DEPLOYED" -> BrandColors.Primary // Orange - In Progress
        "JOB_COMPLETED" -> Color(0xFF10B981) // Green - Completed
        else -> Color(0xFF94A3B8) // Default gray
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(statusColor)
                .padding(vertical = 25.dp, horizontal = 20.dp)
        ) {
            // Back button
            androidx.compose.material3.IconButton(
                onClick = goBack,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Text(
                    "‹",
                    style = getPoppinsSemiBold16().copy(fontSize = 24.sp),
                    color = Color.White
                )
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Toilet Booking Details",
                    style = getPoppinsSemiBold16(),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Agent Avatar
                Box(
                    modifier = Modifier
                        .size(85.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .border(4.dp, Color.White, RoundedCornerShape(24.dp))
                ) {
                    customerBooking.assignedAgent?.profilePictureUrl?.let { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = "Agent Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                customerBooking.assignedAgent?.let { agent ->
                    Text(
                        "${agent.firstName} ${agent.lastName}",
                        style = getPoppinsSemiBold14(),
                        color = Color.White
                    )
                    Text(
                        "Toilet Specialist",
                        style = getPoppinsMedium12(),
                        color = Color.White.copy(alpha = 0.8f)
                    )
                } ?: run {
                    Text(
                        "No Agent Assigned",
                        style = getPoppinsMedium12(),
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Scrollable Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Status Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusBadge(
                    label = "Payment",
                    value = customerBooking.paymentStatus ?: "Pending",
                    color = if (customerBooking.paymentStatus == "PAYMENT_COMPLETED") Color(
                        0xFF27AE60
                    ) else BrandColors.Primary,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(
                    label = "Service",
                    value = when (customerBooking.serviceStatus) {
                        "REQUEST_PENDING" -> "Pending"
                        "REQUEST_RECEIVED" -> "Received"
                        "REQUEST_CONFIRMED" -> "Confirmed"
                        "AGENT_DEPLOYED" -> "In Progress"
                        "JOB_COMPLETED" -> "Completed"
                        else -> customerBooking.serviceStatus ?: "Pending"
                    },
                    color = statusColor,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Contact Agent Card - Only show if agent is assigned
            customerBooking.assignedAgent?.let { agent ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Need to reach ${agent.firstName}?",
                            style = getPoppinsMedium14(),
                            color = Color(0xFF1E293B)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(15.dp)) {
                            // Call button
                            androidx.compose.material3.IconButton(
                                onClick = { dialNumber(agent.phone) },
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                            ) {
                                Text("📞", style = getPoppinsMedium14())
                            }

                            // Message button
                            androidx.compose.material3.IconButton(
                                onClick = { sendMessage(agent.phone) },
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFFECFDF5), RoundedCornerShape(8.dp))
                            ) {
                                Text("💬", style = getPoppinsMedium14())
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Event & Company Info
            InfoCard(title = "Event & Company Info") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    InfoItem("Company", toiletBooking.companyName, Modifier.weight(1f))
                    InfoItem(
                        "Duration",
                        "${toiletBooking.toiletEstimate.numberOfDays} Day Event",
                        Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                InfoItem(
                    "Event Date",
                    "${toiletBooking.startDate.formatToReadableDate()} • ${toiletBooking.startTime} - ${toiletBooking.endTime}"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Toilet Specifications
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBF5)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    CardTitle("Toilet Specifications")
                    Spacer(modifier = Modifier.height(15.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        InfoItem(
                            "Standard Toilets",
                            "${toiletBooking.numberOfStandardToilet} Units",
                            Modifier.weight(1f)
                        )
                        InfoItem(
                            "VIP Toilets",
                            "${toiletBooking.numberOfVipToilet} Units",
                            Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        InfoItem(
                            "Total Guests",
                            "${toiletBooking.toiletEstimate.totalNumberOfGuests} People",
                            Modifier.weight(1f)
                        )
                        InfoItem(
                            "Type",
                            if (toiletBooking.typeOfEvent.isEmpty()) "Unspecified" else toiletBooking.typeOfEvent,
                            Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Location Photos - Combine both lists and filter valid URLs
            val imageUrls =
                (toiletBooking.pictureOfEventLocation + toiletBooking.pictureOfToiletPlacement)
                    .filter { url -> url.length > 5 } // Simple check for valid URL

            if (imageUrls.isNotEmpty()) {
                InfoCard(title = "Location Photos") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(imageUrls) { imageUrl ->
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF3F3F5))
                            ) {
                                AsyncImage(
                                    model = imageUrl,
                                    contentDescription = "Location Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Payment Summary
            InfoCard(title = "Payment Summary") {
                PriceRow(
                    "Base Amount",
                    "₦${(toiletBooking.toiletEstimate.totalAmount).formatBalance()}"
                )
                Spacer(modifier = Modifier.height(8.dp))
                PriceRow(
                    "Tax(0.75%)",
                    "₦${abs(toiletBooking.toiletEstimate.totalAmount - (customerBooking.amountPaid ?: 0.0)).formatBalance()}",
                    Color(0xFF27AE60)
                )
                Spacer(modifier = Modifier.height(15.dp))
                HorizontalDivider(
                    color = Color(0xFFE2E8F0),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Paid", style = getPoppinsBold18(), color = BrandColors.Primary)
                    Text(
                        "₦${customerBooking.amountPaid?.formatBalance()}",
                        style = getPoppinsBold18(),
                        color = BrandColors.Primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun SepticBookingDetailsContent(
    customerBooking: CustomerBooking,
    septicBooking: SepticBookingModel,
    viewModel: BookingDetailsViewModel,
    goBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Determine status color based on service status
    val statusColor = when (customerBooking.serviceStatus) {
        "REQUEST_PENDING", "REQUEST_RECEIVED" -> Color(0xFF64748B) // Gray - Pending
        "REQUEST_CONFIRMED" -> Color(0xFF3498DB) // Blue - Confirmed
        "AGENT_DEPLOYED" -> BrandColors.Primary // Orange - In Progress
        "JOB_COMPLETED" -> Color(0xFF10B981) // Green - Completed
        else -> Color(0xFF64748B) // Default gray
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFFFFF))
    ) {
        // Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(statusColor)
                .padding(vertical = 25.dp, horizontal = 24.dp)
        ) {
            // Back button
            androidx.compose.material3.IconButton(
                onClick = goBack,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Text(
                    "‹",
                    style = getPoppinsSemiBold16().copy(fontSize = 24.sp),
                    color = Color.White
                )
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Agent Avatar
                Box(
                    modifier = Modifier
                        .size(85.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .border(3.dp, Color.White, RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    customerBooking.assignedAgent?.profilePictureUrl?.let { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = "Agent Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } ?: run {
                        // Pending state - show search icon
                        Text("🔍", style = getPoppinsSemiBold16().copy(fontSize = 32.sp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                customerBooking.assignedAgent?.let { agent ->
                    Text(
                        "${agent.firstName} ${agent.lastName}",
                        style = getPoppinsSemiBold14().copy(fontSize = 18.sp),
                        color = Color.White
                    )
                } ?: run {
                    Text(
                        "Finding Your Agent...",
                        style = getPoppinsSemiBold14().copy(fontSize = 18.sp),
                        color = Color.White
                    )
                }

                Text(
                    "Septic Service Expert",
                    style = getPoppinsMedium12(),
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        // Scrollable Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Quick Status Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusBadge(
                    label = "Payment",
                    value = customerBooking.paymentStatus ?: "Pending",
                    color = if (customerBooking.paymentStatus == "PAYMENT_COMPLETED") Color(
                        0xFF10B981
                    ) else Color(0xFF64748B),
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(
                    label = "Service",
                    value = when (customerBooking.serviceStatus) {
                        "REQUEST_PENDING" -> "Pending"
                        "REQUEST_RECEIVED" -> "Received"
                        "REQUEST_CONFIRMED" -> "Confirmed"
                        "AGENT_DEPLOYED" -> "In Progress"
                        "JOB_COMPLETED" -> "Completed"
                        else -> customerBooking.serviceStatus ?: "Pending"
                    },
                    color = statusColor,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hero Metrics Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Tank Capacity",
                            style = getPoppinsMedium12(),
                            color = Color(0xFF6B7280)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${septicBooking.liter} Liters",
                            style = getPoppinsBold18().copy(fontSize = 22.sp),
                            color = Color(0xFF111827)
                        )
                    }

                    // Vertical divider
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .height(50.dp)
                            .background(statusColor, RoundedCornerShape(4.dp))
                    )

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "Total Amount",
                            style = getPoppinsMedium12(),
                            color = Color(0xFF6B7280)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "₦${customerBooking.amountPaid?.formatBalance()}",
                            style = getPoppinsBold18().copy(fontSize = 22.sp),
                            color = statusColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Information Grid
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Service Requested By (Full width)
                    InfoItem(
                        "Service Requested By",
                        septicBooking.fullName,
                        Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Date and Time (Grid)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        InfoItem(
                            "Excavation Date",
                            septicBooking.dateOfExcavation.formatToReadableDate(),
                            Modifier.weight(1f)
                        )
                        InfoItem(
                            "Excavation Time",
                            septicBooking.timeOfExcavation.formatTime(),
                            Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Service Address (Full width)
                    InfoItem("Service Address", septicBooking.address, Modifier.fillMaxWidth())

                    Spacer(modifier = Modifier.height(18.dp))

                    // Special Note (Full width)
                    InfoItem(
                        "Special Note",
                        septicBooking.specialNote.ifEmpty { "No special instructions" },
                        Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun PestControlBookingDetailsContent(
    customerBooking: CustomerBooking,
    pestControlBooking: PestControlBookingModel,
    viewModel: BookingDetailsViewModel,
    goBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Determine status color based on service status
    val statusColor = when (customerBooking.serviceStatus) {
        "REQUEST_PENDING", "REQUEST_RECEIVED" -> Color(0xFF64748B) // Gray - Pending
        "REQUEST_CONFIRMED" -> Color(0xFF3498DB) // Blue - Confirmed
        "AGENT_DEPLOYED" -> BrandColors.Primary // Orange - In Progress
        "JOB_COMPLETED" -> Color(0xFF10B981) // Green - Completed
        else -> Color(0xFF64748B) // Default gray
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE2E8F0))
    ) {
        // Dynamic Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(statusColor)
                .padding(top = 50.dp, start = 24.dp, end = 24.dp, bottom = 30.dp)
        ) {
            // Back button
            androidx.compose.material3.IconButton(
                onClick = goBack,
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Text(
                    "‹",
                    style = getPoppinsSemiBold16().copy(fontSize = 24.sp),
                    color = Color.White
                )
            }

            Column(
                modifier = Modifier.align(Alignment.Center).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Searching Box / Agent Avatar
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(
                            width = 2.dp,
                            color = Color.White.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(24.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    customerBooking.assignedAgent?.profilePictureUrl?.let { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = "Agent Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } ?: run {
                        Text("🐜", style = getPoppinsSemiBold16().copy(fontSize = 32.sp))
                    }
                }

                Spacer(modifier = Modifier.height(15.dp))

                customerBooking.assignedAgent?.let { agent ->
                    Text(
                        "${agent.firstName} ${agent.lastName}",
                        style = getPoppinsBold18(),
                        color = Color.White
                    )
                } ?: run {
                    Text(
                        "Finding Expert...",
                        style = getPoppinsBold18(),
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    if (customerBooking.assignedAgent == null)
                        "Assigning your ${pestControlBooking.preorder.service.serviceName} specialist"
                    else
                        "Pest Control Specialist",
                    style = getPoppinsMedium12().copy(fontSize = 13.sp),
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }

        // Scrollable Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // 1. Service Overview Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            pestControlBooking.preorder.service.serviceName,
                            style = getPoppinsBold18().copy(fontSize = 16.sp),
                            color = Color(0xFF0F172A)
                        )
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "${pestControlBooking.preorder.numberOfRooms} Rooms",
                                style = getPoppinsBold14().copy(fontSize = 12.sp),
                                color = BrandColors.Primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Add-on Tags
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (pestControlBooking.isHotFogging) {
                            AddOnTag("✨ Hot Fogging Active", isActive = true)
                        }
                        if (pestControlBooking.customerOwnVehicle && pestControlBooking.numberOfVehicles > 0) {
                            AddOnTag(
                                "🚗 ${pestControlBooking.numberOfVehicles} Vehicles Included",
                                isActive = true
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Schedule & Location Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        "SCHEDULE & LOCATION",
                        style = getPoppinsExtraBold12().copy(
                            fontSize = 11.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color(0xFF64748B)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Property Address (full width)
                    Column {
                        Text(
                            "PROPERTY ADDRESS",
                            style = getPoppinsSemiBold14().copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.3.sp
                            ),
                            color = Color(0xFF64748B)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            pestControlBooking.address,
                            style = getPoppinsSemiBold14().copy(fontSize = 13.sp),
                            color = Color(0xFF0F172A),
                            lineHeight = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(15.dp))

                    // Schedule Row - Two date boxes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Inspection Date Box
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    "INSPECTION",
                                    style = getPoppinsExtraBold12().copy(
                                        fontSize = 9.sp,
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = BrandColors.Primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    "${pestControlBooking.inspectionDate.formatToReadableDate()} • ${pestControlBooking.inspectionTime.formatTime()}",
                                    style = getPoppinsBold14().copy(fontSize = 12.sp),
                                    color = Color(0xFF0F172A),
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        // Service Date Box
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    "SERVICE DATE",
                                    style = getPoppinsExtraBold12().copy(
                                        fontSize = 9.sp,
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = BrandColors.Primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    "${pestControlBooking.serviceDate.formatToReadableDate()} • ${pestControlBooking.serviceTime.formatTime()}",
                                    style = getPoppinsBold14().copy(fontSize = 12.sp),
                                    color = Color(0xFF0F172A),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Media & Notes Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        "MEDIA & PROPERTY PHOTOS",
                        style = getPoppinsExtraBold12().copy(
                            fontSize = 11.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color(0xFF64748B)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Image Strip
                    if (pestControlBooking.images.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(pestControlBooking.images) { imageUrl ->
                                Box(
                                    modifier = Modifier
                                        .size(70.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                        .background(Color(0xFFF3F3F5))
                                ) {
                                    AsyncImage(
                                        model = imageUrl,
                                        contentDescription = "Property Photo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            "No photos uploaded",
                            style = getPoppinsMedium12().copy(
                                fontSize = 13.sp,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            ),
                            color = Color(0xFF64748B)
                        )
                    }

                    Spacer(modifier = Modifier.height(15.dp))

                    // Additional Notes
                    Text(
                        "ADDITIONAL NOTES",
                        style = getPoppinsExtraBold12().copy(
                            fontSize = 11.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color(0xFF64748B)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        pestControlBooking.extraNote.ifEmpty { "No special notes provided." },
                        style = getPoppinsMedium12().copy(
                            fontSize = 13.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        ),
                        color = Color(0xFF64748B)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Financial Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        "PAYMENT SUMMARY",
                        style = getPoppinsExtraBold12().copy(
                            fontSize = 11.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color(0xFF64748B)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Base Service Fee
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Base Service Fee",
                            style = getPoppinsMedium12().copy(fontSize = 13.sp),
                            color = Color(0xFF64748B)
                        )
                        Text(
                            "₦${pestControlBooking.preorder.amount.formatBalance()}",
                            style = getPoppinsSemiBold14().copy(fontSize = 13.sp),
                            color = Color(0xFF64748B)
                        )
                    }

                    if(pestControlBooking.isHotFogging){
                        Spacer(modifier = Modifier.height(8.dp))

                        // Base Service Fee
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Hot Fogging Fee",
                                style = getPoppinsMedium12().copy(fontSize = 13.sp),
                                color = Color(0xFF64748B)
                            )
                            Text(
                                "₦${30000.00.formatBalance()}",
                                style = getPoppinsSemiBold14().copy(fontSize = 13.sp),
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    if(pestControlBooking.customerOwnVehicle && pestControlBooking.preorder.service.serviceName.equals("Bed Bug Control") ){
                        Spacer(modifier = Modifier.height(8.dp))

                        // Base Service Fee
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Bed Bug Control Fee(${pestControlBooking.numberOfVehicles} Vehicles)",
                                style = getPoppinsMedium12().copy(fontSize = 13.sp),
                                color = Color(0xFF64748B)
                            )
                            Text(
                                "₦${(pestControlBooking.numberOfVehicles * 30000.00).formatBalance()}",
                                style = getPoppinsSemiBold14().copy(fontSize = 13.sp),
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    if(pestControlBooking.customerOwnVehicle && pestControlBooking.preorder.service.serviceName.equals("Tick Control") ){
                        Spacer(modifier = Modifier.height(8.dp))

                        // Base Service Fee
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Tick Control Fee(${pestControlBooking.numberOfVehicles} Vehicles)",
                                style = getPoppinsMedium12().copy(fontSize = 13.sp),
                                color = Color(0xFF64748B)
                            )
                            Text(
                                "₦${(pestControlBooking.numberOfVehicles * 12500.00).formatBalance()}",
                                style = getPoppinsSemiBold14().copy(fontSize = 13.sp),
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))


                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Tax (0.75%)",
                            style = getPoppinsMedium12().copy(fontSize = 13.sp),
                            color = Color(0xFF64748B)
                        )
                        Text(
                            "₦${((pestControlBooking.preorder.amount+30000) * 0.075).formatBalance()}",
                            style = getPoppinsSemiBold14().copy(fontSize = 13.sp),
                            color = Color(0xFF64748B)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    HorizontalDivider(
                        color = Color(0xFFE2E8F0),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    // Total Price
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "✓ PAID TOTAL",
                            style = getPoppinsBold14(),
                            color = Color(0xFF10B981)
                        )
                        Text(
                            "₦${customerBooking.amountPaid?.formatBalance()}",
                            style = getPoppinsBold18(),
                            color = Color(0xFF0F172A)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

// region Toilet rental (layout follows the booking-details HTML guide)

val RentalInk = Color(0xFF0F172A)
 val RentalSecondary = Color(0xFF475569)
 val RentalMuted = Color(0xFF64748B)
val RentalBorder = Color(0xFFE2E8F0)
 val RentalPageBg = Color(0xFFF8FAFC)
 val RentalGreen = Color(0xFF10B981)
val RentalGreenDark = Color(0xFF047857)
 val RentalDotGray = Color(0xFFCBD5E1)

/** Header colour uses the same service-status mapping as the toilet booking screen. */
 fun rentalStatusColor(serviceStatus: String): Color = when (serviceStatus) {
    "REQUEST_CONFIRMED" -> Color(0xFF3498DB)
    "AGENT_DEPLOYED" -> BrandColors.Primary
    "JOB_COMPLETED" -> RentalGreen
    else -> Color(0xFF94A3B8) // pending / received / unknown
}

 fun rentalStatusLabel(raw: String): String = when (raw) {
    "", "REQUEST_PENDING" -> "Pending"
    "PAYMENT_COMPLETED" -> "Paid"
    "REQUEST_RECEIVED" -> "Received"
    "REQUEST_CONFIRMED" -> "Confirmed"
    "AGENT_DEPLOYED" -> "Agent Deployed"
    "JOB_COMPLETED" -> "Completed"
    else -> raw.replace("_", " ").lowercase().capitalizeWords()
}

 fun rentalAgentStatusText(serviceStatus: String): String = when (serviceStatus) {
    "AGENT_DEPLOYED" -> "En route / Active"
    "JOB_COMPLETED" -> "Job completed"
    "REQUEST_CONFIRMED" -> "Agent assigned"
    else -> "Awaiting dispatch"
}

 fun rentalDayLabel(days: Int): String = "$days ${if (days == 1) "day" else "days"}"

 fun rentalDateRange(start: String, end: String): String =
    if (start == end) start.formatToReadableDate()
    else "${start.formatToReadableDate()} – ${end.formatToReadableDate()}"

 fun rentalVatPercent(vatRate: Double): Double = (vatRate * 1000).roundToInt() / 10.0

 fun rentalInitials(name: String?): String {
    val initials = name.orEmpty().trim()
        .split(Regex("\\s+"))
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
    return initials.ifEmpty { "AG" }
}

@Composable
 fun ToiletRentalBookingDetailsContent(
    customerBooking: CustomerBooking,
    rental: ToiletRentalBookingModel,
    goBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quote = rental.quote
    val statusColor = rentalStatusColor(rental.serviceStatus)
    val isPaid = rental.paymentStatus == "PAYMENT_COMPLETED"
    val zoneName = (if (rental.withinLagos) quote.lagos?.zone else null)
        ?: rental.destination
        ?: "Outside Lagos"
    val logisticsFee = (if (rental.withinLagos) quote.lagos?.logisticsFee else null)
        ?: quote.deliveryTotal
    val agentName = rental.agentName?.takeIf { it.isNotBlank() }
        ?: customerBooking.assignedAgent?.let { "${it.firstName} ${it.lastName}" }
    val agentPhone = rental.agentPhone?.takeIf { it.isNotBlank() }
        ?: customerBooking.assignedAgent?.phone
    val avatarUrl = customerBooking.assignedAgent?.profilePictureUrl
    val isCompleted = rental.serviceStatus == "JOB_COMPLETED"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RentalPageBg)
    ) {
        // Fixed status hero header (does not scroll), same pattern as the other booking details screens
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(statusColor)
                .padding(top = 50.dp, start = 24.dp, end = 24.dp, bottom = 30.dp)
        ) {
            androidx.compose.material3.IconButton(
                onClick = goBack,
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Text(
                    "‹",
                    style = getPoppinsSemiBold16().copy(fontSize = 24.sp),
                    color = Color.White
                )
            }

            Column(
                modifier = Modifier.align(Alignment.Center).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(2.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (avatarUrl != null) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = "Agent Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(
                            rentalInitials(agentName),
                            style = getPoppinsBold18(),
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    agentName?.lowercase()?.capitalizeWords() ?: "Finding Your Agent...",
                    style = getPoppinsBold18(),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    if (agentName != null) rentalAgentStatusText(rental.serviceStatus)
                    else "Assigning your toilet rental specialist",
                    style = getPoppinsMedium12().copy(fontSize = 13.sp),
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    "Booking #${rental.customerBookingId} · Quote #${rental.quoteId}",
                    style = getPoppinsMedium12().copy(fontSize = 11.sp),
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        // Scrollable content below the fixed header
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // 1. Status hero + progress
            RentalCard(
                containerColor = BrandColors.PrimaryTint,
                borderColor = BrandColors.PrimaryBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RentalPill(
                        text = rentalStatusLabel(rental.serviceStatus),
                        color = statusColor,
                        showDot = true
                    )
                    RentalPill(
                        text = if (isPaid) "✓ Paid" else rentalStatusLabel(rental.paymentStatus),
                        color = if (isPaid) RentalGreenDark else BrandColors.Primary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "${quote.units} × ${quote.levelName}",
                    style = getPoppinsBold18(),
                    color = RentalInk
                )
                Text(
                    "Booked on ${rental.createdAt.substringBefore("T").formatToReadableDate()}",
                    style = getPoppinsMedium12(),
                    color = RentalSecondary
                )

                RentalTimeline(
                    steps = listOf(
                        "Booked" to true,
                        "Paid" to isPaid,
                        "Agent Deployed" to isCompleted,
                        "Delivered" to isCompleted
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Assigned agent
            RentalCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RentalSectionTitle("Assigned Dispatch Agent")
                    Text(
                        rentalAgentStatusText(rental.serviceStatus),
                        style = getPoppinsBold12().copy(fontSize = 11.sp),
                        color = statusColor
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(BrandColors.PrimarySoft),
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarUrl != null) {
                                AsyncImage(
                                    model = avatarUrl,
                                    contentDescription = "Agent Avatar",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(
                                    rentalInitials(agentName),
                                    style = getPoppinsBold14(),
                                    color = BrandColors.PrimaryDark
                                )
                            }
                        }

                        Column {
                            Text(
                                agentName?.lowercase()?.capitalizeWords() ?: "Awaiting agent",
                                style = getPoppinsBold14(),
                                color = RentalInk
                            )
                            Text(
                                agentPhone ?: "—",
                                style = getPoppinsMedium12(),
                                color = RentalSecondary
                            )
                        }
                    }

                    if (agentPhone != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            androidx.compose.material3.IconButton(
                                onClick = { sendMessage(agentPhone) },
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(Color(0xFFECFDF5), RoundedCornerShape(12.dp))
                            ) {
                                Text("💬", style = getPoppinsMedium14())
                            }
                            androidx.compose.material3.IconButton(
                                onClick = { dialNumber(agentPhone) },
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(BrandColors.Primary, RoundedCornerShape(12.dp))
                            ) {
                                Text("📞", style = getPoppinsMedium14())
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Rental summary
            RentalCard {
                RentalSectionTitle("Rental Summary")
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RentalPageBg, RoundedCornerShape(13.dp))
                        .border(1.dp, RentalBorder, RoundedCornerShape(13.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            quote.levelName,
                            style = getPoppinsBold18().copy(fontSize = 16.sp),
                            color = RentalInk
                        )
                        Text(
                            "${rental.quote.units} units · ${rentalDayLabel(quote.eventDays)} (₦${quote.unitPrice.formatBalance()}/unit)",
                            style = getPoppinsMedium12().copy(fontSize = 12.sp),
                            color = RentalSecondary
                        )
                    }
                    Text(
                        "Tier ${quote.levelId}",
                        style = getPoppinsBold12().copy(fontSize = 11.sp),
                        color = Color(0xFFFDE68A),
                        modifier = Modifier
                            .background(RentalInk, RoundedCornerShape(999.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RentalKv("Event date", rentalDateRange(rental.eventStartDate, rental.eventEndDate))
                    RentalKv("Duration", rentalDayLabel(quote.eventDays))
                    quote.note?.takeIf { it.isNotBlank() }?.let { note ->
                        RentalKv("Order note", note)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Location & on-site contact
            RentalCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RentalSectionTitle("Location & On-Site Contact")
                    RentalPill(
                        text = if (rental.withinLagos) "Within Lagos" else "Outside Lagos",
                        color = RentalMuted
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RentalKv("Zone", zoneName)
                    RentalKv("Area", rental.area)
                    RentalKv("Service address", rental.address)
                    HorizontalDivider(color = RentalBorder)
                    RentalKv("On-site recipient", rental.recipientName)
                    RentalKv(
                        label = "Recipient phone",
                        value = rental.recipientPhone,
                        valueColor = BrandColors.Primary,
                        valueModifier = Modifier.clickable { dialNumber(rental.recipientPhone) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 5. Payment breakdown
            RentalCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RentalSectionTitle("Payment Breakdown")
                    Text(
                        "Quote #${rental.quoteId}",
                        style = getPoppinsBold12().copy(fontSize = 11.sp),
                        color = RentalGreenDark
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RentalKv(
                        "${quote.units} × ${quote.levelName} (${quote.eventDays}d)",
                        "₦${quote.toiletsTotal.formatBalance()}"
                    )
                    RentalKv(
                        "Logistics ($zoneName)",
                        if (logisticsFee == 0.0) "₦0 (Included)" else "₦${logisticsFee.formatBalance()}"
                    )
                    quote.addons.forEach { addon ->
                        RentalKv(addon.name ?: "Add-on", "₦${(addon.total ?: 0.0).formatBalance()}")
                    }
                }

                HorizontalDivider(
                    color = RentalBorder,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RentalKv("Subtotal", "₦${quote.subtotal.formatBalance()}")
                    RentalKv(
                        "VAT (${rentalVatPercent(quote.vatRate)}%)",
                        "₦${quote.vat.formatBalance()}"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BrandColors.PrimaryTint, RoundedCornerShape(13.dp))
                        .border(1.5.dp, BrandColors.PrimaryBorder, RoundedCornerShape(13.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Paid", style = getPoppinsBold14(), color = RentalInk)
                        Text(
                            rentalStatusLabel(rental.paymentStatus),
                            style = getPoppinsMedium10(),
                            color = RentalSecondary
                        )
                    }
                    Text(
                        "₦${rental.totalAmount.formatBalance()}",
                        style = getPoppinsBold18().copy(fontSize = 20.sp),
                        color = BrandColors.Primary
                    )
                }

            }

            Spacer(modifier = Modifier.height(12.dp))

            // 6. Customer details
            RentalCard {
                RentalSectionTitle("Customer Details")
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RentalKv("Booked by", rental.customerName.lowercase().capitalizeWords())
                    RentalKv("Email", rental.customerEmail)
                    RentalKv("Phone", rental.customerPhone)
                }

                if (rental.rating != null) {
                    HorizontalDivider(
                        color = RentalBorder,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                    Text(
                        "Your rating: ${rental.rating}/5",
                        style = getPoppinsBold14(),
                        color = RentalInk
                    )
                    rental.review?.takeIf { it.isNotBlank() }?.let { review ->
                        Text(review, style = getPoppinsMedium12(), color = RentalSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

/** Fixed footer for toilet rental bookings: receipt, call agent, and review while deployed. */
@Composable
private fun ToiletRentalFooter(
    agentPhone: String?,
    showReview: Boolean,
    onReceipt: () -> Unit,
    onReview: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().background(Color.White)) {
        HorizontalDivider(color = RentalBorder)
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (showReview) {
                Button(
                    onClick = onReview,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Primary)
                ) {
                    Text("Write a review", style = getPoppinsSemiBold16())
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReceipt,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, RentalBorder)
                ) {
                    Text("Receipt", style = getPoppinsSemiBold14(), color = RentalInk)
                }

            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToiletRentalReceiptSheet(
    rental: ToiletRentalBookingModel,
    onDismiss: () -> Unit
) {
    val quote = rental.quote
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val dismiss: () -> Unit = {
        scope.launch {
            sheetState.hide()
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = dismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text("Payment Receipt", style = getPoppinsBold18(), color = RentalInk)
            Text(
                "Booking #${rental.customerBookingId} · Quote #${rental.quoteId}",
                style = getPoppinsMedium12(),
                color = RentalMuted
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RentalPageBg, RoundedCornerShape(14.dp))
                    .border(1.dp, RentalBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RentalKv("Customer", rental.customerName.lowercase().capitalizeWords())
                RentalKv("Service", "${quote.units} × ${quote.levelName}")
                RentalKv("Event date", rental.eventStartDate.formatToReadableDate())
                RentalKv("Subtotal", "₦${quote.subtotal.formatBalance()}")
                RentalKv("VAT (${rentalVatPercent(quote.vatRate)}%)", "₦${quote.vat.formatBalance()}")
                RentalKv(
                    "Total Paid",
                    "₦${rental.totalAmount.formatBalance()}",
                    valueColor = BrandColors.Primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = dismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Primary)
            ) {
                Text("Close", style = getPoppinsSemiBold16())
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun RentalCard(
    containerColor: Color = Color.White,
    borderColor: Color = RentalBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
 fun RentalSectionTitle(text: String) {
    Text(
        text.uppercase(),
        style = getPoppinsExtraBold12().copy(fontSize = 11.sp, letterSpacing = 0.5.sp),
        color = RentalMuted
    )
}

@Composable
 fun RentalPill(text: String, color: Color, showDot: Boolean = false) {
    Row(
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (showDot) {
            Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
        }
        Text(text, style = getPoppinsBold12(), color = color)
    }
}

@Composable
fun RentalKv(
    label: String,
    value: String,
    valueColor: Color = RentalInk,
    valueModifier: Modifier = Modifier
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            label,
            style = getPoppinsMedium13(),
            color = RentalMuted,
            modifier = Modifier.weight(0.4f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            value,
            style = getPoppinsSemiBold14(),
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.6f).then(valueModifier)
        )
    }
}

/** Progress track. The first step that is not done is shown as active. */
@Composable
 fun RentalTimeline(steps: List<Pair<String, Boolean>>) {
    val activeIndex = steps.indexOfFirst { !it.second }
    Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        steps.forEachIndexed { index, (label, done) ->
            val isActive = index == activeIndex
            val accent = when {
                done -> RentalGreenDark
                isActive -> BrandColors.Primary
                else -> RentalDotGray
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (done || isActive) accent else Color.White)
                        .border(2.dp, accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (done) "✓" else "${index + 1}",
                        style = getPoppinsBold12().copy(fontSize = 11.sp),
                        color = if (done || isActive) Color.White else RentalMuted
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    label,
                    style = getPoppinsBold12().copy(fontSize = 10.sp),
                    color = if (done || isActive) RentalInk else RentalMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AddOnTag(text: String, isActive: Boolean) {
    Box(
        modifier = Modifier
            .background(
                color = if (isActive) Color(0xFFFFF7ED) else Color(0xFFF1F5F9),
                shape = RoundedCornerShape(8.dp)
            )
            .border(
                width = if (isActive) 1.dp else 0.dp,
                color = if (isActive) Color(0xFFFFEDD5) else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text,
            style = getPoppinsBold12().copy(fontSize = 11.sp),
            color = if (isActive) BrandColors.Primary else Color(0xFF475569)
        )
    }
}

@Composable
private fun StatusBadge(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label.uppercase(), style = getPoppinsExtraBold12(), color = Color(0xFF64748B))
            Spacer(modifier = Modifier.height(4.dp))
            Text(value.replace("_", " "), style = getPoppinsBold12(), color = color)
        }
    }
}

@Composable
private fun InfoCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            CardTitle(title)
            Spacer(modifier = Modifier.height(15.dp))
            content()
        }
    }
}

@Composable
private fun CardTitle(title: String) {
    Text(
        title.uppercase(),
        style = getPoppinsExtraBold12().copy(letterSpacing = 0.8.sp),
        color = Color(0xFF64748B),
        modifier = Modifier.padding(bottom = 8.dp)
    )
    HorizontalDivider(color = Color(0xFFF1F5F9))
}

@Composable
private fun InfoItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label.uppercase(), style = getPoppinsMedium10(), color = Color(0xFF64748B))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = getPoppinsBold14(), color = Color(0xFF1E293B))
    }
}

@Composable
private fun PriceRow(label: String, value: String, valueColor: Color = Color(0xFF64748B)) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = getPoppinsMedium13(), color = Color(0xFF64748B))
        Text(value, style = getPoppinsMedium13(), color = valueColor)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowRatingAndReview(
    customerBooking: CustomerBooking,
    viewModel: BookingDetailsViewModel,
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var rating by remember { mutableStateOf(0) }
    var comment by remember { mutableStateOf("") }
    val colorsPalette = LocalColorsPalette.current

    ModalBottomSheet(
        onDismissRequest = {
            scope.launch {
                sheetState.hide()
                onDismiss()
            }
        },
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            Text(
                text = "Rate Your Experience",
                style = getPoppinsBold18(),
                color = Color(0xFF1E293B)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "How was your service?",
                style = getPoppinsMedium14(),
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Star Rating
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(5) { index ->
                    val starNumber = index + 1
                    androidx.compose.material3.IconButton(
                        onClick = { rating = starNumber },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Text(
                            text = if (starNumber <= rating) "⭐" else "☆",
                            style = getPoppinsSemiBold16().copy(fontSize = 32.sp),
                            color = if (starNumber <= rating) Color(0xFFFBBF24) else Color(
                                0xFFE2E8F0
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Comment TextField
            androidx.compose.material3.OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Share your thoughts (optional)", style = getPoppinsMedium12()) },
                placeholder = {
                    Text(
                        "Tell us about your experience...",
                        style = getPoppinsMedium12()
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                shape = RoundedCornerShape(12.dp),
                colors = androidx.compose.material3.TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = colorsPalette.captionColor,
                    unfocusedIndicatorColor = Color(0xFFE2E8F0),
                    cursorColor = colorsPalette.captionColor
                ),
                textStyle = getPoppinsMedium14(),
                maxLines = 5
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Submit Button
            Button(
                onClick = {
                    if (rating > 0) {
                        scope.launch {
                            viewModel.rateAndReview(
                                serviceType = customerBooking.bookingType,
                                comment = comment.ifBlank { "No comment" },
                                rate = rating,
                                bookingId = customerBooking.bookingId
                            )
                            sheetState.hide()
                            onDismiss()
                        }
                    }
                },
                enabled = rating > 0,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandColors.Primary,
                    disabledContainerColor = Color(0xFFE2E8F0)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "Submit Review",
                    style = getPoppinsSemiBold16(),
                    color = if (rating > 0) Color.White else Color(0xFF94A3B8)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
