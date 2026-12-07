package com.example.ternakku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.uicontroller.routes.DestinasiDetail
import com.example.ternakku.uicontroller.routes.DestinasiEdit
import com.example.ternakku.uicontroller.routes.DestinasiEntry
import com.example.ternakku.uicontroller.routes.DestinasiHome
import com.example.ternakku.uicontroller.routes.DestinasiLogin
import com.example.ternakku.uicontroller.routes.DestinasiRegister
import com.example.ternakku.view.DetailHewanScreen
import com.example.ternakku.view.EditHewanScreen
import com.example.ternakku.view.EntryHewanScreen
import com.example.ternakku.view.HomeScreen
import com.example.ternakku.view.LoginScreen
import com.example.ternakku.view.RegisterScreen
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel

@Composable
fun TernakKUApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    HostNavigasi(navController = navController, modifier = modifier)
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val startDestination = remember {
        if (authViewModel.isLoggedIn()) DestinasiHome.route else DestinasiLogin.route
    }

    val keLoginSetelahLogout: () -> Unit = {
        navController.navigate(DestinasiLogin.route) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                navigateToHome = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                navigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(DestinasiRegister.route) {
            RegisterScreen(
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiHome.route) {
            HomeScreen(
                navigateToItemEntry = {
                    navController.navigate(DestinasiEntry.route)
                },
                onHewanClick = { itemId ->
                    navController.navigate("${DestinasiDetail.route}/$itemId")
                },
                onLogout = keLoginSetelahLogout
            )
        }

        composable(DestinasiEntry.route) {
            EntryHewanScreen(
                navigateBack = { navController.popBackStack() },
                onUnauthorized = keLoginSetelahLogout
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetail.itemIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            DetailHewanScreen(
                navigateToEditItem = {
                    navController.navigate("${DestinasiEdit.route}/$it")
                },
                navigateBack = { navController.popBackStack() },
                onUnauthorized = keLoginSetelahLogout
            )
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEdit.itemIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            EditHewanScreen(
                navigateBack = {
                    navController.popBackStack(DestinasiHome.route, inclusive = false)
                },
                onNavigateUp = { navController.navigateUp() },
                onUnauthorized = keLoginSetelahLogout
            )
        }
    }
}
