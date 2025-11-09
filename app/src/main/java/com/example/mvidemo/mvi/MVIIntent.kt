package com.example.mvidemo.mvi

sealed class MVIIntent {
    data class Input(val input: String): MVIIntent()
    data class Save(val content: String): MVIIntent()
}