package al.trivia.feature.liveshow.impl

import al.trivia.core.data.AnswerOption
import al.trivia.core.data.LiveShowEvent

data class LiveShowState(
    val viewers: Long = 0,
    val likes: Long = 0,
    val question: LiveShowEvent.QuestionOpen? = null,
    /** The open question's options in this player's shuffled order. */
    val options: List<AnswerOption> = emptyList(),
    val open: Boolean = false,
    /** The picked option's id. */
    val picked: String? = null,
    val reveal: LiveShowEvent.Reveal? = null,
    val playersLeft: Long? = null,
    val out: Boolean = false,
    val final: LiveShowEvent.Final? = null,
) {
    /** Final only: still in after the last reveal. */
    val won: Boolean get() = final != null && !out
}
