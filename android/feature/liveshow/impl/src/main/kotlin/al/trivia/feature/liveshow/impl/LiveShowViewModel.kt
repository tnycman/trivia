package al.trivia.feature.liveshow.impl

import al.trivia.core.data.LiveShow
import al.trivia.core.data.LiveShowEvent
import al.trivia.core.protocol.OptionShuffle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** A wrong or missing answer at a reveal puts the player out; they keep watching (play-along). */
@HiltViewModel
class LiveShowViewModel @Inject constructor(private val show: LiveShow) : ViewModel() {
    private val mutableState = MutableStateFlow(LiveShowState())
    val state: StateFlow<LiveShowState> = mutableState.asStateFlow()
    val videoUri: String? = show.videoUri

    init {
        viewModelScope.launch { show.events.collect(::onEvent) }
    }

    fun pick(optionId: String) {
        val current = mutableState.value
        val question = current.question ?: return
        if (!current.open || current.out || current.picked != null) return
        mutableState.update { it.copy(picked = optionId) }
        viewModelScope.launch { show.answer(question.questionId, optionId) }
    }

    fun like() = show.like()

    private fun onEvent(event: LiveShowEvent) = mutableState.update {
        when (event) {
            is LiveShowEvent.Pulse -> it.copy(viewers = event.viewers, likes = event.likes)
            is LiveShowEvent.QuestionOpen -> it.copy(question = event, options = shuffled(event), open = true, picked = null, reveal = null)
            is LiveShowEvent.QuestionClosed -> it.copy(open = false)
            is LiveShowEvent.Reveal -> it.copy(reveal = event, playersLeft = event.playersRemaining, out = it.out || it.picked != event.correctOptionId)
            is LiveShowEvent.Final -> it.copy(question = null, options = emptyList(), reveal = null, final = event)
        }
    }

    private fun shuffled(event: LiveShowEvent.QuestionOpen) =
        OptionShuffle.order(show.shuffleSeed, event.questionId, event.options.size).map { event.options[it] }
}
