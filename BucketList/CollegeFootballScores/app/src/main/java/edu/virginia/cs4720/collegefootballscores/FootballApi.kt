package edu.virginia.cs4720.collegefootballscores

import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Path

interface FootballApi {

    @GET("scoreboard/football/{division}/{year}/{week}")
    suspend fun getScores(
        @Path("division") division: String,
        @Path("year") year: Int,
        @Path("week") week: String
    ): ScoreboardResponse

    companion object {
        private val json = Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

        val service: FootballApi by lazy {
            Retrofit.Builder()
                .baseUrl("https://ncaa-api.henrygd.me/")
                .addConverterFactory(
                    json.asConverterFactory(
                        "application/json".toMediaType()
                    )
                )
                .build()
                .create(FootballApi::class.java)
        }
    }
}