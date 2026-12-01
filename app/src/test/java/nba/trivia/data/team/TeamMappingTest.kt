package nba.trivia.data.team

import nba.trivia.data.remote.LeagueDto
import nba.trivia.data.remote.LogoDto
import nba.trivia.data.remote.SportDto
import nba.trivia.data.remote.TeamDto
import nba.trivia.data.remote.TeamEntryDto
import nba.trivia.data.remote.TeamsResponseDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TeamMappingTest {
    @Test
    fun hexColoursBecomeOpaqueArgb() {
        assertEquals(TeamColor(0xFFC8102EL), parseTeamColor("c8102e"))
        assertEquals(TeamColor(0xFF007A33L), parseTeamColor("#007a33"))
    }

    @Test
    fun missingOrMalformedColoursAreNull() {
        assertNull(parseTeamColor(null))
        assertNull(parseTeamColor(""))
        assertNull(parseTeamColor("zzzzzz"))
        assertNull(parseTeamColor("fff"))
    }

    @Test
    fun responseIsFlattenedSortedAndKeepsOnlyActiveTeams() {
        val response = TeamsResponseDto(
            sports = listOf(
                SportDto(
                    leagues = listOf(
                        LeagueDto(
                            teams = listOf(
                                entry(team("2", "Boston Celtics")),
                                entry(team("1", "Atlanta Hawks")),
                                entry(team("99", "Seattle SuperSonics").copy(isActive = false)),
                            ),
                        ),
                    ),
                ),
            ),
        )

        assertEquals(listOf("Atlanta Hawks", "Boston Celtics"), response.toTeams().map { it.fullName })
    }

    @Test
    fun defaultLogoIsPreferredOverOtherVariants() {
        val dto = team("1", "Atlanta Hawks").copy(
            logos = listOf(
                LogoDto(href = "dark.png", rel = listOf("full", "dark")),
                LogoDto(href = "default.png", rel = listOf("full", "default")),
            ),
        )

        assertEquals("default.png", dto.toTeam().logoUrl)
    }

    private fun entry(team: TeamDto) = TeamEntryDto(team)

    private fun team(id: String, displayName: String) = TeamDto(
        id = id,
        abbreviation = displayName.take(3).uppercase(),
        displayName = displayName,
        location = displayName.substringBefore(' '),
        name = displayName.substringAfter(' '),
        color = "c8102e",
    )
}
