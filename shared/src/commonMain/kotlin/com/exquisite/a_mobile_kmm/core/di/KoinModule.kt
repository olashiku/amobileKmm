package com.exquisite.a_mobile_kmm.core.di

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.exquisite.a_mobile_kmm.core.analytics.AnalyticsProps
import com.exquisite.a_mobile_kmm.core.analytics.AnalyticsProvider
import com.exquisite.a_mobile_kmm.core.analytics.AnalyticsTracker
import com.exquisite.a_mobile_kmm.core.analytics.NoOpAnalyticsProvider
import com.exquisite.a_mobile_kmm.core.database.datastore.AMobileDataStore
import com.exquisite.a_mobile_kmm.core.database.room.ALL_MIGRATIONS
import com.exquisite.a_mobile_kmm.core.database.room.AppDatabase
import com.exquisite.a_mobile_kmm.core.network.ApiConfig
import com.exquisite.a_mobile_kmm.core.network.HttpClientFactory
import com.exquisite.a_mobile_kmm.core.network.isDebugBuild
import com.exquisite.a_mobile_kmm.feature.address.data.repository.AddressRepositoryImpl
import com.exquisite.a_mobile_kmm.feature.address.domain.repository.AddressRepository
import com.exquisite.a_mobile_kmm.feature.address.domain.usecase.CreateAddressUseCase
import com.exquisite.a_mobile_kmm.feature.address.domain.usecase.DeleteAddressUseCase
import com.exquisite.a_mobile_kmm.feature.address.domain.usecase.GetAddressesUseCase
import com.exquisite.a_mobile_kmm.feature.address.domain.usecase.UpdateAddressUseCase
import com.exquisite.a_mobile_kmm.feature.address.presenter.address_form.AddressFormViewModel
import com.exquisite.a_mobile_kmm.feature.address.presenter.address_list.AddressListViewModel
import com.exquisite.a_mobile_kmm.feature.auth.data.repository.AuthRepositoryImpl
import com.exquisite.a_mobile_kmm.feature.auth.domain.repository.AuthRepository
import com.exquisite.a_mobile_kmm.feature.auth.domain.usecase.CompleteForgotPasswordUseCase
import com.exquisite.a_mobile_kmm.feature.auth.domain.usecase.CompleteRegisterUseCase
import com.exquisite.a_mobile_kmm.feature.auth.domain.usecase.InitForgotPasswordUseCase
import com.exquisite.a_mobile_kmm.feature.auth.domain.usecase.InitRegisterUseCase
import com.exquisite.a_mobile_kmm.feature.auth.domain.usecase.LoginUseCase
import com.exquisite.a_mobile_kmm.feature.auth.domain.usecase.ResendOtpUseCase
import com.exquisite.a_mobile_kmm.feature.auth.domain.usecase.UploadFileUseCase
import com.exquisite.a_mobile_kmm.feature.auth.domain.usecase.ValidateOtpUseCase
import com.exquisite.a_mobile_kmm.feature.auth.presenter.create_password.CreatePasswordViewModel
import com.exquisite.a_mobile_kmm.feature.auth.presenter.forgot_password.ForgotPasswordViewModel
import com.exquisite.a_mobile_kmm.feature.auth.presenter.login.LoginViewModel
import com.exquisite.a_mobile_kmm.feature.auth.presenter.otp.OtpViewModel
import com.exquisite.a_mobile_kmm.feature.auth.presenter.signup.SignupViewModel
import com.exquisite.a_mobile_kmm.feature.auth.presenter.upload_image.UploadImageViewModel
import com.exquisite.a_mobile_kmm.feature.booking.data.repository.BookingRepositoryImpl
import com.exquisite.a_mobile_kmm.feature.booking.domain.repository.BookingRepository
import com.exquisite.a_mobile_kmm.feature.booking.domain.usecase.GetCleaningBookingUseCase
import com.exquisite.a_mobile_kmm.feature.booking.domain.usecase.GetCustomerBookingsUseCase
import com.exquisite.a_mobile_kmm.feature.booking.domain.usecase.GetPestControlBookingUseCase
import com.exquisite.a_mobile_kmm.feature.booking.domain.usecase.GetSepticBookingUseCase
import com.exquisite.a_mobile_kmm.feature.booking.domain.usecase.GetToiletBookingUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.GetToiletRentalBookingUseCase
import com.exquisite.a_mobile_kmm.feature.booking.domain.usecase.RateAndReviewUseCase
import com.exquisite.a_mobile_kmm.feature.booking.presenter.booking.BookingViewModel
import com.exquisite.a_mobile_kmm.feature.booking.presenter.booking_details.BookingDetailsViewModel
import com.exquisite.a_mobile_kmm.feature.cart.data.local.data_source.CartDataSource
import com.exquisite.a_mobile_kmm.feature.cart.domain.usecase.CartUseCase
import com.exquisite.a_mobile_kmm.feature.cart.presenter.CartViewModel
import com.exquisite.a_mobile_kmm.feature.cleaners_registration.data.repository.CleanersRegistrationRepositoryImpl
import com.exquisite.a_mobile_kmm.feature.cleaners_registration.domain.repository.CleanersRegistrationRepository
import com.exquisite.a_mobile_kmm.feature.cleaners_registration.domain.usecase.RegisterCleanerUseCase
import com.exquisite.a_mobile_kmm.feature.cleaners_registration.presenter.cleaners_registration.CleanersRegistrationViewModel
import com.exquisite.a_mobile_kmm.feature.cleaning_service.data.local.data_source.CleaningServiceDataSource
import com.exquisite.a_mobile_kmm.feature.cleaning_service.data.repository.CleaningServiceRepositoryImpl
import com.exquisite.a_mobile_kmm.feature.cleaning_service.domain.repository.CleaningServiceRepository
import com.exquisite.a_mobile_kmm.feature.cleaning_service.domain.usecase.CheckBasicCleaningEligibilityUseCase
import com.exquisite.a_mobile_kmm.feature.cleaning_service.domain.usecase.CompleteBasicCleaningPaymentUseCase
import com.exquisite.a_mobile_kmm.feature.cleaning_service.domain.usecase.CompleteDeepCleaningPaymentUseCase
import com.exquisite.a_mobile_kmm.feature.cleaning_service.domain.usecase.DebitFromWalletBasicCleaningPaymentUseCase
import com.exquisite.a_mobile_kmm.feature.cleaning_service.domain.usecase.DebitFromWalletDeepCleaningPaymentUseCase
import com.exquisite.a_mobile_kmm.feature.cleaning_service.domain.usecase.FindAllRegionsUseCase
import com.exquisite.a_mobile_kmm.feature.cleaning_service.domain.usecase.FindApartmentTypeUseCase
import com.exquisite.a_mobile_kmm.feature.cleaning_service.domain.usecase.FindCleaningTypeUseCase
import com.exquisite.a_mobile_kmm.feature.cleaning_service.domain.usecase.FindLocationByRegionUseCase
import com.exquisite.a_mobile_kmm.feature.cleaning_service.domain.usecase.FindNumberOfRoomsUseCase
import com.exquisite.a_mobile_kmm.feature.cleaning_service.domain.usecase.GetBasicCleaningBreakdownUseCase
import com.exquisite.a_mobile_kmm.feature.cleaning_service.domain.usecase.GetBasicCleaningLocationsUseCase
import com.exquisite.a_mobile_kmm.feature.cleaning_service.domain.usecase.GetCleaningPriceUseCase
import com.exquisite.a_mobile_kmm.feature.cleaning_service.domain.usecase.InitBasicCleaningPaymentUseCase
import com.exquisite.a_mobile_kmm.feature.cleaning_service.domain.usecase.InitDeepCleaningPaymentUseCase
import com.exquisite.a_mobile_kmm.feature.cleaning_service.presenter.basic_cleaning_checkout.BasicCleaningCheckoutViewModel
import com.exquisite.a_mobile_kmm.feature.cleaning_service.presenter.basic_cleaning_form.BasicCleaningFormViewModel
import com.exquisite.a_mobile_kmm.feature.cleaning_service.presenter.basic_cleaning_form_two.BasicCleaningFormTwoViewModel
import com.exquisite.a_mobile_kmm.feature.cleaning_service.presenter.cleaning_service.CleaningServiceViewModel
import com.exquisite.a_mobile_kmm.feature.cleaning_service.presenter.deep_cleaning_checkout.DeepCleaningCheckoutViewModel
import com.exquisite.a_mobile_kmm.feature.cleaning_service.presenter.deep_cleaning_form.DeepCleaningFormViewModel
import com.exquisite.a_mobile_kmm.feature.cleaning_service.presenter.deep_cleaning_form_two.DeepCleaningFormTwoViewModel
import com.exquisite.a_mobile_kmm.feature.employee.data.repository.EmployeeRepositoryImpl
import com.exquisite.a_mobile_kmm.feature.employee.domain.repository.EmployeeRepository
import com.exquisite.a_mobile_kmm.feature.employee.domain.usecase.GetAgentBookingsUseCase
import com.exquisite.a_mobile_kmm.feature.employee.domain.usecase.GetAgentServiceCountsUseCase
import com.exquisite.a_mobile_kmm.feature.employee.domain.usecase.UpdateAgentBookingUseCase
import com.exquisite.a_mobile_kmm.feature.employee.domain.usecase.UpdateBookingImagesUseCase
import com.exquisite.a_mobile_kmm.feature.employee.presenter.booking.UpdateBookingViewModel
import com.exquisite.a_mobile_kmm.feature.employee.presenter.booking_details.EmployeeBookingDetailsViewModel
import com.exquisite.a_mobile_kmm.feature.employee.presenter.home.EmployeeHomeScreenViewModel
import com.exquisite.a_mobile_kmm.feature.home_and_ecommerce.data.local.data_source.ProductDataSource
import com.exquisite.a_mobile_kmm.feature.home_and_ecommerce.data.repository.EcommerceRepositoryImpl
import com.exquisite.a_mobile_kmm.feature.home_and_ecommerce.domain.repository.EcommerceRepository
import com.exquisite.a_mobile_kmm.feature.home_and_ecommerce.domain.usecase.CompletePaymentUseCase
import com.exquisite.a_mobile_kmm.feature.home_and_ecommerce.domain.usecase.CreateOrderUseCase
import com.exquisite.a_mobile_kmm.feature.home_and_ecommerce.domain.usecase.DebitFromWalletUseCase
import com.exquisite.a_mobile_kmm.feature.home_and_ecommerce.domain.usecase.GetAllProductsUseCase
import com.exquisite.a_mobile_kmm.feature.home_and_ecommerce.domain.usecase.GetAppProductsUseCase
import com.exquisite.a_mobile_kmm.feature.home_and_ecommerce.domain.usecase.GetProductsByCategoryUseCase
import com.exquisite.a_mobile_kmm.feature.home_and_ecommerce.domain.usecase.InitPaymentUseCase
import com.exquisite.a_mobile_kmm.feature.home_and_ecommerce.presenter.checkout_list.CheckoutListViewModel
import com.exquisite.a_mobile_kmm.feature.home_and_ecommerce.presenter.deliver_option.DeliverOptionViewModel
import com.exquisite.a_mobile_kmm.feature.home_and_ecommerce.presenter.home.HomeViewModel
import com.exquisite.a_mobile_kmm.feature.home_and_ecommerce.presenter.product_details.ProductDetailsViewModel
import com.exquisite.a_mobile_kmm.feature.home_and_ecommerce.presenter.product_listing.ProductListingViewModel
import com.exquisite.a_mobile_kmm.feature.home_and_ecommerce.presenter.product_search.ProductSearchViewModel
import com.exquisite.a_mobile_kmm.feature.janitorial.data.repository.JanitorialRepositoryImpl
import com.exquisite.a_mobile_kmm.feature.janitorial.domain.repository.JanitorialRepository
import com.exquisite.a_mobile_kmm.feature.janitorial.domain.usecase.CreateJanitorialUseCase
import com.exquisite.a_mobile_kmm.feature.janitorial.presenter.janitorial.JanitorialViewModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.data.repository.MobileToiletRepositoryImpl
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.domain.repository.MobileToiletRepository
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.domain.usecase.CheckToiletAvailabilityUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.domain.usecase.CompleteToiletPaymentUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.domain.usecase.DebitFromAccountUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.domain.usecase.GetEventTypeUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.domain.usecase.GetStandardToiletsListUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.domain.usecase.GetToiletPriceUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.domain.usecase.InitToiletPaymentUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.domain.usecase.RequestForConstructionUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.presenter.construction_mobile_toilet.ConstructionMobileToiletViewModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.presenter.event_toilet_checkout.EventToiletCheckoutViewModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.presenter.mobile_toilet_event_toilet_form_two.EventToiletFormViewModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.presenter.mobile_toilet_event_form_one.MobileToiletEventFormOneViewModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.presenter.mobile_toilet_event_form_three.MobileToiletFormThreeViewModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.data.repository.ToiletRentalRepositoryImpl
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.repository.ToiletRentalRepository
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.CompleteToiletRentalPaymentUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.GetOutsideLagosDestinationsUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.GetToiletAddonsUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.GetToiletLevelsUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.GetToiletQuoteUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.GetToiletZonesUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.InitToiletRentalPaymentUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.ToiletRentalViewModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.domain.usecase.RequestToiletPurchaseUseCase
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.buy.ToiletPurchaseViewModel
import com.exquisite.a_mobile_kmm.feature.order.data.repository.OrderRepositoryImpl
import com.exquisite.a_mobile_kmm.feature.order.domain.repository.OrderRepository
import com.exquisite.a_mobile_kmm.feature.order.domain.usecase.GetCustomerOrdersUseCase
import com.exquisite.a_mobile_kmm.feature.order.presenter.order_listing.OrderListingViewModel
import com.exquisite.a_mobile_kmm.feature.pest_control.data.repository.PestControlRepositoryImpl
import com.exquisite.a_mobile_kmm.feature.pest_control.domain.repository.PestControlRepository
import com.exquisite.a_mobile_kmm.feature.pest_control.domain.usecase.CompletePestControlPaymentUseCase
import com.exquisite.a_mobile_kmm.feature.pest_control.domain.usecase.DebitFromWalletPestControlUseCase
import com.exquisite.a_mobile_kmm.feature.pest_control.domain.usecase.GetPestControlPriceUseCase
import com.exquisite.a_mobile_kmm.feature.pest_control.domain.usecase.GetServiceListUseCase
import com.exquisite.a_mobile_kmm.feature.pest_control.domain.usecase.InitPestControlPaymentUseCase
import com.exquisite.a_mobile_kmm.feature.pest_control.domain.usecase.RequestCommercialPestControlUseCase
import com.exquisite.a_mobile_kmm.feature.pest_control.presenter.pest_control_commercial.PestControlCommercialViewModel
import com.exquisite.a_mobile_kmm.feature.pest_control.presenter.pest_control_residential_checkout.PestControlResidentialCheckoutViewModel
import com.exquisite.a_mobile_kmm.feature.pest_control.presenter.pest_control_residential_form.PestControlResidentialFormViewModel
import com.exquisite.a_mobile_kmm.feature.pest_control.presenter.pest_control_residential_form_two.ResidentialPestControlForm2ViewModel
import com.exquisite.a_mobile_kmm.feature.septic.data.repository.SepticRepositoryImpl
import com.exquisite.a_mobile_kmm.feature.septic.domain.repository.SepticRepository
import com.exquisite.a_mobile_kmm.feature.septic.domain.usecase.CompleteSepticPaymentUseCase
import com.exquisite.a_mobile_kmm.feature.septic.domain.usecase.DebitFromAccountSepticUseCase
import com.exquisite.a_mobile_kmm.feature.septic.domain.usecase.GetSepticTruckSizeUseCase
import com.exquisite.a_mobile_kmm.feature.septic.domain.usecase.InitSepticPaymentUseCase
import com.exquisite.a_mobile_kmm.feature.septic.domain.usecase.SendEnquiryUseCase
import com.exquisite.a_mobile_kmm.feature.septic.presenter.septic_commercial_form.SepticCommercialFormViewModel
import com.exquisite.a_mobile_kmm.feature.septic.presenter.septic_residential_checkout.SepticResidentialCheckoutViewModel
import com.exquisite.a_mobile_kmm.feature.septic.presenter.septic_residential_form.SepticResidentialFormViewModel
import com.exquisite.a_mobile_kmm.feature.septic.presenter.septic_residential_form2.SepticResidentialFormViewModel2
import com.exquisite.a_mobile_kmm.feature.profile_and_settings.data.repository.ProfileRepositoryImpl
import com.exquisite.a_mobile_kmm.feature.profile_and_settings.domain.repository.ProfileRepository
import com.exquisite.a_mobile_kmm.feature.profile_and_settings.domain.usecase.ChangePasswordUseCase
import com.exquisite.a_mobile_kmm.feature.profile_and_settings.domain.usecase.EditProfileUseCase
import com.exquisite.a_mobile_kmm.feature.profile_and_settings.domain.usecase.SubmitFeedbackUseCase
import com.exquisite.a_mobile_kmm.feature.profile_and_settings.presenter.feedback.FeedbackViewModel
import com.exquisite.a_mobile_kmm.feature.profile_and_settings.presenter.profile.ProfileViewModel
import com.exquisite.a_mobile_kmm.feature.profile_and_settings.presenter.profile_form.ProfileFormViewModel
import com.exquisite.a_mobile_kmm.feature.training.data.repository.TrainingRepositoryImpl
import com.exquisite.a_mobile_kmm.feature.training.domain.repository.TrainingRepository
import com.exquisite.a_mobile_kmm.feature.training.domain.usecase.CompleteEnrollTrainingUseCase
import com.exquisite.a_mobile_kmm.feature.training.domain.usecase.EnrollTrainingByAccountBalanceUseCase
import com.exquisite.a_mobile_kmm.feature.training.domain.usecase.GetActiveCoursesAndTrainingUseCase
import com.exquisite.a_mobile_kmm.feature.training.domain.usecase.InitEnrollTrainingUseCase
import com.exquisite.a_mobile_kmm.feature.training.presenter.training.TrainingViewModel
import com.exquisite.a_mobile_kmm.feature.training.presenter.training_checkout.TrainingCheckoutViewModel
import com.exquisite.a_mobile_kmm.feature.training.presenter.training_registration.TrainingRegistrationViewModel
import com.exquisite.a_mobile_kmm.feature.wallet.data.repository.WalletRepositoryImpl
import com.exquisite.a_mobile_kmm.feature.wallet.domain.repository.WalletRepository
import com.exquisite.a_mobile_kmm.feature.wallet.domain.usecase.CompleteTopUpAccountUseCase
import com.exquisite.a_mobile_kmm.feature.wallet.domain.usecase.GetCustomerBalanceUseCase
import com.exquisite.a_mobile_kmm.feature.wallet.domain.usecase.GetCustomerTransactionsUseCase
import com.exquisite.a_mobile_kmm.feature.wallet.domain.usecase.InitTopUpAccountUseCase
import com.exquisite.a_mobile_kmm.feature.wallet.presenter.wallet.WalletViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(platformModule, sharedModule)
    }
}

