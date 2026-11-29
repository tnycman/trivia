package al.trivia.app

import al.trivia.core.data.AnswerOption
import al.trivia.core.data.LiveShow
import al.trivia.core.data.LiveShowEvent
import al.trivia.core.designsystem.generated.TokensBase
import java.security.SecureRandom
import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch

/** Debug only: a scripted show with random crowd numbers, emitting the same events real cues will. */
internal class DemoLiveShow(override val videoUri: String?) : LiveShow {
    private val myLikes = AtomicLong()

    override val shuffleSeed: ByteArray = ByteArray(DemoValues.SHUFFLE_SEED_BYTES).also(SecureRandom()::nextBytes)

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
            val options = q.options.mapIndexed { o, text -> AnswerOption(demoOptionIds[o], text) }
            send(LiveShowEvent.QuestionOpen(index, demoQuestions.size, "demo-q$index", q.text, options, timer))
            delay(timer)
            send(LiveShowEvent.QuestionClosed(index))
            val survivors = (players * Random.nextDouble(DemoValues.SURVIVE_MIN, DemoValues.SURVIVE_MAX)).toLong()
            val correct = demoOptionIds[q.correct]
            send(LiveShowEvent.Reveal(index, correct, counts(correct, survivors, players - survivors), survivors))
            players = survivors
            delay(TokensBase.motionRevealHold)
        }
        send(LiveShowEvent.Final(players, DemoValues.PRIZE_MINOR, DemoValues.CURRENCY))
    }

    override suspend fun answer(questionId: String, optionId: String) = Unit

    override fun like() {
        myLikes.incrementAndGet()
    }

    private fun counts(correct: String, right: Long, wrong: Long): Map<String, Long> {
        val first = (wrong * Random.nextDouble()).toLong()
        val wrongCounts = ArrayDeque(listOf(first, wrong - first))
        return demoOptionIds.associateWith { if (it == correct) right else wrongCounts.removeFirst() }
    }
}
