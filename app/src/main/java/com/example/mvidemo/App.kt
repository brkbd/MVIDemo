package com.example.mvidemo

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mvidemo.mvi.MVIRepository
import com.example.mvidemo.mvi.MVIScreen
import com.example.mvidemo.mvi.MVIViewModelFactory

@Composable
fun App() {
    MaterialTheme {
        val factory = MVIViewModelFactory(MVIRepository)
        MVIScreen(viewModel = viewModel(factory = factory))
    }
}