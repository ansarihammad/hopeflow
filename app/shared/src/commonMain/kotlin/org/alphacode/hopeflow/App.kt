
package org.alphacode.hopeflow

import androidx.compose.runtime.*
import org.alphacode.hopeflow.data.FirebaseService
import org.alphacode.hopeflow.models.NGOInfo
import org.alphacode.hopeflow.ui.HopeFlowTheme
import org.alphacode.hopeflow.ui.Screen
import org.alphacode.hopeflow.ui.screens.*
import org.alphacode.hopeflow.ui.screens.NearbyNGOScreen
import org.alphacode.hopeflow.models.User
import org.alphacode.hopeflow.ui.screens.DonateWizardScreen

@Composable
fun App() {
    val firebaseService = remember { FirebaseService() }
    val currentUser by firebaseService.currentUser.collectAsState()

    var currentScreen by remember {
        mutableStateOf(Screen.LANDING_LOGIN)
    }

    var selectedNGO by remember {
        mutableStateOf<NGOInfo?>(null)
    }

    LaunchedEffect(firebaseService) {
        firebaseService.restoreSession()
            .onSuccess { restoredUser ->
                if (restoredUser != null) {
                    currentScreen = if (restoredUser.userType == "NGO") {
                        Screen.NGO_DASHBOARD
                    } else {
                        Screen.DONOR_HOME
                    }
                }
            }
            .onFailure { error ->
                println("Could not restore saved session: ${error.message}")
            }
    }

    HopeFlowTheme {
        when (currentScreen) {

            Screen.LANDING_LOGIN -> LandingAndLoginScreen(
                firebaseService = firebaseService,
                onNavigate = { currentScreen = it },
                onLoginSuccess = {
                    currentScreen =
                        if (currentUser?.userType == "NGO") {
                            Screen.NGO_DASHBOARD
                        } else {
                            Screen.DONOR_HOME
                        }
                }
            )

            Screen.DONOR_REGISTER -> DonorRegisterScreen(
                firebaseService = firebaseService,
                onNavigate = { currentScreen = it }
            )

            Screen.NGO_REGISTER -> NGORegisterScreen(
                firebaseService = firebaseService,
                onNavigate = { currentScreen = it }
            )

            Screen.FORGOT_PASSWORD -> ForgotPasswordScreen(
                firebaseService = firebaseService,
                onNavigate = { currentScreen = it }
            )

            Screen.DONOR_HOME -> DonorHomeScreen(
                firebaseService = firebaseService,
                user = currentUser,
                onNavigate = { currentScreen = it },
                onSelectNGO = { selectedNGO = it },
                onLogout = {
                    firebaseService.signOut()
                    currentScreen = Screen.LANDING_LOGIN
                }
            )

            Screen.NEARBY_NGOS -> NearbyNGOScreen(
                firebaseService = firebaseService,
                user = currentUser,
                onNavigate = { currentScreen = it },
                onSelectNGO = { selectedNGO = it },
                onLogout = {
                    firebaseService.signOut()
                    currentScreen = Screen.LANDING_LOGIN
                }
            )

            Screen.DONOR_HOME -> DonorHomeScreen(
                firebaseService = firebaseService,
                user = currentUser,
                onNavigate = { currentScreen = it },
                onSelectNGO = { selectedNGO = it },
                onLogout = {
                    firebaseService.signOut()
                    currentScreen = Screen.LANDING_LOGIN
                }
            )

            Screen.DONOR_DONATE -> DonateWizardScreen(
                firebaseService = firebaseService,
                user = currentUser,
                selectedNGO = selectedNGO,
                onNavigate = { currentScreen = it },
                onLogout = {
                    firebaseService.signOut()
                    currentScreen = Screen.LANDING_LOGIN
                }
            )

            Screen.DONOR_DONATIONS -> DonorHistoryScreen(
                firebaseService = firebaseService,
                user = currentUser,
                currentScreen = currentScreen,
                onNavigate = { currentScreen = it },
                onLogout = {
                    firebaseService.signOut()
                    currentScreen = Screen.LANDING_LOGIN
                }
            )

            Screen.DONOR_REQUESTS -> DonorRequestsScreen(
                firebaseService = firebaseService,
                user = currentUser,
                onNavigate = { currentScreen = it },
                onLogout = {
                    firebaseService.signOut()
                    currentScreen = Screen.LANDING_LOGIN
                }
            )


            Screen.DONOR_PROFILE -> DonorProfileScreen(
                firebaseService = firebaseService,
                user = currentUser,
                onNavigate = { currentScreen = it },
                onLogout = {
                    firebaseService.signOut()
                    currentScreen = Screen.LANDING_LOGIN
                }
            )

            Screen.NGO_DASHBOARD -> NGODashboardScreen(
                firebaseService = firebaseService,
                user = currentUser,
                onNavigate = { currentScreen = it },
                onLogout = {
                    firebaseService.signOut()
                    currentScreen = Screen.LANDING_LOGIN
                }
            )

            Screen.NGO_ADD_POST -> NGOAddPostScreen(
                firebaseService = firebaseService,
                user = currentUser,
                onNavigate = { currentScreen = it },
                onLogout = {
                    firebaseService.signOut()
                    currentScreen = Screen.LANDING_LOGIN
                }
            )

            Screen.NGO_REQUESTS -> NGORequestsScreen(
                firebaseService = firebaseService,
                user = currentUser,
                onNavigate = { currentScreen = it },
                onLogout = {
                    firebaseService.signOut()
                    currentScreen = Screen.LANDING_LOGIN
                }
            )

            Screen.NGO_DONATIONS -> NGODonationsHistoryScreen(
                firebaseService = firebaseService,
                user = currentUser,
                onNavigate = { currentScreen = it },
                onLogout = {
                    firebaseService.signOut()
                    currentScreen = Screen.LANDING_LOGIN
                }
            )

            Screen.NGO_PROFILE -> NGOProfileScreen(
                firebaseService = firebaseService,
                user = currentUser,
                onNavigate = { currentScreen = it },
                onLogout = {
                    firebaseService.signOut()
                    currentScreen = Screen.LANDING_LOGIN
                }
            )
        }
    }
}