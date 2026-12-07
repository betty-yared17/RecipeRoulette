package com.example.reciperoulette

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import com.google.firebase.auth.FirebaseAuth

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit, onSignUpClick: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("recipe_prefs", Context.MODE_PRIVATE) }
    val savedRemember = prefs.getBoolean("remember", false)

    var email by remember { mutableStateOf(if (savedRemember) prefs.getString("email", "") ?: "" else "") }
    var password by remember { mutableStateOf(if (savedRemember) prefs.getString("password", "") ?: "" else "") }
    var rememberMe by remember { mutableStateOf(savedRemember) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val auth = FirebaseAuth.getInstance()
    val emptyFieldsError = stringResource(R.string.error_empty_fields)
    val loginFailedError = stringResource(R.string.error_login_failed)

    LaunchedEffect(Unit) {
        val user = auth.currentUser
        if (user != null) {
            if (savedRemember) {
                onLoginSuccess()
            } else {
                auth.signOut()
            }
        }
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.email)) },
            singleLine = true,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.password)) },
            singleLine = true,
            enabled = !isLoading,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.remember_me))
            Spacer(modifier = Modifier.weight(1f))
            Switch(checked = rememberMe, onCheckedChange = { rememberMe = it }, enabled = !isLoading)
        }

        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    errorMessage = emptyFieldsError
                    return@Button
                }
                isLoading = true
                errorMessage = ""
                auth.signInWithEmailAndPassword(email.trim(), password)
                    .addOnCompleteListener { task ->
                        isLoading = false
                        if (task.isSuccessful) {
                            // Save or clear remembered credentials
                            prefs.edit {
                                if (rememberMe) {
                                    putString("email", email.trim())
                                    putString("password", password)
                                    putBoolean("remember", true)
                                } else {
                                    clear()
                                }
                            }
                            onLoginSuccess()
                        } else {
                            errorMessage = task.exception?.message ?: loginFailedError
                        }
                    }
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.login))
        }

        if (isLoading) {
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator()
        }

        TextButton(onClick = onSignUpClick, enabled = !isLoading) {
            Text(stringResource(R.string.go_to_signup))
        }
    }
}