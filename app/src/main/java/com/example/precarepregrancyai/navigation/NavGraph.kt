package com.example.precarepregrancyai.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.precarepregrancyai.PreCareApplication
import com.example.precarepregrancyai.ui.screens.*

object Routes {
    const val SPLASH = "splash"
    const val PERMISSIONS = "permissions"
    const val LOGIN = "login"
    const val SIGN_UP = "sign_up"
    const val FORGOT_PASSWORD = "forgot_password"
    const val HOME = "home"
    const val ANALYSIS_RESULT = "analysis_result/{reportId}"
    const val AI_DECISION = "ai_decision/{reportId}"
    const val BOOK_DOCTOR = "book_doctor?replacesReport={replacesReport}"

    /** [replacesReport]: report whose auto-scheduled visit this booking replaces, if any. */
    fun bookDoctor(replacesReport: String? = null) =
        if (replacesReport == null) "book_doctor" else "book_doctor?replacesReport=$replacesReport"
    const val APPOINTMENT = "appointment/{appointmentId}"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val MAYA_CHAT = "maya_chat"
    const val HEALTH_TRACKING = "health_tracking"
    const val EMERGENCY_CONTACTS = "emergency_contacts"
    const val EMERGENCY_STATUS = "emergency_status"

    fun analysis(reportId: String) = "analysis_result/$reportId"
    fun decision(reportId: String) = "ai_decision/$reportId"
    fun appointment(appointmentId: String) = "appointment/$appointmentId"

    /** Screens reachable without signing in. */
    val PUBLIC = setOf(SPLASH, PERMISSIONS, LOGIN, SIGN_UP, FORGOT_PASSWORD)
}

@Composable
fun PreCareNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val container = (LocalContext.current.applicationContext as PreCareApplication).container
    val signedIn by container.session.signedIn.collectAsStateWithLifecycle()

    // Session ended (logout, or refresh token expired/revoked): go back to sign-in from anywhere.
    LaunchedEffect(signedIn) {
        val current = navController.currentDestination?.route
        if (!signedIn && current != null && current !in Routes.PUBLIC) {
            navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
        }
    }

    fun goHome() = navController.navigate(Routes.HOME) { popUpTo(0) { inclusive = true } }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onNavigateNext = {
                    // Ignore a second call (tap + timer) once we've left the splash.
                    if (navController.currentDestination?.route == Routes.SPLASH) {
                        val next = when {
                            !container.preferences.permissionsAsked -> Routes.PERMISSIONS
                            container.session.signedIn.value -> Routes.HOME
                            else -> Routes.LOGIN
                        }
                        navController.navigate(next) { popUpTo(Routes.SPLASH) { inclusive = true } }
                    }
                }
            )
        }

        composable(Routes.PERMISSIONS) {
            PermissionsScreen(
                onContinue = {
                    container.preferences.permissionsAsked = true
                    val next = if (container.session.signedIn.value) Routes.HOME else Routes.LOGIN
                    navController.navigate(next) { popUpTo(Routes.PERMISSIONS) { inclusive = true } }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onSignInSuccess = { goHome() },
                onNavigateToSignUp = { navController.navigate(Routes.SIGN_UP) },
                onNavigateToForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) }
            )
        }

        composable(Routes.SIGN_UP) {
            SignUpScreen(
                onSignUpSuccess = { goHome() },
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) { popUpTo(Routes.SIGN_UP) { inclusive = true } }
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
                onNavigateToProfile = { navController.navigate(Routes.PROFILE) },
                onReportAnalyzed = { id -> navController.navigate(Routes.analysis(id)) },
                onOpenReport = { id -> navController.navigate(Routes.analysis(id)) },
                onOpenAppointment = { id -> navController.navigate(Routes.appointment(id)) },
                onNavigateToHealthTracking = { navController.navigate(Routes.HEALTH_TRACKING) },
                onNavigateToChat = { navController.navigate(Routes.MAYA_CHAT) },
                onNavigateToEmergency = { navController.navigate(Routes.EMERGENCY_STATUS) },
                onBookDoctor = { navController.navigate(Routes.bookDoctor()) }
            )
        }

        composable(
            route = Routes.ANALYSIS_RESULT,
            arguments = listOf(navArgument("reportId") { type = NavType.StringType })
        ) { entry ->
            val reportId = entry.arguments?.getString("reportId").orEmpty()
            AnalysisResultScreen(
                reportId = reportId,
                onBack = { navController.popBackStack() },
                onViewAiDecision = { navController.navigate(Routes.decision(reportId)) }
            )
        }

        composable(
            route = Routes.AI_DECISION,
            arguments = listOf(navArgument("reportId") { type = NavType.StringType })
        ) { entry ->
            val reportId = entry.arguments?.getString("reportId").orEmpty()
            AiHealthDecisionScreen(
                reportId = reportId,
                onBack = { navController.popBackStack() },
                onBookDoctor = { navController.navigate(Routes.bookDoctor(reportId)) },
                onOpenEmergency = { navController.navigate(Routes.EMERGENCY_STATUS) },
                onOpenAppointment = { id -> navController.navigate(Routes.appointment(id)) },
                onDone = { goHome() }
            )
        }

        composable(
            route = Routes.BOOK_DOCTOR,
            arguments = listOf(navArgument("replacesReport") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { entry ->
            BookDoctorScreen(
                replacesReportId = entry.arguments?.getString("replacesReport"),
                onBack = { navController.popBackStack() },
                onBooked = { id ->
                    navController.navigate(Routes.appointment(id)) {
                        popUpTo(Routes.BOOK_DOCTOR) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.APPOINTMENT,
            arguments = listOf(navArgument("appointmentId") { type = NavType.StringType })
        ) { entry ->
            AppointmentConfirmedScreen(
                appointmentId = entry.arguments?.getString("appointmentId").orEmpty(),
                onGoToDashboard = { goHome() }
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
                    navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                }
            )
        }

        composable(Routes.ABOUT) {
            AboutAppScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.MAYA_CHAT) {
            MayaChatScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.HEALTH_TRACKING) {
            HealthTrackingScreen(
                onBack = { navController.popBackStack() },
                onNavigateToAnalysis = { navController.popBackStack(Routes.HOME, inclusive = false) }
            )
        }

        composable(Routes.EMERGENCY_CONTACTS) {
            EmergencyContactsScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.EMERGENCY_STATUS) {
            EmergencyStatusScreen(
                onBack = { navController.popBackStack() },
                onManageContacts = { navController.navigate(Routes.EMERGENCY_CONTACTS) }
            )
        }
    }
}
