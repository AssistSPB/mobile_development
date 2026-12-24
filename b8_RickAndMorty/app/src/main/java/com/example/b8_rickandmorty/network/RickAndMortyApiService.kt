package com.example.b8_rickandmorty.network

import com.example.b8_rickandmorty.model.ApiCharacter
import com.example.b8_rickandmorty.model.ApiCharacterPage
import kotlinx.serialization.json.JsonElement
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RickAndMortyApiService {
    @GET("character")
    suspend fun getCharacters(@Query("page") page: Int): ApiCharacterPage

    @GET("character/{id}")
    suspend fun getCharacter(@Path("id") id: Int): ApiCharacter

    @GET("episode/{ids}")
    suspend fun getEpisodes(@Path("ids") ids: String): JsonElement
}
