package com.mansibit.hafezi.data

import android.content.Context
import org.json.JSONObject

data class Dua(
    val id: Int,
    val title: String,
    val category: String,
    val arabic: String,
    val pronunciation: String,
    val meaning: String,
    val reference: String
)

/** Loads bundled JSON content. Parsing is lazy and cached in memory. */
object Content {
    private var duas: List<Dua>? = null
    private var categories: List<String>? = null

    private fun readAsset(ctx: Context, name: String): String =
        ctx.assets.open(name).bufferedReader(Charsets.UTF_8).use { it.readText() }

    @Synchronized
    fun duas(ctx: Context): List<Dua> {
        duas?.let { return it }
        val root = JSONObject(readAsset(ctx, "duas.json"))
        val arr = root.getJSONArray("duas")
        val list = (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            Dua(
                id = o.optInt("id", it),
                title = o.optString("title"),
                category = o.optString("category"),
                arabic = o.optString("arabic"),
                pronunciation = o.optString("pronunciation"),
                meaning = o.optString("meaning"),
                reference = o.optString("reference")
            )
        }
        duas = list
        return list
    }

    @Synchronized
    fun duaCategories(ctx: Context): List<String> {
        categories?.let { return it }
        val arr = JSONObject(readAsset(ctx, "duas.json")).getJSONArray("categories")
        val list = (0 until arr.length()).map { arr.getString(it) }
        categories = list
        return list
    }
}
