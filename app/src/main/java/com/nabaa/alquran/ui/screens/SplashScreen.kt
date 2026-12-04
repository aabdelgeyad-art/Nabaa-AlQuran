package com.nabaa.alquran.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabaa.alquran.ui.components.IslamicStarDecoration
import com.nabaa.alquran.ui.theme.RoyalEmerald
import com.nabaa.alquran.ui.theme.RoyalGold
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onTimeout()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RoyalEmerald, Color(0xFF063224)))),
        contentAlignment = Alignment.Center
    ) {
        IslamicStarDecoration(modifier = Modifier.size(300.dp), color = RoyalGold.copy(alpha = 0.2f))
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Text(text = "﷽", color = RoyalGold, fontSize = 26.sp, modifier = Modifier.padding(bottom = 16.dp))
            Text(text = "نَبْعُ القُرآن", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = "رفيقك في التلاوة والحفظ والمراجعة", color = RoyalGold, fontSize = 16.sp, textAlign = TextAlign.Center)
        }
    }
}
