package edu.virginia.cs4720.collegefootballscores

import androidx.room.Entity
import androidx.room.Ignore

@Entity(
    tableName = "football_games",
    primaryKeys = ["gameId", "division", "year", "week"]
)
data class FootballGame(
    val gameId: String,
    val division: String,
    val year: Int,
    val week: Int,
    val homeTeam: String,
    val awayTeam: String,
    val homeScore: String,
    val awayScore: String,
    val gameState: String,
    val startDate: String,
    val startTime: String,
    val currentPeriod: String,
    val contestClock: String,
    val finalMessage: String,
    val homeWinner: Boolean,
    val awayWinner: Boolean
) {
    @get:Ignore
    val homeName: String get() = homeTeam

    @get:Ignore
    val awayName: String get() = awayTeam
}
