package al.trivia.core.data

/** Mirrors the cue types: pulse, question_open, reveal, final. The correct option arrives only with the reveal. */
sealed interface LiveShowEvent {
    data class Pulse(val viewers: Long, val likes: Long) : LiveShowEvent

    /** [options] in canonical order, as the cue sends them; the app shuffles them per player. */
    data class QuestionOpen(
        val index: Int,
        val total: Int,
        val questionId: String,
        val text: String,
        val options: List<AnswerOption>,
        val timerMs: Long,
    ) : LiveShowEvent

    data class QuestionClosed(val index: Int) : LiveShowEvent

    /** [optionCounts] is keyed by option id; an option nobody picked may be missing. */
    data class Reveal(
        val index: Int,
        val correctOptionId: String,
        val optionCounts: Map<String, Long>,
        val playersRemaining: Long,
    ) : LiveShowEvent

    data class Final(val winners: Long, val prizeMinor: Long, val currency: String) : LiveShowEvent
}
