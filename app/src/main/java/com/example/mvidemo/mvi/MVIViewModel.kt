package com.example.mvidemo.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MVIViewModel(val repo: MVIRepository) : ViewModel() {
    private val _intent = MutableSharedFlow<MVIIntent>()

    val state =
        _intent
            .toPartialChangeFlow()
            .sendEvent()
            .scan(MVIState.initial) { oldState, partialChange -> partialChange.reduce(oldState) }
            .flowOn(Dispatchers.IO)
            .stateIn(viewModelScope, SharingStarted.Eagerly, MVIState.initial)

    private val eventChannel = Channel<MVIEvent>()
    val eventFlow = eventChannel.receiveAsFlow()

    fun send(intent: MVIIntent) {
        viewModelScope.launch { _intent.emit(intent) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun Flow<MVIIntent>.toPartialChangeFlow(): Flow<PartialChange> = merge(
        filterIsInstance<MVIIntent.Input>().flatMapConcat { it.toPartialChangeFlow() },
        filterIsInstance<MVIIntent.Save>().flatMapConcat { it.toPartialChangeFlow() },
    )

    private fun MVIIntent.Input.toPartialChangeFlow() =
        flowOf(input)
            .map { input -> Input.Update(input) }

    private fun MVIIntent.Save.toPartialChangeFlow() =
        repo.saveText(content)
            .map { random ->
                if (random > 5) Save.Success(content)
                else Save.Fail(content, "unknown error")
            }
            .onStart { emit(Save.Saving) }

    private fun Flow<PartialChange>.sendEvent(): Flow<PartialChange> =
        onEach { partialChange ->
            val event = when (partialChange) {
                is Save.Success -> MVIEvent.Save.Result("${partialChange.content} is saved")
                is Save.Fail -> MVIEvent.Save.Result("${partialChange.content} is not saved, with errorMsg: ${partialChange.error}")
                else -> return@onEach
            }
            eventChannel.send(event)
        }

}

@Suppress("UNCHECKED_CAST")
class MVIViewModelFactory(private val repo: MVIRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MVIViewModel::class.java)) {
            return MVIViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}