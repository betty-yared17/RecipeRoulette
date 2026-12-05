package com.example.reciperoulette

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onSearch: (type: String, query: String) -> Unit,
    onMealClick: (String) -> Unit,
    onFavoritesClick: () -> Unit,
    onShoppingListClick: () -> Unit


) {
    val context = LocalContext.current
    val mealManager = remember { MealManager(context) }
    val scope = rememberCoroutineScope()

    var randomMeal by remember { mutableStateOf<Meal?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var searchText by remember { mutableStateOf("") }

    val networkError = stringResource(R.string.error_network)
    val emptySearchError = stringResource(R.string.error_empty_search)

    fun loadRandomMeal() {
        scope.launch {
            isLoading = true
            errorMessage = ""
            try {
                randomMeal = mealManager.getRandomMeal()
            } catch (e: Exception) {
                errorMessage = networkError
            }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        if (randomMeal == null) loadRandomMeal()
    }
    //Shake = same as tapping Shuffle
    ShakeEffect {
        if (!isLoading) loadRandomMeal()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onFavoritesClick, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.favorites))
            }
            OutlinedButton(onClick = onShoppingListClick, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.shopping_list))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = { Text(stringResource(R.string.search_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    if (searchText.isBlank()) errorMessage = emptySearchError
                    else onSearch("name", searchText.trim())
                },
                modifier = Modifier.weight(1f)
            ) { Text(stringResource(R.string.search_by_name)) }

            Button(
                onClick = {
                    if (searchText.isBlank()) errorMessage = emptySearchError
                    else onSearch("ingredient", searchText.trim())
                },
                modifier = Modifier.weight(1f)
            ) { Text(stringResource(R.string.search_by_ingredient)) }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Text(stringResource(R.string.random_title), style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            stringResource(R.string.shake_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        } else {
            randomMeal?.let { meal ->
                MealCard(meal = meal, onClick = { onMealClick(meal.id) })
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { loadRandomMeal() }, enabled = !isLoading) {
            Text(stringResource(R.string.shuffle))
        }
    }
}

@Composable
fun MealCard(meal: Meal, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClick() }
    ) {
        Column {
            AsyncImage(
                model = meal.thumbnail,
                contentDescription = meal.name,
                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(180.dp)
            )
            Text(
                meal.name,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}