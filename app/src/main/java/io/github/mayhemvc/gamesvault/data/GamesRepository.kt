package io.github.mayhemvc.gamesvault.data

import io.github.mayhemvc.gamesvault.BuildConfig
import io.github.mayhemvc.gamesvault.data.remote.GameDetailDto
import io.github.mayhemvc.gamesvault.data.remote.GameDto
import io.github.mayhemvc.gamesvault.data.remote.RawgClient
import io.github.mayhemvc.gamesvault.model.GameDetail
import io.github.mayhemvc.gamesvault.model.GameSummary
import retrofit2.HttpException
import java.io.IOException

// Erro quando o secrets.properties nao tem a chave
class MissingApiKeyException : Exception()

// Busca jogos na RAWG e converte os DTOs para os modelos que as telas usam.
object GamesRepository {

    private val apiKey: String = BuildConfig.RAWG_API_KEY

    suspend fun search(query: String): List<GameSummary> {
        if (apiKey.isBlank()) throw MissingApiKeyException()
        return RawgClient.api.searchGames(query, apiKey).results.map { it.toSummary() }
    }

    suspend fun getDetail(id: Int): GameDetail {
        if (apiKey.isBlank()) throw MissingApiKeyException()
        return RawgClient.api.getGame(id, apiKey).toDetail()
    }
}

// Tratamento de erro sem e.message()
fun errorMessage(error: Throwable): String = when (error) {
    is MissingApiKeyException -> "Chave da API ausente. Configure o secrets.properties e recompile."
    is HttpException -> if (error.code() == 401) {
        "Chave da API inválida (erro 401)."
    } else {
        "O servidor respondeu com erro ${error.code()}."
    }
    is IOException -> "Sem conexão com a internet."
    else -> "Algo deu errado. Tente de novo."
}

// A RAWG manda nota 0.0 para jogo sem avaliação coloquei como null
private fun Double?.validRating(): Double? = this?.takeIf { it > 0.0 }

private fun GameDto.toSummary() = GameSummary(
    id = id,
    name = name,
    imageUrl = backgroundImage,
    released = released,
    rating = rating.validRating(),
)

private fun GameDetailDto.toDetail() = GameDetail(
    id = id,
    name = name,
    description = descriptionRaw?.ifBlank { null },
    imageUrl = backgroundImage,
    released = released,
    developer = developers.firstOrNull()?.name,
    publisher = publishers.firstOrNull()?.name,
    genres = genres.map { it.name },
    rating = rating.validRating(),
    totalHours = playtime?.takeIf { it > 0 },
)
