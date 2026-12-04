package com.nabaa.alquran.ui.screens

import android.media.MediaPlayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabaa.alquran.data.Ayah
import com.nabaa.alquran.data.QuranRepository
import com.nabaa.alquran.ui.theme.RoyalEmerald
import com.nabaa.alquran.ui.theme.RoyalGold

@Composable
private fun TopSectionBar(title: String, onBack: () -> Unit) {
    Surface(color = RoyalEmerald, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowForward, "رجوع", tint = RoyalGold) }
            Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ListenScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val surahs = remember { QuranRepository.getSurahs(context) }
    val reciters = remember { QuranRepository.getReciters() }
    var selectedReciter by remember { mutableStateOf(reciters.first()) }
    var selectedSurah by remember { mutableStateOf(surahs.firstOrNull()) }
    var playingAyahIdx by remember { mutableStateOf(-1) }
    val mediaPlayer = remember { MediaPlayer() }

    fun playFromIndex(index: Int) {
        val ayahs = selectedSurah?.ayahs.orEmpty()
        if (index !in ayahs.indices) {
            playingAyahIdx = -1
            return
        }
        playingAyahIdx = index
        try {
            mediaPlayer.reset()
            mediaPlayer.setDataSource(QuranRepository.getAyahAudioUrl(selectedReciter.id, ayahs[index].number))
            mediaPlayer.prepareAsync()
            mediaPlayer.setOnPreparedListener { it.start() }
            mediaPlayer.setOnCompletionListener { playFromIndex(index + 1) }
        } catch (_: Exception) {
            playingAyahIdx = -1
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try { if (mediaPlayer.isPlaying) mediaPlayer.stop(); mediaPlayer.release() } catch (_: Exception) {}
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopSectionBar("الاستماع للقرآن الكريم", onBack)
        LazyRow(contentPadding = PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(reciters) { reciter ->
                FilterChip(
                    selected = selectedReciter.id == reciter.id,
                    onClick = { selectedReciter = reciter },
                    label = { Text(reciter.name) }
                )
            }
        }
        if (selectedSurah != null) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalEmerald)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(selectedSurah!!.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(selectedReciter.name, color = RoyalGold, fontSize = 13.sp)
                    }
                    Row {
                        IconButton(onClick = {
                            if (playingAyahIdx != -1) {
                                try { mediaPlayer.stop() } catch (_: Exception) {}
                                playingAyahIdx = -1
                            } else {
                                playFromIndex(0)
                            }
                        }) {
                            Icon(if (playingAyahIdx != -1) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, null, tint = RoyalGold, modifier = Modifier.size(32.dp))
                        }
                    }
                }
            }
        }
        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(surahs) { surah ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        selectedSurah = surah
                        playFromIndex(0)
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedSurah?.number == surah.number) RoyalGold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${surah.number}. ${surah.name}", fontWeight = FontWeight.Bold)
                        Icon(Icons.Rounded.Headphones, null, tint = RoyalEmerald)
                    }
                }
            }
        }
    }
}

@Composable
fun AdhkarScreen(onBack: () -> Unit) {
    val adhkar = remember { QuranRepository.getAdhkar() }
    val categories = remember { adhkar.map { it.category }.distinct() }
    var selectedCat by remember { mutableStateOf(categories.first()) }
    val counts = remember { mutableStateMapOf<Int, Int>() }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopSectionBar("الأذكار والأدعية (حصن المسلم)", onBack)
        LazyRow(contentPadding = PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                FilterChip(selected = selectedCat == cat, onClick = { selectedCat = cat }, label = { Text(cat) })
            }
        }
        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(adhkar.filter { it.category == selectedCat }) { item ->
                val remaining = counts[item.id] ?: item.count
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        if (remaining > 0) counts[item.id] = remaining - 1
                    },
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.45f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(item.text, fontSize = 18.sp, lineHeight = 30.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(item.reference, fontSize = 12.sp, color = RoyalEmerald)
                            Surface(shape = CircleShape, color = if (remaining == 0) Color(0xFF2E7D32) else RoyalEmerald) {
                                Text(
                                    if (remaining == 0) "تم ✓" else "المتبقي: $remaining",
                                    color = RoyalGold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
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
fun TafseerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val surahs = remember { QuranRepository.getSurahs(context) }
    var selectedSurah by remember { mutableStateOf(surahs.firstOrNull()) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopSectionBar("التفسير الميسر وعلوم القرآن", onBack)
        LazyRow(contentPadding = PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(surahs) { surah ->
                FilterChip(
                    selected = selectedSurah?.number == surah.number,
                    onClick = { selectedSurah = surah },
                    label = { Text(surah.name) }
                )
            }
        }
        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(selectedSurah?.ayahs.orEmpty()) { ayah ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.4f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${ayah.text} ﴿${ayah.numberInSurah}﴾", fontWeight = FontWeight.Bold, color = RoyalEmerald, fontSize = 17.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(ayah.tafseer, fontSize = 14.sp, lineHeight = 23.sp)
                    }
                    
