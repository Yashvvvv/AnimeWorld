package com.example.animeworld

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.animeworld.di.ServiceLocator
import com.example.animeworld.ui.detail.AnimeDetailScreen
import com.example.animeworld.ui.list.AnimeListScreen
import com.example.animeworld.ui.list.AnimeListViewModel
import com.example.animeworld.ui.detail.AnimeDetailViewModel
import com.example.animeworld.ui.settings.SettingsScreen
import com.example.animeworld.ui.theme.AnimeWorldTheme
import com.example.animeworld.ui.theme.ThemeStyle
import kotlinx.coroutines.launch
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash before super and setContent
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings = ServiceLocator.provideSettings(this)
            val showImages by settings.showImagesFlow.collectAsState(initial = true)
            val themeName by settings.themeStyleFlow.collectAsState(initial = ThemeStyle.System.name)
            val scope = rememberCoroutineScope()
            val themeStyle = runCatching { ThemeStyle.valueOf(themeName) }.getOrElse { ThemeStyle.System }

            AnimeWorldTheme(themeStyle = themeStyle) {
                val navController = rememberNavController()
                androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                    NavHost(navController = navController, startDestination = "list") {
                        composable("list") {
                            val vm: AnimeListViewModel = viewModel(factory = ServiceLocator.provideAnimeListViewModelFactory(this@MainActivity))
                            AnimeListScreen(
                                viewModel = vm,
                                onAnimeClick = { id -> navController.navigate("detail/$id") },
                                showImages = showImages,
                                onToggleShowImages = { scope.launch { settings.setShowImages(!showImages) } },
                                onOpenSettings = { navController.navigate("settings") }
                            )
                        }
                        composable(
                            route = "detail/{id}",
                            arguments = listOf(navArgument("id") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getInt("id") ?: 0
                            val vm: AnimeDetailViewModel = viewModel(factory = ServiceLocator.provideAnimeDetailViewModelFactory(this@MainActivity, id))
                            AnimeDetailScreen(
                                viewModel = vm,
                                onBack = { navController.popBackStack() },
                                showImages = showImages,
                                onToggleShowImages = { scope.launch { settings.setShowImages(!showImages) } }
                            )
                        }
                        composable("settings") {
                            SettingsScreen(settings = settings, onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}