package com.nabaa.alquran.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabaa.alquran.R
import com.nabaa.alquran.ui.theme.MutedSilver
import com.nabaa.alquran.ui.theme.NightBlueBackground
import com.nabaa.alquran.ui.theme.NightBlueHeader
import com.nabaa.alquran.ui.theme.NightBlueSurface
import com.nabaa.alquran.ui.theme.PearlWhite
import com.nabaa.alquran.ui.theme.RoyalGold
import com.nabaa.alquran.ui.theme.SoftGold

data class HomeSection(val id: String, val title: String, val subtitle: String, val icon: ImageVector)

@Composable
fun HomeScreen(isDarkTheme: Boolean, onToggleTheme: () -> Unit, onSectionClick: (String) -> Unit) {
    val sections = remember {
        listOf(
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
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightBlueBackground)
    ) {
        // صورة أيقونة التطبيق نفسها كخلفية كاملة للواجهة بشفافية هادئة وأنيقة
        Image(
            painter = painterResource(id = R.drawable.nabaa_logo
                                     ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.14f,
            modifier = Modifier.fillMaxSize()
        )

        // طبقة تظليل ليلية خفيفة لضمان وضوح النصوص الذهبية والبيضاء فوق الصورة
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            NightBlueHeader.copy(alpha = 0.70f),
                            NightBlueBackground.copy(alpha = 0.82f)
                        )
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // الشريط العلوي بالأزرق الليلي واللمسات الذهبية بدون رسمة إضافية بداخله
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        NightBlueHeader.copy(alpha = 0.90f),
                        RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "نَبْعُ القُرآن",
                        color = PearlWhite,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "رفيقك في التلاوة والحفظ والمراجعة",
                        color = SoftGold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items = sections, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSectionClick(item.id) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = NightBlueSurface.copy(alpha = 0.88f)
                        ),
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.45f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = RoyalGold.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.35f)),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = RoyalGold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Text(
                                text = item.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = PearlWhite
                            )
                            Text(
                                text = item.subtitle,
                                fontSize = 12.sp,
                                color = MutedSilver
                            )
                        }
                    }
                }
            }
        }
    }
}
