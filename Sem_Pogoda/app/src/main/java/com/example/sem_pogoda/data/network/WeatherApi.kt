package com.example.sem_pogoda.data.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.Query

@Serializable
data class GeocodingResponse(
    val results: List<GeoCityDto>? = null
)

@Serializable
data class GeoCityDto(
    val id: Int,
    val name: String,
    val country: String? = null,
    @SerialName("admin1") val admin1: String? = null,
    val latitude: Double,
    val longitude: Double,
    val population: Int? = null
)

@Serializable
data class NominatimReverseResponse(
    val name: String? = null,
    val lat: String? = null,
    val lon: String? = null,
    val address: NominatimAddress? = null
)

@Serializable
data class NominatimAddress(
    val city: String? = null,
    val town: String? = null,
    val village: String? = null,
    val municipality: String? = null,
    val state: String? = null,
    val region: String? = null,
    val country: String? = null
)

@Serializable
data class ReverseGeoResponse(
    val city: String? = null,
    val locality: String? = null,
    @SerialName("principalSubdivision") val principalSubdivision: String? = null,
    @SerialName("countryName") val countryName: String? = null,
    val latitude: Double,
    val longitude: Double
)

@Serializable
data class ForecastResponse(
    val current: CurrentWeatherDto,
    val daily: DailyWeatherDto
)

@Serializable
data class CurrentWeatherDto(
    val time: String,
    @SerialName("temperature_2m") val temperatureC: Double,
    @SerialName("relative_humidity_2m") val humidity: Int,
    @SerialName("weather_code") val weatherCode: Int,
    @SerialName("wind_speed_10m") val windKmh: Double
)

@Serializable
data class DailyWeatherDto(
    val time: List<String>,
    @SerialName("weather_code") val weatherCode: List<Int>,
    @SerialName("temperature_2m_max") val maxTempC: List<Double>,
    @SerialName("temperature_2m_min") val minTempC: List<Double>
)

interface GeocodingApiService {
    @GET("v1/search")
    suspend fun searchCities(
        @Query("name") name: String,
        @Query("count") count: Int = 20,
        @Query("language") language: String = "ru",
        @Query("format") format: String = "json"
    ): GeocodingResponse
}

/** Основной обратный геокодер: доступен в РФ без VPN и без ключа. */
interface NominatimApiService {
    @GET("reverse")
    @Headers("User-Agent: SemPogoda/1.0 (student project)")
    suspend fun reverseGeocode(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("format") format: String = "json",
        @Query("accept-language") language: String = "ru",
        @Query("zoom") zoom: Int = 10
    ): NominatimReverseResponse
}

/** Резервный обратный геокодер. */
interface ReverseGeocodingApiService {
    @GET("data/reverse-geocode-client")
    suspend fun reverseGeocode(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("localityLanguage") language: String = "ru"
    ): ReverseGeoResponse
}

@Serializable
data class YandexForecastResponse(
    val fact: YandexFactDto,
    val forecasts: List<YandexDayDto> = emptyList()
)

@Serializable
data class YandexFactDto(
    val temp: Double,
    val humidity: Int,
    @SerialName("wind_speed") val windSpeedMs: Double,
    val condition: String,
    @SerialName("obs_time") val obsTime: Long = 0L
)

@Serializable
data class YandexDayDto(
    val date: String,
    val parts: YandexPartsDto? = null
)

@Serializable
data class YandexPartsDto(
    @SerialName("day_short") val dayShort: YandexPartDto? = null,
    @SerialName("night_short") val nightShort: YandexPartDto? = null,
    val day: YandexFullPartDto? = null,
    val night: YandexFullPartDto? = null
)

@Serializable
data class YandexPartDto(
    val temp: Double? = null,
    val condition: String? = null
)

@Serializable
data class YandexFullPartDto(
    @SerialName("temp_max") val tempMax: Double? = null,
    @SerialName("temp_min") val tempMin: Double? = null,
    val condition: String? = null
)

interface YandexForecastApiService {
    @GET("v2/forecast")
    suspend fun getForecast(
        @Header("X-Yandex-Weather-Key") apiKey: String,
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("lang") language: String = "ru_RU",
        @Query("limit") limit: Int = 7,
        @Query("hours") hours: Boolean = false
    ): YandexForecastResponse
}

interface ForecastApiService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 7
    ): ForecastResponse
}
