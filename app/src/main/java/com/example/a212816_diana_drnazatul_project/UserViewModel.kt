package com.example.a212816_diana_drnazatul_project

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

// ── DATA CLASSES (unchanged from Project 1) ───────────────────────────────────

data class UserProfile(
    val name: String = "",
    val email: String = "",
    val location: String = "Putra Heights, Selangor",
    val favoriteCuisine: String = ""
)

data class OrderItem(
    val id: Int,
    val foodName: String,
    val foodPrice: String,
    val quantity: Int,
    val total: String,
    val status: OrderStatus = OrderStatus.PREPARING
)

enum class OrderStatus(val label: String, val emoji: String) {
    PREPARING("Preparing", "🔥"),
    READY("Ready for Pickup", "✅"),
    COMPLETED("Completed", "🎉")
}

data class FavouriteItem(
    val id: Int,
    val foodName: String,
    val foodPrice: String,
    val oldPrice: String,
    val emoji: String,
    val location: String,
    val rating: String
)

// ── SEALED STATE for API ──────────────────────────────────────────────────────

sealed class ApiState<out T> {
    object Idle : ApiState<Nothing>()
    object Loading : ApiState<Nothing>()
    data class Success<T>(val data: T) : ApiState<T>()
    data class Error(val message: String) : ApiState<Nothing>()
}

// ── VIEW MODEL (now AndroidViewModel for Room) ────────────────────────────────

class UserViewModel(application: Application) : AndroidViewModel(application) {

    // ── Room DB
    private val db = SurpluslyDatabase.getInstance(application)
    private val orderDao = db.orderDao()
    private val favouriteDao = db.favouriteDao()
    private val profileDao = db.profileDao()

    // ── Repositories
    private val foodApiRepo = FoodApiRepository()
    val firestoreRepo = FirestoreRepository()

    // ── Profile (backed by Room)
    var userProfile by mutableStateOf(UserProfile())
        private set

    init {
        // Load profile from Room on startup
        viewModelScope.launch {
            profileDao.getProfile().collectLatest { entity ->
                if (entity != null) {
                    userProfile = UserProfile(
                        name            = entity.name,
                        email           = entity.email,
                        location        = entity.location,
                        favoriteCuisine = entity.favoriteCuisine
                    )
                }
            }
        }
        // Load orders from Room
        viewModelScope.launch {
            orderDao.getAllOrders().collectLatest { entities ->
                orders = entities.map { e ->
                    OrderItem(
                        id        = e.id,
                        foodName  = e.foodName,
                        foodPrice = e.foodPrice,
                        quantity  = e.quantity,
                        total     = e.total,
                        status    = OrderStatus.entries.find { it.label == e.statusLabel } ?: OrderStatus.PREPARING
                    )
                }
            }
        }
        // Load favourites from Room
        viewModelScope.launch {
            favouriteDao.getAllFavourites().collectLatest { entities ->
                favourites = entities.map { e ->
                    FavouriteItem(
                        id        = e.foodName.hashCode(),
                        foodName  = e.foodName,
                        foodPrice = e.foodPrice,
                        oldPrice  = e.oldPrice,
                        emoji     = e.emoji,
                        location  = e.location,
                        rating    = e.rating
                    )
                }
            }
        }
    }

    // ── Profile actions
    fun updateProfile(updated: UserProfile) {
        userProfile = updated
        viewModelScope.launch {
            profileDao.saveProfile(
                UserProfileEntity(
                    name            = updated.name,
                    email           = updated.email,
                    location        = updated.location,
                    favoriteCuisine = updated.favoriteCuisine
                )
            )
        }
    }

    fun updateLocation(newLocation: String) {
        updateProfile(userProfile.copy(location = newLocation))
    }

    // ── Orders (persisted in Room)
    var orders by mutableStateOf<List<OrderItem>>(emptyList())
        private set

    fun addOrder(foodName: String, foodPrice: String, quantity: Int, total: String) {
        viewModelScope.launch {
            orderDao.insertOrder(
                SavedOrderEntity(
                    foodName  = foodName,
                    foodPrice = foodPrice,
                    quantity  = quantity,
                    total     = total
                )
            )
        }
    }

    fun markOrderReady(orderId: Int) {
        orders = orders.map {
            if (it.id == orderId) it.copy(status = OrderStatus.READY) else it
        }
    }

    fun markOrderCompleted(orderId: Int) {
        orders = orders.map {
            if (it.id == orderId) it.copy(status = OrderStatus.COMPLETED) else it
        }
    }

    // ── Favourites (persisted in Room)
    var favourites by mutableStateOf<List<FavouriteItem>>(emptyList())
        private set

    fun toggleFavourite(item: FavouriteItem) {
        viewModelScope.launch {
            val entity = SavedFavouriteEntity(
                foodName  = item.foodName,
                foodPrice = item.foodPrice,
                oldPrice  = item.oldPrice,
                emoji     = item.emoji,
                location  = item.location,
                rating    = item.rating
            )
            if (favouriteDao.isFavourite(item.foodName) > 0) {
                favouriteDao.deleteFavourite(entity)
            } else {
                favouriteDao.insertFavourite(entity)
            }
        }
    }

    fun isFavourite(foodName: String): Boolean = favourites.any { it.foodName == foodName }

    // ── API state (for barcode scanner screen)
    var apiState by mutableStateOf<ApiState<ScannedFoodItem>>(ApiState.Idle)
        private set

    var lastScannedItem by mutableStateOf<ScannedFoodItem?>(null)
        private set

    fun fetchProductByBarcode(barcode: String) {
        viewModelScope.launch {
            apiState = ApiState.Loading
            val result = foodApiRepo.fetchProduct(barcode)
            apiState = if (result.isSuccess) {
                lastScannedItem = result.getOrNull()
                ApiState.Success(result.getOrNull()!!)
            } else {
                ApiState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }

    fun resetApiState() {
        apiState = ApiState.Idle
        lastScannedItem = null
    }

    // ── Firebase donate action
    var donateState by mutableStateOf<ApiState<Unit>>(ApiState.Idle)
        private set

    fun donateToFoodBank(item: ScannedFoodItem) {
        viewModelScope.launch {
            donateState = ApiState.Loading
            val donated = DonatedFoodItem(
                foodName   = item.name,
                brand      = item.brand,
                quantity   = item.quantity,
                donorName  = userProfile.name.ifEmpty { "Anonymous" },
                location   = userProfile.location,
                barcode    = item.barcode
            )
            val result = firestoreRepo.donateItem(donated)
            donateState = if (result.isSuccess) {
                ApiState.Success(Unit)
            } else {
                ApiState.Error(result.exceptionOrNull()?.message ?: "Donation failed")
            }
        }
    }

    fun resetDonateState() { donateState = ApiState.Idle }
}
