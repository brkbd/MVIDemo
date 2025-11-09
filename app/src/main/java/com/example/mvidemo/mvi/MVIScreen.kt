package com.example.mvidemo.mvi

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun MVIScreen(viewModel: MVIViewModel) {
    val state = viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is MVIEvent.Save.Result -> Toast.makeText(
                    context,
                    event.saveToast,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) {
        InputScreen(
            onValueChanged = { viewModel.send(MVIIntent.Input(it)) },
            onSave = { viewModel.send(MVIIntent.Save(it)) },
            state = state.value
        )
    }
}

@Composable
fun InputScreen(
    onValueChanged: (String) -> Unit,
    onSave: (String) -> Unit,
    state: MVIState
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        OutlinedTextField(
            value = state.text,
            onValueChange = onValueChanged,
        )
        Button(onClick = {
            if (!state.isSaving) {
                onSave(state.text)
            } else {
                Toast.makeText(
                    context, "saving is in progress, please wait",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }) {
            AnimatedVisibility(state.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(20.dp),
                    color = LocalContentColor.current,
                )
            }
            Text("Save")
        }
    }
}
