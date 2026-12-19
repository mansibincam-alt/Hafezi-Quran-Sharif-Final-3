package com.mansibit.hafezi.data

object QuranMap {
    const val TOTAL_PAGES = 611

    fun surahStartPage(surahNumber: Int): Int = SURAH_START_PAGES[surahNumber] ?: 1

    fun paraStartPage(paraNumber: Int): Int = JUZ_START_PAGES[paraNumber] ?: 1

    fun surahForPage(page: Int): SurahInfo {
        val p = page.coerceIn(1, TOTAL_PAGES)
        var result = ALL_SURAHS.first()
        for (s in ALL_SURAHS) {
            val start = SURAH_START_PAGES[s.number] ?: 1
            if (start <= p) result = s else break
        }
        return result
    }

    fun paraForPage(page: Int): ParaInfo {
        val p = page.coerceIn(1, TOTAL_PAGES)
        var result = ALL_PARAS.first()
        for (para in ALL_PARAS) {
            val start = JUZ_START_PAGES[para.number] ?: 1
            if (start <= p) result = para else break
        }
        return result
    }

    /** Last page of a para = the page before the next para starts. */
    fun paraEndPage(paraNumber: Int): Int {
        val next = JUZ_START_PAGES[paraNumber + 1] ?: (TOTAL_PAGES + 1)
        return (next - 1).coerceAtLeast(paraStartPage(paraNumber))
    }
}
