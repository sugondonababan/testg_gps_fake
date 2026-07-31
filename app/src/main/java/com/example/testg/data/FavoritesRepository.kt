package com.example.testg.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class FavoriteLocation(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double
)

/**
 * Daftar lokasi tersimpan. Sengaja pakai SharedPreferences + JSON: datanya kecil,
 * jarang berubah, dan tidak menambah dependensi baru.
 */
class FavoritesRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("favorites", Context.MODE_PRIVATE)

    fun load(): List<FavoriteLocation> {
        val raw = prefs.getString(KEY_ITEMS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                array.optJSONObject(index)?.let {
                    FavoriteLocation(
                        id = it.optLong("id"),
                        name = it.optString("name"),
                        latitude = it.optDouble("lat"),
                        longitude = it.optDouble("lon")
                    )
                }
            }
        }.getOrElse { emptyList() }
    }

    fun add(name: String, latitude: Double, longitude: Double): List<FavoriteLocation> {
        val nextId = prefs.getLong(KEY_NEXT_ID, 1L)
        val updated = load() + FavoriteLocation(nextId, name, latitude, longitude)
        prefs.edit().putLong(KEY_NEXT_ID, nextId + 1).apply()
        return save(updated)
    }

    fun remove(id: Long): List<FavoriteLocation> = save(load().filterNot { it.id == id })

    private fun save(items: List<FavoriteLocation>): List<FavoriteLocation> {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject()
                    .put("id", item.id)
                    .put("name", item.name)
                    .put("lat", item.latitude)
                    .put("lon", item.longitude)
            )
        }
        prefs.edit().putString(KEY_ITEMS, array.toString()).apply()
        return items
    }

    private companion object {
        const val KEY_ITEMS = "items"
        const val KEY_NEXT_ID = "next_id"
    }
}
