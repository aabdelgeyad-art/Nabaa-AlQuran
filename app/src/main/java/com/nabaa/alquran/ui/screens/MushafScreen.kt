package com.nabaa.alquran.ui.screens

import android.media.MediaPlayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import com.nabaa.alquran.ui.theme.RoyalEmerald
import com.nabaa.alquran.ui.theme.RoyalGold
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
        MushafPagesView(
            initialPage = selectedPage!!,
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
        if (query.isBlank()) surahs else surahs.filter { it.name.contains(query) || it.number.toString() == query.trim() }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Surface(color = RoyalEmerald, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowForward, "رجوع", tint = RoyalGold)
                    }
                    Text("فهرس السور (المصحف الشريف)", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث باسم السورة أو رقمها...", color = Color.White.copy(alpha = 0.7f)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = RoyalGold) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = RoyalGold.copy(alpha = 0.5f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }

        if (surahs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("جاري تحميل المصحف الشريف...", fontSize = 16.sp)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered) { surah ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onSelectPage(surah.startPage) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = RoyalEmerald,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("${surah.number}", color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(surah.name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    Text("${surah.revelationType} • ${surah.ayahs.size} آية", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = RoyalGold.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    "وجه ${surah.startPage}",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    color = RoyalEmerald,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MushafPagesView(
    initialPage: Int,
    pagesMap: Map<Int, List<Ayah>>,
    favoriteAyahs: Set<Int>,
    onToggleFavorite: (Int) -> Unit,
    onBackToIndex: () -> Unit
) {
    val pagerState = rememberPagerState(initialPage = (initialPage - 1).coerceIn(0, 603)) { 604 }
    val scope = rememberCoroutineScope()
    var selectedAyah by remember { mutableStateOf<Ayah?>(null) }
    var showTafseerDialog by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var fontSizeSp by remember { mutableStateOf(22) }
    val reciters = remember { QuranRepository.getReciters() }
    var selectedReciter by remember { mutableStateOf(reciters.first()) }
    val mediaPlayer = remember { MediaPlayer() }

    DisposableEffect(Unit) {
        onDispose {
            try {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.release()
            } catch (_: Exception) {}
        }
    }

    fun playAyah(ayah: Ayah) {
        try {
            mediaPlayer.reset()
            mediaPlayer.setDataSource(QuranRepository.getAyahAudioUrl(selectedReciter.id, ayah.number))
            mediaPlayer.prepareAsync()
            mediaPlayer.setOnPreparedListener {
                it.start()
                isPlaying = true
            }
            mediaPlayer.setOnCompletionListener {
                isPlaying = false
            }
        } catch (_: Exception) {
            isPlaying = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val currentPageNum = pagerState.currentPage + 1
        val currentAyahs = pagesMap[currentPageNum].orEmpty()
        val headerSurah = currentAyahs.firstOrNull()?.surahName ?: ""
        val headerJuz = currentAyahs.firstOrNull()?.juz ?: 1

        Surface(color = RoyalEmerald, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackToIndex) {
                        Icon(Icons.Rounded.ArrowForward, "الفهرس", tint = RoyalGold)
                    }
                    Column {
                        Text(headerSurah, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("الجزء $headerJuz • الوجه $currentPageNum من 604", color = RoyalGold, fontSize = 12.sp)
                    }
                }
                Row {
                  
