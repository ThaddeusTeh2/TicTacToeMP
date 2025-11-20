package com.dx.tictactoemp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.dx.tictactoemp.ui.screen.game.GameScreen
import com.dx.tictactoemp.ui.screen.home.HomeScreen
import com.dx.tictactoemp.ui.screen.login.LoginScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Route.Login,
        modifier = modifier
    ) {
        composable<Route.Login> {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(Route.Home) {
                        popUpTo(Route.Login) { inclusive = true }
                    }
                }
            )
        }

        composable<Route.Home> {
            HomeScreen(
                onNavigateToGame = { roomId ->
                    navController.navigate(Route.Game(roomId))
                },
                onSignOut = {
                    navController.navigate(Route.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable<Route.Game> { backStackEntry ->
            val game = backStackEntry.toRoute<Route.Game>()
            GameScreen(
                roomId = game.roomId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
