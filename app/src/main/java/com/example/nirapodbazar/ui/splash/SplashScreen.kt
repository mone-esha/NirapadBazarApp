package com.example.nirapodbazar.ui.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nirapodbazar.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onSplashFinished: () -> Unit)
{
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit)
    {
        visible = true
        delay(2500)
        onSplashFinished()
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(1000)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.alpha(alpha)
        ) {

            Image(
                painter = painterResource(id = R.drawable.nirapadbazar_logo),
                contentDescription = "NirapadBazar Logo",
                modifier = Modifier
                    .size(150.dp)
                    .padding(bottom = 24.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(16.dp))


            Text(
                text = "নিরাপদবাজার",
                style = MaterialTheme.typography.headlineLarge,
                color = Color(0xFF4CAF50),
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp
            )

            Spacer(modifier = Modifier.height(8.dp))


            Text(
                text = "নিরাপদ কেনাকাটা করুন",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF4CAF50),
                fontSize = 16.sp
            )
        }
    }
}