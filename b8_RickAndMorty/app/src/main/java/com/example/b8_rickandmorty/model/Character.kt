package com.example.b8_rickandmorty.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiLocation(
    val name: String,
    val url: String = ""
)

@Serializable
data class ApiCharacter(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String = "",
    val gender: String,
    val origin: ApiLocation,
    val location: ApiLocation,
    val image: String,
    val episode: List<String>
)

@Serializable
data class ApiPageInfo(
    val count: Int,
    val pages: Int,
    val next: String? = null,
    val prev: String? = null
)

@Serializable
data class ApiCharacterPage(
    val info: ApiPageInfo,
    val results: List<ApiCharacter>
)

@Serializable
data class ApiEpisode(
    val id: Int,
    val name: String,
    @SerialName("air_date") val airDate: String,
    val episode: String
)

data class Character(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val origin: String,
    val location: String,
    val imageUrl: String,
    val episodeIds: List<Int>
)

data class CharacterPage(
    val characters: List<Character>,
    val nextPage: Int?
)

data class Episode(
    val id: Int,
    val name: String,
    val airDate: String,
    val code: String
)

fun ApiCharacter.asDomainModel(): Character = Character(
    id = id,
    name = name,
    status = status,
    species = species,
    type = type,
    gender = gender,
    origin = origin.name,
    location = location.name,
    imageUrl = image,
    episodeIds = episode.mapNotNull { it.substringAfterLast('/').toIntOrNull() }
)

fun ApiEpisode.asDomainModel(): Episode = Episode(
    id = id,
    name = name,
    airDate = airDate,
    code = episode
)
