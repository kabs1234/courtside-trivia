package nba.trivia.ui.teams

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import nba.trivia.data.team.FailureReason
import nba.trivia.data.team.Team
import nba.trivia.data.team.TeamRepository
import nba.trivia.data.team.TeamsResult

sealed interface TeamsUiState {
    data object Loading : TeamsUiState

    data class Success(val teams: List<Team>) : TeamsUiState

    data class Error(val reason: FailureReason) : TeamsUiState
}

class TeamsViewModel(private val repository: TeamRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<TeamsUiState>(TeamsUiState.Loading)
    val uiState: StateFlow<TeamsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadTeams()
    }

    fun loadTeams() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = TeamsUiState.Loading
            _uiState.value = repository.fetchTeams().toUiState()
        }
    }
}

private fun TeamsResult.toUiState(): TeamsUiState = when (this) {
    is TeamsResult.Success -> TeamsUiState.Success(teams)
    is TeamsResult.Failure -> TeamsUiState.Error(reason)
}
