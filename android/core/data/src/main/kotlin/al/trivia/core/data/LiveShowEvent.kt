package al.trivia.core.data

/** Mirrors the cue types: pulse, question_open, reveal, final. The correct option arrives only with the reveal. */
sealed interface LiveShowEvent {
    data class Pulse(val viewers: Long, val likes: Long) : LiveShowEvent

    data class QuestionOpen(
        val index: Int,
        val total: Int,
        val text: String,
        val options: List<String>,
        val timerMs: Long,
    ) : LiveShowEvent

    data class QuestionClosed(val index: Int) : LiveShowEvent

    data class Reveal(
        val index: Int,
        val correctOption: Int,
        val optionCounts: List<Long>,
        val playersRemaining: Long,
    ) : LiveShowEvent

    data class Final(val winners: Long, val prizeMinor: Long, val currency: String) : LiveShowEvent
}
