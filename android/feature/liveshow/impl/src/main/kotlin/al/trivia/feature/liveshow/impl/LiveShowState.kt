package al.trivia.feature.liveshow.impl

import al.trivia.core.data.LiveShowEvent

data class LiveShowState(
    val viewers: Long = 0,
    val likes: Long = 0,
    val question: LiveShowEvent.QuestionOpen? = null,
    val open: Boolean = false,
    val picked: Int? = null,
    val reveal: LiveShowEvent.Reveal? = null,
    val playersLeft: Long? = null,
    val out: Boolean = false,
    val final: LiveShowEvent.Final? = null,
) {
    /** Final only: still in after the last reveal. */
    val won: Boolean get() = final != null && !out
}
