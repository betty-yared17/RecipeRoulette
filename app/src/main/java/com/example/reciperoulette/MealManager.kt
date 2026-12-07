package com.example.reciperoulette

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class Meal(
    val id: String,
    val name: String,
    val thumbnail: String,
    val category: String = "",
    val area: String = "",
    val instructions: String = "",
    val ingredients: List<String> = emptyList(),
    val youtube: String = ""
)
data class Category(val name: String, val thumbnail: String)

class MealManager(context: Context) {
    private val client = OkHttpClient()
    private val apiKey = context.getString(R.string.meal_api_key)
    private val baseUrl = "https://www.themealdb.com/api/json/v1/$apiKey"

    suspend fun getRandomMeal(): Meal? =
        fetchMeals("$baseUrl/random.php").firstOrNull()

    suspend fun searchByName(name: String): List<Meal> =
        fetchMeals("$baseUrl/search.php?s=${Uri.encode(name.trim())}")

    suspend fun filterByIngredient(ingredient: String): List<Meal> =
        fetchMeals("$baseUrl/filter.php?i=${Uri.encode(ingredient.trim().replace(" ", "_"))}")

    suspend fun lookupById(id: String): Meal? =
        fetchMeals("$baseUrl/lookup.php?i=$id").firstOrNull()
    suspend fun filterByCategory(category: String): List<Meal> =
        fetchMeals("$baseUrl/filter.php?c=${Uri.encode(category)}")

    suspend fun getCategories(): List<Category> = withContext(Dispatchers.IO) {
        val request = Request.Builder().url("$baseUrl/categories.php").build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string()
            if (!response.isSuccessful || body.isNullOrEmpty()) {
                throw Exception("Request failed: ${response.code}")
            }
            val json = JSONObject(body)
            if (json.isNull("categories")) return@withContext emptyList()
            val array = json.getJSONArray("categories")
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                Category(obj.clean("strCategory"), obj.clean("strCategoryThumb"))
            }
        }
    }

    private suspend fun fetchMeals(url: String): List<Meal> = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(url).build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string()
            if (!response.isSuccessful || body.isNullOrEmpty()) {
                throw Exception("Request failed: ${response.code}")
            }
            val json = JSONObject(body)
            val meals = mutableListOf<Meal>()
            // The API returns "meals": null when nothing matches
            if (json.isNull("meals")) return@withContext meals

            val array = json.getJSONArray("meals")
            for (i in 0 until array.length()) {
                meals.add(parseMeal(array.getJSONObject(i)))
            }
            meals
        }
    }
    private fun parseMeal(obj: JSONObject): Meal {
        val ingredients = mutableListOf<String>()
        for (n in 1..20) {
            val ingredient = obj.clean("strIngredient$n")
            val measure = obj.clean("strMeasure$n")
            if (ingredient.isNotEmpty()) {
                ingredients.add(if (measure.isNotEmpty()) "$measure $ingredient" else ingredient)
            }
        }
        return Meal(
            id = obj.clean("idMeal"),
            name = obj.clean("strMeal"),
            thumbnail = obj.clean("strMealThumb"),
            category = obj.clean("strCategory"),
            area = obj.clean("strArea"),
            instructions = obj.clean("strInstructions"),
            ingredients = ingredients,
            youtube = obj.clean("strYoutube")
        )
    }

    private fun JSONObject.clean(key: String): String =
        if (isNull(key)) "" else optString(key).trim()
}