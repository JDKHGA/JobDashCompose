package com.example.composejob

import android.graphics.drawable.Icon
import android.media.Image
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.composejob.R
import com.example.composejob.ui.theme.Mako
import com.example.composejob.ui.theme.MyBlue
import com.example.composejob.ui.theme.e
import com.example.composejob.ui.theme.f


@Preview
@Composable
fun WelcomeScreen() {

    Box() {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color = f)
        ) {
            // Top right text
            Text(
                text = "JobDash",
                style = TextStyle(
                    fontFamily = Mako,
                    fontSize = 20.sp,
                    color = e
                ),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 40.dp, end = 40.dp) // Combining paddings
            )



            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start,// Align all text towards the left
            ) {
                Image(
                    painter = painterResource(id = R.drawable.welcome), // Replace with your drawable resource
                    contentDescription = "Welcome Image",
                    modifier = Modifier.size(500.dp)
                )

                Text(
                    text = "Welcome!",
                    fontSize = 50.sp,
                    fontWeight = FontWeight.Medium,
                    style = TextStyle(fontFamily = Mako),
                    color = e,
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
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 40.dp)
                    .padding(40.dp), // Fill the entire screen
                contentAlignment = Alignment.BottomEnd, // Center the Icon within the Box
            ) {
                LargeFloatingActionButton(
                    onClick = {},
                    shape = CircleShape,
                    modifier = Modifier.size(60.dp),
                    containerColor = Color(0xFF468DC3) 
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowForward,
                        contentDescription = "Large floating action button",
                        modifier = Modifier.size(30.dp),
                        tint = White
                    )
                }
            }


        }

    }


}

