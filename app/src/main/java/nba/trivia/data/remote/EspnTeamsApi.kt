package nba.trivia.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET

const val ESPN_BASE_URL = "https://site.api.espn.com/apis/site/v2/sports/basketball/nba/"

interface EspnTeamsApi {
    @GET("teams")
    suspend fun getTeams(): TeamsResponseDto
}

@Serializable
data class TeamsResponseDto(val sports: List<SportDto> = emptyList())

@Serializable
data class SportDto(val leagues: List<LeagueDto> = emptyList())

@Serializable
data class LeagueDto(val teams: List<TeamEntryDto> = emptyList())

@Serializable
data class TeamEntryDto(val team: TeamDto)

@Serializable
data class TeamDto(
    val id: String,
    val abbreviation: String,
    val displayName: String,
    val location: String,
    val name: String,
    val color: String? = null,
    val alternateColor: String? = null,
    val isActive: Boolean = true,
    val logos: List<LogoDto> = emptyList(),
)

@Serializable
data class LogoDto(val href: String, val rel: List<String> = emptyList())
