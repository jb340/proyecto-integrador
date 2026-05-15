package com.example.proyectointegrador.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proyectointegrador.core.Routes
import com.example.proyectointegrador.ui.auth.LoginScreen
import com.example.proyectointegrador.ui.auth.RegisterScreen
import com.example.proyectointegrador.ui.camera.CameraScreen
import com.example.proyectointegrador.ui.reports.create.CreateReportScreen
import com.example.proyectointegrador.ui.reports.detail.ReportDetailScreen
import com.example.proyectointegrador.ui.reports.list.ReportListScreen

private const val PHOTO_PATH_KEY = "photoPath"

@Composable
fun AppNavHost(
    startDestination: String,
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.REPORT_LIST) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Routes.REPORT_LIST) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.REPORT_LIST) {
            ReportListScreen(
                onCreateReport = { navController.navigate(Routes.REPORT_CREATE) },
                onOpenReport = { id -> navController.navigate(Routes.reportDetail(id)) },
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REPORT_LIST) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.REPORT_CREATE) { backStackEntry ->
            val photoPathFlow = remember(backStackEntry) {
                backStackEntry.savedStateHandle.getStateFlow<String?>(PHOTO_PATH_KEY, null)
            }
            val photoPath by photoPathFlow.collectAsStateWithLifecycle()

            CreateReportScreen(
                photoPath = photoPath,
                onPhotoConsumed = {
                    backStackEntry.savedStateHandle[PHOTO_PATH_KEY] = null
                },
                onOpenCamera = { navController.navigate(Routes.CAMERA) },
                onBack = { navController.popBackStack() },
                onReportCreated = {
                    navController.popBackStack(Routes.REPORT_LIST, inclusive = false)
                }
            )
        }

        composable(
            route = Routes.REPORT_DETAIL,
            arguments = listOf(navArgument(Routes.REPORT_DETAIL_ARG) { type = NavType.StringType })
        ) {
            ReportDetailScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.CAMERA) {
            CameraScreen(
                onPhotoCaptured = { path ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(PHOTO_PATH_KEY, path)
                    navController.popBackStack()
                },
                onCancel = { navController.popBackStack() }
            )
        }
    }
}
