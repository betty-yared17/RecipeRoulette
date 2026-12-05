package com.example.reciperoulette

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

@Composable
fun ShoppingListScreen() {
    var items by remember { mutableStateOf<List<ShoppingItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    val loadError = stringResource(R.string.error_load)

    DisposableEffect(Unit) {
        val ref = FirebaseManager.shoppingRef()
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                items = snapshot.children.map {
                    ShoppingItem(
                        key = it.key ?: "",
                        item = it.child("item").getValue(String::class.java) ?: "",
                        checked = it.child("checked").getValue(Boolean::class.java) ?: false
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
        Text(stringResource(R.string.shopping_list), style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))

        when {
            isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            errorMessage.isNotEmpty() -> Text(errorMessage, color = MaterialTheme.colorScheme.error)
            items.isEmpty() -> Text(stringResource(R.string.empty_list))
            else -> {
                if (items.any { it.checked }) {
                    OutlinedButton(onClick = { FirebaseManager.clearChecked(items) }) {
                        Text(stringResource(R.string.clear_checked))
                    }
                }
                LazyColumn {
                    items(items, key = { it.key }) { shoppingItem ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked = shoppingItem.checked,
                                onCheckedChange = { FirebaseManager.setChecked(shoppingItem.key, it) }
                            )
                            Text(
                                shoppingItem.item,
                                modifier = Modifier.weight(1f),
                                textDecoration = if (shoppingItem.checked) TextDecoration.LineThrough else null
                            )
                            IconButton(onClick = { FirebaseManager.removeItem(shoppingItem.key) }) {
                                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete))
                            }
                        }
                    }
                }
            }
        }
    }
}