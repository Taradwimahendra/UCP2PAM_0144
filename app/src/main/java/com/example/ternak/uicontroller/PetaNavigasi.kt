package com.example.ternak.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternak.AplikasiTernak
import com.example.ternak.uicontroller.route.DestinasiDetail
import com.example.ternak.uicontroller.route.DestinasiEdit
import com.example.ternak.uicontroller.route.DestinasiEntry
import com.example.ternak.uicontroller.route.DestinasiHome
import com.example.ternak.uicontroller.route.DestinasiLogin
import com.example.ternak.uicontroller.route.DestinasiRegister
import com.example.ternak.uicontroller.route.DestinasiWelcome
import com.example.ternak.uicontroller.view.DetailTernakScreen
import com.example.ternak.uicontroller.view.EditTernakScreen
import com.example.ternak.uicontroller.view.EntryTernakScreen
import com.example.ternak.uicontroller.view.HomeScreen
import com.example.ternak.uicontroller.view.LoginScreen
import com.example.ternak.uicontroller.view.RegisterScreen
import com.example.ternak.uicontroller.view.WelcomeScreen

@Composable
fun TernakKUApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    HostNavigasi(navController = navController, modifier = modifier)
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as AplikasiTernak
    val startDest = if (!app.container.sessionManager.fetchAuthToken().isNullOrEmpty()) {
        DestinasiHome.route
    } else {
        DestinasiWelcome.route
    }

    NavHost(
        navController = navController,
        startDestination = startDest,
        modifier = modifier
    ) {
        composable(DestinasiWelcome.route) {
            WelcomeScreen(
                onNavigateToLogin = { navController.navigate(DestinasiLogin.route) },
                onNavigateToRegister = { navController.navigate(DestinasiRegister.route) }
            )
        }
        composable(DestinasiLogin.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiWelcome.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }
        composable(DestinasiRegister.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiRegister.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(DestinasiLogin.route)
                }
            )
        }
        composable(DestinasiHome.route) {
            HomeScreen(
                navigateToItemEntry = { navController.navigate(DestinasiEntry.route) },
                navigateToItemUpdate = {
                    navController.navigate("${DestinasiDetail.route}/$it")
                },
                onLogout = {
                    navController.navigate(DestinasiWelcome.route) {
                        popUpTo(DestinasiHome.route) { inclusive = true }
                    }
                }
            )
        }
        composable(DestinasiEntry.route) {
            EntryTernakScreen(
                navigateBack = { navController.navigate(DestinasiHome.route) }
            )
        }
        composable(
            DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailTernakScreen(
                navigateToEditItem = { navController.navigate("${DestinasiEdit.route}/$it") },
                navigateBack = { navController.navigate(DestinasiHome.route) }
            )
        }
        composable(
            DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditTernakScreen(
                navigateBack = { navController.navigate(DestinasiHome.route) },
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}