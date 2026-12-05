package com.example.reciperoulette

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

data class ShoppingItem(
    val key: String = "",
    val item: String = "",
    val checked: Boolean = false
)

object FirebaseManager {
    private val db = FirebaseDatabase.getInstance().reference

    private fun userRef(): DatabaseReference {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: "unknown"
        return db.child("users").child(uid)
    }

    fun favoritesRef(): DatabaseReference = userRef().child("favorites")
    fun shoppingRef(): DatabaseReference = userRef().child("shoppingList")

    fun addFavorite(meal: Meal, onDone: (Boolean) -> Unit) {
        val data = mapOf("id" to meal.id, "name" to meal.name, "thumbnail" to meal.thumbnail)
        favoritesRef().child(meal.id).setValue(data)
            .addOnCompleteListener { onDone(it.isSuccessful) }
    }

    fun removeFavorite(mealId: String, onDone: (Boolean) -> Unit) {
        favoritesRef().child(mealId).removeValue()
            .addOnCompleteListener { onDone(it.isSuccessful) }
    }

    fun isFavorite(mealId: String, onResult: (Boolean) -> Unit) {
        favoritesRef().child(mealId).get()
            .addOnSuccessListener { onResult(it.exists()) }
            .addOnFailureListener { onResult(false) }
    }

    fun addToShoppingList(ingredients: List<String>, onDone: (Boolean) -> Unit) {
        val updates = mutableMapOf<String, Any>()
        ingredients.forEach { ingredient ->
            val key = shoppingRef().push().key ?: return@forEach   // unique ID per item
            updates[key] = mapOf("item" to ingredient, "checked" to false)
        }
        shoppingRef().updateChildren(updates)
            .addOnCompleteListener { onDone(it.isSuccessful) }
    }

    fun setChecked(key: String, checked: Boolean) {
        shoppingRef().child(key).child("checked").setValue(checked)
    }

    fun removeItem(key: String) {
        shoppingRef().child(key).removeValue()
    }

    fun clearChecked(items: List<ShoppingItem>) {
        items.filter { it.checked }.forEach { removeItem(it.key) }
    }
}