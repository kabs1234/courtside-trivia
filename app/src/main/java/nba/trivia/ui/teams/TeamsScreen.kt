package nba.trivia.ui.teams

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import nba.trivia.data.team.FailureReason
import nba.trivia.data.team.Team
import nba.trivia.data.team.TeamColor
import nba.trivia.ui.LocalTeamRepository
import nba.trivia.ui.components.EmptyState
import nba.trivia.ui.components.TriviaTopBar

private const val LIGHT_BACKGROUND_LUMINANCE = 0.5f
private val BANNER_MIN_WIDTH = 150.dp
private val LOGO_SIZE = 72.dp
private val TRIM_HEIGHT = 6.dp

@Composable
fun TeamsScreen(viewModel: TeamsViewModel = teamsViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TriviaTopBar(title = "Teams") {
                if (state !is TeamsUiState.Loading) {
                    IconButton(onClick = viewModel::loadTeams) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Reload teams")
                    }
                }
            }
        },
    ) { padding ->
        val contentModifier = Modifier.padding(padding)
        when (val current = state) {
            TeamsUiState.Loading -> LoadingContent(contentModifier)
            is TeamsUiState.Error -> ErrorContent(current.reason, onRetry = viewModel::loadTeams, modifier = contentModifier)
            is TeamsUiState.Success -> TeamGrid(current.teams, contentModifier)
        }
    }
}

@Composable
private fun teamsViewModel(): TeamsViewModel {
    val repository = LocalTeamRepository.current
    return viewModel { TeamsViewModel(repository) }
}

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Text("Loading teams from ESPN", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ErrorContent(reason: FailureReason, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    EmptyState(
        icon = Icons.Filled.Warning,
        title = "Couldn't load teams",
        message = reason.message,
        modifier = modifier,
    ) {
        Button(onClick = onRetry) { Text("Try again") }
    }
}

private val FailureReason.message: String
    get() = when (this) {
        FailureReason.NO_CONNECTION -> "Check your internet connection and try again."
        FailureReason.SERVER_ERROR -> "ESPN's server returned an error. Try again in a minute."
        FailureReason.BAD_RESPONSE -> "ESPN sent data the app couldn't read."
    }

@Composable
private fun TeamGrid(teams: List<Team>, modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(BANNER_MIN_WIDTH),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(teams, key = { it.id }) { TeamBanner(it) }
    }
}

@Composable
private fun TeamBanner(team: Team) {
    val background = team.primaryColor.toComposeColor(fallback = MaterialTheme.colorScheme.secondary)
    val trim = team.secondaryColor.toComposeColor(fallback = background)
    val content = if (background.luminance() > LIGHT_BACKGROUND_LUMINANCE) Color.Black else Color.White

    Surface(shape = MaterialTheme.shapes.small, color = background, contentColor = content) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TeamLogo(team)
                Text(team.abbreviation, style = MaterialTheme.typography.displaySmall)
                Text(team.fullName, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.fillMaxWidth().height(TRIM_HEIGHT).background(trim))
        }
    }
}

@Composable
private fun TeamLogo(team: Team) {
    Box(
        modifier = Modifier
            .size(LOGO_SIZE)
            .background(Color.White, CircleShape)
            .padding(8.dp),
    ) {
        AsyncImage(
            model = team.logoUrl,
            contentDescription = "${team.fullName} logo",
            modifier = Modifier.fillMaxSize(),
        )
    }
}

private fun TeamColor?.toComposeColor(fallback: Color): Color = this?.let { Color(it.argb) } ?: fallback
