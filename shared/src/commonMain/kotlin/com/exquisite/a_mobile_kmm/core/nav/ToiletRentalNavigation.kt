package com.exquisite.a_mobile_kmm.core.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.ToiletRentalViewModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.buy.PurchaseGalleryStepScreen
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.buy.PurchaseRequestStepScreen
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.buy.PurchaseUnitStepScreen
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.buy.ToiletPurchaseViewModel
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.step1_service.RentalServiceStepScreen
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.step2_tier.RentalTierStepScreen
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.step3_location.RentalLocationStepScreen
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.step4_dates.RentalDatesStepScreen
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.step5_quote.RentalQuoteStepScreen
import com.exquisite.a_mobile_kmm.feature.mobile_toilet.toilet_rental.presenter.step6_checkout.RentalCheckoutStepScreen
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel

// region Routes

@Serializable
object ToiletRentalGraph

@Serializable
object ToiletRentalService

@Serializable
object ToiletRentalTier

@Serializable
object ToiletRentalLocation

@Serializable
object ToiletRentalDates

@Serializable
object ToiletRentalQuote

@Serializable
object ToiletRentalCheckout

@Serializable
object ToiletPurchaseGallery

@Serializable
object ToiletPurchaseUnit

@Serializable
object ToiletPurchaseRequest

// endregion

/**
 * The toilet rental (6 steps) and buy (4 steps) flows. All steps share one [ToiletRentalViewModel]
 * scoped to the [ToiletRentalGraph] back-stack entry, so form state survives
 * moving between steps and is cleared when the flow is left.
 */
fun NavGraphBuilder.toiletRentalGraph(navController: NavHostController) {
    navigation<ToiletRentalGraph>(startDestination = ToiletRentalService) {

        composable<ToiletRentalService> { entry ->
            RentalServiceStepScreen(
                viewModel = entry.rentalViewModel(navController),
                goBack = { navController.popBackStack() },
                goToNext = { navController.navigate(ToiletRentalTier) },
                goToBuy = { navController.navigate(ToiletPurchaseGallery) }
            )
        }

        composable<ToiletRentalTier> { entry ->
            RentalTierStepScreen(
                viewModel = entry.rentalViewModel(navController),
                goBack = { navController.popBackStack() },
                goToNext = { navController.navigate(ToiletRentalLocation) }
            )
        }

        composable<ToiletRentalLocation> { entry ->
            RentalLocationStepScreen(
                viewModel = entry.rentalViewModel(navController),
                goBack = { navController.popBackStack() },
                goToNext = { navController.navigate(ToiletRentalDates) }
            )
        }

        composable<ToiletRentalDates> { entry ->
            RentalDatesStepScreen(
                viewModel = entry.rentalViewModel(navController),
                goBack = { navController.popBackStack() },
                goToTier = { navController.popBackStack(ToiletRentalTier, inclusive = false) },
                goToNext = { navController.navigate(ToiletRentalQuote) { launchSingleTop = true } }
            )
        }

        composable<ToiletRentalQuote> { entry ->
            RentalQuoteStepScreen(
                viewModel = entry.rentalViewModel(navController),
                goBack = { navController.popBackStack() },
                editDates = { navController.popBackStack(ToiletRentalDates, inclusive = false) },
                editLocation = { navController.popBackStack(ToiletRentalLocation, inclusive = false) },
                goToContactUs = { navController.navigate(ContactUs) },
                goToNext = { navController.navigate(ToiletRentalCheckout) }
            )
        }

        composable<ToiletRentalCheckout> { entry ->
            RentalCheckoutStepScreen(
                viewModel = entry.rentalViewModel(navController),
                savedStateHandle = entry.savedStateHandle,
                goBack = { navController.popBackStack() },
                goToWebView = { url -> navController.navigate(WebViewUrl(url)) },
                goToSuccess = { title, message, buttonText ->
                    navController.navigate(Success(message, title, buttonText, false)) {
                        // Booking is done — drop the rental flow from the back stack.
                        popUpTo<ToiletRentalGraph> { inclusive = true }
                    }
                }
            )
        }

        // region Buy flow (4 steps: service → gallery → unit → request)

        composable<ToiletPurchaseGallery> { entry ->
            PurchaseGalleryStepScreen(
                viewModel = entry.purchaseViewModel(navController),
                goBack = { navController.popBackStack() },
                goToNext = { navController.navigate(ToiletPurchaseUnit) }
            )
        }

        composable<ToiletPurchaseUnit> { entry ->
            PurchaseUnitStepScreen(
                viewModel = entry.purchaseViewModel(navController),
                goBack = { navController.popBackStack() },
                goToNext = { navController.navigate(ToiletPurchaseRequest) }
            )
        }

        composable<ToiletPurchaseRequest> { entry ->
            PurchaseRequestStepScreen(
                viewModel = entry.purchaseViewModel(navController),
                goBack = { navController.popBackStack() },
                changeUnit = { navController.popBackStack(ToiletPurchaseUnit, inclusive = false) },
                goToSuccess = { title, message, buttonText ->
                    navController.navigate(Success(message, title, buttonText, false)) {
                        popUpTo<ToiletRentalGraph> { inclusive = true }
                    }
                }
            )
        }

        // endregion
    }
}

@Composable
private fun NavBackStackEntry.purchaseViewModel(navController: NavHostController): ToiletPurchaseViewModel {
    val graphEntry = remember(this) { navController.getBackStackEntry<ToiletRentalGraph>() }
    return koinViewModel(viewModelStoreOwner = graphEntry)
}

@Composable
private fun NavBackStackEntry.rentalViewModel(navController: NavHostController): ToiletRentalViewModel {
    val graphEntry = remember(this) { navController.getBackStackEntry<ToiletRentalGraph>() }
    return koinViewModel(viewModelStoreOwner = graphEntry)
}
