package com.nabaa.alquran.data

import android.content.Context
import org.json.JSONObject

object QuranRepository {
    private var cachedSurahs: List<Surah>? = null
    private var cachedPages: Map<Int, List<Ayah>>? = null

    fun getSurahs(context: Context): List<Surah> {
        cachedSurahs?.let { return it }
        return try {
            val uthmaniText = context.assets.open("quran_uthmani.json").bufferedReader().use { it.readText() }
            val simpleText = context.assets.open("quran_simple.json").bufferedReader().use { it.readText() }
            val tafseerText = context.assets.open("tafseer_muyassar.json").bufferedReader().use { it.readText() }

            val uthmaniSurahs = JSONObject(uthmaniText).getJSONObject("data").getJSONArray("surahs")
            val simpleSurahs = JSONObject(simpleText).getJSONObject("data").getJSONArray("surahs")
            val tafseerSurahs = JSONObject(tafseerText).getJSONObject("data").getJSONArray("surahs")

            val result = mutableListOf<Surah>()
            for (i in 0 until uthmaniSurahs.length()) {
                val sObj = uthmaniSurahs.getJSONObject(i)
                val simpObj = simpleSurahs.getJSONObject(i)
                val tafObj = tafseerSurahs.getJSONObject(i)

                val sNum = sObj.getInt("number")
                val sName = sObj.getString("name")
                val sEng = sObj.getString("englishName")
                val sRev = if (sObj.getString("revelationType") == "Meccan") "مكية" else "مدنية"

                val uAyahs = sObj.getJSONArray("ayahs")
                val simAyahs = simpObj.getJSONArray("ayahs")
                val tafAyahs = tafObj.getJSONArray("ayahs")

                val ayahsList = mutableListOf<Ayah>()
                for (j in 0 until uAyahs.length()) {
                    val a = uAyahs.getJSONObject(j)
                    val sa = simAyahs.getJSONObject(j)
                    val ta = tafAyahs.getJSONObject(j)
                    ayahsList.add(
                        Ayah(
                            number = a.getInt("number"),
                            numberInSurah = a.getInt("numberInSurah"),
                            text = a.getString("text"),
                            textSimple = sa.getString("text"),
                            surahNumber = sNum,
                            surahName = sName,
                            juz = a.getInt("juz"),
                            page = a.getInt("page"),
                            tafseer = ta.getString("text")
                        )
                    )
                }
                val startPage = ayahsList.firstOrNull()?.page ?: 1
                result.add(Surah(sNum, sName, sEng, sRev, startPage, ayahsList))
            }
            cachedSurahs = result
            result
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getPagesMap(context: Context): Map<Int, List<Ayah>> {
        cachedPages?.let { return it }
        val allAyahs = getSurahs(context).flatMap { it.ayahs }
        val map = allAyahs.groupBy { it.page }
        cachedPages = map
        return map
    }

    fun getReciters(): List<Reciter> = listOf(
        Reciter("ar.alafasy", "مشاري راشد العفاسي", "مرتل", "https://islamic.network"),
        Reciter("ar.husary", "محمود خليل الحصري", "مرتل", "https://islamic.network"),
        Reciter("ar.minshawi", "محمد صديق المنشاوي", "مرتل", "https://islamic.network"),
        Reciter("ar.abdulbasitmurattal", "عبد الباسط عبد الصمد", "مرتل", "https://islamic.network"),
        Reciter("ar.mahermuaiqly", "ماهر المعيقلي", "مرتل", "https://islamic.network"),
        Reciter("ar.saoodshuraym", "سعود الشريم", "مرتل", "https://islamic.network")
    )

    fun getAyahAudioUrl(reciterId: String, globalAyahNumber: Int): String {
                val host = "cdn.islamic.network"
        return "https://$host/quran/audio/128/$reciterId/$globalAyahNumber.mp3"
      
    }

    fun getAdhkar(): List<DhikrItem> = listOf(
        DhikrItem(1, "أذكار الصباح", "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.", "رواه مسلم", 1),
        DhikrItem(2, "أذكار الصباح", "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.", "سيد الاستغفار - البخاري", 1),
        DhikrItem(3, "أذكار الصباح", "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.", "رواه أبو داود والترمذي", 3),
        DhikrItem(4, "أذكار الصباح", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ.", "رواه مسلم", 100),
        DhikrItem(5, "أذكار المساء", "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.", "رواه مسلم", 1),
        DhikrItem(6, "أذكار المساء", "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.", "رواه مسلم", 3),
        DhikrItem(7, "أذكار النوم", "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا.", "رواه البخاري", 1),
        DhikrItem(8, "أذكار النوم", "سُبْحَانَ اللَّهِ (33) وَالْحَمْدُ لِلَّهِ (33) وَاللَّهُ أَكْبَرُ (34).", "متفق عليه", 1),
        DhikrItem(9, "أدعية قرآنية", "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ.", "سورة البقرة: 201", 1),
        DhikrItem(10, "أدعية قرآنية", "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً إِنَّكَ أَنتَ الْوَهَّابُ.", "سورة آل عمران: 8", 1)
    )
}

