package com.example.products_app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.products_app.data.repository.AuthRepository
import com.example.products_app.ui.screens.cart.CartScreen
import com.example.products_app.ui.screens.login.LoginScreen
import com.example.products_app.ui.screens.products.ProductsScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Products : Screen("products")
    object Cart : Screen("cart")
}

@Composable
fun ShoppingAppNavigation(
    authRepository: AuthRepository,
    navController: NavHostController = rememberNavController()
) {
    val isLoggedIn by authRepository.isLoggedIn.collectAsState(initial = false)

    val startDestination = if (isLoggedIn) Screen.Products.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Products.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Products.route) {
            ProductsScreen(
                onNavigateToCart = {
                    navController.navigate(Screen.Cart.route)
                }
            )
        }

        composable(Screen.Cart.route) {
            CartScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}