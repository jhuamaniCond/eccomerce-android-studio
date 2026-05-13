package com.example.labtiecomerce.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.labtiecomerce.ui.screens.auth.LoginScreen
import com.example.labtiecomerce.ui.screens.auth.RegisterScreen
import com.example.labtiecomerce.ui.screens.cliente.CartScreen
import com.example.labtiecomerce.ui.screens.cliente.CheckoutScreen
import com.example.labtiecomerce.ui.screens.cliente.HomeScreen
import com.example.labtiecomerce.ui.screens.cliente.OrderSuccessScreen
import com.example.labtiecomerce.ui.screens.cliente.ProductDetailScreen
import com.example.labtiecomerce.ui.screens.vendedor.DeliveryDetailScreen
import com.example.labtiecomerce.ui.screens.vendedor.DeliveriesScreen
import com.example.labtiecomerce.ui.screens.vendedor.InventoryScreen
import com.example.labtiecomerce.ui.screens.vendedor.SellerHomeScreen
import com.example.labtiecomerce.viewmodel.AppViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
    viewModel: AppViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        // Auth
        composable(Routes.LOGIN) {
            LoginScreen(viewModel = viewModel, navController = navController)
        }
        composable(Routes.REGISTER) {
            RegisterScreen(viewModel = viewModel, navController = navController)
        }

        // Cliente
        composable(Routes.HOME) {
            HomeScreen(viewModel = viewModel, navController = navController)
        }
        composable(Routes.PRODUCT_DETAIL) { backStack ->
            val productId = backStack.arguments?.getString("productId") ?: return@composable
            ProductDetailScreen(
                productId = productId,
                viewModel = viewModel,
                navController = navController
            )
        }
        composable(Routes.CART) {
            CartScreen(viewModel = viewModel, navController = navController)
        }
        composable(Routes.CHECKOUT) {
            CheckoutScreen(viewModel = viewModel, navController = navController)
        }
        composable(Routes.ORDER_SUCCESS) {
            OrderSuccessScreen(navController = navController)
        }

        // Vendedor
        composable(Routes.SELLER_HOME) {
            SellerHomeScreen(viewModel = viewModel, navController = navController)
        }
        composable(Routes.DELIVERIES) {
            DeliveriesScreen(viewModel = viewModel, navController = navController)
        }
        composable(Routes.DELIVERY_DETAIL) { backStack ->
            val orderId = backStack.arguments?.getString("orderId") ?: return@composable
            DeliveryDetailScreen(
                orderId = orderId,
                viewModel = viewModel,
                navController = navController
            )
        }
        composable(Routes.INVENTORY) {
            InventoryScreen(viewModel = viewModel, navController = navController)
        }
    }
}
