package com.example.sem_pogoda.data.network

import com.example.sem_pogoda.domain.model.CurrentWeather
import com.example.sem_pogoda.domain.model.DailyForecast
import com.example.sem_pogoda.domain.model.Forecast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Приводит текстовые условия Яндекс.Погоды к кодам WMO, уже используемым в UI. */
fun yandexConditionToCode(condition: String?): Int = when (condition) {
    "clear" -> 0
    "partly-cloudy" -> 2
    "cloudy", "overcast" -> 3
    "light-rain" -> 51
    "rain" -> 61
    "heavy-rain" -> 65
    "showers" -> 80
    "wet-snow" -> 56
    "light-snow" -> 71
    "snow" -> 75
    "snow-showers" -> 85
    "hail" -> 96
    "thunderstorm", "thunderstorm-with-rain" -> 95
    "thunderstorm-with-hail" -> 96
    else -> 3
}

fun YandexForecastResponse.toDomain(cityId: Int): Forecast {
    val time = if (fact.obsTime > 0) {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            .format(Date(fact.obsTime * 1000))
    } else {
        ""
    }
    return Forecast(
        cityId = cityId,
        updatedAt = System.currentTimeMillis(),
        current = CurrentWeather(
            temperatureC = fact.temp,
            humidity = fact.humidity,
            windKmh = fact.windSpeedMs * 3.6,
            weatherCode = yandexConditionToCode(fact.condition),
            time = time
        ),
        daily = forecasts.map { day ->
            val parts = day.parts
            DailyForecast(
                date = day.date,
                weatherCode = yandexConditionToCode(
                    parts?.dayShort?.condition ?: parts?.day?.condition
                ),
                maxTempC = parts?.dayShort?.temp
                    ?: parts?.day?.tempMax
                    ?: fact.temp,
                minTempC = parts?.nightShort?.temp
                    ?: parts?.night?.tempMin
                    ?: fact.temp
            )
        }
    )
}
