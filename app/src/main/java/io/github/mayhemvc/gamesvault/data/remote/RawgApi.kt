package io.github.mayhemvc.gamesvault.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// suspend pausar esperando a rede (coroutines).
interface RawgApi {

    @GET("games")
    suspend fun searchGames(
        @Query("search") query: String,
        @Query("key") apiKey: String,
    ): GameListResponse

    @GET("games/{id}")
    suspend fun getGame(
        @Path("id") id: Int,
        @Query("key") apiKey: String,
    ): GameDetailDto
}

object RawgClient {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    val api: RawgApi = Retrofit.Builder()
        .baseUrl("https://api.rawg.io/api/")
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(RawgApi::class.java)
}
