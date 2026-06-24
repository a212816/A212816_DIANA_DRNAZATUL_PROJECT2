package com.example.a212816_diana_drnazatul_project

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

// ── DATA MODELS ───────────────────────────────────────────────────────────────

data class OpenFoodResponse(
    val status: Int,           // 1 = found, 0 = not found
    val product: FoodProduct?
)

data class FoodProduct(
    val product_name: String?,
    val brands: String?,
    val categories: String?,
    val quantity: String?,
    val image_url: String?,
    val nutriments: Nutriments?
)

data class Nutriments(
    val energy_kcal_100g: Double?,
    val proteins_100g: Double?,
    val carbohydrates_100g: Double?,
    val fat_100g: Double?
)

// Simplified model for UI
data class ScannedFoodItem(
    val barcode: String,
    val name: String,
    val brand: String,
    val category: String,
    val quantity: String,
    val calories: String,
    val imageUrl: String
)

// ── RETROFIT SERVICE ──────────────────────────────────────────────────────────

interface OpenFoodFactsApi {
    @GET("api/v0/product/{barcode}.json")
    suspend fun getProductByBarcode(@Path("barcode") barcode: String): OpenFoodResponse
}

object FoodApiClient {
    private const val BASE_URL = "https://world.openfoodfacts.org/"

    val api: OpenFoodFactsApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenFoodFactsApi::class.java)
    }
}

// ── REPOSITORY ────────────────────────────────────────────────────────────────

class FoodApiRepository {
    suspend fun fetchProduct(barcode: String): Result<ScannedFoodItem> {
        return try {
            val response = FoodApiClient.api.getProductByBarcode(barcode)
            if (response.status == 1 && response.product != null) {
                val p = response.product
                val item = ScannedFoodItem(
                    barcode   = barcode,
                    name      = p.product_name?.ifBlank { "Unknown Product" } ?: "Unknown Product",
                    brand     = p.brands?.ifBlank { "Unknown Brand" } ?: "Unknown Brand",
                    category  = p.categories?.split(",")?.firstOrNull()?.trim() ?: "Food",
                    quantity  = p.quantity ?: "N/A",
                    calories  = p.nutriments?.energy_kcal_100g?.let { "%.0f kcal/100g".format(it) } ?: "N/A",
                    imageUrl  = p.image_url ?: ""
                )
                Result.success(item)
            } else {
                Result.failure(Exception("Product not found in database"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
