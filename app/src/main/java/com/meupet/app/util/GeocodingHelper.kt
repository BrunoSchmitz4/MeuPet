package com.meupet.app.util
import android.util.Log
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object GeocodingHelper {
    private const val TAG = "GeocodingHelper"
    data class LatLng(val latitude: Double, val longitude: Double)

    fun geocode(address: String, apiKey: String): LatLng? {
        return try {
            val encoded = URLEncoder.encode(address, "UTF-8")
            val urlStr = "https://maps.googleapis.com/maps/api/geocode/json?address=$encoded&key=$apiKey"
            val connection = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10000
                readTimeout = 10000
            }
            val response = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(response)
            val status = json.optString("status")
            if (status != "OK") {
                Log.w(TAG, "Geocoding status=$status msg=${json.optString("error_message")}")
                return null
            }
            val location = json.getJSONArray("results")
                .getJSONObject(0)
                .getJSONObject("geometry")
                .getJSONObject("location")
            LatLng(location.getDouble("lat"), location.getDouble("lng"))
        } catch (e: Exception) {
            Log.e(TAG, "Geocoding request failed", e)
            null
        }
    }
}
