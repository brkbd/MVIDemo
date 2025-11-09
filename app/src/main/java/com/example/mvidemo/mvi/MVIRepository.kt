package com.example.mvidemo.mvi

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.asFlow
import kotlin.random.Random


object MVIRepository {
    fun saveText(text: String) =
        suspend {
            delay(2000)
            Random.nextInt(1, 10)
        }.asFlow()
}