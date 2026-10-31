package edu.virginia.cs4720.collegefootballscores

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class FootballDao {

    @Query(
        """
        SELECT * FROM football_games
        WHERE division = :division
          AND year = :year
          AND week = :week
        ORDER BY startDate, startTime, awayTeam
        """
    )
    abstract fun observeGames(
        division: String,
        year: Int,
        week: Int
    ): Flow<List<FootballGame>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertGames(games: List<FootballGame>)

    @Query(
        """
        DELETE FROM football_games
        WHERE division = :division
          AND year = :year
          AND week = :week
        """
    )
    abstract suspend fun deleteWeek(
        division: String,
        year: Int,
        week: Int
    )

    @Transaction
    open suspend fun replaceWeek(
        division: String,
        year: Int,
        week: Int,
        games: List<FootballGame>
    ) {
        deleteWeek(division, year, week)
        if (games.isNotEmpty()) {
            insertGames(games)
        }
    }
}