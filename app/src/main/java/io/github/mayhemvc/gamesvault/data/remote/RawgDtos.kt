package io.github.mayhemvc.gamesvault.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Resposta de GET /games?search=
@Serializable
data class GameListResponse(
    val results: List<GameDto> = emptyList(),
)

// Um item da busca
@Serializable
data class GameDto(
    val id: Int,
    val name: String,
    @SerialName("background_image") val backgroundImage: String? = null,
    val released: String? = null,
    val rating: Double? = null,
)

// Resposta de GET /games/{id}
@Serializable
data class GameDetailDto(
    val id: Int,
    val name: String,
    @SerialName("description_raw") val descriptionRaw: String? = null,
    @SerialName("background_image") val backgroundImage: String? = null,
    val released: String? = null,
    val rating: Double? = null,
    val playtime: Int? = null,
    val developers: List<NamedDto> = emptyList(),
    val publishers: List<NamedDto> = emptyList(),
    val genres: List<NamedDto> = emptyList(),
)

// Desenvolvedora, distribuidora e gênero como { "name": }
@Serializable
data class NamedDto(
    val name: String,
)
