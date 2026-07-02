package com.example

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CityInfo(
    val name: String,
    val id: String,
    val defaultFajr: String,
    val defaultSunrise: String,
    val defaultDhuhr: String,
    val defaultMaghrib: String
)

object IraqPrayerTimesFetcher {

    val IraqCities = listOf(
        CityInfo("كربلاء المقدسة", "94824", "04:15", "05:40", "12:15", "19:22"),
        CityInfo("النجف الأشرف", "98860", "04:16", "05:41", "12:16", "19:23"),
        CityInfo("بغداد", "98182", "04:13", "05:38", "12:13", "19:20"),
        CityInfo("البصرة", "99532", "04:18", "05:42", "12:10", "19:15"),
        CityInfo("العمارة", "99608", "04:16", "05:40", "12:10", "19:15"),
        CityInfo("الناصرية", "98854", "04:17", "05:41", "12:12", "19:18"),
        CityInfo("الديوانية", "99762", "04:16", "05:41", "12:14", "19:21"),
        CityInfo("الكوت", "99131", "04:14", "05:39", "12:11", "19:17"),
        CityInfo("الحلة", "99347", "04:15", "05:40", "12:14", "19:21"),
        CityInfo("بعقوبة", "97990", "04:12", "05:37", "12:12", "19:19"),
        CityInfo("كركوك", "94787", "04:08", "05:33", "12:10", "19:18"),
        CityInfo("الموصل", "99071", "04:08", "05:34", "12:13", "19:22")
    )

    fun getCityInfoById(id: String): CityInfo {
        return IraqCities.find { it.id == id } ?: IraqCities[0]
    }

    private fun convertDigitsToEnglish(input: String): String {
        var str = input
        val arabic = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        for (i in 0..9) {
            str = str.replace(arabic[i], ('0' + i))
        }
        return str
    }

