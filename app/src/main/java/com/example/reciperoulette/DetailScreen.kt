package com.example.reciperoulette

import android.widget.Toast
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
        // Check Firebase so the button shows the right text
        FirebaseManager.isFavorite(mealId) { isFavorite = it }
    }

    when {
        isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        errorMessage.isNotEmpty() || meal == null -> Box(
            Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center
        ) {
            Text(errorMessage.ifEmpty { stringResource(R.string.no_results) },
                color = MaterialTheme.colorScheme.error)
        }
        else -> {
            val m = meal!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                AsyncImage(
                    model = m.thumbnail,
                    contentDescription = m.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(250.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(m.name, style = MaterialTheme.typography.headlineSmall)
                Text("${m.category} · ${m.area}", style = MaterialTheme.typography.bodyMedium)

                Spacer(modifier = Modifier.height(12.dp))

                // Favorite toggle
                Button(
                    onClick = {
                        isSaving = true
                        if (isFavorite) {
                            FirebaseManager.removeFavorite(m.id) { success ->
                                isSaving = false
                                if (success) {
                                    isFavorite = false
                                    Toast.makeText(context, context.getString(R.string.favorite_removed), Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, context.getString(R.string.error_save), Toast.LENGTH_SHORT).show()
                                }
                            }
                        } else {
                            FirebaseManager.addFavorite(m) { success ->
                                isSaving = false
                                if (success) {
                                    isFavorite = true
                                    Toast.makeText(context, context.getString(R.string.favorite_added), Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, context.getString(R.string.error_save), Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(if (isFavorite) R.string.remove_favorite else R.string.add_favorite))
                }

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
                    Text(stringResource(R.string.add_to_list))
                }

                if (isSaving) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(stringResource(R.string.ingredients), style = MaterialTheme.typography.titleMedium)
                m.ingredients.forEach { Text("• $it") }

                Spacer(modifier = Modifier.height(16.dp))
                Text(stringResource(R.string.instructions), style = MaterialTheme.typography.titleMedium)
                Text(m.instructions)
            }
        }
    }
}