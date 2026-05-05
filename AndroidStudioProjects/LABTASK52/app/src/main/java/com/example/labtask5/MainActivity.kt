package com.example.labtask5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.labtask5.ui.theme.LABTASK5Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LABTASK5Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        QuizScreen()
                    }
                }
            }
        }
    }

    data class Question(
        val questionRes: Int,
        val optionsRes: List<Int>,
        val correctAnswer: Int
    )

    sealed class QuizEvent {
        data class OptionSelected(val index: Int) : QuizEvent()
        object NextQuestion : QuizEvent()
        object Restart : QuizEvent()
    }

    class QuizViewModel : ViewModel() {

        val questions = listOf(
            Question(
                R.string.q1_text,
                listOf(R.string.q1_op1, R.string.q1_op2, R.string.q1_op3, R.string.q1_op4),
                0
            ),
            Question(
                R.string.q2_text,
                listOf(R.string.q2_op1, R.string.q2_op2, R.string.q2_op3, R.string.q2_op4),
                1
            ),
            Question(
                R.string.q3_text,
                listOf(R.string.q3_op1, R.string.q3_op2, R.string.q3_op3, R.string.q3_op4),
                2
            ),
            Question(
                R.string.q4_text,
                listOf(R.string.q4_op1, R.string.q4_op2, R.string.q4_op3, R.string.q4_op4),
                1
            ),
            Question(
                R.string.q5_text,
                listOf(R.string.q5_op1, R.string.q5_op2, R.string.q5_op3, R.string.q5_op4),
                1
            )
        )

        var currentIndex by mutableStateOf(0)
        var selectedOption by mutableStateOf<Int?>(null)
        var score by mutableStateOf(0)

        fun onEvent(event: QuizEvent) {
            when (event) {
                is QuizEvent.OptionSelected -> {
                    selectedOption = event.index
                    if (event.index == questions[currentIndex].correctAnswer) {
                        score++
                    }
                }

                QuizEvent.NextQuestion -> {
                    currentIndex++
                    selectedOption = null
                }

                QuizEvent.Restart -> {
                    currentIndex = 0
                    score = 0
                    selectedOption = null
                }
            }
        }
    }
}

@Composable
fun QuizScreen(viewModel: MainActivity.QuizViewModel = viewModel()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (viewModel.currentIndex >= viewModel.questions.size) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.score_text, viewModel.score, viewModel.questions.size),
                    fontSize = 24.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.onEvent(MainActivity.QuizEvent.Restart)
                    }
                ) {
                    Text(stringResource(R.string.btn_restart))
                }
            }
        } else {
            val question = viewModel.questions[viewModel.currentIndex]

            Text(
                text = stringResource(question.questionRes),
                fontSize = 22.sp
            )

            Spacer(Modifier.height(20.dp))

            question.optionsRes.forEachIndexed { index, optionRes ->
                val selected = viewModel.selectedOption
                val correct = question.correctAnswer

                val color =
                    when {
                        selected == null -> Color.LightGray
                        index == correct -> Color.Green
                        index == selected -> Color.Red
                        else -> Color.LightGray
                    }

                Button(
                    onClick = {
                        viewModel.onEvent(
                            MainActivity.QuizEvent.OptionSelected(index)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = color)
                ) {
                    Text(stringResource(optionRes))
                }
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    viewModel.onEvent(MainActivity.QuizEvent.NextQuestion)
                },
                enabled = viewModel.selectedOption != null
            ) {
                Text(stringResource(R.string.btn_next))
            }
        }
    }
}
