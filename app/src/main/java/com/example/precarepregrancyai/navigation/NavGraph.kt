package com.example.precarepregrancyai.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.precarepregrancyai.ui.screens.*

object Routes {
    const val SPLASH = "splash"
    const val PERMISSIONS = "permissions"
    const val LOGIN = "login"
    const val SIGN_UP = "sign_up"
    const val FORGOT_PASSWORD = "forgot_password"
    const val HOME = "home"
    const val ANALYSIS_RESULT = "analysis_result"
    const val AI_DECISION = "ai_decision"
    const val BOOK_DOCTOR = "book_doctor"
    const val APPOINTMENT_CONFIRMED = "appointment_confirmed"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val MAYA_CHAT = "maya_chat"
    const val HEALTH_TRACKING = "health_tracking"
    const val EMERGENCY_CONTACTS = "emergency_contacts"
    const val EMERGENCY_STATUS = "emergency_status"
}

@Composable
fun PreCareNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onNavigateNext = {
                    navController.navigate(Routes.PERMISSIONS) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.PERMISSIONS) {
            PermissionsScreen(
                onContinue = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.PERMISSIONS) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onSignInSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToSignUp = {
                    navController.navigate(Routes.SIGN_UP)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(Routes.FORGOT_PASSWORD)
                }
            )
        }

        composable(Routes.SIGN_UP) {
            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SIGN_UP) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SIGN_UP) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onBack = { navController.popBackStack() },
                onResetSuccess = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToProfile = {
                    navController.navigate(Routes.PROFILE)
                },
                onStartAnalysis = {
                    navController.navigate(Routes.ANALYSIS_RESULT)
                },
                onNavigateToHealthTracking = {
                    navController.navigate(Routes.HEALTH_TRACKING)
                },
                onNavigateToChat = {
                    navController.navigate(Routes.MAYA_CHAT)
                }
            )
        }

        composable(Routes.ANALYSIS_RESULT) {
            AnalysisResultScreen(
                onBack = { navController.popBackStack() },
                onViewAiDecision = { navController.navigate(Routes.AI_DECISION) }
            )
        }

        composable(Routes.AI_DECISION) {
            AiHealthDecisionScreen(
                onBack = { navController.popBackStack() },
                onBookDoctor = { navController.navigate(Routes.BOOK_DOCTOR) },
                onEmergencyCall = { navController.navigate(Routes.EMERGENCY_STATUS) },
                onViewAppointmentDetails = { navController.navigate(Routes.EMERGENCY_STATUS) },
                onMaybeLater = { navController.navigate(Routes.HOME) }
            )
        }

        composable(Routes.BOOK_DOCTOR) {
            BookDoctorScreen(
                onBack = { navController.popBackStack() },
                onDoctorSelected = { doctor ->
                    navController.navigate("${Routes.APPOINTMENT_CONFIRMED}/${doctor.name}")
                }
            )
        }

        composable(
            route = "${Routes.APPOINTMENT_CONFIRMED}/{doctorName}",
            arguments = listOf(navArgument("doctorName") { type = NavType.StringType })
        ) { backStackEntry ->
            val doctorName = backStackEntry.arguments?.getString("doctorName") ?: "Dr. Ananya Sharma"
            AppointmentConfirmedScreen(
                doctorName = doctorName,
                onGoToDashboard = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) },
                onEmergencyContactsClick = { navController.navigate(Routes.EMERGENCY_CONTACTS) }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onNavigateToAbout = { navController.navigate(Routes.ABOUT) },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ABOUT) {
            AboutAppScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MAYA_CHAT) {
            MayaChatScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.HEALTH_TRACKING) {
            HealthTrackingScreen(
                onBack = { navController.popBackStack() },
                onNavigateToAnalysis = { navController.navigate(Routes.HOME) }
            )
        }

        composable(Routes.EMERGENCY_CONTACTS) {
            EmergencyContactsScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.EMERGENCY_STATUS) {
            EmergencyStatusScreen(
                onBack = { navController.popBackStack() },
                onCallContact = { /* Call contact */ },
                onSosCall = { /* SOS Call */ }
            )
        }
    }
}
