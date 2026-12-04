package com.nabaa.alquran.ui.screens

import android.media.MediaPlayer
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabaa.alquran.data.Ayah
import com.nabaa.alquran.data.QuranRepository
import com.nabaa.alquran.data.Surah
import com.nabaa.alquran.ui.theme.NightBlueBackground
import com.nabaa.alquran.ui.theme.NightBlueHeader
import com.nabaa.alquran.ui.theme.NightBlueSurface
import com.nabaa.alquran.ui.theme.PearlWhite
import com.nabaa.alquran.ui.theme.RoyalGold
import com.nabaa.alquran.ui.theme.SoftGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MushafScreen(
    favoriteAyahs: Set<Int>,
    onToggleFavorite: (Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val surahs = remember { QuranRepository.getSurahs(context) }
    val pagesMap = remember { QuranRepository.getPagesMap(context) }
    var selectedPage by remember { mutableStateOf<Int?>(null) }

    if (selectedPage == null) {
        SurahIndexView(
            surahs = surahs,
            onSelectPage = { page -> selectedPage = page },
            onBack = onBack
        )
    } else {
        MushafContinuousPagesView(
            initialPage = selectedPage!!,
            surahs = surahs,
            pagesMap = pagesMap,
            favoriteAyahs = favoriteAyahs,
            onToggleFavorite = onToggleFavorite,
            onBackToIndex = { selectedPage = null }
        )
    }
}

@Composable
private fun SurahIndexView(
    surahs: List<Surah>,
    onSelectPage: (Int) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, surahs) {
        if (query.isBlank()) surahs
        else surahs.filter {
            it.name.contains(query.trim()) || it.number.toString() == query.trim()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NightBlueBackground)
    ) {
        // الشريط العلوي الفاخر
        Surface(color = NightBlueHeader, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Rounded.ArrowForward, "رجوع", tint = RoyalGold)
                        }
                        Text(
                            text = "فهرس السور",
                            color = PearlWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = RoyalGold.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "المصحف الشريف",
                            color = SoftGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            "ابحث باسم السورة أو رقمها...",
                            color = PearlWhite.copy(alpha = 0.55f),
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = RoyalGold) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = RoyalGold.copy(alpha = 0.35f),
                        focusedTextColor = PearlWhite,
                        unfocusedTextColor = PearlWhite,
                        cursorColor = RoyalGold
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }

        if (surahs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RoyalGold)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = filtered,
                    key = { it.number }
                ) { surah ->
                    // تصميم بطاقة السورة مطابق للصورة المطلوبة (اسم السورة + عدد الآيات + رقم السورة بدون عدد الأوجه)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectPage(surah.startPage) },
                        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 12.dp, bottomEnd = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = NightBlueSurface),
                        border = BorderStroke(1.2.dp, RoyalGold.copy(alpha = 0.45f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // الجزء العلوي: اسم السورة بخط عربي كبير وواضح في المنتصف
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                NightBlueHeader.copy(alpha = 0.75f),
                                                NightBlueSurface
                                            )
                                        )
                                    )
                                    .padding(vertical = 16.dp, horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = surah.name,
                                    color = PearlWhite,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }

                            HorizontalDivider(
                                thickness = 1.dp,
                                color = RoyalGold.copy(alpha = 0.35f)
                            )

                            // الجزء السفلي: مقسوم إلى نصفين (عدد الآيات على اليسار | رقم السورة على اليمين)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // النصف الأيسر: عدد الآيات
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "آياتها ${surah.ayahs.size}",
                                        color = SoftGold,
                                        fontSize = 15.sp,
                                        
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            VerticalDivider(
                                thickness = 1.dp,
                                color = RoyalGold.copy(alpha = 0.35f)
                            )

                            // النصف الأيسر: رقم السورة
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "رقم ${surah.number}",
                                    color = PearlWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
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
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MushafContinuousPagesView(
    initialPage: Int,
    surahs: List<Surah>,
    pagesMap: Map<Int, List<Ayah>>,
    favoriteAyahs: Set<Int>,
    onToggleFavorite: (Int) -> Unit,
    onBackToIndex: () -> Unit
) {
    val sortedPages = remember(pagesMap) { pagesMap.keys.sorted() }
    val initialIndex = remember(sortedPages, initialPage) {
        sortedPages.indexOf(initialPage).coerceAtLeast(0)
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NightBlueBackground)
    ) {
        Surface(color = NightBlueHeader, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackToIndex) {
                        Icon(Icons.Rounded.ArrowForward, "رجوع للفهرس", tint = RoyalGold)
                    }
                    Text(
                        text = "المصحف الشريف",
                        color = PearlWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(items = sortedPages, key = { it }) { pageNumber ->
                val pageAyahs = pagesMap[pageNumber].orEmpty()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = NightBlueSurface),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = buildAnnotatedString {
                                pageAyahs.forEach { ayah ->
                                    append(ayah.text)
                                    withStyle(SpanStyle(color = RoyalGold, fontWeight = FontWeight.Bold)) {
                                        append(" ﴿${ayah.numberInSurah}﴾ ")
                                    }
                                }
                            },
                            color = PearlWhite,
                            fontSize = 20.sp,
                            lineHeight = 36.sp,
                            textAlign = TextAlign.Justify,
                            modifier = Modifier.combinedClickable(
                                onClick = {},
                                onLongClick = {
                                    val fullText = pageAyahs.joinToString(" ") { "${it.text} (${it.numberInSurah})" }
                                    clipboardManager.setText(AnnotatedString(fullText))
                                    Toast.makeText(context, "تم نسخ نص الصفحة", Toast.LENGTH_SHORT).show()
                                }
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = RoyalGold.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "صفحة $pageNumber",
                            color = SoftGold,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

