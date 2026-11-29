package al.trivia.core.data

import kotlinx.coroutines.flow.Flow

/** One live show as the app sees it: cue-driven events in, answers and likes out (SPEC §6.3, §6.4). */
interface LiveShow {
    val events: Flow<LiveShowEvent>

    suspend fun answer(questionIndex: Int, optionIndex: Int)

    fun like()
}
