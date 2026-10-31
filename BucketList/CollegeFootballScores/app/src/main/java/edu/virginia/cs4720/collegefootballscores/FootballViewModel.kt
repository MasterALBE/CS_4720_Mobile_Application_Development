package edu.virginia.cs4720.collegefootballscores

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FootballSelection(
    val division: String = "fbs",
    val year: Int = 2024,
    val week: Int = 1
)

sealed interface FootballUiState {
    data object Idle : FootballUiState
    data object Loading : FootballUiState
    data object Success : FootballUiState
    data class Error(val message: String) : FootballUiState
}

class FootballViewModel(application: Application) : AndroidViewModel(application) {

    private val database = FootballDatabase.getDatabase(application)
    private val repository = FootballRepository(
        api = FootballApi.service,
        dao = database.footballDao()
    )

    private val _selection = MutableStateFlow(FootballSelection())
    val selection: StateFlow<FootballSelection> = _selection.asStateFlow()

    private val _uiState = MutableStateFlow<FootballUiState>(FootballUiState.Idle)
    val uiState: StateFlow<FootballUiState> = _uiState.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val games: StateFlow<List<FootballGame>> = _selection
        .flatMapLatest { sel ->
            repository.observeGames(sel.division, sel.year, sel.week)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val loading: StateFlow<Boolean> = uiState
        .map { it is FootballUiState.Loading }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val message: StateFlow<String?> = uiState
        .map { (it as? FootballUiState.Error)?.message }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    init {
        refresh()
    }

    fun selectDivision(division: String) {
        if (_selection.value.division != division) {
            _selection.value = _selection.value.copy(division = division)
            refresh()
        }
    }

    fun selectWeek(week: Int) {
        if (_selection.value.week != week) {
            _selection.value = _selection.value.copy(week = week)
            refresh()
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = FootballUiState.Loading
            try {
                val current = _selection.value
                repository.refresh(
                    division = current.division,
                    year = current.year,
                    week = current.week
                )
                _uiState.value = FootballUiState.Success
            } catch (e: Exception) {
                _uiState.value = FootballUiState.Error(
                    e.localizedMessage ?: "Failed to update scores. Check network connection."
                )
            }
        }
    }
}
