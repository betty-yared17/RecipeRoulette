package com.example.reciperoulette

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.reciperoulette.ui.theme.RecipeRouletteTheme
import com.google.firebase.auth.FirebaseAuth
import android.app.LocaleManager
import android.os.LocaleList
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RecipeRouletteTheme {
                AppNavigation()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val current = configuration.locales[0].language

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopBar = currentRoute != null && currentRoute != "login" && currentRoute != "signup"

    Scaffold(
        topBar = {
            if (showTopBar) {
                TopAppBar(
                    title = { Text(stringResource(R.string.app_name)) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    navigationIcon = {
                        // Back arrow everywhere except Home
                        if (currentRoute != "home") {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.back)
                                )
                            }
                        }
                    },

                    actions = {
                        // Switch app language (Android 13+ per-app language)
                        TextButton(
                            onClick = {
                                val localeManager = context.getSystemService(LocaleManager::class.java)
                                val next = if (current == "es") "en" else "es"
                                localeManager.applicationLocales = LocaleList.forLanguageTags(next)
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text(stringResource(R.string.switch_language))
                        }
                        if (currentRoute != "home") {
                            IconButton(onClick = {
                                navController.popBackStack("home", inclusive = false)
                            }) {
                                Icon(Icons.Filled.Home, contentDescription = stringResource(R.string.home_title))
                            }
                        }
                        IconButton(onClick = {
                            FirebaseAuth.getInstance().signOut()
                            navController.navigate("login") {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = stringResource(R.string.logout)
                            )
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(innerPadding)  // replaces the old 40.dp top padding
        ) {
            composable("login") {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onSignUpClick = { navController.navigate("signup") }
                )
            }
            composable("signup") {
                SignUpScreen(
                    onSignUpSuccess = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onBackToLogin = { navController.popBackStack() }
                )
            }
            composable("home") {
                HomeScreen(
                    onSearch = { type, query ->
                        navController.navigate("results/$type/${Uri.encode(query)}")
                    },
                    onMealClick = { id -> navController.navigate("detail/$id") },
                    onFavoritesClick = { navController.navigate("favorites") },
                    onShoppingListClick = { navController.navigate("shopping") }
                )
            }
            composable("results/{type}/{query}") { entry ->
                val type = entry.arguments?.getString("type") ?: "name"
                val query = entry.arguments?.getString("query") ?: ""
                ResultsScreen(
                    type = type,
                    query = query,
                    onMealClick = { id -> navController.navigate("detail/$id") }
                )
            }
            composable("detail/{mealId}") { entry ->
                val mealId = entry.arguments?.getString("mealId") ?: ""
                DetailScreen(mealId = mealId)
            }
            composable("favorites") {
                FavoritesScreen(onMealClick = { id -> navController.navigate("detail/$id") })
            }
            composable("shopping") {
                ShoppingListScreen()
            }
        }
    }
}