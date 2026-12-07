package com.example.reciperoulette

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
fun ResultsScreen(type: String, query: String, onMealClick: (String) -> Unit) {
    val context = LocalContext.current
    val mealManager = remember { MealManager(context) }

    var meals by remember { mutableStateOf<List<Meal>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    val networkError = stringResource(R.string.error_network)

    LaunchedEffect(type, query) {
        isLoading = true
        errorMessage = ""
        try {
            meals = when (type) {
                "ingredient" -> mealManager.filterByIngredient(query)
                "category" -> mealManager.filterByCategory(query).map { it.copy(category = query) }
                else -> mealManager.searchByName(query)
            }
        } catch (e: Exception) {
            errorMessage = networkError
        }
        isLoading = false
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            stringResource(R.string.results_title, query),
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(8.dp))

        when {
            isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            errorMessage.isNotEmpty() ->
                Text(errorMessage, color = MaterialTheme.colorScheme.error)
            meals.isEmpty() ->
                Text(stringResource(R.string.no_results))
            else -> LazyColumn {
                items(meals) { meal ->
                    MealCard(meal = meal, onClick = { onMealClick(meal.id) })
                }
            }
        }
    }
}