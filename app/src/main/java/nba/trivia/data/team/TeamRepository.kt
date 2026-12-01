package nba.trivia.data.team

import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import nba.trivia.data.remote.EspnTeamsApi
import nba.trivia.data.remote.TeamDto
import nba.trivia.data.remote.TeamsResponseDto
import retrofit2.HttpException

interface TeamRepository {
    suspend fun fetchTeams(): TeamsResult
}

class NetworkTeamRepository(
    private val api: EspnTeamsApi,
    private val ioDispatcher: CoroutineDispatcher,
) : TeamRepository {
    override suspend fun fetchTeams(): TeamsResult = withContext(ioDispatcher) {
        try {
            TeamsResult.Success(api.getTeams().toTeams())
        } catch (_: IOException) {
            TeamsResult.Failure(FailureReason.NO_CONNECTION)
        } catch (_: HttpException) {
            TeamsResult.Failure(FailureReason.SERVER_ERROR)
        } catch (_: SerializationException) {
            TeamsResult.Failure(FailureReason.BAD_RESPONSE)
        }
    }
}

private const val HEX_RGB_LENGTH = 6
private const val OPAQUE_ALPHA = 0xFF000000L
private const val DEFAULT_LOGO_REL = "default"

internal fun TeamsResponseDto.toTeams(): List<Team> = sports
    .flatMap { it.leagues }
    .flatMap { it.teams }
    .map { it.team }
    .filter { it.isActive }
    .map { it.toTeam() }
    .sortedBy { it.fullName }

internal fun TeamDto.toTeam() = Team(
    id = id,
    abbreviation = abbreviation,
    fullName = displayName,
    city = location,
    nickname = name,
    primaryColor = parseTeamColor(color),
    secondaryColor = parseTeamColor(alternateColor),
    logoUrl = (logos.firstOrNull { DEFAULT_LOGO_REL in it.rel } ?: logos.firstOrNull())?.href,
)

internal fun parseTeamColor(hex: String?): TeamColor? {
    val digits = hex?.removePrefix("#")?.takeIf { it.length == HEX_RGB_LENGTH } ?: return null
    return digits.toLongOrNull(radix = 16)?.let { TeamColor(OPAQUE_ALPHA or it) }
}
