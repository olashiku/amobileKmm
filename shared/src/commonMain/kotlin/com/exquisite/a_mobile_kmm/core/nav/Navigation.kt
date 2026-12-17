package com.exquisite.a_mobile_kmm.core.nav

import kotlinx.serialization.Serializable


// Authentication navigation
@Serializable
object Splash

@Serializable
object Onboard

@Serializable
object Login


@Serializable
object Dashboard

@Serializable
object ForgotPassword


@Serializable
object SignUp

@Serializable
data class Otp(val uniqueRef: String, val email: String, val from: String)

@Serializable
data class CreatePassword(
    val uniqueRef: String, val realOtp: String, val from: String
)

@Serializable
data class UploadImage(val uniqueRef: String, val otp: String, val password: String)


@Serializable
data class Success(
    val message: String,
    val title: String,
    val buttonText: String,
    val isAuth: Boolean
)

@Serializable
object Home

@Serializable
object EmployeeHome

@Serializable
data class EmployeeBooking(val bookingType: String)


@Serializable
data class EmployeeBookingDetails(val agentBooking:String)

@Serializable
object EmployeeProfile

@Serializable
object Booking

@Serializable
data class BookingDetails(val customerBooking:String)

@Serializable
object Cart

@Serializable
object Academy

@Serializable
data class CourseDetails(val trainingCourse: String)

@Serializable
data class TrainingForm(val trainingCourse: String)

@Serializable
data class TrainingCheckout(val trainingCourse: String,val trainingFormModel:String)


@Serializable
object Profile

@Serializable
object ProfileForm

@Serializable
object PasswordManager

@Serializable
object MyOrder

@Serializable
data class MyOrderDetails(val orderId: Int)

@Serializable
object MyWallet

@Serializable
object ContactUs

@Serializable
object AuthNav

@Serializable
object DashboardNav

@Serializable
object EmployeeDashboardNav

@Serializable
object Feedback

@Serializable
data class ProductDetails(
    val productItem: String
)

@Serializable
object Search

@Serializable
data class ProductListing(
    val categoryId: Int,
    val categoryName: String
)

@Serializable
object CheckoutList

@Serializable
data class AddressList(val from:String)

@Serializable
data class AddressForm
    (val id: Int?, val address: String?, val phone: String?)

@Serializable
data class DeliverOption(
    val createOrderModelJson: String,
    val paymentOption: String
)

@Serializable
data class WebViewUrl(val url: String)

@Serializable
object CleanersRegistration

@Serializable
data class CleanersDocumentUpload(val data: String)

@Serializable
object CleaningService

@Serializable
object DeepCleaningForm

@Serializable
data class DeepCleaningPriceDetails(val response: String, val data: String)

@Serializable
object BasicCleaningForm

@Serializable
data class BasicCleaningPriceDetails(val data: String, val response: String)


@Serializable
data class BasicCleaningFormTwo(val data: String, val response: String)

@Serializable
data class BasicCleaningCheckout(val data: String, val response: String, val inputData: String)

@Serializable
data class DeepCleaningFormTwo(
    val response: String, val data: String
)

@Serializable
data class DeepCleaningCheckout(
    val response: String, val data: String,
    val imageData: String
)

@Serializable
object PestControl

@Serializable
object ResidentialPestControl

@Serializable
data class ResidentialPestControlPricing(
    val amount: String,
    val uniqueRef: String,
    val formData: String
)

@Serializable
data class ResidentialPestControlFormTwo(
    val amount: String,
    val uniqueRef: String,
    val formData: String
)

@Serializable
data class ResidentialPestControlCheckout(
    val amount: String,
    val uniqueRef: String,
    val formData: String,
    val formData2: String
)


@Serializable
object CompanyPestControl

@Serializable
object JanitorialService


@Serializable
object SepticService

@Serializable
object SepticServiceResidential

@Serializable
data class SepticResidentialPricing(val septicTruckSizeModel: String)

@Serializable
data class SepticResidentialForm2(val septicTruckSizeModel: String)

@Serializable
data class SepticResidentialCheckout(val septicTruckSizeModel: String,
    val septicResidentialForm2Model:String)



@Serializable
object SepticServiceCommercial

@Serializable
object MobileToiletOnboarding

@Serializable
object MobileToilet

@Serializable
object MobileToiletEventFormOne
@Serializable
data class  MobileToiletEventFormTwo(
    val mobileToiletEventFormOneFormData:String,
    val toiletAvailabilityModel:String
)


@Serializable
data class  MobileToiletPricing (
    val mobileToiletEventFormOneFormData:String,
    val toiletAvailabilityModel:String,
    val toiletPriceModel:String
)

@Serializable
data class  MobileToiletFormThree (
    val mobileToiletEventFormOneFormData:String,
    val toiletAvailabilityModel:String,
    val toiletPriceModel:String
)

@Serializable
data class  EventToiletCheckout (
    val mobileToiletEventFormOneFormData:String,
    val toiletAvailabilityModel:String,
    val toiletPriceModel:String,
    val mobileToiletFormThreeData:String
)


@Serializable
object MobileToiletConstruction







