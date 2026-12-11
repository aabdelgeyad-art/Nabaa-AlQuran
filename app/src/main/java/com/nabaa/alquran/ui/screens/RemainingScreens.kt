package com.nabaa.alquran.ui.screens

import android.content.Context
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL

private fun getLocalAyahFile(context: Context, reciterId: String, ayahNumber: Int): File {
    val dir = File(context.filesDir, "reciters/$reciterId")
    if (!dir.exists()) dir.mkdirs()
    return File(dir, "$ayahNumber.mp3")
}

private fun isReciterDownloaded(context: Context, reciterId: String, totalAyahs: Int): Boolean {
    val dir = File(context.filesDir, "reciters/$reciterId")
    return dir.exists() && (dir.listFiles()?.size ?: 0) >= totalAyahs && totalAyahs > 0
}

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
    val scope = rememberCoroutineScope()
    val surahs = remember { QuranRepository.getSurahs(context) }
    val allAyahNumbers = remember(surahs) { surahs.flatMap { s -> s.ayahs.map { it.number } } }
    val reciters = remember { QuranRepository.getReciters() }

    var selectedReciter by remember { mutableStateOf(reciters.first()) }
    var selectedSurah by remember { mutableStateOf(surahs.firstOrNull()) }
    var playingAyahIdx by remember { mutableStateOf(-1) }
    var isBuffering by remember { mutableStateOf(false) }

    val downloadProgressMap = remember { mutableStateMapOf<String, Float>() }
    val downloadedReciters = remember {
        mutableStateMapOf<String, Boolean>().apply {
            reciters.forEach { put(it.id, isReciterDownloaded(context, it.id, allAyahNumbers.size)) }
        }
    }

    val mediaPlayer = remember { MediaPlayer() }

    fun playFromIndex(index: Int) {
        val ayahs = selectedSurah?.ayahs.orEmpty()
        if (index !in ayahs.indices) {
            playingAyahIdx = -1
            isBuffering = false
            return
        }
        playingAyahIdx = index
        val ayahNum = ayahs[index].number
        val localFile = getLocalAyahFile(context, selectedReciter.id, ayahNum)

        try {
            mediaPlayer.reset()
            if (localFile.exists() && localFile.length() > 0L) {
                isBuffering = false
                mediaPlayer.setDataSource(localFile.absolutePath)
                mediaPlayer.prepare()
                mediaPlayer.start()
            } else {
                isBuffering = true
                mediaPlayer.setDataSource(QuranRepository.getAyahAudioUrl(selectedReciter.id, ayahNum))
                mediaPlayer.prepareAsync()
                mediaPlayer.setOnPreparedListener {
                    isBuffering = false
                    it.start()
                }
            }
            mediaPlayer.setOnCompletionListener { playFromIndex(index + 1) }
        } catch (_: Exception) {
            playingAyahIdx = -1
            isBuffering = false
        }
    }

    fun startDownloadReciter(reciterId: String) {
        if (downloadProgressMap.containsKey(reciterId) || allAyahNumbers.isEmpty()) return
        downloadProgressMap[reciterId] = 0.01f
        scope.launch(Dispatchers.IO) {
            try {
                val total = allAyahNumbers.size
                allAyahNumbers.forEachIndexed { idx, ayahNum ->
                    val targetFile = getLocalAyahFile(context, reciterId, ayahNum)
                    if (!targetFile.exists() || targetFile.length() == 0L) {
                        val url = URL(QuranRepository.getAyahAudioUrl(reciterId, ayahNum))
                        url.openStream().use { input ->
                            targetFile.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        }
                    }
                    if (idx % 10 == 0 || idx == total - 1) {
                        val progress = (idx + 1).toFloat() / total.toFloat()
                        withContext(Dispatchers.Main) {
                            downloadProgressMap[reciterId] = progress
                        }
                    }
                }
                withContext(Dispatchers.Main) {
                    downloadProgressMap.remove(reciterId)
                    downloadedReciters[reciterId] = true
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    downloadProgressMap.remove(reciterId)
                }
            }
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
                val isSelected = selectedReciter.id == reciter.id
                val progress = downloadProgressMap[reciter.id]
                val isDone = downloadedReciters[reciter.id] == true

                FilterChip(
                    selected = isSelected,
                    onClick = { selectedReciter = reciter },
                    label = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(reciter.name)
                            when {
                                progress != null -> {
                                    CircularProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = RoyalGold
                                    )
                                }
                                isDone -> {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = "محمل بدون نت",
                                        tint = Color(0xFF22C55E),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                else -> {
                                    Icon(
                                        Icons.Rounded.Download,
                                        contentDescription = "تحميل القارئ",
                                        tint = RoyalGold,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable { startDownloadReciter(reciter.id) }
                                    )
                                }
                            }
                        }
                    }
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
                        val statusText = when {
                            downloadedReciters[selectedReciter.id] == true -> "${selectedReciter.name} • متاح بدون نت ✓"
                            downloadProgressMap.containsKey(selectedReciter.id) -> "${selectedReciter.name} • جاري التحميل (${((downloadProgressMap[selectedReciter.id] ?: 0f) * 100).toInt()}%)"
                            else -> selectedReciter.name
                        }
                        Text(statusText, color = RoyalGold, fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isBuffering) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp).padding(end = 6.dp),
                                strokeWidth = 2.dp,
                                color = RoyalGold
                            )
                        }
                        IconButton(onClick = {
                            if (playingAyahIdx != -1) {
                                try { mediaPlayer.stop() } catch (_: Exception) {}
                                playingAyahIdx = -1
                                isBuffering = false
                            } else {
                                playFromIndex(0)
                            }
                        }) {
                            Icon(
                                if (playingAyahIdx != -1) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                null,
                                tint = RoyalGold,
                                modifier = Modifier.size(32.dp)
                            )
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
                }
            }
        }
    }
}

