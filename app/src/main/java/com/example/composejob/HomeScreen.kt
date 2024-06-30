package com.example.composejob

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideOut
import androidx.compose.animation.with
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.RemoveFromQueue
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.composejob.ui.theme.DarkSlateBlue
import com.example.composejob.ui.theme.DeepBlack
@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(navController: NavController, serviceOfferId: String?) {
    var serviceOffer by remember { mutableStateOf<ServiceOffer?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(serviceOfferId) {
        if (serviceOfferId != null) {
            fetchServiceOffers(
                onSuccess = { offers ->
                    serviceOffer = offers.find { it.id == serviceOfferId }
                },
                onFailure = { exception ->
                    error = exception.message
                }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.fillMaxWidth(),
                title = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = {
                                if (navController.previousBackStackEntry != null) {
                                    navController.popBackStack()
                                } else {
                                    // Handle root screen navigation (e.g., exit app or navigate)
                                    navController.navigate("add")
                                }
                            },
                            modifier = Modifier.align(Alignment.CenterStart)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                        Text(
                            text = "View Job",
                            style = TextStyle(
                                fontWeight = FontWeight.Bold,
                                fontSize = 25.sp,
                                color = DarkSlateBlue
                            )
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        if (error != null) {
            Text(
                text = "Error: $error",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            serviceOffer?.let { offer ->
                ServiceOfferDetails(offer, modifier = Modifier.padding(paddingValues))
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ServiceOfferDetails(serviceOffer: ServiceOffer, modifier: Modifier = Modifier) {
    AnimatedContent(
        targetState = serviceOffer,
        transitionSpec = {
            slideIn(
                initialOffset = { fullSize -> IntOffset(0, fullSize.height / 2) },
                animationSpec = spring(stiffness = Spring.StiffnessLow)
            ) + fadeIn() with
                    slideOut(
                        targetOffset = { fullSize -> IntOffset(0, -fullSize.height / 2) },
                        animationSpec = spring(stiffness = Spring.StiffnessLow)
                    ) + fadeOut()
        }
    ) { targetState ->
        LazyColumn(modifier = modifier.padding(10.dp)) {
            item {
                Column {
                    Text(
                        text = targetState.title,
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .animateContentSize()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = targetState.category,
                        style = TextStyle(
                            fontWeight = FontWeight.Light,
                            fontSize = 15.sp
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = targetState.description,
                        style = TextStyle(
                            fontWeight = FontWeight.Light,
                            fontSize = 15.sp,
                            lineHeight = 25.sp
                        ),
                        modifier = Modifier.padding(16.dp)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = targetState.amount,
                            style = TextStyle(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = Color.Black
                        )
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Completion Time Icon",
                            modifier = Modifier
                                .padding(start = 150.dp)
                                .size(15.dp),
                            tint = DeepBlack
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Completion time: ${targetState.completionTime}",
                            fontSize = 11.sp,
                            color = DeepBlack,
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider()
                    targetState.images.forEach { imageUrl ->
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .size(120.dp)
                                .padding(vertical = 8.dp),
                            contentScale = ContentScale.Crop,
                        )
                    }
                    Divider()
                    Spacer(modifier = Modifier.height(25.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        OutlinedButton(
                            onClick = { /* Handle Chat button click */ },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = "Chat")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Chat Seller")
                        }
                        Spacer(modifier = Modifier.width(9.dp))
                        ElevatedButton(
                            onClick = { /* Handle Request button click */ },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RemoveFromQueue,
                                contentDescription = "Request"
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Request Service")
                        }
                    }
                }
            }
        }
    }
}
