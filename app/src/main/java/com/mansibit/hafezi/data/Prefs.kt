package com.mansibit.hafezi.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Bookmark(
    val id: Long,
    val page: Int,
    val title: String,
    val createdAt: Long
)

data class TasbeehSession(
    val dhikr: String,
    val target: Int,
    val count: Int,
    val savedAt: Long
)

/** Single place for all persisted app state (SharedPreferences + small JSON blobs). */
object AppPrefs {
    private const val NAME = "hafezi_remix_prefs"
    private const val K_LAST_PAGE = "last_page"
    private const val K_LAST_AT = "last_at"
    private const val K_BOOKMARKS = "bookmarks"
    private const val K_QUICK = "quick_surahs"
    private const val K_TASBEEH = "tasbeeh_history"
    private const val K_FAV_DUA = "fav_duas"
    private const val K_NIGHT = "night_mode"
    private const val K_KEEP_AWAKE = "keep_awake"
    private const val K_PAGE_BADGE = "page_badge"
    private const val K_HAPTIC = "haptic"
    private const val K_RECITER = "reciter_id"
    private const val K_ENGLISH = "english_ui"
    private const val K_VERTICAL_READ = "vertical_read_mode"
    private const val K_READ_TUTORIAL = "read_mode_tutorial_seen"

    private val defaultQuick = listOf(1, 36, 55, 67, 18)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    // ---- toggles ----
    fun isNightMode(ctx: Context) = prefs(ctx).getBoolean(K_NIGHT, false)
    fun setNightMode(ctx: Context, v: Boolean) = prefs(ctx).edit().putBoolean(K_NIGHT, v).apply()

    fun keepAwake(ctx: Context) = prefs(ctx).getBoolean(K_KEEP_AWAKE, true)
    fun setKeepAwake(ctx: Context, v: Boolean) = prefs(ctx).edit().putBoolean(K_KEEP_AWAKE, v).apply()

    fun showPageBadge(ctx: Context) = prefs(ctx).getBoolean(K_PAGE_BADGE, true)
    fun setShowPageBadge(ctx: Context, v: Boolean) = prefs(ctx).edit().putBoolean(K_PAGE_BADGE, v).apply()

    fun haptic(ctx: Context) = prefs(ctx).getBoolean(K_HAPTIC, true)
    fun setHaptic(ctx: Context, v: Boolean) = prefs(ctx).edit().putBoolean(K_HAPTIC, v).apply()

    // ---- audio ----
    fun reciterId(ctx: Context): String? = prefs(ctx).getString(K_RECITER, null)
    fun setReciterId(ctx: Context, id: String) = prefs(ctx).edit().putString(K_RECITER, id).apply()

    // ---- language ----
    fun isEnglish(ctx: Context) = prefs(ctx).getBoolean(K_ENGLISH, false)
    fun setEnglish(ctx: Context, v: Boolean) = prefs(ctx).edit().putBoolean(K_ENGLISH, v).apply()

    // ---- reading mode (page-turn vs vertical "lift" scroll) ----
    fun verticalReadMode(ctx: Context) = prefs(ctx).getBoolean(K_VERTICAL_READ, false)
    fun setVerticalReadMode(ctx: Context, v: Boolean) = prefs(ctx).edit().putBoolean(K_VERTICAL_READ, v).apply()

    fun readTutorialSeen(ctx: Context) = prefs(ctx).getBoolean(K_READ_TUTORIAL, false)
    fun setReadTutorialSeen(ctx: Context, v: Boolean) = prefs(ctx).edit().putBoolean(K_READ_TUTORIAL, v).apply()

    // ---- last read ----
    fun lastReadPage(ctx: Context): Int? =
        if (prefs(ctx).contains(K_LAST_PAGE)) prefs(ctx).getInt(K_LAST_PAGE, 1) else null

    fun lastReadAt(ctx: Context): Long = prefs(ctx).getLong(K_LAST_AT, 0L)

