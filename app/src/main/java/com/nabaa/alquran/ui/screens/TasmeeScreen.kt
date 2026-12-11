package com.nabaa.alquran.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.core.content.ContextCompat
import com.nabaa.alquran.data.Ayah
import com.nabaa.alquran.data.QuranRepository
import com.nabaa.alquran.ui.theme.MutedSilver
import com.nabaa.alquran.ui.theme.NightBlueBackground
import com.nabaa.alquran.ui.theme.NightBlueHeader
import com.nabaa.alquran.ui.theme.NightBlueSurface
import com.nabaa.alquran.ui.theme.PearlWhite
import com.nabaa.alquran.ui.theme.RoyalGold
import com.nabaa.alquran.ui.theme.SoftGold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.RecognitionListener
import org.vosk.android.SpeechService
import org.vosk.android.StorageService
import java.io.File
import java.net.URL
import java.util.zip.ZipInputStream

private suspend fun downloadAndExtractVoskModel(context: Context, onProgress: (Int) -> Unit): File = withContext(Dispatchers.IO) {
    val targetDir = File(context.filesDir, "vosk-model-ar")
    if (targetDir.exists() && File(targetDir, "am/final.mdl").exists()) {
        return@withContext targetDir
    }
    targetDir.deleteRecursively()
    targetDir.mkdirs()

    val modelUrl = URL("https://alphacephei.com"+ "/vosk/models/vosk-model-ar-mgb2-0.4.zip")
    val conn = modelUrl.openConnection()
    val totalBytes = conn.contentLength.coerceAtLeast(1)
    var downloadedBytes = 0L

    conn.getInputStream().use { input ->
        ZipInputStream(input).use { zis ->
            var entry = zis.nextEntry
            val buffer = ByteArray(8192)
            while (entry != null) {
                val entryName = entry.name.substringAfter("/", "")
                if (entryName.isNotEmpty()) {
                    val outFile = File(targetDir, entryName)
                    if (entry.isDirectory) {
                        outFile.mkdirs()
                    } else {
                        outFile.parentFile?.mkdirs()
                        outFile.outputStream().use { out ->
                            var len: Int
                            while (zis.read(buffer).also { len = it } > 0) {
                                out.write(buffer, 0, len)
                                downloadedBytes += len 
                                val pct = ((downloadedBytes * 100) / totalBytes).toInt().coerceIn(1, 99)
                                withContext(Dispatchers.Main) { onProgress(pct) }
                            }
                        }
                }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
    }
    targetDir
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasmeeScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val surahs = remember { QuranRepository.getSurahs(context) }
    var selectedSurahIndex by remember { mutableStateOf(0) }
    var expandedSurahMenu by remember { mutableStateOf(false) }

    val currentSurah = surahs.getOrNull(selectedSurahIndex)
    val ayahs = currentSurah?.ayahs.orEmpty()

    var currentAyahIdx by remember { mutableStateOf(0) }
    var revealedWordsCount by remember { mutableStateOf(0) }
    var hintLettersCount by remember { mutableStateOf(0) }
    var statusMessage by remember { mutableStateOf("جاري تجهيز محرك التسميع بدون إنترنت...") }
    var isModelReady by remember { mutableStateOf(false) }
    var needModelDownload by remember { mutableStateOf(false) }
    var isDownloadingModel by remember { mutableStateOf(false) }
    var downloadPct by remember { mutableStateOf(0) }
    var isListening by remember { mutableStateOf(false) }
    var spokenPreview by remember { mutableStateOf("") }
    var isPlayingAudio by remember { mutableStateOf(false) }

    var voskModel by remember { mutableStateOf<Model?>(null) }
    var speechService by remember { mutableStateOf<SpeechService?>(null) }
    val mediaPlayer = remember { MediaPlayer() }
    val scrollState = rememberScrollState()

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasMicPermission = granted
    }

    LaunchedEffect(Unit) {
        val localDir = File(context.filesDir, "vosk-model-ar")
        if (localDir.exists() && File(localDir, "am/final.mdl").exists()) {
            try {
                voskModel = withContext(Dispatchers.IO) { Model(localDir.absolutePath) }
                isModelReady = true
                statusMessage = "جاهز للتسميع بدون إنترنت — اضغط على الميكروفون وابدأ التلاوة"
                return@LaunchedEffect
            } catch (_: Exception) {}
        }

        StorageService.unpack(
            context,
            "model-ar",
            "model-ar",
            { model ->
                voskModel = model
                isModelReady = true
                statusMessage = "جاهز للتسميع بدون إنترنت — اضغط على الميكروفون وابدأ التلاوة"
            },
            {
                needModelDownload = true
                statusMessage = "اضغط على زر تحميل نموذج التسميع الذكي بالأسفل (مرة واحدة فقط)"
            }
        )
    }

    fun startDownloadModel() {
        if (isDownloadingModel) return
        isDownloadingModel = true
        needModelDownload = false
        statusMessage = "جاري تحميل نموذج التسميع الصوتي... 0%"
        scope.launch {
            try {
                val dir = downloadAndExtractVoskModel(context) { pct ->
                    downloadPct = pct
                    statusMessage = "جاري تحميل نموذج التسميع الصوتي... $pct%"
                }
                voskModel = withContext(Dispatchers.IO) { Model(dir.absolutePath) }
                isModelReady = true
                isDownloadingModel = false
                statusMessage = "تم التجهيز بنجاح! اضغط على الميكروفون وابدأ التلاوة بدون نت"
            } catch (e: Exception) {
                isDownloadingModel = false
                needModelDownload = true
                statusMessage = "فشل التحميل، تأكد من الإنترنت وحاول مجدداً: ${e.message}"
            }
        }
    }
        fun normalizeArabic(s: String): String {
        return s.replace(Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]"), "")
            .replace("أ", "ا").replace("إ", "ا").replace("آ", "ا").replace("ٱ", "ا")
            .replace("ة", "ه").replace("ى", "ي").replace("ؤ", "و").replace("ئ", "ي")
            .trim()
    }

    fun processSpokenWords(spokenText: String) {
        if (spokenText.isBlank() || ayahs.isEmpty() || currentAyahIdx >= ayahs.size) return
        val spokenWords = spokenText.split(" ").filter { it.isNotBlank() }

        for (rawSpoken in spokenWords) {
            if (currentAyahIdx >= ayahs.size) break
            val activeAyah = ayahs[currentAyahIdx]
            val targetWords = activeAyah.text.split(" ").filter { it.isNotBlank() }
            if (revealedWordsCount >= targetWords.size) continue

            val expectedClean = normalizeArabic(targetWords[revealedWordsCount])
            val spokenClean = normalizeArabic(rawSpoken)

            if (spokenClean.isEmpty()) continue

            val isMatch = spokenClean == expectedClean ||
                (spokenClean.length >= 2 && expectedClean.contains(spokenClean)) ||
                (expectedClean.length >= 2 && spokenClean.contains(expectedClean))

            if (isMatch) {
                revealedWordsCount++
                hintLettersCount = 0
                if (revealedWordsCount >= targetWords.size) {
                    if (currentAyahIdx + 1 < ayahs.size) {
                        currentAyahIdx++
                        revealedWordsCount = 0
                        hintLettersCount = 0
                    }
                }
            }
        }
    }

    fun toggleOfflineListening() {
        if (!hasMicPermission) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        val model = voskModel ?: return

        if (isListening) {
            speechService?.stop()
            speechService?.shutdown()
            speechService = null
            isListening = false
        } else {
            try {
                val recognizer = Recognizer(model, 16000.0f)
                val service = SpeechService(recognizer, 16000.0f)
                speechService = service
                isListening = true
                service.startListening(object : RecognitionListener {
                    override fun onPartialResult(hypothesis: String?) {
                        if (hypothesis.isNullOrBlank()) return
                        val partial = JSONObject(hypothesis).optString("partial", "")
                        if (partial.isNotBlank()) {
                            spokenPreview = partial
                            processSpokenWords(partial)
                        }
                    }

                    override fun onResult(hypothesis: String?) {
                        if (hypothesis.isNullOrBlank()) return
                        val text = JSONObject(hypothesis).optString("text", "")
                        if (text.isNotBlank()) {
                            spokenPreview = text
                            processSpokenWords(text)
                        }
                    }

                    override fun onFinalResult(hypothesis: String?) {
                        onResult(hypothesis)
                    }

                    override fun onError(exception: Exception?) {
                        isListening = false
                    }

                    override fun onTimeout() {
                        isListening = false
                    }
                })
            } catch (_: Exception) {
                isListening = false
            }
        }
    }

    fun playCurrentAyah(ayah: Ayah) {
        try {
            mediaPlayer.reset()
            mediaPlayer.setDataSource(QuranRepository.getAyahAudioUrl("ar.alafasy", ayah.number))
            mediaPlayer.prepareAsync()
            mediaPlayer.setOnPreparedListener {
                it.start()
                isPlayingAudio = true
            }
            mediaPlayer.setOnCompletionListener { isPlayingAudio = false }
        } catch (_: Exception) {
            isPlayingAudio = false
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                speechService?.stop()
                speechService?.shutdown()
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.release()
            } catch (_: Exception) {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NightBlueBackground)
    ) {
        Surface(color = NightBlueHeader, modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowForward, "رجوع", tint = RoyalGold)
                    }
                    Column {
                        Text(
                            "التسميع الذكي (بدون نت)",
                            color = PearlWhite,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "نظام إظهار الكلمات أثناء التلاوة",
                            color = SoftGold,
                            fontSize = 11.sp
                        )
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = expandedSurahMenu,
                    onExpandedChange = { expandedSurahMenu = !expandedSurahMenu }
                ) {
                    OutlinedButton(
                        onClick = { expandedSurahMenu = true },
                        border = BorderStroke(1.dp, RoyalGold),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.menuAnchor()
                    ) {
                        Text(currentSurah?.name ?: "اختر السورة", color = SoftGold, fontSize = 13.sp)
                    }
                    ExposedDropdownMenu(
                        expanded = expandedSurahMenu,
                        onDismissRequest = { expandedSurahMenu = false },
                        modifier = Modifier.background(NightBlueSurface)
                    ) {
                        surahs.forEachIndexed { index, surah ->
                            DropdownMenuItem(
                                text = { Text("${surah.number}. ${surah.name}", color = PearlWhite) },
                                onClick = {
                                    selectedSurahIndex = index
                                    currentAyahIdx = 0
                                    revealedWordsCount = 0
                                    hintLettersCount = 0
                                    spokenPreview = ""
                                    expandedSurahMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(14.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = NightBlueSurface),
            border = BorderStroke(1.5.dp, RoyalGold.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(scrollState)
            ) {
                Text(
                    text = statusMessage,
                    fontSize = 12.sp,
                    color = SoftGold,
                    fontWeight = FontWeight.SemiBold
                )
                if (needModelDownload) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { startDownloadModel() },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = Color.Black)
                    ) {
                        Icon(Icons.Rounded.Download, null)
                        Spacer(Modifier.width(6.dp))
                        Text("تحميل نموذج التسميع الذكي (مرة واحدة)", fontWeight = FontWeight.Bold)
                    }
                }
                if (isDownloadingModel) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { downloadPct / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = RoyalGold
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                val pageText = buildAnnotatedString {
                    ayahs.forEachIndexed { aIdx, ayah ->
                        val words = ayah.text.split(" ").filter { it.isNotBlank() }
                        when {
                            aIdx < currentAyahIdx -> {
                                withStyle(
                                    SpanStyle(
                                        color = PearlWhite,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                ) {
                                    append(ayah.text)
                                }
                            }
                            aIdx == currentAyahIdx -> {
                                words.forEachIndexed { wIdx, word ->
                                    when {
                                        wIdx < revealedWordsCount -> {
                                            withStyle(
                                                SpanStyle(
                                                    color = SoftGold,
                                                    fontSize = 23.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            ) {
                                                append("$word ")
                                            }
                                        }
                                        wIdx == revealedWordsCount && hintLettersCount > 0 -> {
                                            val shownPart = word.take(hintLettersCount)
                                            withStyle(
                                                SpanStyle(
                                                    color = RoyalGold,
                                                    fontSize = 22.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            ) {
                                                append("$shownPart••• ")
                                            }
                                        }
                                        else -> {
                                            val mask = "ـ".repeat(word.length.coerceIn(3, 7))
                                            withStyle(
                                                SpanStyle(
                                                    color = MutedSilver.copy(alpha = 0.25f),
                                                    fontSize = 20.sp
                                                )
                                            ) {
                                                append("$mask ")
                                            }
                                        }
                                    }
                                }
                            }
                            else -> {
                                withStyle(
                                    SpanStyle(
                                        color = MutedSilver.copy(alpha = 0.16f),
                                        fontSize = 19.sp
                                    )
                                ) {
                                    append("••••• ••••• ••••• ")
                                }
                            }
                        }
                        withStyle(
                            SpanStyle(
                                color = RoyalGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        ) {
                            append(" ﴿${ayah.numberInSurah}﴾ ")
                        }
                    }
                }

                Text(
                    text = pageText,
                    textAlign = TextAlign.Justify,
                    lineHeight = 40.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (spokenPreview.isNotBlank()) {
            Text(
                text = "تلاوتك: $spokenPreview",
                fontSize = 13.sp,
                color = SoftGold,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val activeAyah = ayahs.getOrNull(currentAyahIdx)
            val activeWords = activeAyah?.text?.split(" ")?.filter { it.isNotBlank() }.orEmpty()

            OutlinedButton(
                onClick = {
                    if (revealedWordsCount < activeWords.size) {
                        hintLettersCount = (hintLettersCount + 2).coerceAtMost(activeWords[revealedWordsCount].length)
                    }
                },
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("تلميح حرف", color = PearlWhite, fontSize = 12.sp)
            }

            OutlinedButton(
                onClick = {
                    if (revealedWordsCount < activeWords.size) {
                        revealedWordsCount++
                        hintLettersCount = 0
                        if (revealedWordsCount >= activeWords.size && currentAyahIdx + 1 < ayahs.size) {
                            currentAyahIdx++
                            revealedWordsCount = 0
                        }
                    }
                },
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("تلميح كلمة", color = PearlWhite, fontSize = 12.sp)
            }

            OutlinedButton(
                onClick = {
                    if (currentAyahIdx < ayahs.size) {
                        currentAyahIdx++
                        revealedWordsCount = 0
                        hintLettersCount = 0
                    }
                },
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("تخطي آية", color = PearlWhite, fontSize = 12.sp)
            }

            IconButton(onClick = {
                activeAyah?.let {
                    if (isPlayingAudio) {
                        mediaPlayer.pause()
                        isPlayingAudio = false
                    } else {
                        playCurrentAyah(it)
                    }
                }
            }) {
                Icon(
                    if (isPlayingAudio) Icons.Rounded.Pause else Icons.Rounded.VolumeUp,
                    "استماع",
                    tint = RoyalGold
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            FloatingActionButton(
                onClick = { if (isModelReady) toggleOfflineListening() },
                containerColor = if (isListening) Color(0xFFB71C1C) else RoyalGold,
                shape = CircleShape,
                modifier = Modifier.size(66.dp)
            ) {
                Icon(
                    if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    "تسميع",
                    tint = if (isListening) Color.White else Color.Black,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}
