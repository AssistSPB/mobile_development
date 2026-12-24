package com.example.sem_pogoda.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Update
import androidx.room.Upsert
import com.example.sem_pogoda.domain.model.City
import com.example.sem_pogoda.domain.model.CurrentWeather
import com.example.sem_pogoda.domain.model.DailyForecast
import com.example.sem_pogoda.domain.model.Forecast
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "cities")
data class CityEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val country: String,
    val admin1: String,
    val latitude: Double,
    val longitude: Double,
    val population: Int,
    val isFavorite: Boolean,
    val lastSearchedAt: Long = 0L
)

@Entity(tableName = "forecasts")
data class ForecastEntity(
    @PrimaryKey val cityId: Int,
    val updatedAt: Long,
    val temperatureC: Double,
    val humidity: Int,
    val windKmh: Double,
    val weatherCode: Int,
    val currentTime: String,
    val dailyJson: String
)

class ForecastConverters {
    @TypeConverter
    fun fromDaily(list: List<DailyForecast>): String = Json.encodeToString(list)

    @TypeConverter
    fun toDaily(json: String): List<DailyForecast> = Json.decodeFromString(json)
}

@Dao
interface WeatherDao {
    @Query("SELECT * FROM cities ORDER BY isFavorite DESC, lastSearchedAt DESC")
    fun observeCities(): Flow<List<CityEntity>>

    @Query(
        "DELETE FROM cities WHERE isFavorite = 0 AND id NOT IN " +
            "(SELECT id FROM cities WHERE isFavorite = 0 ORDER BY lastSearchedAt DESC LIMIT :limit)"
    )
    suspend fun trimRecentCities(limit: Int)

    @Query("DELETE FROM forecasts WHERE cityId NOT IN (SELECT id FROM cities)")
    suspend fun trimForecasts()

    @Query("SELECT * FROM cities WHERE isFavorite = 1 ORDER BY name ASC")
    fun observeFavorites(): Flow<List<CityEntity>>

    @Query("SELECT * FROM cities WHERE id = :id")
    fun observeCity(id: Int): Flow<CityEntity?>

    @Query("SELECT * FROM cities WHERE id = :id")
    suspend fun getCity(id: Int): CityEntity?

    @Upsert
    suspend fun upsertCities(cities: List<CityEntity>)

    @Update
    suspend fun updateCity(city: CityEntity)

    @Query("SELECT * FROM forecasts WHERE cityId = :cityId")
    fun observeForecast(cityId: Int): Flow<ForecastEntity?>

    @Query("SELECT * FROM forecasts WHERE cityId = :cityId")
    suspend fun getForecast(cityId: Int): ForecastEntity?

    @Upsert
    suspend fun upsertForecast(forecast: ForecastEntity)
}

@Database(
    entities = [CityEntity::class, ForecastEntity::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(ForecastConverters::class)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun weatherDao(): WeatherDao

    companion object {
        @Volatile
        private var instance: WeatherDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cities ADD COLUMN admin1 TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE cities ADD COLUMN population INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM cities")
                db.execSQL("DELETE FROM forecasts")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cities ADD COLUMN lastSearchedAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): WeatherDatabase = instance ?: synchronized(this) {
            Room.databaseBuilder(
                context.applicationContext,
                WeatherDatabase::class.java,
                "weather.db"
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build().also { instance = it }
        }
    }
}

fun CityEntity.toDomain(): City = City(
    id = id,
    name = name,
    country = country,
    admin1 = admin1,
    latitude = latitude,
    longitude = longitude,
    population = population,
    isFavorite = isFavorite
)

fun ForecastEntity.toDomain(): Forecast = Forecast(
    cityId = cityId,
    updatedAt = updatedAt,
    current = CurrentWeather(
        temperatureC = temperatureC,
        humidity = humidity,
        windKmh = windKmh,
        weatherCode = weatherCode,
        time = currentTime
    ),
    daily = Json.decodeFromString(dailyJson)
)

fun Forecast.toEntity(): ForecastEntity = ForecastEntity(
    cityId = cityId,
    updatedAt = updatedAt,
    temperatureC = current.temperatureC,
    humidity = current.humidity,
    windKmh = current.windKmh,
    weatherCode = current.weatherCode,
    currentTime = current.time,
    dailyJson = Json.encodeToString(daily)
)