    // Modern proximity-based scraping
    suspend fun fetchPrayerTimes(cityId: String): Map<String, String>? = withContext(Dispatchers.IO) {
        val city = getCityInfoById(cityId)
        val urlString = "https://www.karbala-tv.iq/live.php?c=$cityId"
        
        try {
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
            
            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream, "UTF-8"))
                val html = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    html.append(line).append("\n")
                }
                reader.close()
                
                val parsedTimes = parsePrayerTimesFromHtml(html.toString())
                if (parsedTimes != null && parsedTimes.size >= 4) {
                    return@withContext parsedTimes
                }
            } else {
                Log.e("PrayerTimesFetcher", "Server returned HTTP code: $code")
            }
        } catch (e: Exception) {
            Log.e("PrayerTimesFetcher", "Error fetching prayer times: ${e.message}", e)
        }
        return@withContext null
    }

    private fun parsePrayerTimesFromHtml(html: String): Map<String, String>? {
        // Find tags containing names of prayers and capture the next matching time string
        val prayers = listOf(
            "الفجر" to "صلاة الفجر",
            "الشروق" to "الشروق",
            "الظهر" to "صلاة الظهر",
            "المغرب" to "صلاة المغرب"
        )
        
        val results = mutableMapOf<String, String>()
        
        // Clean comments to avoid false matches
        val cleanedHtml = html.replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")
        
        // A direct pattern to look for time (XX:XX) using English or Arabic digits
        val timeRegex = Regex("([0-9٠-٩]{1,2})\\s*:\\s*([0-9٠-٩]{2})")
        
        for ((searchText, label) in prayers) {
            var idx = cleanedHtml.indexOf(searchText)
            if (idx == -1) {
                // Secondary check: search without "صلاة" or other prefixes if any
                continue
            }
            
            // Search inside a window of 350 characters after the keyword
            val windowEnd = (idx + 350).coerceAtMost(cleanedHtml.length)
            val windowText = cleanedHtml.substring(idx, windowEnd)
            
            val match = timeRegex.find(windowText)
            if (match != null) {
                val foundTime = convertDigitsToEnglish(match.value.trim())
                results[label] = foundTime
            }
        }
        
        if (results.containsKey("صلاة الفجر") && results.containsKey("صلاة المغرب")) {
            return results
        }
        
        return null
    }

    // Retrieve cached data, or download if empty or if date changed (once per day)
    suspend fun getOrUpdatePrayerTimes(context: Context, cityId: String, forceRefresh: Boolean = false): Map<String, String> {
        val prefs = context.getSharedPreferences("iraq_prayer_times_prefs", Context.MODE_PRIVATE)
        val city = getCityInfoById(cityId)
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        
        val cachedJsonStr = prefs.getString("prayer_data_$cityId", null)
        val lastFetchedDate = prefs.getString("last_fetched_date_$cityId", "")
        
        var shouldFetch = forceRefresh || cachedJsonStr.isNullOrEmpty() || lastFetchedDate != todayStr
        
        if (!shouldFetch && !cachedJsonStr.isNullOrEmpty()) {
            try {
                val json = JSONObject(cachedJsonStr)
                val cityTimes = json.optJSONObject(city.name)
                if (cityTimes != null) {
                    val timesObj = cityTimes.optJSONObject("times")
                    if (timesObj != null) {
                        return mapOf(
                            "صلاة الفجر" to timesObj.optString("صلاة الفجر"),
                            "الشروق" to timesObj.optString("الشروق"),
                            "صلاة الظهر" to timesObj.optString("صلاة الظهر"),
                            "صلاة المغرب" to timesObj.optString("صلاة المغرب")
                        )
                    }
                }
            } catch (e: Exception) {
                shouldFetch = true
            }
        }
        
        if (shouldFetch) {
            val fetched = fetchPrayerTimes(cityId)
            if (fetched != null && fetched.size >= 4) {
                // Save in the requested JSON structure:
                // { "اسم_المحافظة": { "date": "...", "times": { ... } } }
                try {
                    val root = JSONObject()
                    val cityNode = JSONObject()
                    cityNode.put("date", todayStr)
                    
                    val timesNode = JSONObject()
                    fetched.forEach { (k, v) -> timesNode.put(k, v) }
                    cityNode.put("times", timesNode)
                    
                    root.put(city.name, cityNode)
                    
                    prefs.edit()
                        .putString("prayer_data_$cityId", root.toString())
                        .putString("last_fetched_date_$cityId", todayStr)
                        .apply()
                        
                    return fetched
                } catch (e: Exception) {
                    Log.e("PrayerTimesFetcher", "Error structuring cache JSON: ${e.message}")
                }
            }
        }
        
        // If everything fails, return Fallback Default estimated times gracefully with a log
        return mapOf(
            "صلاة الفجر" to city.defaultFajr,
            "الشروق" to city.defaultSunrise,
            "صلاة الظهر" to city.defaultDhuhr,
            "صلاة المغرب" to city.defaultMaghrib,
            "is_fallback" to "true"
        )
    }

    fun findClosestCity(lat: Double, lon: Double): CityInfo {
        val cityCoords = mapOf(
            "94824" to Pair(32.616, 44.025), // كربلاء
            "98860" to Pair(31.996, 44.33),  // النجف
            "98182" to Pair(33.315, 44.366), // بغداد
            "99532" to Pair(30.508, 47.783), // البصرة
            "99608" to Pair(31.849, 47.143), // العمارة
            "98854" to Pair(31.058, 46.258), // الناصرية
            "99762" to Pair(31.99, 44.925),  // الديوانية
            "99131" to Pair(32.504, 45.818), // الكوت
            "99347" to Pair(32.484, 44.421), // الحلة
            "97990" to Pair(33.743, 44.646), // بعقوبة
            "94787" to Pair(35.468, 44.392), // كركوك
            "99071" to Pair(36.34, 43.13)    // الموصل
        )
        
        var minDistance = Double.MAX_VALUE
        var closestCityId = "94824"
        
        for ((id, coords) in cityCoords) {
            val dLat = lat - coords.first
            val dLon = lon - coords.second
            val distance = dLat * dLat + dLon * dLon
            if (distance < minDistance) {
                minDistance = distance
                closestCityId = id
            }
        }
        return getCityInfoById(closestCityId)
    }
}
