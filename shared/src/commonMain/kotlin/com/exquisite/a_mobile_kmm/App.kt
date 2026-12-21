package com.exquisite.a_mobile_kmm

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.exquisite.a_mobile_kmm.core.analytics.AnalyticsEvents
import com.exquisite.a_mobile_kmm.core.analytics.AnalyticsProps
import com.exquisite.a_mobile_kmm.core.analytics.AnalyticsTracker
import com.exquisite.a_mobile_kmm.core.database.datastore.AMobileDataStore
import com.exquisite.a_mobile_kmm.core.network.SessionEvents
import com.exquisite.a_mobile_kmm.core.nav.AuthNav
import com.exquisite.a_mobile_kmm.core.nav.AuthenticationNavigation
import com.exquisite.a_mobile_kmm.core.nav.DashboardNav
import com.exquisite.a_mobile_kmm.core.nav.DashboardNavigation
import com.exquisite.a_mobile_kmm.core.nav.EmployeeDashboardNav
import com.exquisite.a_mobile_kmm.core.nav.EmployeeDashboardNavigation
import com.exquisite.a_mobile_kmm.core.nav.Login
import com.exquisite.a_mobile_kmm.core.nav.Splash
import com.exquisite.a_mobile_kmm.core.theme.AMobileTheme
import com.exquisite.a_mobile_kmm.core.update.AppUpdatePrompt
import com.exquisite.a_mobile_kmm.core.network.Result
import com.exquisite.a_mobile_kmm.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun App() {
    AMobileTheme {

        val navController = rememberNavController()
        val scope = rememberCoroutineScope()
        val dataStore: AMobileDataStore = koinInject()
        val analytics: AnalyticsTracker = koinInject()
        val authRepository: AuthRepository = koinInject()

        fun logout(from: Any) {
            scope.launch {
                // Invalidate the session on the server (token is still present at this point).
                // Best effort: local logout proceeds even if the call fails or times out.
                try {
                    withTimeoutOrNull(10_000) {
                        when (val result = authRepository.logout().first()) {
                            is Result.Success -> println("App: logout -> ${result.data.responseCode} ${result.data.responseMessage}")
                            is Result.Exception -> println("App: logout failed: ${result.exception.message}")
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    println("App: logout failed: ${e.message}")
                }
                analytics.track(AnalyticsEvents.LOGGED_OUT)
                analytics.reset()
                dataStore.saveHasLoggedIn(false)
                dataStore.saveRole("")
                navController.navigate(AuthNav) {
                    popUpTo(from) { inclusive = true }
                }
            }
        }

        // Auth start destination - set once and stable
        val authStartDestination = remember { mutableStateOf<Any>(Splash) }
        var userRole by remember { mutableStateOf<String?>(null) }

        // Determine initial start destination - set once and never changes
        val initialStartDestination = remember {
            mutableStateOf<Any?>(null)
        }

        LaunchedEffect(Unit) {
            try {
                // Read initial values once using first() instead of collect()
                // This avoids iOS Flow collection issues
                println("App: Reading initial data...")

                val loggedIn = try {
                    dataStore.hasLoggedIn().first() ?: false
                } catch (e: Exception) {
                    println("App: Error reading hasLoggedIn: ${e.message}")
                    false
                }

                val role = try {
                    dataStore.getRole().first()
                } catch (e: Exception) {
                    println("App: Error reading role: ${e.message}")
                    null
                }

                println("App: hasLoggedIn: $loggedIn")
                println("App: role: $role")

                userRole = role

                // Returning user: re-identify so this session is linked to their person profile
                if (loggedIn && !role.isNullOrEmpty()) {
                    val userId = dataStore.getUserId().first()
                    if (userId.isNotBlank()) {
                        analytics.identify(
                            userId,
                            mapOf(
                                "email" to dataStore.getUserEmail().first(),
                                "name" to dataStore.getCustomerName().first(),
                                AnalyticsProps.ROLE to role,
                            )
                        )
                    }
                }

                // Set auth start destination (for nested AuthenticationNavigation)
                authStartDestination.value = when {
                    role == "CUSTOMER" -> Login
                    role.isNullOrEmpty() -> Splash
                    else -> Login
                }

                // Set main start destination
                initialStartDestination.value = if (loggedIn && !role.isNullOrEmpty()) {
                    when (role) {
                        "CUSTOMER" -> DashboardNav
                        "EMPLOYEE", "AGENT" -> EmployeeDashboardNav
                        else -> {
                            // Unknown role - log and redirect to auth
                            println("App: WARNING - Unknown role '$role', redirecting to auth")
                            AuthNav
                        }
                    }
                } else {
                    AuthNav
                }

                println("App: authStartDestination set to ${authStartDestination.value}")
                println("App: initialStartDestination set to ${initialStartDestination.value}")

            } catch (e: Exception) {
                println("App: Error in LaunchedEffect: ${e.message}")
                e.printStackTrace()
                // Fallback to default navigation
                authStartDestination.value = Splash
                initialStartDestination.value = AuthNav
            }
        }

        // Ends the session locally and returns the user to login. Email is kept by clearAllData().
        suspend fun endSessionAndGoToLogin() {
            println("App: ending expired session")
            analytics.reset()
            dataStore.clearAllData()
            authStartDestination.value = Login
            userRole = null
            navController.navigate(AuthNav) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }

        // Central handling for "Invalid or Expired Session" (responseCode 92), from any API call.
        // Shows a message first; the session is ended when the user taps OK.
        var showSessionEndedDialog by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            SessionEvents.expired.collect {
                // Ignore if there is no active session (already handled, or user logged out).
                if (dataStore.getAuthorization().first().isBlank()) return@collect
                showSessionEndedDialog = true
            }
        }

        // Wait for initial data to load
        if (initialStartDestination.value == null) {
            return@AMobileTheme
        }

        NavHost(
            navController = navController,
            startDestination = initialStartDestination.value!!
        ) {

            composable<AuthNav> {
                AuthenticationNavigation(
                    goToDashboard = {
                        navController.navigate(DashboardNav) {
                            popUpTo(AuthNav) { inclusive = true }
                        }
                    },
                    goToEmployeeDashboard = {
                        navController.navigate(EmployeeDashboardNav) {
                            popUpTo(AuthNav) { inclusive = true }
                        }
                    },
                    startDestination = authStartDestination.value
                )
            }
            composable<DashboardNav> {
                DashboardNavigation(
                    onLogout = { logout(DashboardNav) }
                )
            }

            composable<EmployeeDashboardNav> {
                EmployeeDashboardNavigation(
                    onLogout = { logout(EmployeeDashboardNav) }
                )
            }
        }

        if (showSessionEndedDialog) {
            AlertDialog(
                onDismissRequest = { /* must confirm */ },
                title = { Text("Session ended") },
                text = { Text("Your session has ended. Please log in again.") },
                confirmButton = {
                    TextButton(onClick = {
                        showSessionEndedDialog = false
                        scope.launch { endSessionAndGoToLogin() }
                    }) {
                        Text("OK")
                    }
                }
            )
        }

        AppUpdatePrompt()
    }
}