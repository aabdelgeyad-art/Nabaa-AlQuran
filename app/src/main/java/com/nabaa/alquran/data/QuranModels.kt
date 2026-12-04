package com.nabaa.alquran.data

data class Ayah(
    val number: Int,
    val numberInSurah: Int,
    val text: String,
    val textSimple: String = "",
    val surahNumber: Int = 1,
    val surahName: String = "",
    val juz: Int = 1,
    val page: Int = 1,
    val tafseer: String = ""
)

data class Surah(
    val number: Int,
    val name: String,
    val englishName: String,
    val revelationType: String,
    val startPage: Int = 1,
    val ayahs: List<Ayah>
)

data class DhikrItem(
    val id: Int,
    val category: String,
    val text: String,
    val reference: String,
    val count: Int
)

data class Reciter(
    val id: String,
    val name: String,
    val style: String,
    val serverUrl: String
)

