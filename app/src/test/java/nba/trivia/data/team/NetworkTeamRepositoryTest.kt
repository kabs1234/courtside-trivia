package nba.trivia.data.team

import java.io.IOException
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import nba.trivia.data.remote.EspnTeamsApi
import nba.trivia.data.remote.TeamsResponseDto
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

private const val HTTP_INTERNAL_SERVER_ERROR = 500

class NetworkTeamRepositoryTest {
    private val dispatcher = StandardTestDispatcher()

    @Test
    fun serverErrorBecomesServerErrorFailure() = runTest(dispatcher) {
        val errorResponse = Response.error<TeamsResponseDto>(HTTP_INTERNAL_SERVER_ERROR, "".toResponseBody())
        val repository = repositoryThatThrows(HttpException(errorResponse))

        assertEquals(TeamsResult.Failure(FailureReason.SERVER_ERROR), repository.fetchTeams())
    }

    @Test
    fun unreadableResponseBecomesBadResponseFailure() = runTest(dispatcher) {
        val repository = repositoryThatThrows(SerializationException("Field 'id' is required"))

        assertEquals(TeamsResult.Failure(FailureReason.BAD_RESPONSE), repository.fetchTeams())
    }

    @Test
    fun networkErrorBecomesNoConnectionFailure() = runTest(dispatcher) {
        val repository = repositoryThatThrows(IOException("Unable to resolve host"))

        assertEquals(TeamsResult.Failure(FailureReason.NO_CONNECTION), repository.fetchTeams())
    }

    private fun repositoryThatThrows(error: Exception) = NetworkTeamRepository(
        api = object : EspnTeamsApi {
            override suspend fun getTeams(): TeamsResponseDto = throw error
        },
        ioDispatcher = dispatcher,
    )
}
