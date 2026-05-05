package com.example.labtask3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.labtask3.ui.theme.LABTASK3Theme

data class Course(
    val id: Int,
    val name: String,
    val credits: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LABTASK3Theme {
                CourseListScreen()
            }
        }
    }
}

@Composable
fun CourseListScreen() {

    val courses = listOf(
        Course(1, "Data Science", 3),
        Course(2, "Algorithms", 4),
        Course(3, "AI", 3),
        Course(4, "Operating Systems", 4),
        Course(5, "Database Systems", 3),
        Course(6, "Machine Learning", 4),
        Course(7, "Cloud Computing", 3),
        Course(8, "Computer Networks", 3)
    )

    var selected by remember { mutableStateOf(setOf<Int>()) }

    val selectedCourses = courses.filter { it.id in selected }
    val totalCredits = selectedCourses.sumOf { it.credits }

    Scaffold(
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${selectedCourses.size} courses selected, $totalCredits credits")
                Button(onClick = { selected = emptySet() }) {
                    Text("Clear All")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding)
        ) {
            items(courses, key = { it.id }) { course ->
                val isSelected = course.id in selected
                Card(
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth()
                        .clickable {
                            selected =
                                if (isSelected)
                                    selected - course.id
                                else
                                    selected + course.id
                        },
                    colors = CardDefaults.cardColors(
                        containerColor =
                        if (isSelected)
                            Color(0xFFD0F0C0)
                        else
                            Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(course.name)
                        Text("${course.credits} credits")
                    }
                }
            }
        }
    }
}
