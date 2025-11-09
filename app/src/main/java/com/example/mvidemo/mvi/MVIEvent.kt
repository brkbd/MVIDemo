package com.example.mvidemo.mvi

sealed interface MVIEvent{
    sealed interface Save: MVIEvent{
        data class Result(val saveToast: String): Save
    }
}