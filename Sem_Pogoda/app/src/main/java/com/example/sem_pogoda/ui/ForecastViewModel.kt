package com.example.sem_pogoda.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewModelScope
import com.example.sem_pogoda.SemPogodaApplication
import com.example.sem_pogoda.domain.model.City
import com.example.sem_pogoda.domain.model.Forecast
import com.example.sem_pogoda.domain.model.Result
import com.example.sem_pogoda.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ForecastUiState(
    val city: City? = null,
    val forecast: Forecast? = null,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)

sealed interface ForecastEvent {
    data object Refresh : ForecastEvent
    data object ToggleFavorite : ForecastEvent
}

class ForecastViewModel(
    private val cityId: Int,
    private val repository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForecastUiState())
    val uiState: StateFlow<ForecastUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeCity(cityId).collect { city ->
                _uiState.update { it.copy(city = city) }
            }
        }
        viewModelScope.launch {
            repository.observeForecast(cityId).collect { forecast ->
                _uiState.update { it.copy(forecast = forecast) }
            }
        }
        onEvent(ForecastEvent.Refresh)
    }

    fun onEvent(event: ForecastEvent) {
        when (event) {
            ForecastEvent.Refresh -> refresh()
            ForecastEvent.ToggleFavorite -> viewModelScope.launch {
                val isFavorite = _uiState.value.city?.isFavorite ?: false
                repository.setFavorite(cityId, !isFavorite)
            }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            when (val result = repository.refreshForecast(cityId)) {
                is Result.Success -> _uiState.update { it.copy(errorMessage = null) }
                is Result.Error -> _uiState.update { it.copy(errorMessage = result.message) }
                Result.Loading -> Unit
            }
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    companion object {
        fun provideFactory(cityId: Int): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>,
                    extras: CreationExtras
                ): T {
                    val application = checkNotNull(
                        extras[ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY]
                    ) as SemPogodaApplication
                    return ForecastViewModel(
                        cityId,
                        application.container.weatherRepository
                    ) as T
                }
            }
    }
}
