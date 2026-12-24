package com.example.b8_rickandmorty.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

private const val CHARACTERS_ROUTE = "characters"
private const val CHARACTER_ROUTE = "character/{characterId}"

@Composable
fun RickAndMortyApp(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = CHARACTERS_ROUTE
    ) {
        composable(CHARACTERS_ROUTE) {
            val charactersViewModel: CharactersViewModel = viewModel(
                factory = CharactersViewModel.provideFactory()
            )
            CharactersScreen(
                charactersUiState = charactersViewModel.charactersUiState,
                onCharacterClicked = { id ->
                    navController.navigate("character/$id")
                },
                onLoadNextPage = { charactersViewModel.loadNextPage() },
                onRetry = { charactersViewModel.getCharacters() }
            )
        }
        composable(CHARACTER_ROUTE) { backStackEntry ->
            val characterId = backStackEntry.arguments?.getString("characterId")?.toIntOrNull()
                ?: 1
            val detailsViewModel: CharacterDetailsViewModel = viewModel(
                factory = CharacterDetailsViewModel.provideFactory()
            )
            LaunchedEffect(characterId) {
                detailsViewModel.getCharacter(characterId)
            }
            CharacterDetailsScreen(
                characterDetailsUiState = detailsViewModel.characterDetailsUiState,
                onBackClicked = { navController.navigateUp() },
                onRetry = { detailsViewModel.retry() }
            )
        }
    }
}
