package com.example.sem_pogoda.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

private const val SEARCH_ROUTE = "search"
private const val FAVORITES_ROUTE = "favorites"
private const val FORECAST_ROUTE = "forecast/{cityId}"
private const val CITY_ID_ARG = "cityId"

@Composable
fun WeatherApp(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = SEARCH_ROUTE
    ) {
        composable(SEARCH_ROUTE) {
            val viewModel: SearchViewModel = viewModel(
                factory = SearchViewModel.provideFactory()
            )
            SearchScreen(
                viewModel = viewModel,
                onCityClick = { cityId -> navController.navigate("forecast/$cityId") },
                onOpenFavorites = { navController.navigate(FAVORITES_ROUTE) }
            )
        }
        composable(FAVORITES_ROUTE) {
            val viewModel: FavoritesViewModel = viewModel(
                factory = FavoritesViewModel.provideFactory()
            )
            FavoritesScreen(
                viewModel = viewModel,
                onCityClick = { cityId -> navController.navigate("forecast/$cityId") },
                onBackClicked = { navController.navigateUp() },
                onOpenSearch = { navController.popBackStack(SEARCH_ROUTE, inclusive = false) }
            )
        }
        composable(
            route = FORECAST_ROUTE,
            arguments = listOf(
                navArgument(CITY_ID_ARG) { type = NavType.IntType }
            )
        ) { entry ->
            val cityId = entry.arguments?.getInt(CITY_ID_ARG) ?: return@composable
            val viewModel: ForecastViewModel = viewModel(
                factory = ForecastViewModel.provideFactory(cityId)
            )
            ForecastScreen(
                viewModel = viewModel,
                onBackClicked = { navController.navigateUp() }
            )
        }
    }
}
