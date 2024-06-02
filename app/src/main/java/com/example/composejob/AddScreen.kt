package com.example.composejob

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.composejob.ui.theme.Mako
import com.example.composejob.ui.theme.e

@Preview
@Composable
fun AddScreen() {

    LazyColumn {
        item {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Add a Job",
                        style = TextStyle(fontFamily = Mako),
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .align(alignment = Alignment.CenterHorizontally),
                        fontSize = 24.sp,
                        color = e,

                        )

                    Text(
                        text = "Title",
                        style = TextStyle(fontFamily = Mako),
                        modifier = Modifier
                            .padding(bottom = 8.dp),
                        fontSize = 16.sp,

                        )

                    OutlinedTextField(
                        value = "",
                        onValueChange = { /* Handle title input */ },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(15.dp))

                    Text(
                        text = "Category",
                        style = TextStyle(fontFamily = Mako),
                        modifier = Modifier
                            .padding(bottom = 8.dp),
                        fontSize = 16.sp,

                        )
                    OutlinedTextField(
                        value = "",
                        onValueChange = { /* Handle content input */ },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 5
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { /* Handle post submission */ }) {
                        Text(text = "Post")
                    }
                }
            }
        }
    }
}