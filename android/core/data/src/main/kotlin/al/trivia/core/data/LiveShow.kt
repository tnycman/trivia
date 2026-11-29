package al.trivia.core.data

import kotlinx.coroutines.flow.Flow

/** One live show as the app sees it: cue-driven events in, answers and likes out (SPEC §6.3, §6.4). */
interface LiveShow {
    /** The show's video, or null when there is none to play. */
    val videoUri: String?

    /** The player's `JoinShowResponse.shuffle_seed` for the per-player option order. */
    val shuffleSeed: ByteArray

    val events: Flow<LiveShowEvent>

    /** Sends the option id, never its position on screen. */
    suspend fun answer(questionId: String, optionId: String)

    fun like()
}
