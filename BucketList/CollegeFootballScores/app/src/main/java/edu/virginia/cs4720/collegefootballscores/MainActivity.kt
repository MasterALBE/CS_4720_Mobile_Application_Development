package edu.virginia.cs4720.collegefootballscores

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: FootballViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel =
            ViewModelProvider(this)[FootballViewModel::class.java]

        setContent {
            MaterialTheme {
                FootballScreen(viewModel)
            }
        }
    }
}

@Composable
fun FootballScreen(viewModel: FootballViewModel) {
    val selection by viewModel.selection.collectAsState()
    val games by viewModel.games.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    var weekMenuExpanded by remember {
        mutableStateOf(false)
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "College Football",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Scores, schedules, and game updates",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(16.dp))

            // Division toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.selectDivision("fbs")
                    },
                    enabled = selection.division != "fbs",
                    modifier = Modifier.weight(1f)
                ) {
                    Text("FBS")
                }

                Button(
                    onClick = {
                        viewModel.selectDivision("fcs")
                    },
                    enabled = selection.division != "fcs",
                    modifier = Modifier.weight(1f)
                ) {
                    Text("FCS")
                }
            }

            Spacer(Modifier.height(8.dp))

            // Week selector and refresh
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column {
                    Text(
                        text = "Season ${selection.year}",
                        style = MaterialTheme.typography.labelMedium
                    )

                    TextButton(
                        onClick = {
                            weekMenuExpanded = true
                        }
                    ) {
                        Text("Week ${selection.week} ▼")
                    }

                    DropdownMenu(
                        expanded = weekMenuExpanded,
                        onDismissRequest = {
                            weekMenuExpanded = false
                        }
                    ) {
                        (1..14).forEach { week ->
                            DropdownMenuItem(
                                text = {
                                    Text("Week $week")
                                },
                                onClick = {
                                    weekMenuExpanded = false
                                    viewModel.selectWeek(week)
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                Button(
                    onClick = {
                        viewModel.refresh()
                    }
                ) {
                    Text("Refresh")
                }
            }

            // Loading indicator is visible for every fetch.
            if (uiState is FootballUiState.Loading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator()

                    Text(
                        text = " Loading scores...",
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }

            // Error state, including offline fallback information.
            if (uiState is FootballUiState.Error) {
                val error =
                    (uiState as FootballUiState.Error).message

                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )

                        Button(
                            onClick = {
                                viewModel.refresh()
                            }
                        ) {
                            Text("Retry")
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
            }

            when {
                games.isNotEmpty() -> {
                    LazyColumn(
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = games,
                            key = {
                                "${it.division}-${it.year}-${it.week}-${it.gameId}"
                            }
                        ) { game ->
                            GameCard(game)
                        }
                    }
                }

                uiState is FootballUiState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🏈",
                            style = MaterialTheme.typography.displayMedium
                        )

                        Text(
                            text = "No games this week",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            text = "Try another week or division."
                        )
                    }
                }

                uiState is FootballUiState.Error -> {
                    // Error and retry controls are already visible.
                    // If there are cached games, they remain above.
                }

                else -> {
                    // Loading indicator is already displayed.
                }
            }
        }
    }
}

@Composable
fun GameCard(game: FootballGame) {
    val state = game.gameState.trim().lowercase()

    val isFinal = state in setOf("final", "f")
    val isLive = state in setOf("live", "i", "in progress")

    val overtime = game.finalMessage.contains(
        "ot",
        ignoreCase = true
    ) || game.currentPeriod.contains(
        "ot",
        ignoreCase = true
    )

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = when {
                    isLive -> "● LIVE"
                    isFinal -> if (overtime) {
                        "FINAL · OVERTIME"
                    } else {
                        "FINAL"
                    }
                    else -> "UPCOMING"
                },
                color = when {
                    isLive -> MaterialTheme.colorScheme.error
                    isFinal -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.secondary
                },
                fontWeight = FontWeight.Bold
            )

            TeamRow(
                name = game.awayName,
                score = game.awayScore,
                isWinner = isFinal && game.awayWinner,
                showScore = isLive || isFinal,
                label = "Away"
            )

            TeamRow(
                name = game.homeName,
                score = game.homeScore,
                isWinner = isFinal && game.homeWinner,
                showScore = isLive || isFinal,
                label = "Home"
            )

            when {
                isLive -> {
                    val period = game.currentPeriod.ifBlank {
                        "In progress"
                    }

                    val clock = game.contestClock
                        .takeIf { it.isNotBlank() && it != "0:00" }

                    Text(
                        text = if (clock != null) {
                            "$period · $clock remaining"
                        } else {
                            period
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                isFinal -> {
                    Text(
                        text = if (overtime) {
                            "Final after overtime"
                        } else {
                            "Final"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                else -> {
                    Text(
                        text = formatStart(
                            game.startDate,
                            game.startTime
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun TeamRow(
    name: String,
    score: String,
    isWinner: Boolean,
    showScore: Boolean,
    label: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "$label · $name",
                fontWeight = if (isWinner) {
                    FontWeight.Bold
                } else {
                    FontWeight.Normal
                }
            )

            if (isWinner) {
                Text(
                    text = "Winner",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        if (showScore) {
            Text(
                text = score.ifBlank { "0" },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun formatStart(date: String, time: String): String {
    val formattedDate = try {
        LocalDate.parse(date).format(
            DateTimeFormatter.ofPattern("EEE, MMM d")
        )
    } catch (_: Exception) {
        date.ifBlank { "Date TBD" }
    }

    return if (time.isBlank()) {
        formattedDate
    } else {
        "$formattedDate · $time"
    }
}