package com.example.b8_rickandmorty.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewModelScope
import com.example.b8_rickandmorty.RickAndMortyApplication
import com.example.b8_rickandmorty.data.CharactersRepository
import com.example.b8_rickandmorty.model.Character
import com.example.b8_rickandmorty.model.Episode
import kotlinx.coroutines.launch

sealed interface CharacterDetailsUiState {
    data object Loading : CharacterDetailsUiState
    data class Success(
        val character: Character,
        val episodes: List<Episode>
    ) : CharacterDetailsUiState
    data object Error : CharacterDetailsUiState
}

class CharacterDetailsViewModel(
    private val charactersRepository: CharactersRepository
) : ViewModel() {

    var characterDetailsUiState: CharacterDetailsUiState by mutableStateOf(
        CharacterDetailsUiState.Loading
    )
        private set

    private var characterId: Int? = null

    fun getCharacter(id: Int) {
        characterId = id
        viewModelScope.launch {
            characterDetailsUiState = CharacterDetailsUiState.Loading
            characterDetailsUiState = try {
                val character = charactersRepository.getCharacter(id)
                val episodes = charactersRepository.getEpisodes(character.episodeIds)
                CharacterDetailsUiState.Success(character, episodes)
            } catch (e: Exception) {
                CharacterDetailsUiState.Error
            }
        }
    }

    fun retry() {
        characterId?.let { getCharacter(it) }
    }

    companion object {
        fun provideFactory(): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>,
                extras: CreationExtras
            ): T {
                val application = checkNotNull(
                    extras[ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY]
                ) as RickAndMortyApplication
                return CharacterDetailsViewModel(application.container.charactersRepository) as T
            }
        }
    }
}
