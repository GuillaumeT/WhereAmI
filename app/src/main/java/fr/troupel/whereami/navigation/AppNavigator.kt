package fr.troupel.whereami.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import fr.troupel.whereami.ui.menu.MenuScreen
import fr.troupel.whereami.ui.options.OptionsScreen

/**
 * @param onNewGame called right before navigating to [Screen.Game], to start a fresh game.
 * @param gameContent the game UI, hosted at [Screen.Game].
 */
@Composable
fun AppNavigator(
    onNewGame: () -> Unit,
    gameContent: @Composable () -> Unit,
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Menu.route) {
        composable(Screen.Menu.route) {
            MenuScreen(
                onNewGame = {
                    onNewGame()
                    navController.navigate(Screen.Game.route)
                },
                onOptions = { navController.navigate(Screen.Options.route) },
            )
        }
        composable(Screen.Game.route) {
            gameContent()
        }
        composable(Screen.Options.route) {
            OptionsScreen(onBack = { navController.popBackStack() })
        }
    }
}
