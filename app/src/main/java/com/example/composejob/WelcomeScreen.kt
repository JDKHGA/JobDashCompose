package com.example.JobDashCompose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.composejob.R
import com.example.composejob.ui.theme.Mako
import com.example.composejob.ui.theme.MyBlue

@Preview
@Composable
fun WelcomeScreen() {

    Box(modifier = Modifier.background(White)) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top right text
            Text(
                text = "JobDash",
                style = TextStyle(
                    fontFamily = Mako,
                    fontSize = 20.sp,
                    color = MyBlue
                ),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 50.dp, end = 26.dp) // Combining paddings
            )



            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start,// Align all text towards the left
            ) {
                Image(
                    painter = painterResource(id = com.example.composejob.R.drawable.welcome), // Replace with your drawable resource
                    contentDescription = "Welcome Image",
                    modifier = Modifier.size(500.dp)
                )

                Text(
                    text = "Welcome!",
                    fontSize = 50.sp,
                    fontWeight = FontWeight.Medium,
                    style = TextStyle(fontFamily = Mako),
                    color = MyBlue,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(
                            start = 16.dp,
                            top = 8.dp,
                            end = 16.dp,
                            bottom = 0.dp
                        ) // Adjust padding values as needed
                )

                Spacer(modifier = Modifier.height(8.dp)) // Add space between texts

                Text(
                    text = "Empowering Tradespeople and",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Light,
                    style = TextStyle(fontFamily = Mako),
                    color = Color.Black,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(horizontal = 16.dp) // Adjust padding values as needed
                )

                Text(
                    text = "Simplifying Service Seeker’s Experience",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Light,
                    style = TextStyle(fontFamily = Mako),
                    color = Color.Black,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(horizontal = 16.dp) // Adjust padding values as needed
                )
            }

            Box(
                modifier = Modifier.fillMaxSize() // Fill the entire screen
            ) {
                Image(
                    painter = painterResource(id = R.drawable.my_arrow), // Replace with your drawable resource
                    contentDescription = "My Arrow",
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 100.dp, end = 35.dp)
                        .size(46.dp)
                        .clickable {

                        }

                )
            }
            BottomNavigation()

        }

    }


}
