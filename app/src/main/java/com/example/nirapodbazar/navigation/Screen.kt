package com.example.nirapodbazar.navigation

sealed class Screen(val route: String)
{
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object ProductResults : Screen("product_results/{productId}")
    {
        fun createRoute(productId: String) = "product_results/$productId"
    }
}