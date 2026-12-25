package com.example.productsapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.productsapp.data.ProductDatabase
import com.example.productsapp.data.ProductRepository
import com.example.productsapp.viewmodel.ProductViewModel
import com.example.productsapp.viewmodel.ProductViewModelFactory

@Composable
fun ProductApp() {
    val navController = rememberNavController()
    val context = LocalContext.current.applicationContext

    val repository = remember(context) {
        ProductRepository(ProductDatabase.getInstance(context).productDao())
    }
    val factory = remember(repository) { ProductViewModelFactory(repository) }

    NavHost(
        navController = navController,
        startDestination = "product_list"
    ) {
        composable("product_list") { backStackEntry ->
            val vm: ProductViewModel = viewModel(
                viewModelStoreOwner = backStackEntry,
                factory = factory
            )
            ProductListScreen(
                onAddProduct = { navController.navigate("product_detail/-1") },
                onProductClick = { id -> navController.navigate("product_detail/$id") },
                viewModel = vm
            )
        }

        composable(
            route = "product_detail/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.LongType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: -1L
            val vm: ProductViewModel = viewModel(
                viewModelStoreOwner = navController.getBackStackEntry("product_list"),
                factory = factory
            )
            ProductDetailScreen(
                productId = productId,
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
