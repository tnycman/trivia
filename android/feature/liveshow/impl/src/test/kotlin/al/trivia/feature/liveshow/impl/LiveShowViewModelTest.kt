package al.trivia.feature.liveshow.impl

import al.trivia.core.data.AnswerOption
import al.trivia.core.data.LiveShow
import al.trivia.core.data.LiveShowEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LiveShowViewModelTest {
    private val show = FakeShow()
    private lateinit var viewModel: LiveShowViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = LiveShowViewModel(show)
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun optionsShowInThePlayersShuffledOrder() {
        openVectorQuestion()
        assertEquals(listOf("b", "a", "c"), viewModel.state.value.options.map { it.id })
    }

    @Test
    fun aPickSubmitsTheOptionIdNotThePosition() {
        openVectorQuestion()
        viewModel.pick(viewModel.state.value.options[0].id)
        assertEquals(VECTOR_QUESTION to "b", show.answers.single())
        assertEquals("b", viewModel.state.value.picked)
    }

    @Test
    fun correctPickStaysIn() {
        open(1)
        viewModel.pick("c")
        reveal(1, correct = "c")
        assertFalse(viewModel.state.value.out)
    }

    @Test
    fun wrongPickIsOut() {
        open(1)
        viewModel.pick("a")
        reveal(1, correct = "c")
        assertTrue(viewModel.state.value.out)
    }

    @Test
    fun noPickIsOut() {
        open(1)
        reveal(1, correct = "c")
        assertTrue(viewModel.state.value.out)
    }

    @Test
    fun picksAreIgnoredAfterCloseAndOnceOut() {
        open(1)
        show.events.tryEmit(LiveShowEvent.QuestionClosed(1))
        viewModel.pick("b")
        assertNull(viewModel.state.value.picked)
        reveal(1, correct = "c")
        open(2)
        viewModel.pick("b")
        assertNull(viewModel.state.value.picked)
        assertTrue(show.answers.isEmpty())
    }

    @Test
    fun aSecondPickIsIgnored() {
        open(1)
        viewModel.pick("a")
        viewModel.pick("b")
        assertEquals(listOf("q1" to "a"), show.answers)
    }

    @Test
    fun finalWinOnlyWhenStillIn() {
        open(1)
        viewModel.pick("c")
        reveal(1, correct = "c")
        show.events.tryEmit(LiveShowEvent.Final(winners = 4, prizeMinor = 100_000, currency = "EUR"))
        assertTrue(viewModel.state.value.won)
    }

    @Test
    fun playersLeftStaysIntoTheNextQuestion() {
        assertNull(viewModel.state.value.playersLeft)
        open(1)
        reveal(1, correct = "c")
        open(2)
        assertEquals(5L, viewModel.state.value.playersLeft)
    }

    @Test
    fun pulseUpdatesCounts() {
        show.events.tryEmit(LiveShowEvent.Pulse(viewers = 120, likes = 7))
        assertEquals(120L, viewModel.state.value.viewers)
        assertEquals(7L, viewModel.state.value.likes)
    }

    @Test
    fun revealLooksAreMatchedById() {
        val reveal = LiveShowEvent.Reveal(1, "c", mapOf("a" to 1L, "c" to 5L), 5L)
        assertEquals(OptionLook.Correct, optionLook("c", picked = "a", reveal))
        assertEquals(OptionLook.WrongPick, optionLook("a", picked = "a", reveal))
        assertEquals(OptionLook.Other, optionLook("b", picked = "a", reveal))
        assertEquals(OptionLook.Picked, optionLook("a", picked = "a", reveal = null))
        assertEquals(OptionLook.Idle, optionLook("b", picked = "a", reveal = null))
    }

    private fun openVectorQuestion() =
        show.events.tryEmit(LiveShowEvent.QuestionOpen(5, 12, VECTOR_QUESTION, "Q5", CANONICAL, 10_000))

    private fun open(index: Int) =
        show.events.tryEmit(LiveShowEvent.QuestionOpen(index, 12, "q$index", "Q$index", CANONICAL, 10_000))

    private fun reveal(index: Int, correct: String) =
        show.events.tryEmit(LiveShowEvent.Reveal(index, correct, mapOf("a" to 1L, "b" to 1L, "c" to 5L), 5L))

    private class FakeShow : LiveShow {
        override val videoUri: String? = null
        override val shuffleSeed = SEED
        override val events = MutableSharedFlow<LiveShowEvent>(extraBufferCapacity = 16)
        val answers = mutableListOf<Pair<String, String>>()

        override suspend fun answer(questionId: String, optionId: String) {
            answers += questionId to optionId
        }

        override fun like() = Unit
    }

    private companion object {
        // protocol/testvectors/shuffle_vectors.json "player_04_q5": order [1, 0, 2].
        val SEED = "312c6518df54bdbe54116ec4f99dc6b9".chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        const val VECTOR_QUESTION = "0193a1b3-0000-7000-8000-000000000004"
        val CANONICAL = listOf(AnswerOption("a", "A"), AnswerOption("b", "B"), AnswerOption("c", "C"))
    }
}
