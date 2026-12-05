package com.example.reciperoulette

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

@Composable
fun FavoritesScreen(onMealClick: (String) -> Unit) {
    var favorites by remember { mutableStateOf<List<Meal>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    val loadError = stringResource(R.string.error_load)

    DisposableEffect(Unit) {
        val ref = FirebaseManager.favoritesRef()
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                favorites = snapshot.children.map {
                    Meal(
                        id = it.child("id").getValue(String::class.java) ?: "",
                        name = it.child("name").getValue(String::class.java) ?: "",
                        thumbnail = it.child("thumbnail").getValue(String::class.java) ?: ""
                    )
                }
                isLoading = false
            }
            override fun onCancelled(error: DatabaseError) {
                errorMessage = loadError
                isLoading = false
            }
        }
        ref.addValueEventListener(listener)
        onDispose { ref.removeEventListener(listener) }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(stringResource(R.string.favorites), style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))

        when {
            isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            errorMessage.isNotEmpty() -> Text(errorMessage, color = MaterialTheme.colorScheme.error)
            favorites.isEmpty() -> Text(stringResource(R.string.no_favorites))
            else -> LazyColumn {
                items(favorites) { meal ->
                    MealCard(meal = meal, onClick = { onMealClick(meal.id) })
                }
            }
        }
    }
}