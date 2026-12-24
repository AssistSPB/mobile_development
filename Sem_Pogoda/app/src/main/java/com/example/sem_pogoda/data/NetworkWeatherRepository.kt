package com.example.sem_pogoda.data

import android.util.Log
import com.example.sem_pogoda.data.local.CityEntity
import com.example.sem_pogoda.data.local.WeatherDao
import com.example.sem_pogoda.data.local.toDomain
import com.example.sem_pogoda.data.local.toEntity
import com.example.sem_pogoda.data.network.ForecastApiService
import com.example.sem_pogoda.data.network.GeocodingApiService
import com.example.sem_pogoda.data.network.NominatimApiService
import com.example.sem_pogoda.data.network.ReverseGeocodingApiService
import com.example.sem_pogoda.data.network.YandexForecastApiService
import com.example.sem_pogoda.data.network.toDomain
import com.example.sem_pogoda.domain.model.City
import com.example.sem_pogoda.domain.model.CurrentWeather
import com.example.sem_pogoda.domain.model.DailyForecast
import com.example.sem_pogoda.domain.model.Forecast
import com.example.sem_pogoda.domain.model.Result
import com.example.sem_pogoda.domain.repository.WeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.math.abs

private const val CACHE_TTL_MS = 30L * 60 * 1000
private const val MAX_SEARCH_RESULTS = 6
private const val MAX_RECENT_CITIES = 10

