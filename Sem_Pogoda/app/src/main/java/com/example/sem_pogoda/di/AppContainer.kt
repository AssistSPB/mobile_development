package com.example.sem_pogoda.di

import android.content.Context
import com.example.sem_pogoda.BuildConfig
import com.example.sem_pogoda.data.NetworkWeatherRepository
import com.example.sem_pogoda.data.local.WeatherDatabase
import com.example.sem_pogoda.data.network.ForecastApiService
import com.example.sem_pogoda.data.network.GeocodingApiService
import com.example.sem_pogoda.data.network.NominatimApiService
import com.example.sem_pogoda.data.network.ReverseGeocodingApiService
import com.example.sem_pogoda.data.network.YandexForecastApiService
import com.example.sem_pogoda.domain.repository.WeatherRepository
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit

interface AppContainer {
    val weatherRepository: WeatherRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val json = Json { ignoreUnknownKeys = true }

    private fun createRetrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val geocodingApi: GeocodingApiService by lazy {
        createRetrofit("https://geocoding-api.open-meteo.com/")
            .create(GeocodingApiService::class.java)
    }

    private val nominatimApi: NominatimApiService by lazy {
        createRetrofit("https://nominatim.openstreetmap.org/")
            .create(NominatimApiService::class.java)
    }

    private val reverseGeocodingApi: ReverseGeocodingApiService by lazy {
        createRetrofit("https://api.bigdatacloud.net/")
            .create(ReverseGeocodingApiService::class.java)
    }

    private val yandexForecastApi: YandexForecastApiService by lazy {
        createRetrofit("https://api.weather.yandex.ru/")
            .create(YandexForecastApiService::class.java)
    }

    private val forecastApi: ForecastApiService by lazy {
        createRetrofit("https://api.open-meteo.com/")
            .create(ForecastApiService::class.java)
    }

    private val dao = WeatherDatabase.getInstance(context).weatherDao()

    override val weatherRepository: WeatherRepository by lazy {
        NetworkWeatherRepository(
            geocodingApi = geocodingApi,
            nominatimApi = nominatimApi,
            reverseGeocodingApi = reverseGeocodingApi,
            yandexForecastApi = yandexForecastApi,
            yandexApiKey = BuildConfig.YANDEX_WEATHER_KEY,
            forecastApi = forecastApi,
            dao = dao
        )
    }
}