    fun setLastRead(ctx: Context, page: Int) {
        prefs(ctx).edit()
            .putInt(K_LAST_PAGE, page.coerceIn(1, QuranMap.TOTAL_PAGES))
            .putLong(K_LAST_AT, System.currentTimeMillis())
            .apply()
    }

    // ---- bookmarks ----
    fun bookmarks(ctx: Context): List<Bookmark> {
        val raw = prefs(ctx).getString(K_BOOKMARKS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                Bookmark(o.getLong("id"), o.getInt("page"), o.getString("title"), o.getLong("createdAt"))
            }.sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveBookmarks(ctx: Context, list: List<Bookmark>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().put("id", it.id).put("page", it.page).put("title", it.title).put("createdAt", it.createdAt))
        }
        prefs(ctx).edit().putString(K_BOOKMARKS, arr.toString()).apply()
    }

    fun isBookmarked(ctx: Context, page: Int) = bookmarks(ctx).any { it.page == page }

    /** Returns true if added, false if removed. */
    fun toggleBookmark(ctx: Context, page: Int): Boolean {
        val list = bookmarks(ctx).toMutableList()
        val existing = list.indexOfFirst { it.page == page }
        return if (existing >= 0) {
            list.removeAt(existing)
            saveBookmarks(ctx, list)
            false
        } else {
            list.add(0, newBookmark(page, "পৃষ্ঠা $page · ${QuranMap.surahForPage(page).banglaName}"))
            saveBookmarks(ctx, list)
            true
        }
    }

    fun addBookmark(ctx: Context, page: Int, title: String) {
        val list = bookmarks(ctx).filterNot { it.page == page }.toMutableList()
        val finalTitle = title.ifBlank { "পৃষ্ঠা $page · ${QuranMap.surahForPage(page).banglaName}" }
        list.add(0, newBookmark(page, finalTitle))
        saveBookmarks(ctx, list)
    }

    fun deleteBookmark(ctx: Context, id: Long) {
        saveBookmarks(ctx, bookmarks(ctx).filterNot { it.id == id })
    }

    private fun newBookmark(page: Int, title: String) =
        Bookmark(System.currentTimeMillis(), page, title, System.currentTimeMillis())

    // ---- quick surahs ----
    fun quickSurahs(ctx: Context): List<Int> {
        val raw = prefs(ctx).getString(K_QUICK, null) ?: return defaultQuick
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.getInt(it) }
        } catch (e: Exception) {
            defaultQuick
        }
    }

    fun saveQuickSurahs(ctx: Context, list: List<Int>) {
        prefs(ctx).edit().putString(K_QUICK, JSONArray(list).toString()).apply()
    }

    // ---- tasbeeh history ----
    fun tasbeehHistory(ctx: Context): List<TasbeehSession> {
        val raw = prefs(ctx).getString(K_TASBEEH, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                TasbeehSession(o.getString("dhikr"), o.getInt("target"), o.getInt("count"), o.getLong("savedAt"))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addTasbeehSession(ctx: Context, session: TasbeehSession) {
        val arr = JSONArray()
        (listOf(session) + tasbeehHistory(ctx)).take(50).forEach {
            arr.put(JSONObject().put("dhikr", it.dhikr).put("target", it.target).put("count", it.count).put("savedAt", it.savedAt))
        }
        prefs(ctx).edit().putString(K_TASBEEH, arr.toString()).apply()
    }

    fun clearTasbeehHistory(ctx: Context) {
        prefs(ctx).edit().remove(K_TASBEEH).apply()
    }

    // ---- favourite duas ----
    fun favoriteDuas(ctx: Context): Set<Int> =
        prefs(ctx).getStringSet(K_FAV_DUA, emptySet())?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()

    fun toggleFavoriteDua(ctx: Context, id: Int): Boolean {
        val current = favoriteDuas(ctx).toMutableSet()
        val nowFavorite = !current.contains(id)
        if (nowFavorite) current.add(id) else current.remove(id)
        prefs(ctx).edit().putStringSet(K_FAV_DUA, current.map { it.toString() }.toSet()).apply()
        return nowFavorite
    }
}
