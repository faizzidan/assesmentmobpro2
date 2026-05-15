package com.example.assesmentmobpro2.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.assesmentmobpro2.ui.screens.*
import com.example.assesmentmobpro2.ui.viewmodel.*

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Level : Screen("level")
    object Game : Screen("game/{level}") {
        fun createRoute(level: Int) = "game/$level"
    }
    object Settings : Screen("settings")
    object WordList : Screen("word_list")
    object AddEditWord : Screen("add_edit_word?wordId={wordId}") {
        fun createRoute(wordId: Int? = null) = if (wordId != null) "add_edit_word?wordId=$wordId" else "add_edit_word"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    themeViewModel: ThemeViewModel
) {
    val userName by themeViewModel.userName.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                userName = userName,
                onPlayClick = { navController.navigate(Screen.Level.route) },
                onProfileClick = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.Level.route) {
            LevelScreen(
                onLevelSelected = { level ->
                    navController.navigate(Screen.Game.createRoute(level))
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.Game.route,
            arguments = listOf(navArgument("level") { type = NavType.IntType })
        ) { backStackEntry ->
            val level = backStackEntry.arguments?.getInt("level") ?: 1
            val gameViewModel: GameViewModel = viewModel(factory = GameViewModel.Factory)
            
            // Start game when screen is entered
            androidx.compose.runtime.LaunchedEffect(level) {
                gameViewModel.startGame(level)
            }
            
            GameScreen(
                viewModel = gameViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = themeViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.WordList.route) {
            val wordViewModel: WordViewModel = viewModel(factory = WordViewModel.Factory)
            WordListScreen(
                viewModel = wordViewModel,
                onAddClick = { navController.navigate(Screen.AddEditWord.createRoute()) },
                onEditClick = { wordId ->
                    navController.navigate(Screen.AddEditWord.createRoute(wordId))
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.AddEditWord.route,
            arguments = listOf(navArgument("wordId") { 
                type = NavType.IntType
                nullable = false // Default to 0 or check if it exists
                defaultValue = -1
            })
        ) { backStackEntry ->
            val wordId = backStackEntry.arguments?.getInt("wordId").takeIf { it != -1 }
            val wordViewModel: WordViewModel = viewModel(factory = WordViewModel.Factory)
            AddEditWordScreen(
                viewModel = wordViewModel,
                wordId = wordId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
