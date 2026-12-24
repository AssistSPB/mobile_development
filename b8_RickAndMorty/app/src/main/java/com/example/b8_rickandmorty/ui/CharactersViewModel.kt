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
import kotlinx.coroutines.launch

sealed interface CharactersUiState {
    data object Loading : CharactersUiState
    data class Success(
        val characters: List<Character>,
        val nextPage: Int?,
        val isLoadingMore: Boolean = false,
        val loadMoreError: Boolean = false
    ) : CharactersUiState
    data object Error : CharactersUiState
}

class CharactersViewModel(
    private val charactersRepository: CharactersRepository
) : ViewModel() {

    var charactersUiState: CharactersUiState by mutableStateOf(CharactersUiState.Loading)
        private set

    init {
        getCharacters()
    }

    fun getCharacters() {
        loadPage(page = 1, firstPage = true)
    }

    fun loadNextPage() {
        val current = charactersUiState as? CharactersUiState.Success ?: return
        if (current.nextPage == null || current.isLoadingMore || current.loadMoreError) return
        loadPage(page = current.nextPage, firstPage = false)
    }

    private fun loadPage(page: Int, firstPage: Boolean) {
        viewModelScope.launch {
            val previous = charactersUiState as? CharactersUiState.Success
            if (firstPage) {
                charactersUiState = CharactersUiState.Loading
            } else {
                if (previous == null || previous.nextPage == null || previous.isLoadingMore) {
                    return@launch
                }
                charactersUiState = previous.copy(isLoadingMore = true, loadMoreError = false)
            }
            charactersUiState = try {
                val result = charactersRepository.getCharacters(page)
                val currentList = if (firstPage) emptyList() else previous?.characters.orEmpty()
                CharactersUiState.Success(
                    characters = currentList + result.characters,
                    nextPage = result.nextPage
                )
            } catch (e: Exception) {
                if (firstPage) {
                    CharactersUiState.Error
                } else {
                    previous?.copy(isLoadingMore = false, loadMoreError = true)
                        ?: CharactersUiState.Error
                }
            }
        }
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
                return CharactersViewModel(application.container.charactersRepository) as T
            }
        }
    }
}
