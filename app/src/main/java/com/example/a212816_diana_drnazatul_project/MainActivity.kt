package com.example.a212816_diana_drnazatul_project

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a212816_diana_drnazatul_project.ui.theme.SurpluslyTheme

// ── NAV ROUTES (updated with 2 new screens) ───────────────────────────────────

object NavRoutes {
    const val HOME      = "home"
    const val PROFILE   = "profile"
    const val ORDER     = "order/{foodName}/{foodPrice}"
    const val ABOUT     = "about"
    const val ORDERS    = "orders"
    const val FAVOURITES = "favourites"
    // ── NEW for Project 2
    const val SCANNER   = "scanner"   // Screen 7 — Camera + API
    const val FOOD_BANK = "food_bank" // Screen 8 — Firebase Firestore

    fun orderRoute(foodName: String, foodPrice: String): String {
        val encodedName  = Uri.encode(foodName)
        val encodedPrice = Uri.encode(foodPrice)
        return "order/$encodedName/$encodedPrice"
    }
}

// ── MAIN ACTIVITY ─────────────────────────────────────────────────────────────

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val systemInDarkTheme = isSystemInDarkTheme()
            var isDarkMode by remember { mutableStateOf(systemInDarkTheme) }
            LaunchedEffect(systemInDarkTheme) { isDarkMode = systemInDarkTheme }

            SurpluslyTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SurpluslyApp()
                }
            }
        }
    }
}

@Composable
fun SurpluslyApp() {
    val navController = rememberNavController()
    val userViewModel: UserViewModel = viewModel()

    NavHost(navController = navController, startDestination = NavRoutes.HOME) {

        // Screen 1 – Home
        composable(NavRoutes.HOME) {
            SurpluslyHomeScreen(userViewModel = userViewModel, navController = navController)
        }

        // Screen 2 – Profile
        composable(NavRoutes.PROFILE) {
            ProfileScreen(userViewModel = userViewModel, navController = navController)
        }

        // Screen 3 – Order Confirmation
        composable(
            route     = NavRoutes.ORDER,
            arguments = listOf(
                navArgument("foodName")  { type = NavType.StringType },
                navArgument("foodPrice") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val foodName  = backStackEntry.arguments?.getString("foodName")  ?: ""
            val foodPrice = backStackEntry.arguments?.getString("foodPrice") ?: ""
            OrderScreen(
                foodName      = foodName,
                foodPrice     = foodPrice,
                userViewModel = userViewModel,
                navController = navController
            )
        }

        // Screen 4 – About
        composable(NavRoutes.ABOUT) {
            AboutScreen(navController = navController)
        }

        // Screen 5 – My Orders
        composable(NavRoutes.ORDERS) {
            MyOrdersScreen(userViewModel = userViewModel, navController = navController)
        }

        // Screen 6 – Favourites
        composable(NavRoutes.FAVOURITES) {
            FavouritesScreen(userViewModel = userViewModel, navController = navController)
        }

        // Screen 7 – Barcode Scanner (Camera Sensor + OpenFoodFacts API) [NEW]
        composable(NavRoutes.SCANNER) {
            BarcodeScannerScreen(userViewModel = userViewModel, navController = navController)
        }

        // Screen 8 – Community Food Bank (Firebase Firestore) [NEW]
        composable(NavRoutes.FOOD_BANK) {
            CommunityFoodBankScreen(userViewModel = userViewModel, navController = navController)
        }
    }
}
