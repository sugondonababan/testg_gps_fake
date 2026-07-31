package com.example.testg.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class PlaceResult(
    val label: String,
    val latitude: Double,
    val longitude: Double
)

/**
 * Geocoding gratis lewat Nominatim (OpenStreetMap). Tidak butuh API key.
 * Kebijakan pemakaian Nominatim membatasi 1 request/detik dan mewajibkan User-Agent
 * yang mengidentifikasi aplikasi — keduanya dipatuhi di sini.
 */
object NominatimClient {

    private const val TAG = "NominatimClient"
    private const val BASE = "https://nominatim.openstreetmap.org"
    private const val USER_AGENT = "TestG/1.0 (Android; fake gps testing tool)"
    private const val TIMEOUT_MS = 15_000

    suspend fun search(query: String, limit: Int = 8): List<PlaceResult> =
        withContext(Dispatchers.IO) {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val body = get("$BASE/search?q=$encoded&format=jsonv2&limit=$limit&addressdetails=1")
                ?: return@withContext emptyList()
            runCatching {
                val array = JSONArray(body)
                (0 until array.length()).mapNotNull { index ->
                    array.optJSONObject(index)?.toPlace()
                }
            }.getOrElse {
                Log.w(TAG, "Gagal mengurai hasil pencarian", it)
                emptyList()
            }
        }

    suspend fun reverse(latitude: Double, longitude: Double): String? =
        withContext(Dispatchers.IO) {
            val body = get("$BASE/reverse?lat=$latitude&lon=$longitude&format=jsonv2")
                ?: return@withContext null
            runCatching { JSONObject(body).optString("display_name").ifBlank { null } }
                .getOrNull()
        }

    private fun JSONObject.toPlace(): PlaceResult? {
        val lat = optString("lat").toDoubleOrNull() ?: return null
        val lon = optString("lon").toDoubleOrNull() ?: return null
        val label = optString("display_name").ifBlank { "$lat, $lon" }
        return PlaceResult(label, lat, lon)
    }

    private fun get(url: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept-Language", "id,en")
            }
            if (connection.responseCode !in 200..299) {
                Log.w(TAG, "HTTP ${connection.responseCode} untuk $url")
                null
            } else {
                connection.inputStream.bufferedReader().use { it.readText() }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Request gagal: $url", e)
            null
        } finally {
            connection?.disconnect()
        }
    }
}
