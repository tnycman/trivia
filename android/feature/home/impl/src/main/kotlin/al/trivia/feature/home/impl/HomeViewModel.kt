package al.trivia.feature.home.impl

import al.trivia.core.data.NextShow
import al.trivia.core.data.NextShows
import al.trivia.core.data.SessionManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface HomeState {
    data object Loading : HomeState

    data class Ready(val show: NextShow?) : HomeState
}

@HiltViewModel
class HomeViewModel @Inject constructor(nextShows: NextShows, private val session: SessionManager) : ViewModel() {
    private val mutableState = MutableStateFlow<HomeState>(HomeState.Loading)
    val state: StateFlow<HomeState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch { mutableState.value = HomeState.Ready(nextShows.next()) }
    }

    /** The app shows sign-in once the stored session is cleared. */
    fun signOut() {
        viewModelScope.launch { session.signOut() }
    }
}