class NetworkWeatherRepository(
    private val geocodingApi: GeocodingApiService,
    private val nominatimApi: NominatimApiService,
    private val reverseGeocodingApi: ReverseGeocodingApiService,
    private val yandexForecastApi: YandexForecastApiService,
    private val yandexApiKey: String,
    private val forecastApi: ForecastApiService,
    private val dao: WeatherDao
) : WeatherRepository {

    override fun observeCities(): Flow<List<City>> =
        dao.observeCities().map { list -> list.map { it.toDomain() } }

    override fun observeFavorites(): Flow<List<City>> =
        dao.observeFavorites().map { list -> list.map { it.toDomain() } }

    override fun observeCity(cityId: Int): Flow<City?> =
        dao.observeCity(cityId).map { it?.toDomain() }

    override fun observeForecast(cityId: Int): Flow<Forecast?> =
        dao.observeForecast(cityId).map { it?.toDomain() }

    override suspend fun searchCities(query: String): Result<List<City>> {
        if (query.isBlank()) return Result.Success(emptyList())
        return withContext(Dispatchers.IO) {
            try {
                val response = geocodingApi.searchCities(query.trim())
                // По одному самому крупному городу с каждым названием, плюс отсекаем
                // мелкие одноимённые объекты (например, Moscow, США или Kemerovo Airport):
                // оставляем только варианты с населением не меньше 5% от самого крупного.
                val candidates = response.results.orEmpty()
                    .groupBy { it.name.lowercase() }
                    .map { (_, matches) -> matches.maxByOrNull { it.population ?: 0 }!! }
                    .sortedByDescending { it.population ?: 0 }
                val maxPopulation = candidates.firstOrNull()?.population ?: 0
                val filtered = if (maxPopulation > 0) {
                    candidates.filter { (it.population ?: 0) >= maxPopulation / 20 }
                } else {
                    candidates.take(3)
                }
                val now = System.currentTimeMillis()
                val unique = filtered.take(MAX_SEARCH_RESULTS)
                    .map { dto ->
                        CityEntity(
                            id = dto.id,
                            name = dto.name,
                            country = dto.country.orEmpty(),
                            admin1 = dto.admin1.orEmpty(),
                            latitude = dto.latitude,
                            longitude = dto.longitude,
                            population = dto.population ?: 0,
                            isFavorite = dao.getCity(dto.id)?.isFavorite ?: false,
                            lastSearchedAt = now
                        )
                    }
                dao.upsertCities(unique)
                dao.trimRecentCities(MAX_RECENT_CITIES)
                dao.trimForecasts()
                Result.Success(unique.map { it.toDomain() })
            } catch (e: Exception) {
                Log.e("SemPogoda", "searchCities failed", e)
                Result.Error(e.message ?: "Ошибка сети")
            }
        }
    }

    override suspend fun resolveLocation(latitude: Double, longitude: Double): Result<City> =
        withContext(Dispatchers.IO) {
            var lastError: Exception? = null
            // Nominatim (OpenStreetMap) работает в РФ без VPN; BigDataCloud — резерв.
            try {
                val response = nominatimApi.reverseGeocode(latitude, longitude)
                val address = response.address
                val name = address?.city
                    ?: address?.town
                    ?: address?.village
                    ?: address?.municipality
                    ?: response.name
                    ?: "Моё местоположение"
                val id = locationCityId(latitude, longitude)
                val cityEntity = CityEntity(
                    id = id,
                    name = name,
                    country = address?.country.orEmpty(),
                    admin1 = address?.state ?: address?.region.orEmpty(),
                    latitude = response.lat?.toDoubleOrNull() ?: latitude,
                    longitude = response.lon?.toDoubleOrNull() ?: longitude,
                    population = 0,
                    isFavorite = dao.getCity(id)?.isFavorite ?: false,
                    lastSearchedAt = System.currentTimeMillis()
                )
                dao.upsertCities(listOf(cityEntity))
                dao.trimRecentCities(MAX_RECENT_CITIES)
                dao.trimForecasts()
                return@withContext Result.Success(cityEntity.toDomain())
            } catch (e: Exception) {
                Log.e("SemPogoda", "Nominatim reverse geocode failed", e)
                lastError = e
            }
            try {
                val response = reverseGeocodingApi.reverseGeocode(latitude, longitude)
                val name = response.city
                    ?: response.locality
                    ?: response.principalSubdivision
                    ?: "Моё местоположение"
                val id = locationCityId(latitude, longitude)
                val cityEntity = CityEntity(
                    id = id,
                    name = name,
                    country = response.countryName.orEmpty(),
                    admin1 = response.principalSubdivision.orEmpty(),
                    latitude = response.latitude,
                    longitude = response.longitude,
                    population = 0,
                    isFavorite = dao.getCity(id)?.isFavorite ?: false,
                    lastSearchedAt = System.currentTimeMillis()
                )
                dao.upsertCities(listOf(cityEntity))
                dao.trimRecentCities(MAX_RECENT_CITIES)
                dao.trimForecasts()
                Result.Success(cityEntity.toDomain())
            } catch (e: Exception) {
                Log.e("SemPogoda", "reverse geocode failed", e)
                Result.Error(lastError?.message ?: e.message ?: "Не удалось определить город")
            }
        }

    /** Сначала отдаём кэш (через observeForecast), затем обновляем из сети при истечении TTL. */
    override suspend fun refreshForecast(cityId: Int): Result<Forecast> =
        withContext(Dispatchers.IO) {
            val cached = dao.getForecast(cityId)
            if (cached != null && System.currentTimeMillis() - cached.updatedAt < CACHE_TTL_MS) {
                return@withContext Result.Success(cached.toDomain())
            }
            val city = dao.getCity(cityId)
                ?: return@withContext Result.Error("Город не найден в кэше")
            var lastError: Exception? = null
            // Если задан ключ Яндекс.Погоды, сначала пробуем его; при ошибке — Open-Meteo.
            if (yandexApiKey.isNotBlank()) {
                try {
                    val forecast = yandexForecastApi
                        .getForecast(yandexApiKey, city.latitude, city.longitude)
                        .toDomain(cityId)
                    dao.upsertForecast(forecast.toEntity())
                    return@withContext Result.Success(forecast)
                } catch (e: Exception) {
                    Log.e("SemPogoda", "Yandex forecast failed", e)
                    lastError = e
                }
            }
            try {
                val response = forecastApi.getForecast(city.latitude, city.longitude)
                val count = minOf(
                    response.daily.time.size,
                    response.daily.weatherCode.size,
                    response.daily.maxTempC.size,
                    response.daily.minTempC.size
                )
                val forecast = Forecast(
                    cityId = cityId,
                    updatedAt = System.currentTimeMillis(),
                    current = CurrentWeather(
                        temperatureC = response.current.temperatureC,
                        humidity = response.current.humidity,
                        windKmh = response.current.windKmh,
                        weatherCode = response.current.weatherCode,
                        time = response.current.time
                    ),
                    daily = (0 until count).map { i ->
                        DailyForecast(
                            date = response.daily.time[i],
                            weatherCode = response.daily.weatherCode[i],
                            maxTempC = response.daily.maxTempC[i],
                            minTempC = response.daily.minTempC[i]
                        )
                    }
                )
                dao.upsertForecast(forecast.toEntity())
                Result.Success(forecast)
            } catch (e: Exception) {
                Log.e("SemPogoda", "refreshForecast failed", e)
                Result.Error(lastError?.message ?: e.message ?: "Ошибка сети")
            }
        }

    override suspend fun setFavorite(cityId: Int, isFavorite: Boolean) =
        withContext(Dispatchers.IO) {
            val city = dao.getCity(cityId) ?: return@withContext
            dao.updateCity(city.copy(isFavorite = isFavorite))
        }

    /** Отрицательный ID не пересекается с ID городов из Open-Meteo. */
    private fun locationCityId(latitude: Double, longitude: Double): Int =
        -((abs((latitude * 100).toInt()) * 100_000) + abs((longitude * 100).toInt()))
}
