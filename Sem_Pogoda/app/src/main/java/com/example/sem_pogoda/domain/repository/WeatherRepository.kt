package com.example.sem_pogoda.domain.repository

import com.example.sem_pogoda.domain.model.City
import com.example.sem_pogoda.domain.model.Forecast
import com.example.sem_pogoda.domain.model.Result
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    fun observeCities(): Flow<List<City>>
    fun observeFavorites(): Flow<List<City>>
    fun observeCity(cityId: Int): Flow<City?>
    fun observeForecast(cityId: Int): Flow<Forecast?>
    suspend fun searchCities(query: String): Result<List<City>>
    suspend fun resolveLocation(latitude: Double, longitude: Double): Result<City>
    suspend fun refreshForecast(cityId: Int): Result<Forecast>
    suspend fun setFavorite(cityId: Int, isFavorite: Boolean)
}