expect var platformModule: Module

val sharedModule: Module = module {

    // analytics
    single {
        AnalyticsTracker(
            provider = getOrNull<AnalyticsProvider>() ?: NoOpAnalyticsProvider,
            logEvents = isDebugBuild(),
        ).apply {
            registerSuperProperty(AnalyticsProps.ENVIRONMENT, if (isDebugBuild()) "debug" else "release")
        }
    }

    single { HttpClientFactory.createHttpClient(get(), ApiConfig.BASE_URL, get(), get()) }
    single { AMobileDataStore(get()) }

    // data source
    single { CartDataSource(get()) }
    single { CleaningServiceDataSource(get(), get(), get(), get()) }
    single { ProductDataSource(get(), get()) }

    //dao
    single { get<AppDatabase>().cartDao() }
    single { get<AppDatabase>().apartmentTypeDao() }
    single { get<AppDatabase>().cleaningTypeDao() }
    single { get<AppDatabase>().regionDao() }
    single { get<AppDatabase>().numberOfRoomsDao() }
    single { get<AppDatabase>().categoryProductDao() }
    single { get<AppDatabase>().productDao() }

    // database
    single<AppDatabase> {
        get<RoomDatabase.Builder<AppDatabase>>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
            .addMigrations(*ALL_MIGRATIONS)
            // ONLY use fallbackToDestructiveMigration in development
            // Remove this line before production or you'll lose user data!
            .fallbackToDestructiveMigrationOnDowngrade(true)
            .build()
    }

    //repository
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<EcommerceRepository> { EcommerceRepositoryImpl(get(), get()) }
    single<OrderRepository> { OrderRepositoryImpl(get()) }
    single<BookingRepository> { BookingRepositoryImpl(get()) }
    single<TrainingRepository> { TrainingRepositoryImpl(get()) }
    single<CleanersRegistrationRepository> { CleanersRegistrationRepositoryImpl(get()) }
    single<CleaningServiceRepository> { CleaningServiceRepositoryImpl(get(), get()) }
    single<MobileToiletRepository> { MobileToiletRepositoryImpl(get()) }
    single<ToiletRentalRepository> { ToiletRentalRepositoryImpl(get()) }
    single<JanitorialRepository> { JanitorialRepositoryImpl(get()) }
    single<PestControlRepository> { PestControlRepositoryImpl(get()) }
    single<SepticRepository> { SepticRepositoryImpl(get()) }
    single<AddressRepository> { AddressRepositoryImpl(get()) }
    single<ProfileRepository> { ProfileRepositoryImpl(get()) }
    single<WalletRepository> { WalletRepositoryImpl(get()) }
    single<EmployeeRepository> { EmployeeRepositoryImpl(get()) }

    //usecase
    single { InitRegisterUseCase(get()) }
    single { InitForgotPasswordUseCase(get()) }
    single { ResendOtpUseCase(get()) }
    single { LoginUseCase(get(), get(), get()) }
    single { CompleteForgotPasswordUseCase(get()) }
    single { CompleteRegisterUseCase(get()) }
    single { ValidateOtpUseCase(get()) }
    single { UploadFileUseCase(get()) }
    single { GetAppProductsUseCase(get()) }
    single { GetProductsByCategoryUseCase(get()) }
    single { GetAllProductsUseCase(get()) }
    single { CreateOrderUseCase(get()) }
    single { InitPaymentUseCase(get()) }
    single { DebitFromWalletUseCase(get()) }
    single { CompletePaymentUseCase(get()) }
    single { GetCustomerOrdersUseCase(get()) }
    single { GetCustomerBookingsUseCase(get()) }
    single { GetCleaningBookingUseCase(get()) }
    single { GetSepticBookingUseCase(get()) }
    single { GetPestControlBookingUseCase(get()) }
    single { GetToiletBookingUseCase(get()) }
    single { GetToiletRentalBookingUseCase(get()) }
    single { RateAndReviewUseCase(get()) }
    single { GetActiveCoursesAndTrainingUseCase(get()) }
    single { InitEnrollTrainingUseCase(get()) }
    single { CompleteEnrollTrainingUseCase(get()) }
    single { EnrollTrainingByAccountBalanceUseCase(get()) }
    single { RegisterCleanerUseCase(get()) }
    single { FindAllRegionsUseCase(get()) }
    single { FindLocationByRegionUseCase(get()) }
    single { FindApartmentTypeUseCase(get()) }
    single { FindCleaningTypeUseCase(get()) }
    single { FindNumberOfRoomsUseCase(get()) }
    single { GetCleaningPriceUseCase(get()) }
    single { DebitFromWalletDeepCleaningPaymentUseCase(get()) }
    single { InitDeepCleaningPaymentUseCase(get()) }
    single { CompleteDeepCleaningPaymentUseCase(get()) }
    single { GetBasicCleaningLocationsUseCase(get()) }
    single { CheckBasicCleaningEligibilityUseCase(get()) }
    single { GetBasicCleaningBreakdownUseCase(get()) }
    single { InitBasicCleaningPaymentUseCase(get()) }
    single { DebitFromWalletBasicCleaningPaymentUseCase(get()) }
    single { CompleteBasicCleaningPaymentUseCase(get()) }
    single { RequestForConstructionUseCase(get()) }
    single { InitToiletPaymentUseCase(get()) }
    single { GetToiletPriceUseCase(get()) }
    single { CompleteToiletPaymentUseCase(get()) }
    single { DebitFromAccountUseCase(get()) }
    single { GetStandardToiletsListUseCase(get()) }
    single { GetEventTypeUseCase(get()) }
    single { CheckToiletAvailabilityUseCase(get()) }
    single { GetToiletZonesUseCase(get()) }
    single { GetToiletLevelsUseCase(get()) }
    single { GetOutsideLagosDestinationsUseCase(get()) }
    single { GetToiletAddonsUseCase(get()) }
    single { GetToiletQuoteUseCase(get()) }
    single { InitToiletRentalPaymentUseCase(get()) }
    single { CompleteToiletRentalPaymentUseCase(get()) }
    single { RequestToiletPurchaseUseCase(get()) }
    single { CreateJanitorialUseCase(get()) }
    single { RequestCommercialPestControlUseCase(get()) }
    single { GetServiceListUseCase(get()) }
    single { GetPestControlPriceUseCase(get()) }
    single { DebitFromWalletPestControlUseCase(get()) }
    single { InitPestControlPaymentUseCase(get()) }
    single { CompletePestControlPaymentUseCase(get()) }
    single { GetSepticTruckSizeUseCase(get()) }
    single { InitSepticPaymentUseCase(get()) }
    single { DebitFromAccountSepticUseCase(get()) }
    single { SendEnquiryUseCase(get()) }
    single { CompleteSepticPaymentUseCase(get()) }
    single { GetAddressesUseCase(get())}
    single { UpdateAddressUseCase(get()) }
    single { CreateAddressUseCase(get()) }
    single { DeleteAddressUseCase(get()) }
    single { EditProfileUseCase(get()) }
    single { ChangePasswordUseCase(get()) }
    single { SubmitFeedbackUseCase(get()) }
    single { GetCustomerBalanceUseCase(get()) }
    single { GetCustomerTransactionsUseCase(get()) }
    single { InitTopUpAccountUseCase(get()) }
    single { CompleteTopUpAccountUseCase(get()) }
    single { CartUseCase(get()) }
    single { GetAgentServiceCountsUseCase(get()) }
    single { UpdateAgentBookingUseCase(get()) }
    single { UpdateBookingImagesUseCase(get()) }
    single { GetAgentBookingsUseCase(get()) }

    //viewModel
    viewModel { SignupViewModel(get()) }
    viewModel { LoginViewModel(get()) }
    viewModel { OtpViewModel(get(), get()) }
    viewModel { UploadImageViewModel(get(), get()) }
    viewModel { ForgotPasswordViewModel(get()) }
    viewModel { CreatePasswordViewModel(get()) }
    viewModel { HomeViewModel(get(), get(), get()) }
    viewModel { ProductListingViewModel(get()) }
    viewModel { ProductSearchViewModel(get()) }
    viewModel { ProductDetailsViewModel(get()) }
    viewModel { CheckoutListViewModel(get(), get(), get()) }
    viewModel { DeliverOptionViewModel(get(), get(), get(), get(), get()) }
    viewModel { OrderListingViewModel(get(), get()) }
    viewModel { BookingViewModel(get(),get()) }
    viewModel { BookingDetailsViewModel(get(), get(), get(), get(), get(), get(), get()) }
    viewModel { TrainingViewModel(get()) }
    viewModel { TrainingRegistrationViewModel() }
    viewModel { CleanersRegistrationViewModel(get(), get(), get()) }
    viewModel { CleaningServiceViewModel(get(), get()) }
    viewModel { DeepCleaningFormViewModel(get(), get(), get(), get(), get(), get(), get()) }
    viewModel { DeepCleaningFormTwoViewModel(get()) }
    viewModel { DeepCleaningCheckoutViewModel(get(), get(), get(), get()) }
    viewModel { BasicCleaningFormViewModel(get(), get(), get()) }
    viewModel { ConstructionMobileToiletViewModel(get(),get()) }
    viewModel { EventToiletCheckoutViewModel(get(), get(), get(),get()) }
    viewModel { EventToiletFormViewModel(get(), get()) }
    viewModel { JanitorialViewModel(get(),get(),get()) }
    viewModel { PestControlCommercialViewModel(get(),get()) }
    viewModel { PestControlResidentialFormViewModel(get(), get(), get(), get()) }
    viewModel { PestControlResidentialCheckoutViewModel(get(), get(), get(), get()) }
    viewModel { SepticResidentialFormViewModel(get()) }
    viewModel { SepticResidentialCheckoutViewModel(get(), get(), get(), get()) }
    viewModel { SepticCommercialFormViewModel(get(),get(),get()) }
    viewModel { AddressListViewModel(get(), get(), get()) }
    viewModel { AddressFormViewModel(get(), get(), get()) }
    viewModel { ProfileFormViewModel(get(), get(), get(),get()) }
    viewModel { WalletViewModel(get(), get(), get(), get(), get()) }
    viewModel { CartViewModel(get()) }
    viewModel { BasicCleaningFormTwoViewModel(get(), get(), get(), get()) }
    viewModel { BasicCleaningCheckoutViewModel(get(), get(), get(), get()) }
    viewModel { ResidentialPestControlForm2ViewModel(get(),get()) }
    viewModel { SepticResidentialFormViewModel2() }
    viewModel {TrainingRegistrationViewModel()}
    viewModel { TrainingCheckoutViewModel(get(), get(), get(), get()) }
    viewModel { MobileToiletEventFormOneViewModel(get()) }
    viewModel { MobileToiletFormThreeViewModel(get()) }
    viewModel { ToiletRentalViewModel(get(), get(), get(), get(), get(), get(), get()) }
    viewModel { ToiletPurchaseViewModel(get()) }
    viewModel { ProfileViewModel(get()) }
    viewModel { FeedbackViewModel(get()) }

    //employee view model
    viewModel { EmployeeHomeScreenViewModel(get(), get()) }
    viewModel { UpdateBookingViewModel(get(), get()) }
    viewModel { EmployeeBookingDetailsViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }

}
