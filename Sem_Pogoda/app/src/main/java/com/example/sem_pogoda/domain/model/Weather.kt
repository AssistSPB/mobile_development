package com.example.sem_pogoda.domain.model

import kotlinx.serialization.Serializable

data class City(
    val id: Int,
    val name: String,
    val country: String,
    val admin1: String = "",
    val latitude: Double,
    val longitude: Double,
    val population: Int = 0,
    val isFavorite: Boolean = false
) {
    val subtitle: String
        get() = listOf(country, admin1)
            .filter { it.isNotBlank() && !it.equals(name, ignoreCase = true) }
            .distinct()
            .joinToString(", ")
}

@Serializable
data class CurrentWeather(
    val temperatureC: Double,
    val humidity: Int,
    val windKmh: Double,
    val weatherCode: Int,
    val time: String
)

@Serializable
data class DailyForecast(
    val date: String,
    val weatherCode: Int,
    val maxTempC: Double,
    val minTempC: Double
)

@Serializable
data class Forecast(
    val cityId: Int,
    val updatedAt: Long,
    val current: CurrentWeather,
    val daily: List<DailyForecast>
)

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
    data object Loading : Result<Nothing>()
}

fun weatherDescription(code: Int): String = when (code) {
    0 -> "Ясно"
    1 -> "Преимущественно ясно"
    2 -> "Переменная облачность"
    3 -> "Пасмурно"
    45, 48 -> "Туман"
    51, 53, 55 -> "Морось"
    56, 57 -> "Ледяная морось"
    61, 63, 65 -> "Дождь"
    66, 67 -> "Ледяной дождь"
    71, 73, 75, 77 -> "Снег"
    80, 81, 82 -> "Ливень"
    85, 86 -> "Снегопад"
    95 -> "Гроза"
    96, 99 -> "Гроза с градом"
    else -> "Неизвестно"
}

fun weatherEmoji(code: Int): String = when (code) {
    0 -> "☀️"
    1, 2 -> "🌤️"
    3 -> "☁️"
    45, 48 -> "🌫️"
    51, 53, 55, 56, 57 -> "🌦️"
    61, 63, 65, 66, 67, 80, 81, 82 -> "🌧️"
    71, 73, 75, 77, 85, 86 -> "❄️"
    95, 96, 99 -> "⛈️"
    else -> "🌡️"
}
