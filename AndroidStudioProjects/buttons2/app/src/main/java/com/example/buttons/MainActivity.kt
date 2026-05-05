@file:Suppress("PreviewAnnotationInFunctionWithParameters")

package com.example.buttons

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.buttons.ui.theme.ButtonsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ButtonsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Wrapping content in a Column to correctly use innerPadding and organize the UI
                    Column(modifier = Modifier.padding(innerPadding)) {
                        Greeting(
                            name = "Android"
                        )
                        MyButton(onClick = { })
                        CheckButton()
                        RadioButtonSample()
                        MySlider()
                        MyFloatingActionButton()
                    }
                }
            }
        }
    }
} // Added missing closing brace for MainActivity class to properly separate it from top-level functions

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ButtonsTheme {
        Greeting("Android")
    }
}

@Preview(showBackground = true)
@Composable
fun MyButton(onClick: () -> Unit = {}) {
    Button(onClick = onClick) {
        Text(text = "Click me")
    }
}

@Preview(showBackground = true)
@Composable
fun CheckButton() {
    val checked = remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = checked.value,
            onCheckedChange = { checked.value = it }
        )
        Text(text = "Click")
    }
}

@Preview(showBackground = true)
@Composable
fun RadioButtonSample() {
    val radioOptions = listOf("Option 1", "Option 2", "Option 3")
    val selectedOption = remember { mutableStateOf(radioOptions[0]) }

    Column {
        radioOptions.forEach { text ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = (text == selectedOption.value),
                    onClick = { selectedOption.value = text }
                )
                Text(text = text)
            }
        }
        Text(text = "Selected: ${selectedOption.value}")
    }
}
@Preview(showBackground = true)
@Composable
fun MySlider(){
    val sliderPosition = remember { mutableStateOf(0f) }
    Column {
        Text(text = "Current position: ${sliderPosition.value.toInt()}")
        Slider(
            value = sliderPosition.value,
            onValueChange = { sliderPosition.value = it },
            valueRange = 0f..100f,
            steps = 5
        )
    }
}
@Preview
@Composable
fun MyFloatingActionButton(){
    val counter = remember { mutableStateOf(0) }
    FloatingActionButton(onClick = { counter.value++ }) {
        Text(text = counter.value.toString())
    }
}


