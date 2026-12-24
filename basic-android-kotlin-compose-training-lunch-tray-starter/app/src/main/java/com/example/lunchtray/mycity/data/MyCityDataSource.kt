package com.example.lunchtray.mycity.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.lunchtray.R

/** Категория рекомендаций. Все тексты и изображения хранятся в ресурсах. */
enum class PlaceCategory(
    val id: String,
    @param:StringRes val titleRes: Int,
    @param:DrawableRes val imageRes: Int
) {
    RESTAURANTS("restaurants", R.string.mycity_category_restaurants, R.drawable.category_restaurants),
    PARKS("parks", R.string.mycity_category_parks, R.drawable.category_parks),
    CAFES("cafes", R.string.mycity_category_cafes, R.drawable.category_cafes),
    CINEMAS("cinemas", R.string.mycity_category_cinemas, R.drawable.category_cinemas),
    MALLS("malls", R.string.mycity_category_malls, R.drawable.category_malls)
}

/** Рекомендация: имя, описание, адрес, часы работы и фотография из ресурсов. */
data class Place(
    val id: String,
    val categoryId: String,
    @param:StringRes val nameRes: Int,
    @param:StringRes val descriptionRes: Int,
    @param:StringRes val addressRes: Int,
    @param:StringRes val hoursRes: Int,
    @param:DrawableRes val imageRes: Int
)

/** Единственный источник данных приложения My City (слой данных). */
object MyCityDataSource {

    val categories: List<PlaceCategory> = PlaceCategory.entries.toList()

    val places: List<Place> = listOf(
        // Рестораны
        Place("rest_1", "restaurants",
            R.string.place_rest_1_name, R.string.place_rest_1_description,
            R.string.place_rest_1_address, R.string.place_rest_1_hours, R.drawable.place_rest_1),
        Place("rest_2", "restaurants",
            R.string.place_rest_2_name, R.string.place_rest_2_description,
            R.string.place_rest_2_address, R.string.place_rest_2_hours, R.drawable.place_rest_2),
        Place("rest_3", "restaurants",
            R.string.place_rest_3_name, R.string.place_rest_3_description,
            R.string.place_rest_3_address, R.string.place_rest_3_hours, R.drawable.place_rest_3),
        Place("rest_4", "restaurants",
            R.string.place_rest_4_name, R.string.place_rest_4_description,
            R.string.place_rest_4_address, R.string.place_rest_4_hours, R.drawable.place_rest_4),
        // Парки
        Place("park_1", "parks",
            R.string.place_park_1_name, R.string.place_park_1_description,
            R.string.place_park_1_address, R.string.place_park_1_hours, R.drawable.place_park_1),
        Place("park_2", "parks",
            R.string.place_park_2_name, R.string.place_park_2_description,
            R.string.place_park_2_address, R.string.place_park_2_hours, R.drawable.place_park_2),
        Place("park_3", "parks",
            R.string.place_park_3_name, R.string.place_park_3_description,
            R.string.place_park_3_address, R.string.place_park_3_hours, R.drawable.place_park_3),
        Place("park_4", "parks",
            R.string.place_park_4_name, R.string.place_park_4_description,
            R.string.place_park_4_address, R.string.place_park_4_hours, R.drawable.place_park_4),
        // Кофейни
        Place("cafe_1", "cafes",
            R.string.place_cafe_1_name, R.string.place_cafe_1_description,
            R.string.place_cafe_1_address, R.string.place_cafe_1_hours, R.drawable.place_cafe_1),
        Place("cafe_2", "cafes",
            R.string.place_cafe_2_name, R.string.place_cafe_2_description,
            R.string.place_cafe_2_address, R.string.place_cafe_2_hours, R.drawable.place_cafe_2),
        Place("cafe_3", "cafes",
            R.string.place_cafe_3_name, R.string.place_cafe_3_description,
            R.string.place_cafe_3_address, R.string.place_cafe_3_hours, R.drawable.place_cafe_3),
        Place("cafe_4", "cafes",
            R.string.place_cafe_4_name, R.string.place_cafe_4_description,
            R.string.place_cafe_4_address, R.string.place_cafe_4_hours, R.drawable.place_cafe_4),
        // Кинотеатры
        Place("cinema_1", "cinemas",
            R.string.place_cinema_1_name, R.string.place_cinema_1_description,
            R.string.place_cinema_1_address, R.string.place_cinema_1_hours, R.drawable.place_cinema_1),
        Place("cinema_2", "cinemas",
            R.string.place_cinema_2_name, R.string.place_cinema_2_description,
            R.string.place_cinema_2_address, R.string.place_cinema_2_hours, R.drawable.place_cinema_2),
        Place("cinema_3", "cinemas",
            R.string.place_cinema_3_name, R.string.place_cinema_3_description,
            R.string.place_cinema_3_address, R.string.place_cinema_3_hours, R.drawable.place_cinema_3),
        Place("cinema_4", "cinemas",
            R.string.place_cinema_4_name, R.string.place_cinema_4_description,
            R.string.place_cinema_4_address, R.string.place_cinema_4_hours, R.drawable.place_cinema_4),
        // Торговые центры
        Place("mall_1", "malls",
            R.string.place_mall_1_name, R.string.place_mall_1_description,
            R.string.place_mall_1_address, R.string.place_mall_1_hours, R.drawable.place_mall_1),
        Place("mall_2", "malls",
            R.string.place_mall_2_name, R.string.place_mall_2_description,
            R.string.place_mall_2_address, R.string.place_mall_2_hours, R.drawable.place_mall_2),
        Place("mall_3", "malls",
            R.string.place_mall_3_name, R.string.place_mall_3_description,
            R.string.place_mall_3_address, R.string.place_mall_3_hours, R.drawable.place_mall_3),
        Place("mall_4", "malls",
            R.string.place_mall_4_name, R.string.place_mall_4_description,
            R.string.place_mall_4_address, R.string.place_mall_4_hours, R.drawable.place_mall_4)
    )

    fun categoryById(id: String): PlaceCategory? = categories.find { it.id == id }

    fun placesForCategory(categoryId: String): List<Place> =
        places.filter { it.categoryId == categoryId }

    fun placeById(id: String): Place? = places.find { it.id == id }
}
