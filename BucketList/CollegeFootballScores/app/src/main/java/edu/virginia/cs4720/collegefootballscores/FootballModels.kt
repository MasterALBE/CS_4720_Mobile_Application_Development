package edu.virginia.cs4720.collegefootballscores

import kotlinx.serialization.Serializable

@Serializable
data class ScoreboardResponse(
    val games: List<GameWrapper> = emptyList()
)

@Serializable
data class GameWrapper(
    val game: ApiGame = ApiGame()
)

@Serializable
data class ApiGame(
    val gameID: String = "",
    val gameState: String = "pre",
    val startDate: String = "",
    val startTime: String = "",
    val currentPeriod: String = "",
    val contestClock: String = "",
    val finalMessage: String = "",
    val home: ApiTeam = ApiTeam(),
    val away: ApiTeam = ApiTeam()
)

@Serializable
data class ApiTeam(
    val score: String = "",
    val winner: Boolean = false,
    val names: ApiTeamNames = ApiTeamNames()
)

@Serializable
data class ApiTeamNames(
    val short: String = "",
    val full: String = ""
)