package al.trivia.core.data

import kotlinx.coroutines.flow.Flow

/** One live show as the app sees it: cue-driven events in, answers and likes out (SPEC §6.3, §6.4). */
interface LiveShow {
    /** The show's video, or null when there is none to play. */
    val videoUri: String?

    val events: Flow<LiveShowEvent>

    suspend fun answer(questionIndex: Int, optionIndex: Int)

    fun like()
}
