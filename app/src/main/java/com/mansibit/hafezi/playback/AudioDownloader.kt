package com.mansibit.hafezi.playback

import android.content.Context
import com.mansibit.hafezi.data.ALL_SURAHS
import com.mansibit.hafezi.data.AyahIndex
import com.mansibit.hafezi.data.Reciter
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Stores ayah audio in app storage so a surah can be played offline.
 * Files are kept per reciter: filesDir/audio/<reciter>/<SSSAAA>.mp3
 */
object AudioDownloader {

    fun localFile(ctx: Context, r: Reciter, global: Int): File {
        val (surah, ayah) = AyahIndex.locate(global)
        return File(ctx.filesDir, "audio/${r.id}/%03d%03d.mp3".format(surah, ayah))
    }

    /** Local file when it has been downloaded, otherwise the streaming address. */
    fun playbackUri(ctx: Context, r: Reciter, global: Int): String {
        val local = localFile(ctx, r, global)
        return if (local.exists()) local.toURI().toString() else AyahIndex.ayahUrl(r, global)
    }

    /** True when every ayah of [surah] (and its Bismillah file) is already on the device. */
    fun isSurahDownloaded(ctx: Context, r: Reciter, surah: Int): Boolean {
        val start = AyahIndex.surahStart(surah)
        val count = ALL_SURAHS[surah - 1].verseCount
        if (!localFile(ctx, r, 0).exists()) return false
        return (start until start + count).all { localFile(ctx, r, it).exists() }
    }

    /**
     * Downloads all ayahs of [surah] plus the Bismillah file.
     * [onProgress] runs on the calling coroutine context after each file. Returns false if any file failed.
     */
    suspend fun downloadSurah(ctx: Context, r: Reciter, surah: Int, onProgress: (Int, Int) -> Unit): Boolean {
        val start = AyahIndex.surahStart(surah)
        val count = ALL_SURAHS[surah - 1].verseCount
        val targets = listOf(0) + (start until start + count)
        var done = 0
        for (g in targets) {
            val dest = localFile(ctx, r, g)
            if (!dest.exists()) {
                val ok = withContext(Dispatchers.IO) { fetch(AyahIndex.ayahUrl(r, g), dest) }
                if (!ok) return false
            }
            done++
            onProgress(done, targets.size)
        }
        return true
    }

    private fun fetch(url: String, dest: File): Boolean {
        return try {
            dest.parentFile?.mkdirs()
            val part = File(dest.parentFile, dest.name + ".part")
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.connectTimeout = 15_000
            conn.readTimeout = 20_000
            conn.inputStream.use { input -> part.outputStream().use { input.copyTo(it) } }
            conn.disconnect()
            part.renameTo(dest)
        } catch (e: Exception) {
            false
        }
    }
}
