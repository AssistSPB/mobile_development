package com.example.b8_rickandmorty.data

import com.example.b8_rickandmorty.model.ApiEpisode
import com.example.b8_rickandmorty.model.Character
import com.example.b8_rickandmorty.model.CharacterPage
import com.example.b8_rickandmorty.model.Episode
import com.example.b8_rickandmorty.model.asDomainModel
import com.example.b8_rickandmorty.network.RickAndMortyApiService
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.decodeFromJsonElement

interface CharactersRepository {
    suspend fun getCharacters(page: Int): CharacterPage
    suspend fun getCharacter(id: Int): Character
    suspend fun getEpisodes(ids: List<Int>): List<Episode>
}

class NetworkCharactersRepository(
    private val apiService: RickAndMortyApiService,
    private val json: Json
) : CharactersRepository {
    override suspend fun getCharacters(page: Int): CharacterPage {
        val response = apiService.getCharacters(page)
        return CharacterPage(
            characters = response.results.map { it.asDomainModel() },
            nextPage = response.info.next?.substringAfter("page=")?.toIntOrNull()
        )
    }

    override suspend fun getCharacter(id: Int): Character =
        apiService.getCharacter(id).asDomainModel()

    override suspend fun getEpisodes(ids: List<Int>): List<Episode> {
        if (ids.isEmpty()) return emptyList()
        val element = apiService.getEpisodes(ids.joinToString(","))
        return if (element is JsonArray) {
            json.decodeFromJsonElement<List<ApiEpisode>>(element).map { it.asDomainModel() }
        } else {
            listOf(json.decodeFromJsonElement<ApiEpisode>(element).asDomainModel())
        }
    }
}
