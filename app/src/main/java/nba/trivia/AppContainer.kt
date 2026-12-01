package nba.trivia

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import nba.trivia.data.QuizRepository
import nba.trivia.data.local.RoomQuizRepository
import nba.trivia.data.local.TriviaDatabase
import nba.trivia.data.remote.ESPN_BASE_URL
import nba.trivia.data.remote.EspnTeamsApi
import nba.trivia.data.team.NetworkTeamRepository
import nba.trivia.data.team.TeamRepository
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class AppContainer(context: Context) {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val database = TriviaDatabase.create(context.applicationContext, applicationScope)

    private val json = Json { ignoreUnknownKeys = true }

    private val retrofit = Retrofit.Builder()
        .baseUrl(ESPN_BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val repository: QuizRepository = RoomQuizRepository(database.questionDao(), database.quizHistoryDao())

    val teamRepository: TeamRepository = NetworkTeamRepository(
        api = retrofit.create(EspnTeamsApi::class.java),
        ioDispatcher = Dispatchers.IO,
    )
}
