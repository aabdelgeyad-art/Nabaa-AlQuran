package com.nabaa.alquran.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabaa.alquran.R
import com.nabaa.alquran.ui.theme.NightBlueBackground
import com.nabaa.alquran.ui.theme.NightBlueHeader
import com.nabaa.alquran.ui.theme.PearlWhite
import com.nabaa.alquran.ui.theme.RoyalGold
import com.nabaa.alquran.ui.theme.SoftGold
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1600)
        onTimeout()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightBlueHeader),
        contentAlignment = Alignment.Center
    ) {
        // صورة أيقونة التطبيق كخلفية كاملة بشفافية أنيقة
        Image(
            painter = painterResource(id = R.drawable.nabaa_logo
                                     ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.16f,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            NightBlueHeader.copy(alpha = 0.75f),
                            NightBlueBackground.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "﷽",
                color = RoyalGold,
                fontSize = 28.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
              Image(
                painter = painterResource(id = R.drawable.nabaa_logo),
                contentDescription = "شعار التطبيق",
                modifier = Modifier.size(120.dp)
            )
              
            Text(
                text = "نَبْعُ القُرآن",
                color = PearlWhite,
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "رفيقك في التلاوة والحفظ والمراجعة",
                color = SoftGold,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

