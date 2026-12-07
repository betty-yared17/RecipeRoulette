package com.example.reciperoulette

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun DetailScreen(mealId: String) {
    val context = LocalContext.current
    val mealManager = remember { MealManager(context) }

    var meal by remember { mutableStateOf<Meal?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var isFavorite by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    val networkError = stringResource(R.string.error_network)

    LaunchedEffect(mealId) {
        isLoading = true
        try {
            meal = mealManager.lookupById(mealId)
        } catch (e: Exception) {
            errorMessage = networkError
        }
        isLoading = false
        FirebaseManager.isFavorite(mealId) { isFavorite = it }
    }

    when {
        isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        errorMessage.isNotEmpty() || meal == null -> Box(
            Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center
        ) {
            Text(
                errorMessage.ifEmpty { stringResource(R.string.no_results) },
                color = MaterialTheme.colorScheme.error
            )
        }
        else -> {
            val m = meal!!

            // Split instructions into steps; drop blank lines and "STEP 1"-style labels
            val steps = remember(m.instructions) {
                m.instructions.split("\n")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() && !it.matches(Regex("(?i)^step\\s*\\d+:?$")) }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Big photo with the recipe name on top
                Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
                    AsyncImage(
                        model = m.thumbnail,
                        contentDescription = m.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.5f to Color.Transparent,
                                    1f to Color.Black.copy(alpha = 0.8f)
                                )
                            )
                    )
                    Text(
                        m.name,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    )
                }

                Column(modifier = Modifier.padding(16.dp)) {
                    // Category and cuisine tags
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(m.category, m.area).filter { it.isNotEmpty() }.forEach { tag ->
                            SuggestionChip(onClick = { }, label = { Text(tag) })
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    // Favorite toggle (heart fills in when saved)
                    Button(
                        onClick = {
                            isSaving = true
                            if (isFavorite) {
                                FirebaseManager.removeFavorite(m.id) { success ->
                                    isSaving = false
                                    if (success) isFavorite = false
                                    val msg = if (success) R.string.favorite_removed else R.string.error_save
                                    Toast.makeText(context, context.getString(msg), Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                FirebaseManager.addFavorite(m) { success ->
                                    isSaving = false
                                    if (success) isFavorite = true
                                    val msg = if (success) R.string.favorite_added else R.string.error_save
                                    Toast.makeText(context, context.getString(msg), Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(if (isFavorite) R.string.remove_favorite else R.string.add_favorite))
                    }

                    // Add ingredients to shopping list
                    OutlinedButton(
                        onClick = {
                            isSaving = true
                            FirebaseManager.addToShoppingList(m.ingredients) { success ->
                                isSaving = false
                                val msg = if (success) R.string.added_to_list else R.string.error_save
                                Toast.makeText(context, context.getString(msg), Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = !isSaving && m.ingredients.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.ShoppingCart, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.add_to_list))
                    }

                    // YouTube video, only if the recipe has one
                    if (m.youtube.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(m.youtube)))
                                } catch (e: Exception) {
                                    Toast.makeText(context, context.getString(R.string.error_video), Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.watch_video))
                        }
                    }

                    if (isSaving) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                    }

                    // Ingredients in a tinted card
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                stringResource(R.string.ingredients),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            m.ingredients.forEach {
                                Text("• $it", modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }
                    }

                    // Numbered instruction steps
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        stringResource(R.string.instructions),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    steps.forEachIndexed { index, step ->
                        Row(modifier = Modifier.padding(vertical = 6.dp)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                            ) {
                                Text(
                                    "${index + 1}",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(step, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}