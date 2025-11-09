package com.example.mvidemo.mvi

data class MVIState (
    val text: String,
    val isSaving: Boolean
) {
    companion object{
        val initial = MVIState(
            text = "",
            isSaving = false,
        )
    }
}