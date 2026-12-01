package nba.trivia.data.team

data class Team(
    val id: String,
    val abbreviation: String,
    val fullName: String,
    val city: String,
    val nickname: String,
    val primaryColor: TeamColor?,
    val secondaryColor: TeamColor?,
    val logoUrl: String?,
)

/** An opaque ARGB colour, kept free of Compose types so the data layer stays UI-agnostic. */
@JvmInline
value class TeamColor(val argb: Long)

sealed interface TeamsResult {
    data class Success(val teams: List<Team>) : TeamsResult

    data class Failure(val reason: FailureReason) : TeamsResult
}

enum class FailureReason {
    NO_CONNECTION,
    SERVER_ERROR,
    BAD_RESPONSE,
}
