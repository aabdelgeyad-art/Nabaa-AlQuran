package com.nabaa.alquran.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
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
import com.nabaa.alquran.ui.theme.RoyalEmerald
import com.nabaa.alquran.ui.theme.RoyalGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasmeeScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val surahs = remember { QuranRepository.getSurahs(context) }
    var selectedSurahIndex by remember { mutableStateOf(0) }
    var expandedSurahMenu by remember { mutableStateOf(false) }

    val currentSurah = surahs.getOrNull(selectedSurahIndex)
    val ayahs = currentSurah?.ayahs.orEmpty()

    var currentAyahIdx by remember { mutableStateOf(0) }
    var revealedWordsCount by remember { mutableStateOf(0) }
    var hintLettersCount by remember { mutableStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isListening by remember { mutableStateOf(false) }
    var spokenPreview by remember { mutableStateOf("") }
    var isPlayingAudio by remember { mutableStateOf(false) }

    val mediaPlayer = remember { MediaPlayer() }
    var hasMicPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasMicPermission = granted
    }

    fun normalizeNoHarakat(s: String): String {
        return s.replace(Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]"), "")
            .replace("أ", "ا").replace("إ", "ا").replace("آ", "ا")
            .replace("ة", "ه").replace("ى", "ي").trim()
    }

    fun extractCoreHarakat(s: String): String {
        return s.filter { it in listOf('\u064E', '\u064F', '\u0650', '\u064B', '\u064C', '\u064D') }
    }

    fun checkSpokenText(spoken: String) {
        if (ayahs.isEmpty() || currentAyahIdx >= ayahs.size) return
        val activeAyah = ayahs[currentAyahIdx]
        val targetWords = activeAyah.text.split(" ").filter { it.isNotBlank() }
        val spokenWords = spoken.split(" ").filter { it.isNotBlank() }

        for (sw in spokenWords) {
            if (revealedWordsCount >= targetWords.size) break
            val expectedWord = targetWords[revealedWordsCount]
            val cleanExpected = normalizeNoHarakat(expectedWord)
            val cleanSpoken = normalizeNoHarakat(sw)

            if (cleanSpoken == cleanExpected || cleanExpected.contains(cleanSpoken) && cleanSpoken.length >= 2) {
                val expectedHarakat = extractCoreHarakat(expectedWord)
                val spokenHarakat = extractCoreHarakat(sw)
                if (spokenHarakat.isNotEmpty() && expectedHarakat.isNotEmpty() && spokenHarakat != expectedHarakat) {
                    errorMessage = "تنبيه التشكيل: الكلمة الصحيحة هي «$expectedWord» (انتبه للفتحة والضمة والكسرة)"
                    return
                }
                errorMessage = null
                revealedWordsCount++
                hintLettersCount = 0
                if (revealedWordsCount >= targetWords.size) {
                    if (currentAyahIdx + 1 < ayahs.size) {
                        currentAyahIdx++
                        revealedWordsCount = 0
                        hintLettersCount = 0
                    }
                }
            } else {
                // البحث التلقائي عن موضع القارئ إذا بدأ من آية أخرى في السورة
                val foundIdx = ayahs.indexOfFirst { a ->
                    normalizeNoHarakat(a.text).startsWith(cleanSpoken) && cleanSpoken.length >= 3
                }
                if (foundIdx != -1 && foundIdx != currentAyahIdx) {
                    currentAyahIdx = foundIdx
                    revealedWordsCount = 1
                    hintLettersCount = 0
                    errorMessage = null
                } else {
                    errorMessage = "كلمة غير مطابقة: سمعت «$sw» — راجع الآية أو اطلب تلميحًا"
                }
            }
        }
    }

    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }

    fun startListening() {
        if (!hasMicPermission) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListening = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) { isListening = false }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull().orEmpty()
                spokenPreview = text
                checkSpokenText(text)
                isListening = false
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull().orEmpty()
                if (text.isNotBlank()) {
                    spokenPreview = text
                    checkSpokenText(text)
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        speechRecognizer.startListening(intent)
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
        } catch (_: Exception) { isPlayingAudio = false }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                speechRecognizer.destroy()
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.release()
            } catch (_: Exception) {}
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Surface(color = RoyalEmerald, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowForward, "رجوع", tint = RoyalGold) }
                        Text("التسميع الذكي التفاعلي", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    ExposedDropdownMenuBox(expanded = expandedSurahMenu, onExpandedChange = { expandedSurahMenu = !expandedSurahMenu }) {
                        OutlinedButton(
                            onClick = { expandedSurahMenu = true },
                            border = BorderStroke(1.dp, RoyalGold),
                            modifier = Modifier.menuAnchor()
                        ) {
                            Text(currentSurah?.name ?: "اختر السورة", color = RoyalGold, fontSize = 13.sp)
                        }
                        ExposedDropdownMenu(expanded = expandedSurahMenu, onDismissRequest = { expandedSurahMenu = false }) {
                            surahs.forEachIndexed { index, surah ->
                                DropdownMenuItem(
                                    text = { Text("${surah.number}. ${surah.name}") },
                                    onClick = {
                                        selectedSurahIndex = index
                                        currentAyahIdx = 0
                                        revealedWordsCount = 0
                                      
