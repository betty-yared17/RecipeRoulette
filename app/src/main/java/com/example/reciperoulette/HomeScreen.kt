package com.example.reciperoulette

import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }

    val shakeDetectedMsg = stringResource(R.string.shake_detected)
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

    LaunchedEffect(Unit) {
        try {
            categories = mealManager.getCategories()
        } catch (e: Exception) { }
    }

    // Shake sensor: vibrate, show a message, load a new recipe
    ShakeEffect {
        if (!isLoading) {
            vibrateShort(context)
            Toast.makeText(context, shakeDetectedMsg, Toast.LENGTH_SHORT).show()
            loadRandomMeal()
        }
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
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            shape = RoundedCornerShape(16.dp),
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

        // Category carousel
        if (categories.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                stringResource(R.string.browse_categories),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(categories) { category ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(80.dp)
                            .clickable { onSearch("category", category.name) }
                    ) {
                        AsyncImage(
                            model = category.thumbnail,
                            contentDescription = category.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .padding(8.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            category.name,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            stringResource(R.string.random_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            stringResource(R.string.shake_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Crossfade(targetState = if (isLoading) null else randomMeal, label = "mealFade") { meal ->
            if (meal == null) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (isLoading) CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                }
            } else {
                MealCard(meal = meal, onClick = { onMealClick(meal.id) })
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { loadRandomMeal() }, enabled = !isLoading) {
            Text(stringResource(R.string.shuffle))
        }
    }
}

// Photo card with the recipe name over a dark gradient
@Composable
fun MealCard(meal: Meal, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
            AsyncImage(
                model = meal.thumbnail,
                contentDescription = meal.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.45f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.8f)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                if (meal.category.isNotEmpty()) {
                    Text(
                        listOf(meal.category, meal.area).filter { it.isNotEmpty() }
                            .joinToString(" · ").uppercase(),
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Text(
                    meal.name,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}