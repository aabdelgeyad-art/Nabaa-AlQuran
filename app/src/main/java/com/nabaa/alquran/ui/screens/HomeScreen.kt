package com.nabaa.alquran.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabaa.alquran.ui.components.IslamicStarDecoration
import com.nabaa.alquran.ui.theme.RoyalEmerald
import com.nabaa.alquran.ui.theme.RoyalGold

data class HomeSection(val id: String, val title: String, val subtitle: String, val icon: ImageVector)

@Composable
fun HomeScreen(isDarkTheme: Boolean, onToggleTheme: () -> Unit, onSectionClick: (String) -> Unit) {
    val sections = listOf(
        HomeSection("mushaf", "المصحف الشريف", "قراءة وتصفح السور", Icons.Rounded.MenuBook),
        HomeSection("listen", "الاستماع للقرآن", "تلاوات خاشعة", Icons.Rounded.Headphones),
        HomeSection("tasmee", "التسميع الذكي", "اختبر حفظك صوتياً", Icons.Rounded.Mic),
        HomeSection("hifz", "الحفظ والمراجعة", "خطط وجداول الحفظ", Icons.Rounded.EventRepeat),
        HomeSection("tafseer", "التفسير وعلوم القرآن", "معاني الآيات وأسباب النزول", Icons.Rounded.AutoStories),
        HomeSection("adhkar", "الأذكار والأدعية", "حصن المسلم اليومي", Icons.Rounded.Favorite),
        HomeSection("search", "البحث القرآني", "ابحث في الآيات والكلمات", Icons.Rounded.Search),
        HomeSection("favorites", "المفضلة", "الآيات والسور المحفوظة", Icons.Rounded.Bookmark),
        HomeSection("stats", "الإحصائيات", "متابعة الورد والإنجاز", Icons.Rounded.BarChart),
        HomeSection("settings", "الإعدادات", "تخصيص الخط والمظهر", Icons.Rounded.Settings)
    )

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(RoyalEmerald, Color(0xFF083D2C))), RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .padding(20.dp)
        ) {
            IslamicStarDecoration(modifier = Modifier.size(130.dp).align(Alignment.CenterEnd), color = RoyalGold.copy(alpha = 0.25f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(text = "نَبْعُ القُرآن", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(text = "رفيقك في التلاوة والحفظ والمراجعة", color = RoyalGold, fontSize = 13.sp)
                }
                IconButton(onClick = onToggleTheme) {
                    Icon(if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, "تبديل المظهر", tint = RoyalGold)
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(sections) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSectionClick(item.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.45f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = RoundedCornerShape(12.dp), color = RoyalEmerald.copy(alpha = 0.12f), modifier = Modifier.size(42.dp)) {
                            Icon(item.icon, item.title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(9.dp))
                        }
                        Text(text = item.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = item.subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    }
                }
            }
        }
    }
}
