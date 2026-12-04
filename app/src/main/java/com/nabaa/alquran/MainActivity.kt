package com.nabaa.alquran

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.nabaa.alquran.ui.screens.HomeScreen
import com.nabaa.alquran.ui.screens.SplashScreen
import com.nabaa.alquran.ui.theme.NabaaAlQuranTheme
import com.nabaa.alquran.ui.theme.RoyalGold

enum class BottomTab(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "الرئيسية", Icons.Rounded.Home),
    MUSHAF("mushaf", "المصحف", Icons.Rounded.MenuBook),
    LISTEN("listen", "الاستماع", Icons.Rounded.Headphones),
    TASMEE("tasmee", "التسميع", Icons.Rounded.Mic),
    PROGRESS("stats", "تقدمي", Icons.Rounded.Insights)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                var isDarkTheme by remember { mutableStateOf(false) }
                var showSplash by remember { mutableStateOf(true) }
                var currentRoute by remember { mutableStateOf("home") }

                NabaaAlQuranTheme(darkTheme = isDarkTheme) {
                    if (showSplash) {
                        SplashScreen(onTimeout = { showSplash = false })
                    } else {
                        Scaffold(
                            bottomBar = {
                                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                                    BottomTab.entries.forEach { tab ->
                                        val selected = currentRoute == tab.route
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { currentRoute = tab.route },
                                            icon = {
                                                Icon(
                                                    tab.icon,
                                                    tab.label,
                                                    tint = if (selected) RoyalGold else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                                )
                                            },
                                            label = {
                                                Text(tab.label, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                                            }
                                        )
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                                when (currentRoute) {
                                    "home" -> HomeScreen(
                                        isDarkTheme = isDarkTheme,
                                        onToggleTheme = { isDarkTheme = !isDarkTheme },
                                        onSectionClick = { currentRoute = it }
                                    )
                                    else -> {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(text = "قسم: $currentRoute", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                                Button(onClick = { currentRoute = "home" }) { Text("العودة للرئيسية") }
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
    }
}
