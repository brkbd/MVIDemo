package com.example.mvidemo.mvi

sealed interface PartialChange {
    fun reduce(oldState: MVIState): MVIState
}

sealed class Input() : PartialChange {
    override fun reduce(oldState: MVIState): MVIState =
        when (this) {
            is Update -> oldState.copy(
                text = content
            )
        }

    data class Update(val content: String) : Input()
}

sealed class Save : PartialChange {
    override fun reduce(oldState: MVIState): MVIState =
        when (this) {
            Saving -> oldState.copy(
                isSaving = true
            )

            is Success -> oldState.copy(
                isSaving = false
            )

            is Fail -> oldState.copy(
                isSaving = false
            )
        }

    object Saving : Save()
    data class Success(val content: String) : Save()
    data class Fail(val content: String, val error: String) : Save()
}
