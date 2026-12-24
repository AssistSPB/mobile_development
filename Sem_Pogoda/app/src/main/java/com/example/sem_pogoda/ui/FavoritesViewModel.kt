package com.example.sem_pogoda.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewModelScope
import com.example.sem_pogoda.SemPogodaApplication
import com.example.sem_pogoda.domain.model.City
import com.example.sem_pogoda.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val cities: List<City> = emptyList()
)

sealed interface FavoritesEvent {
    data class ToggleFavorite(val cityId: Int) : FavoritesEvent
}

class FavoritesViewModel(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeFavorites().collect { cities ->
                _uiState.update { it.copy(cities = cities) }
            }
        }
    }

    fun onEvent(event: FavoritesEvent) {
        when (event) {
            is FavoritesEvent.ToggleFavorite -> viewModelScope.launch {
                repository.setFavorite(event.cityId, false)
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
                ) as SemPogodaApplication
                return FavoritesViewModel(application.container.weatherRepository) as T
            }
        }
    }
}
