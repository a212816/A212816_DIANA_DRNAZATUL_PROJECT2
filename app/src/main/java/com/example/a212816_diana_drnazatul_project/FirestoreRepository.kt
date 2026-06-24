package com.example.a212816_diana_drnazatul_project

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

// ── DATA MODEL ────────────────────────────────────────────────────────────────

data class DonatedFoodItem(
    val id: String = "",
    val foodName: String = "",
    val brand: String = "",
    val quantity: String = "",
    val donorName: String = "",
    val location: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val barcode: String = ""
)

// ── FIRESTORE REPOSITORY ──────────────────────────────────────────────────────

class FirestoreRepository {
    private val db: FirebaseFirestore = Firebase.firestore
    private val collection = db.collection("community_food_bank")

    // Real-time listener — returns Flow of donated items
    fun getDonatedItems(): Flow<List<DonatedFoodItem>> = callbackFlow {
        val listener = collection
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(DonatedFoodItem::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    // Donate a scanned item to the community food bank
    suspend fun donateItem(item: DonatedFoodItem): Result<Unit> {
        return try {
            val data = hashMapOf(
                "foodName"   to item.foodName,
                "brand"      to item.brand,
                "quantity"   to item.quantity,
                "donorName"  to item.donorName,
                "location"   to item.location,
                "timestamp"  to item.timestamp,
                "barcode"    to item.barcode
            )
            collection.add(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Remove a donation (e.g., claimed)
    suspend fun removeItem(itemId: String): Result<Unit> {
        return try {
            collection.document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