@Composable
fun SearchScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val allAyahs = remember { QuranRepository.getSurahs(context).flatMap { it.ayahs } }
    var query by remember { mutableStateOf("") }
    val results = remember(query) {
        if (query.trim().length < 2) emptyList()
        else allAyahs.filter { it.textSimple.contains(query.trim()) || it.text.contains(query.trim()) }.take(60)
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopSectionBar("البحث القرآني الفوري", onBack)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("اكتب كلمة أو جزءًا من آية...") },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = RoyalEmerald) },
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            shape = RoundedCornerShape(14.dp)
        )
        LazyColumn(contentPadding = PaddingValues(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(results) { ayah ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${ayah.surahName} • آية ${ayah.numberInSurah} • وجه ${ayah.page}", color = RoyalEmerald, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(ayah.text, fontSize = 17.sp, lineHeight = 28.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun HifzPlanScreen(onBack: () -> Unit) {
    val plans = listOf(
        Triple("خطة حفظ جزء عمّ وتبارك", "نصف وجه يوميًا • المدة: شهران", 0.65f),
        Triple("خطة حفظ القرآن في سنتين", "وجه واحد يوميًا مع مراجعة 5 أوجه", 0.30f),
        Triple("خطة المراجعة المكثفة", "مراجعة جزء كامل يوميًا", 0.80f)
    )
    var dailyDone by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopSectionBar("الحفظ والمراجعة الذكية", onBack)
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = RoyalEmerald), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ورد اليوم: حفظ وجه + مراجعة 3 أوجه", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { dailyDone = !dailyDone },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = Color.Black)
                    ) {
                        Text(if (dailyDone) "تم إنجاز ورد اليوم ✓" else "تأكيد إنجاز ورد اليوم")
                    }
                }
            }

            plans.forEach { (title, desc, prog) ->
                Card(modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.4f))) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(desc, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(progress = { prog }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}  

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    favoriteAyahs: Set<Int>,
    onToggleFavorite: (Int) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الآيات المفضلة", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { padding ->
        if (favoriteAyahs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "لا توجد آيات مفضلة حاليًا",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(favoriteAyahs.toList()) { ayahNum ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("آية محفوظة رقم: $ayahNum", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            IconButton(onClick = { onToggleFavorite(ayahNum) }) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = RoyalGold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsAndSettingsScreen(
    isStats: Boolean,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    favoriteCount: Int,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isStats) "إحصائيات القراءة والحفظ" else "الإعدادات",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isStats) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("ملخص الإنجاز", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("عدد الآيات في المفضلة: $favoriteCount", fontSize = 15.sp)
                        Text("الوضع الحالي: ${if (isDarkTheme) "الوضع الليلي" else "الوضع النهاري"}", fontSize = 15.sp)
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("الوضع الليلي (Dark Mode)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Switch(checked = isDarkTheme, onCheckedChange = { onToggleTheme() })
                    }
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("عن التطبيق", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("نبأ القرآن - الإصدار 1.0.1", fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

            
