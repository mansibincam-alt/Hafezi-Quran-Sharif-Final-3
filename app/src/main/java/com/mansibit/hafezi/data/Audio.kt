package com.mansibit.hafezi.data

import com.mansibit.hafezi.util.AppLang

data class Reciter(val id: String, val banglaName: String, val englishName: String, val folder: String) {
    val displayName: String get() = if (AppLang.english) englishName else banglaName
}

/**
 * Four recitations from the Masjid al-Haram (Makkah) and Masjid an-Nabawi (Madinah).
 * Ayah-by-ayah MP3 files are streamed from everyayah.com.
 * The folder names must be checked against that site before release.
 */
val RECITERS = listOf(
    Reciter("sudais", "আব্দুর রহমান আস-সুদাইস", "Abdur-Rahman As-Sudais", "Abdurrahmaan_As-Sudais_192kbps"),
    Reciter("shuraim", "সাউদ আশ-শুরাইম", "Saud Ash-Shuraim", "Saood_ash-Shuraym_128kbps"),
    Reciter("hudhaify", "আলী আল-হুযাইফী", "Ali Al-Hudhaify", "Hudhaify_128kbps"),
    Reciter("muaiqly", "মাহের আল-মুয়াইকলী", "Maher Al-Muaiqly", "MaherAlMuaiqly128kbps"),
    Reciter("alafasy", "মিশারি রাশিদ আল-আফাসি", "Mishary Rashid Alafasy", "Alafasy_128kbps"),
    Reciter("husary", "মাহমুদ খলিল আল-হুসারি", "Mahmoud Khalil Al-Husary", "Husary_128kbps"),
    Reciter("basit", "আব্দুল বাসিত আব্দুস সামাদ", "Abdul Basit Abdus-Samad", "Abdul_Basit_Murattal_192kbps"),
    Reciter("minshawi", "মুহাম্মাদ সিদ্দীক আল-মিনশাবী", "Muhammad Siddiq Al-Minshawi", "Minshawy_Murattal_128kbps")
)

/** First ayah (surah, ayah) of each juz 1..30. */
private val JUZ_FIRST_AYAH = listOf(
    1 to 1, 2 to 142, 2 to 253, 3 to 93, 4 to 24, 4 to 148, 5 to 82, 6 to 111, 7 to 88, 8 to 41,
    9 to 93, 11 to 6, 12 to 53, 15 to 1, 17 to 1, 18 to 75, 21 to 1, 23 to 1, 25 to 21, 27 to 56,
    29 to 46, 33 to 31, 36 to 28, 39 to 32, 41 to 47, 46 to 1, 51 to 31, 58 to 1, 67 to 1, 78 to 1
)

/**
 * Maps the whole Quran onto one running ayah number (0-based), so playback can continue
 * from any surah or juz straight to the end of the Quran.
 */
object AyahIndex {
    // before[k] = number of ayahs before surah k+1
    private val before = IntArray(115).also { a ->
        for (k in 1..114) a[k] = a[k - 1] + SURAH_VERSE_COUNTS[k - 1]
    }

    val total: Int get() = before[114]

    fun surahStart(surah: Int): Int = before[surah - 1]

    fun juzStart(juz: Int): Int {
        val (surah, ayah) = JUZ_FIRST_AYAH[juz - 1]
        return before[surah - 1] + ayah - 1
    }

    /** Returns (surah, ayah) with the ayah number starting at 1. */
    fun locate(global: Int): Pair<Int, Int> {
        var s = 1
        while (s < 114 && global >= before[s]) s++
        return s to (global - before[s - 1] + 1)
    }

    fun ayahUrl(reciter: Reciter, global: Int): String {
        val (surah, ayah) = locate(global)
        return "https://everyayah.com/data/${reciter.folder}/%03d%03d.mp3".format(surah, ayah)
    }
}
