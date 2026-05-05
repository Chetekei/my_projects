package com.example.labtask4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.labtask4.ui.theme.LABTASK4Theme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CounterUiState(
    val count: Int = 0,
    val history: List<String> = emptyList()
)

sealed class CounterEvent {
    object Increment : CounterEvent()
    object Decrement : CounterEvent()
    object Reset : CounterEvent()
}

class CounterViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CounterUiState())
    val uiState = _uiState.asStateFlow()

    fun onEvent(event: CounterEvent) {
        when (event) {
            CounterEvent.Increment -> {
                val newCount = _uiState.value.count + 1
                _uiState.value = _uiState.value.copy(
                    count = newCount,
                    history = _uiState.value.history + "+1 → $newCount"
                )
            }
            CounterEvent.Decrement -> {
                val newCount = maxOf(0, _uiState.value.count - 1)
                _uiState.value = _uiState.value.copy(
                    count = newCount,
                    history = _uiState.value.history + "-1 → $newCount"
                )
            }
            CounterEvent.Reset -> {
                _uiState.value = CounterUiState()
            }
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LABTASK4Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CounterScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun CounterScreen(
    vm: CounterViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val state by vm.uiState.collectAsState()

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Text(
            text = state.count.toString(),
            fontSize = 60.sp
        )

        Row {
            Button(
                onClick = { vm.onEvent(CounterEvent.Decrement) }
            ) {
                Text("-")
            }

            Button(
                onClick = { vm.onEvent(CounterEvent.Increment) }
            ) {
                Text("+")
            }

            Button(
                onClick = { vm.onEvent(CounterEvent.Reset) }
            ) {
                Text("Reset")
            }
        }

        LazyColumn {
            items(state.history) {
                Text(it)
            }
        }
    }
}
