package com.example.nirapodbazar.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.nirapodbazar.ui.auth.AuthViewModel
import com.example.nirapodbazar.ui.auth.LoginScreen
import com.example.nirapodbazar.ui.auth.RegisterScreen
import com.example.nirapodbazar.ui.home.HomeScreen
import com.example.nirapodbazar.ui.results.ProductResultsScreen
import com.example.nirapodbazar.ui.splash.SplashScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel = viewModel()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onSplashFinished = {
                    if (authViewModel.state.value.isLoggedIn) {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.Login.route)
        {
            LoginScreen(
                onNavigateToRegister =
                    {
                    navController.navigate(Screen.Register.route)
                },
                onLoginSuccess =
                    {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route)
        {
            RegisterScreen(
                onNavigateToLogin =
                    {
                    navController.popBackStack()
                },
                onRegisterSuccess =
                    {
                    navController.navigate(Screen.Home.route)
                    {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route)
        {
            HomeScreen(
                onProductClick = { productId ->
                    navController.navigate(Screen.ProductResults.createRoute(productId))
                },
                onLogout =
                    {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.ProductResults.route,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            ProductResultsScreen(
                productId = productId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}