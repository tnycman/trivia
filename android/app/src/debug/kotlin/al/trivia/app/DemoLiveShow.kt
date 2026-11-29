package al.trivia.app

import al.trivia.core.data.LiveShow
import al.trivia.core.data.LiveShowEvent
import al.trivia.core.designsystem.generated.TokensBase
import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch

/** Debug only: a scripted show with random crowd numbers, emitting the same events real cues will. */
internal class DemoLiveShow(override val videoUri: String?) : LiveShow {
    private val myLikes = AtomicLong()

    override val events: Flow<LiveShowEvent> = channelFlow {
        launch {
            var viewers = DemoValues.START_VIEWERS
            var othersLikes = 0L
            while (true) {
                send(LiveShowEvent.Pulse(viewers, othersLikes + myLikes.get()))
                delay(DemoValues.PULSE_MS)
                val swing = (viewers * DemoValues.VIEWER_SWING).toLong().coerceAtLeast(1)
                viewers = (viewers + Random.nextLong(-swing, swing + 1)).coerceAtLeast(1)
                othersLikes += Random.nextLong(0, DemoValues.OTHERS_LIKES_PER_PULSE + 1)
            }
        }
        delay(DemoValues.LOBBY_MS)
        var players = DemoValues.START_VIEWERS
        demoQuestions.forEachIndexed { i, q ->
            val index = i + 1
            val timer = DemoValues.timerMs(index)
            send(LiveShowEvent.QuestionOpen(index, demoQuestions.size, q.text, q.options, timer))
            delay(timer)
            send(LiveShowEvent.QuestionClosed(index))
            val survivors = (players * Random.nextDouble(DemoValues.SURVIVE_MIN, DemoValues.SURVIVE_MAX)).toLong()
            send(LiveShowEvent.Reveal(index, q.correct, counts(q.correct, survivors, players - survivors), survivors))
            players = survivors
            delay(TokensBase.motionRevealHold)
        }
        send(LiveShowEvent.Final(players, DemoValues.PRIZE_MINOR, DemoValues.CURRENCY))
    }

    override suspend fun answer(questionIndex: Int, optionIndex: Int) = Unit

    override fun like() {
        myLikes.incrementAndGet()
    }

    private fun counts(correct: Int, right: Long, wrong: Long): List<Long> {
        val first = (wrong * Random.nextDouble()).toLong()
        val wrongCounts = ArrayDeque(listOf(first, wrong - first))
        return List(3) { if (it == correct) right else wrongCounts.removeFirst() }
    }
}
