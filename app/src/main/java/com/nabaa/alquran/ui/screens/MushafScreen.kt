package com.nabaa.alquran.ui.screens

import android.media.MediaPlayer
import androidx.compose.foundation.ExperimentalFoundationApi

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
@OptIn(ExperimentalFoundationApi::class)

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
                    IconButton(onClick = { if (fontSizeSp > 16) fontSizeSp -= 2 }) {
                        Text("أ-", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { if (fontSizeSp < 32) fontSizeSp += 2 }) {
                        Text("أ+", color = RoyalGold, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) { pageIndex ->
            val pageNum = pageIndex + 1
            val ayahs = pagesMap[pageNum].orEmpty()

            Card(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(2.dp, RoyalGold)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        val annotatedPage = buildAnnotatedString {
                            ayahs.forEach { ayah ->
                                if (ayah.numberInSurah == 1) {
                                    withStyle(SpanStyle(color = RoyalEmerald, fontWeight = FontWeight.Bold, fontSize = (fontSizeSp + 2).sp)) {
                                        append("\n﴿ ${ayah.surahName} ﴾\n")
                                    }
                                    if (ayah.surahNumber != 1 && ayah.surahNumber != 9) {
                                        withStyle(SpanStyle(color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = fontSizeSp.sp)) {
                                            append("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\n")
                                        }
                                    }
                                }
                                val isSelected = selectedAyah?.number == ayah.number
                                withStyle(
                                    SpanStyle(
                                        color = if (isSelected) RoyalEmerald else MaterialTheme.colorScheme.onSurface,
                                        background = if (isSelected) RoyalGold.copy(alpha = 0.28f) else Color.Transparent,
                                        fontSize = fontSizeSp.sp
                                    )
                                ) {
                                    append(ayah.text)
                                }
                                withStyle(SpanStyle(color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = (fontSizeSp - 2).sp)) {
                                    append(" ﴿${ayah.numberInSurah}﴾ ")
                                }
                            }
                        }

                        Text(
                            text = annotatedPage,
                            textAlign = TextAlign.Justify,
                            lineHeight = (fontSizeSp * 1.85).sp,
                            modifier = Modifier.fillMaxWidth().clickable {
                                if (ayahs.isNotEmpty()) {
                                    val idx = ayahs.indexOfFirst { it.number == selectedAyah?.number }
                                    selectedAyah = ayahs[(idx + 1) % ayahs.size]
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = {
                            if (pagerState.currentPage > 0) scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        }) { Text("الوجه السابق") }

                        Surface(shape = CircleShape, color = RoyalEmerald, modifier = Modifier.size(34.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("$pageNum", color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        TextButton(onClick = {
                            if (pagerState.currentPage < 603) scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        }) { Text("الوجه التالي") }
                    }
                }
            }
        }

        selectedAyah?.let { ayah ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, RoyalGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        "${ayah.surahName} - آية ${ayah.numberInSurah}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalEmerald
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = {
                            if (isPlaying) {
                                mediaPlayer.pause()
                                isPlaying = false
                            } else {
                                playAyah(ayah)
                            }
                        }) {
                            Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.VolumeUp, null, tint = RoyalEmerald)
                            Spacer(Modifier.width(4.dp))
                            Text(if (isPlaying) "إيقاف" else "استماع للآية")
                        }

                        TextButton(onClick = { showTafseerDialog = true }) {
                            Icon(Icons.Rounded.AutoStories, null, tint = RoyalEmerald)
                            Spacer(Modifier.width(4.dp))
                            Text("التفسير")
                        }

                        TextButton(onClick = { onToggleFavorite(ayah.number) }) {
                            val isFav = favoriteAyahs.contains(ayah.number)
                            Icon(if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, null, tint = RoyalGold)
                            Spacer(Modifier.width(4.dp))
                            Text(if (isFav) "محفوظة" else "حفظ")
                        }
                    }
                }
            }
        }
    }

    if (showTafseerDialog && selectedAyah != null) {
        AlertDialog(
            onDismissRequest = { showTafseerDialog = false },
            title = { Text("التفسير الميسر - ${selectedAyah!!.surahName} (${selectedAyah!!.numberInSurah})", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(selectedAyah!!.text, fontWeight = FontWeight.Bold, color = RoyalEmerald, fontSize = 17.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(selectedAyah!!.tafseer, fontSize = 15.sp, lineHeight = 24.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showTafseerDialog = false }) { Text("إغلاق") }
            }
        )
    }
}

                  
