package com.example.composejob

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.Blue
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.composejob.ui.theme.Mako

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    var searchQuery by remember { mutableStateOf(TextFieldValue("")) }
    val popularJobs = listOf("Job 1", "Job 2", "Job 3", "Job 4", "Job 5", "Job 6")
    val recentJobs = listOf("Job A", "Job B", "Job C", "Job D", "Job E", "Job F")

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Blue)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .background(color =Color(0xFF625b71))

        ) {
            item {
                Spacer(modifier = Modifier.height(100.dp))
                TextField(
                    value = searchQuery,
                    onValueChange = { newValue -> searchQuery = newValue },
                    placeholder = { Text("Search...") },
                    colors = TextFieldDefaults.textFieldColors(
                        containerColor = Color(0xFFBAA2D9),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                Text(
                    text = "Popular Jobs",
                    style = TextStyle(
                        fontSize = 24.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontFamily = Mako
                    ),
                    modifier = Modifier.padding( 16.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(popularJobs) { job ->
                        JobCard(title = job)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Recent Jobs",
                    style = TextStyle(
                        fontSize = 24.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontFamily = Mako
                    ),
                    modifier = Modifier.padding( 16.dp)
                )
            }

            items(recentJobs) { job ->
                JobCard(title = job)
            }
        }
    }
}

@Composable
fun JobCard(title: String) {
    Card(
        modifier = Modifier
            .padding( 8.dp)
            .height(100.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(5.dp),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .background(Color.White)
        ) {
            Text(
                text = title,
                style = TextStyle(
                    fontSize = 20.sp,
                    color = Color.Black,
                )
            )
            Text(
                text = "This is the content of the card.",
                style = TextStyle(
                    fontSize = 16.sp,
                    color = Color.Gray
                )
            )
        }
    }
}

