package nba.trivia.ui.teams

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import nba.trivia.data.team.FailureReason
import nba.trivia.data.team.Team
import nba.trivia.data.team.TeamRepository
import nba.trivia.data.team.TeamsResult
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TeamsViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun startsLoadingThenShowsTeams() = runTest(dispatcher) {
        val response = CompletableDeferred<TeamsResult>()
        val viewModel = TeamsViewModel(FakeTeamRepository { response.await() })

        advanceUntilIdle()
        assertEquals(TeamsUiState.Loading, viewModel.uiState.value)

        response.complete(TeamsResult.Success(listOf(HAWKS)))
        advanceUntilIdle()
        assertEquals(TeamsUiState.Success(listOf(HAWKS)), viewModel.uiState.value)
    }

    @Test
    fun failureBecomesErrorState() = runTest(dispatcher) {
        val viewModel = TeamsViewModel(FakeTeamRepository { TeamsResult.Failure(FailureReason.NO_CONNECTION) })

        advanceUntilIdle()

        assertEquals(TeamsUiState.Error(FailureReason.NO_CONNECTION), viewModel.uiState.value)
    }

    @Test
    fun retryAfterErrorLoadsTeams() = runTest(dispatcher) {
        val results = ArrayDeque(
            listOf(TeamsResult.Failure(FailureReason.SERVER_ERROR), TeamsResult.Success(listOf(HAWKS))),
        )
        val viewModel = TeamsViewModel(FakeTeamRepository { results.removeFirst() })
        advanceUntilIdle()

        viewModel.loadTeams()
        advanceUntilIdle()

        assertEquals(TeamsUiState.Success(listOf(HAWKS)), viewModel.uiState.value)
    }

    private class FakeTeamRepository(private val respond: suspend () -> TeamsResult) : TeamRepository {
        override suspend fun fetchTeams(): TeamsResult = respond()
    }

    private companion object {
        val HAWKS = Team(
            id = "1",
            abbreviation = "ATL",
            fullName = "Atlanta Hawks",
            city = "Atlanta",
            nickname = "Hawks",
            primaryColor = null,
            secondaryColor = null,
            logoUrl = null,
        )
    }
}
