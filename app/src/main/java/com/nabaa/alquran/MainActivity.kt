package com.nabaa.alquran

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.nabaa.alquran.ui.screens.*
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
                var favoriteAyahs by remember { mutableStateOf(setOf<Int>()) }

                // عند الضغط على زر الرجوع في الهاتف: يرجع للرئيسية إذا كنت في أي صفحة فرعية
                BackHandler(enabled = !showSplash && currentRoute != "home") {
                    currentRoute = "home"
                }

                fun toggleFavorite(ayahNum: Int) {
                    favoriteAyahs = if (favoriteAyahs.contains(ayahNum)) {
                        favoriteAyahs - ayahNum
                    } else {
                        favoriteAyahs + ayahNum
                    }
                }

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
                                    "mushaf" -> MushafScreen(
                                        favoriteAyahs = favoriteAyahs,
                                        onToggleFavorite = ::toggleFavorite,
                                        onBack = { currentRoute = "home" }
                                    )
                                    "listen" -> ListenScreen(onBack = { currentRoute = "home" })
                                    "tasmee" -> TasmeeScreen(onBack = { currentRoute = "home" })
                                    "hifz" -> HifzPlanScreen(onBack = { currentRoute = "home" })
                                    "tafseer" -> TafseerScreen(onBack = { currentRoute = "home" })
                                    "adhkar" -> AdhkarScreen(onBack = { currentRoute = "home" })
                                    "search" -> SearchScreen(onBack = { currentRoute = "home" })
                                    "favorites" -> FavoritesScreen(
                                        favoriteAyahs = favoriteAyahs,
                                        onToggleFavorite = ::toggleFavorite,
                                        onBack = { currentRoute = "home" }
                                    )
                                    "stats" -> StatsAndSettingsScreen(
                                        isStats = true,
                                        isDarkTheme = isDarkTheme,
                                        onToggleTheme = { isDarkTheme = !isDarkTheme },
                                        favoriteCount = favoriteAyahs.size,
                                        onBack = { currentRoute = "home" }
                                    )
                                    "settings" -> StatsAndSettingsScreen(
                                        isStats = false,
                                        isDarkTheme = isDarkTheme,
                                        onToggleTheme = { isDarkTheme = !isDarkTheme },
                                        favoriteCount = favoriteAyahs.size,
                                        onBack = { currentRoute = "home" }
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
