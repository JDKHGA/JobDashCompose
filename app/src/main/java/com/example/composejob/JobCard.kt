package com.example.composejob

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import com.example.composejob.ui.theme.Mako

@Composable
fun HomeScreen(navController: NavController) {
    var serviceOffers by remember { mutableStateOf<List<ServiceOffer>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        fetchServiceOffers(
            onSuccess = { offers ->
                serviceOffers = offers
            },
            onFailure = { exception ->
                error = exception.message
            }
        )
    }

    if (error != null) {
        Text(
            text = "Error: $error",
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(16.dp)
        )
    } else {
        LazyColumn(modifier = Modifier.padding(16.dp)) {
            items(serviceOffers.chunked(2)) { rowOffers ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowOffers.forEach { serviceOffer ->
                        OutlinedCard(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .padding(8.dp)
                                .clickable {
                                    navController.navigate(
                                        "home_Screen/${serviceOffer.id}",
                                        navOptions = NavOptions
                                            .Builder()
                                            .setEnterAnim(android.R.anim.fade_in)
                                            .setExitAnim(android.R.anim.fade_out)
                                            .setPopEnterAnim(android.R.anim.fade_in)
                                            .setPopExitAnim(android.R.anim.fade_out)
                                            .build()
                                    )
                                }
                                .size(width = 200.dp, height = 200.dp),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = serviceOffer.title,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    style = TextStyle(fontFamily = Mako)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = serviceOffer.category,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Light,
                                    style = TextStyle(fontFamily = Mako)
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                Box(
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = serviceOffer.amount,
                                            style = TextStyle(fontFamily = Mako),
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                        Text(
                                            text = serviceOffer.completionTime,
                                            style = TextStyle(fontFamily = Mako),
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
