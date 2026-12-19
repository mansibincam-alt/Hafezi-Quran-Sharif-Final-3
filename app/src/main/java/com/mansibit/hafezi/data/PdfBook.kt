package com.mansibit.hafezi.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.File

/**
 * Renders pages of the Quran book shipped as `assets/book.pdf`.
 * The PDF is copied once into the cache dir because PdfRenderer needs a real file.
 * Page index mapping follows the original app: printed page N == PDF page index N (0-based).
 */
class PdfBook private constructor(
    private val renderer: PdfRenderer,
    private val descriptor: ParcelFileDescriptor
) {
    val pageCount: Int get() = renderer.pageCount

    fun render(index: Int, targetWidthPx: Int): Bitmap? {
        synchronized(this) {
            if (renderer.pageCount == 0 || targetWidthPx <= 0) return null
            val i = index.coerceIn(0, renderer.pageCount - 1)
            val page = renderer.openPage(i)
            try {
                val scale = targetWidthPx.toFloat() / page.width
                val h = (page.height * scale).toInt().coerceAtLeast(1)
                val bmp = Bitmap.createBitmap(targetWidthPx, h, Bitmap.Config.ARGB_8888)
                bmp.eraseColor(Color.WHITE)
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                return bmp
            } finally {
                page.close()
            }
        }
    }

    /** Width / height ratio of a page, used to size pages in the vertical (lift) reading mode. */
    fun aspectRatio(index: Int): Float {
        synchronized(this) {
            if (renderer.pageCount == 0) return 0.7f
            val page = renderer.openPage(index.coerceIn(0, renderer.pageCount - 1))
            try {
                return page.width.toFloat() / page.height.toFloat()
            } finally {
                page.close()
            }
        }
    }

    fun close() {
        synchronized(this) {
            try { renderer.close() } catch (_: Exception) {}
            try { descriptor.close() } catch (_: Exception) {}
        }
    }

    companion object {
        const val ASSET_NAME = "book.pdf"

        fun isAvailable(ctx: Context): Boolean =
            ctx.assets.list("")?.any { it.equals(ASSET_NAME, ignoreCase = true) } == true

        /** Returns null when book.pdf is not bundled, so the UI can show a helpful message. */
        fun open(ctx: Context): PdfBook? {
            if (!isAvailable(ctx)) return null
            return try {
                val file = File(ctx.cacheDir, ASSET_NAME)
                if (!file.exists() || file.length() == 0L) {
                    ctx.assets.open(ASSET_NAME).use { input ->
                        file.outputStream().use { out -> input.copyTo(out) }
                    }
                }
                val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                PdfBook(PdfRenderer(pfd), pfd)
            } catch (e: Exception) {
                null
            }
        }
    }
}
