package edu.virginia.cs4720.collegefootballscores

import kotlinx.coroutines.flow.Flow

class FootballRepository(
    private val api: FootballApi,
    private val dao: FootballDao
) {
    fun observeGames(
        division: String,
        year: Int,
        week: Int
    ): Flow<List<FootballGame>> {
        return dao.observeGames(division, year, week)
    }

    suspend fun refresh(
        division: String,
        year: Int,
        week: Int
    ) {
        val response = api.getScores(
            division = division.lowercase(),
            year = year,
            week = "%02d".format(week)
        )

        val games = response.games.mapNotNull { wrapper ->
            val game = wrapper.game

            if (game.gameID.isBlank()) {
                return@mapNotNull null
            }

            FootballGame(
                gameId = game.gameID,
                division = division.lowercase(),
                year = year,
                week = week,

                homeTeam = game.home.names.full
                    .takeIf { it.isNotBlank() }
                    ?: game.home.names.short.ifBlank { "Home team" },

                awayTeam = game.away.names.full
                    .takeIf { it.isNotBlank() }
                    ?: game.away.names.short.ifBlank { "Away team" },

                homeScore = game.home.score,
                awayScore = game.away.score,
                gameState = game.gameState,
                startDate = game.startDate,
                startTime = game.startTime,
                currentPeriod = game.currentPeriod,
                contestClock = game.contestClock,
                finalMessage = game.finalMessage,
                homeWinner = game.home.winner,
                awayWinner = game.away.winner
            )
        }

        // Only replace cached games after the API request succeeds.
        dao.replaceWeek(
            division = division.lowercase(),
            year = year,
            week = week,
            games = games
        )
    }
}