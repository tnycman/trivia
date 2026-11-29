package al.trivia.feature.liveshow.impl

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
    fun correctPickStaysIn() {
        open(1)
        viewModel.pick(2)
        assertEquals(1 to 2, show.answers.single())
        reveal(1, correct = 2)
        assertFalse(viewModel.state.value.out)
    }

    @Test
    fun wrongPickIsOut() {
        open(1)
        viewModel.pick(0)
        reveal(1, correct = 2)
        assertTrue(viewModel.state.value.out)
    }

    @Test
    fun noPickIsOut() {
        open(1)
        reveal(1, correct = 2)
        assertTrue(viewModel.state.value.out)
    }

    @Test
    fun picksAreIgnoredAfterCloseAndOnceOut() {
        open(1)
        show.events.tryEmit(LiveShowEvent.QuestionClosed(1))
        viewModel.pick(1)
        assertNull(viewModel.state.value.picked)
        reveal(1, correct = 2)
        open(2)
        viewModel.pick(1)
        assertNull(viewModel.state.value.picked)
        assertTrue(show.answers.isEmpty())
    }

    @Test
    fun finalWinOnlyWhenStillIn() {
        open(1)
        viewModel.pick(2)
        reveal(1, correct = 2)
        show.events.tryEmit(LiveShowEvent.Final(winners = 4, prizeMinor = 100_000, currency = "EUR"))
        assertTrue(viewModel.state.value.won)
    }

    @Test
    fun playersLeftStaysIntoTheNextQuestion() {
        assertNull(viewModel.state.value.playersLeft)
        open(1)
        reveal(1, correct = 2)
        open(2)
        assertEquals(5L, viewModel.state.value.playersLeft)
    }

    @Test
    fun pulseUpdatesCounts() {
        show.events.tryEmit(LiveShowEvent.Pulse(viewers = 120, likes = 7))
        assertEquals(120L, viewModel.state.value.viewers)
        assertEquals(7L, viewModel.state.value.likes)
    }

    private fun open(index: Int) =
        show.events.tryEmit(LiveShowEvent.QuestionOpen(index, 12, "Q$index", listOf("a", "b", "c"), 10_000))

    private fun reveal(index: Int, correct: Int) =
        show.events.tryEmit(LiveShowEvent.Reveal(index, correct, listOf(1L, 1L, 5L), 5L))

    private class FakeShow : LiveShow {
        override val videoUri: String? = null
        override val events = MutableSharedFlow<LiveShowEvent>(extraBufferCapacity = 16)
        val answers = mutableListOf<Pair<Int, Int>>()

        override suspend fun answer(questionIndex: Int, optionIndex: Int) {
            answers += questionIndex to optionIndex
        }

        override fun like() = Unit
    }
}
