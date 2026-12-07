package com.flora.app.util

import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class HttpException(val code: Int, val body: String) : Exception("HTTP $code")

object Http {
    fun get(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15000; c.readTimeout = 20000
        return c.read()
    }

    fun HttpURLConnection.read(): String {
        val code = responseCode
        val stream = if (code < 400) inputStream else errorStream
        val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
        if (code >= 400) throw HttpException(code, text)
        return text
    }
}

data class WeatherData(val city: String, val temp: Double, val humidity: Int, val precip: Double,
                       val wind: Double, val code: Int, val tMax: Double, val tMin: Double)

object WeatherApi {
    /** Open-Meteo : gratuit, sans clé. À appeler hors du thread principal. */
    fun fetch(city: String): WeatherData {
        val geo = JSONObject(Http.get(
            "https://geocoding-api.open-meteo.com/v1/search?name=${URLEncoder.encode(city, "UTF-8")}&count=1&language=fr"))
        val res = geo.optJSONArray("results")?.optJSONObject(0) ?: throw IllegalArgumentException("Ville introuvable")
        val lat = res.getDouble("latitude"); val lon = res.getDouble("longitude")
        val j = JSONObject(Http.get(
            "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,relative_humidity_2m,precipitation,weather_code,wind_speed_10m" +
                "&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=1"))
        val cur = j.getJSONObject("current"); val daily = j.getJSONObject("daily")
        return WeatherData(
            res.optString("name", city), cur.getDouble("temperature_2m"), cur.getInt("relative_humidity_2m"),
            cur.getDouble("precipitation"), cur.getDouble("wind_speed_10m"), cur.getInt("weather_code"),
            daily.getJSONArray("temperature_2m_max").getDouble(0), daily.getJSONArray("temperature_2m_min").getDouble(0))
    }
}

object PlantNet {
    /** Identification via Pl@ntNet. À appeler hors du thread principal. */
    fun identify(jpeg: ByteArray): String {
        val boundary = "----Flora${System.currentTimeMillis()}"
        val c = URL("https://my-api.plantnet.org/v2/identify/all?api-key=${Config.PLANTNET_API_KEY}&lang=fr")
            .openConnection() as HttpURLConnection
        c.requestMethod = "POST"; c.doOutput = true
        c.connectTimeout = 20000; c.readTimeout = 40000
        c.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        val body = ByteArrayOutputStream()
        body.write("--$boundary\r\nContent-Disposition: form-data; name=\"organs\"\r\n\r\nauto\r\n".toByteArray())
        body.write(("--$boundary\r\nContent-Disposition: form-data; name=\"images\"; filename=\"plant.jpg\"\r\n" +
            "Content-Type: image/jpeg\r\n\r\n").toByteArray())
        body.write(jpeg)
        body.write("\r\n--$boundary--\r\n".toByteArray())
        c.outputStream.use { it.write(body.toByteArray()) }
        val text = with(Http) { c.read() }

        val results = JSONObject(text).getJSONArray("results")
        val sb = StringBuilder("🔎 Résultats de l'identification :\n")
        for (i in 0 until minOf(3, results.length())) {
            val r = results.getJSONObject(i)
            val sp = r.getJSONObject("species")
            val common = sp.optJSONArray("commonNames")?.optString(0).orEmpty()
            val pct = (r.getDouble("score") * 100).toInt()
            sb.append("\n${i + 1}. ${sp.getString("scientificNameWithoutAuthor")}")
            if (common.isNotBlank()) sb.append(" ($common)")
            sb.append(" — $pct %")
        }
        sb.append("\n\n⚠️ Résultat indicatif : vérifiez toujours avec une source fiable.")
        return sb.toString()
    }
}
