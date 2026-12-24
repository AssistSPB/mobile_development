package com.example.sem_pogoda.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewModelScope
import com.example.sem_pogoda.SemPogodaApplication
import com.example.sem_pogoda.domain.model.City
import com.example.sem_pogoda.domain.model.Result
import com.example.sem_pogoda.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val cities: List<City> = emptyList(),
    val resultIds: List<Int>? = null,
    val isLoading: Boolean = false,
    val isLocating: Boolean = false,
    val errorMessage: String? = null,
    val locationError: String? = null
) {
    val visibleCities: List<City>
        get() = resultIds?.mapNotNull { id -> cities.find { it.id == id } } ?: cities
}

sealed interface SearchEvent {
    data class Search(val query: String) : SearchEvent
    data class ToggleFavorite(val cityId: Int) : SearchEvent
    data class LocationFound(val latitude: Double, val longitude: Double) : SearchEvent
    data class LocationError(val message: String) : SearchEvent
}

class SearchViewModel(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _detectedCityId = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val detectedCityId: SharedFlow<Int> = _detectedCityId.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.observeCities().collect { cities ->
                _uiState.update { it.copy(cities = cities) }
            }
        }
    }

    fun onEvent(event: SearchEvent) {
        when (event) {
            is SearchEvent.Search -> search(event.query)
            is SearchEvent.ToggleFavorite -> viewModelScope.launch {
                val isFavorite = _uiState.value.cities.find { it.id == event.cityId }?.isFavorite ?: false
                repository.setFavorite(event.cityId, !isFavorite)
            }
            is SearchEvent.LocationFound -> locate(event.latitude, event.longitude)
            is SearchEvent.LocationError -> _uiState.update {
                it.copy(isLocating = false, locationError = event.message)
            }
        }
    }

    private fun search(query: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, locationError = null) }
            when (val result = repository.searchCities(query)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(resultIds = result.data.map { city -> city.id }, isLoading = false)
                    }
                    // Заранее кэшируем прогноз для найденных городов, чтобы они открывались и офлайн.
                    result.data.forEach { city ->
                        launch { repository.refreshForecast(city.id) }
                    }
                }
                is Result.Error -> _uiState.update {
                    it.copy(errorMessage = result.message, isLoading = false)
                }
                Result.Loading -> Unit
            }
        }
    }

    private fun locate(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLocating = true, locationError = null) }
            when (val result = repository.resolveLocation(latitude, longitude)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLocating = false,
                            resultIds = listOf(result.data.id)
                        )
                    }
                    _detectedCityId.emit(result.data.id)
                }
                is Result.Error -> _uiState.update {
                    it.copy(isLocating = false, locationError = result.message)
                }
                Result.Loading -> Unit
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
                return SearchViewModel(application.container.weatherRepository) as T
            }
        }
    }
}
