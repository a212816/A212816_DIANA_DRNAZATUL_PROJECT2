package com.example.a212816_diana_drnazatul_project

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurpluslyHomeScreen(
    userViewModel: UserViewModel,
    navController: NavController
) {
    val profile = userViewModel.userProfile
    var locationInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "SURPLUSLY",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 3.sp
                        ),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                actions = {
                    IconButton(onClick = { navController.navigate(NavRoutes.ABOUT) }) {
                        Icon(Icons.Default.Info, contentDescription = "About", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        },
        bottomBar = { BottomNavBarUI(navController) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            WelcomeCard(name = profile.name.ifEmpty { "Guest" }, location = profile.location)

            LocationCard(
                locationInput = locationInput,
                onLocationChange = { locationInput = it },
                onUpdate = {
                    if (locationInput.isNotEmpty()) {
                        userViewModel.updateLocation(locationInput)
                        locationInput = ""
                    }
                },
                currentLocation = profile.location
            )

            FoodCard(
                name = "Nasi Lemak", priceOld = "RM 12.00", priceNew = "RM 7.80", emoji = "🍛", tag = "Best Seller",
                isFavourite = userViewModel.isFavourite("Nasi Lemak"),
                onFavouriteClick = { userViewModel.toggleFavourite(FavouriteItem(1, "Nasi Lemak", "RM 7.80", "RM 12.00", "🍛", "Kedai Kebun Puisi", "4.9")) },
                onOrderClick = { navController.navigate(NavRoutes.orderRoute("Nasi Lemak", "RM 7.80")) }
            )

            FoodCard(
                name = "Char Kuey Teow", priceOld = "RM 18.00", priceNew = "RM 12.00", emoji = "🍜", tag = "Top Deal",
                isFavourite = userViewModel.isFavourite("Char Kuey Teow"),
                onFavouriteClick = { userViewModel.toggleFavourite(FavouriteItem(2, "Char Kuey Teow", "RM 12.00", "RM 18.00", "🍜", "Azimuddin CKT", "4.3")) },
                onOrderClick = { navController.navigate(NavRoutes.orderRoute("Char Kuey Teow", "RM 12.00")) }
            )

            FoodCard(
                name = "Roti Canai", priceOld = "RM 5.00", priceNew = "RM 3.00", emoji = "🥙", tag = "Pickup Now",
                isFavourite = userViewModel.isFavourite("Roti Canai"),
                onFavouriteClick = { userViewModel.toggleFavourite(FavouriteItem(3, "Roti Canai", "RM 3.00", "RM 5.00", "🥙", "Restoran Pelita", "4.7")) },
                onOrderClick = { navController.navigate(NavRoutes.orderRoute("Roti Canai", "RM 3.00")) }
            )

            // ── Card: Barcode Scanner shortcut ────────────────────────────────
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navController.navigate(NavRoutes.SCANNER) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("📷", fontSize = 32.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Scan Food Item",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            "Use camera to look up product info & check nutrition data",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f)
                        )
                    }
                    Icon(
                        Icons.Default.ArrowForward, null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // ── Card: Community Food Bank shortcut ────────────────────────────
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navController.navigate(NavRoutes.FOOD_BANK) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🏦", fontSize = 32.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Community Food Bank",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            "See & claim donated surplus food from your community",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.75f)
                        )
                    }
                    Icon(
                        Icons.Default.ArrowForward, null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }
    }
}

@Composable
fun LocationCard(
    locationInput: String,
    onLocationChange: (String) -> Unit,
    onUpdate: () -> Unit,
    currentLocation: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Your Location",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = locationInput,
                onValueChange = onLocationChange,
                label = { Text("Enter new location") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onUpdate,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) { Text("Update Location", fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(8.dp))
            Text(
                "Current: $currentLocation",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun WelcomeCard(name: String, location: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Good day, $name! 👋",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "📍 $location",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                )
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) { Text("🛍️", fontSize = 22.sp) }
        }
    }
}

@Composable
fun BottomNavBarUI(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 8.dp) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") },
            selected = currentRoute == NavRoutes.HOME,
            onClick = { navController.navigate(NavRoutes.HOME) { popUpTo(NavRoutes.HOME) { inclusive = true }; launchSingleTop = true } }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Favorite, null) }, label = { Text("Favourites") },
            selected = currentRoute == NavRoutes.FAVOURITES,
            onClick = { navController.navigate(NavRoutes.FAVOURITES) { launchSingleTop = true } }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.ShoppingCart, null) }, label = { Text("Orders") },
            selected = currentRoute == NavRoutes.ORDERS,
            onClick = { navController.navigate(NavRoutes.ORDERS) { launchSingleTop = true } }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profile") },
            selected = currentRoute == NavRoutes.PROFILE,
            onClick = { navController.navigate(NavRoutes.PROFILE) { launchSingleTop = true } }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Store, null) }, label = { Text("Food Bank") },
            selected = currentRoute == NavRoutes.FOOD_BANK,
            onClick = { navController.navigate(NavRoutes.FOOD_BANK) { launchSingleTop = true } }
        )
    }
}

@Composable
fun FoodCard(
    name: String, priceOld: String, priceNew: String, emoji: String, tag: String,
    isFavourite: Boolean, onFavouriteClick: () -> Unit, onOrderClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f)

    Card(
        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.size(52.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text(emoji, fontSize = 26.sp) }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(name, fontWeight = FontWeight.Bold)
                    Text(priceNew, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onFavouriteClick) {
                    Icon(if (isFavourite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if (isFavourite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline)
                }
                Icon(Icons.Default.KeyboardArrowDown, null, Modifier.rotate(arrowRotation))
            }
            AnimatedVisibility(visible = expanded) {
                Button(onClick = onOrderClick, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text("Order Now")
                }
            }
        }
    }
}
