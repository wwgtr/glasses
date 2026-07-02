package com.example

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import java.util.Calendar

class PrayerNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            rescheduleAllPrayers(context)
            return
        }

        if (intent.action == "com.example.ACTION_PRAYER_ALERT") {
            val prayerName = intent.getStringExtra("PRAYER_NAME") ?: "الصلاة"
            val cityName = intent.getStringExtra("CITY_NAME") ?: ""
            showPrayerNotification(context, prayerName, cityName)
            rescheduleAllPrayers(context)
        }
    }

    private fun showPrayerNotification(context: Context, prayerName: String, cityName: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "iraq_prayer_alerts"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "تنبيهات أوقات الصلاة",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات للأذان والصلوات المباركة كل صلاة في وقتها"
                enableLights(true)
                lightColor = android.graphics.Color.parseColor("#FFD700")
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = " حان الآن موعد $prayerName "
        val body = "أذان وموعد صلاة البهجة واليقين في محافظة $cityName وما يجاورها."

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(com.example.R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setLights(android.graphics.Color.parseColor("#FFD700"), 1000, 1000)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(102, notification)
    }

    companion object {
        fun cancelAllPrayers(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, PrayerNotificationReceiver::class.java)
            for (reqCode in 1001..1004) {
                val pendingIntent = PendingIntent.getBroadcast(
                    context, reqCode, intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                if (pendingIntent != null) {
                    alarmManager.cancel(pendingIntent)
                    pendingIntent.cancel()
                }
            }
        }

        fun rescheduleAllPrayers(context: Context) {
            cancelAllPrayers(context)

            val sharedPref = SecurePrefs.getSecurePrefs(context, "app_settings")
            val isEnabled = sharedPref.getBoolean("prayer_notifications_enabled", false)
            if (!isEnabled) return

            val cityId = sharedPref.getString("iraq_selected_city_id", "94824") ?: "94824"
            val city = IraqPrayerTimesFetcher.getCityInfoById(cityId)
            
            // Try fetching from the shared preferences we write during UI update
            val iraqPrefs = context.getSharedPreferences("iraq_prayer_times_prefs", Context.MODE_PRIVATE)
            
            // Parse custom storage if presents, or use the default times
            val cachedJsonStr = iraqPrefs.getString("prayer_data_$cityId", null)
            var fajr = city.defaultFajr
            var dhuhr = city.defaultDhuhr
            var maghrib = city.defaultMaghrib

            if (!cachedJsonStr.isNullOrEmpty()) {
                try {
                    val json = org.json.JSONObject(cachedJsonStr)
                    val cityTimes = json.optJSONObject(city.name)
                    if (cityTimes != null) {
                        val timesObj = cityTimes.optJSONObject("times")
                        if (timesObj != null) {
                            fajr = timesObj.optString("صلاة الفجر", city.defaultFajr)
                            dhuhr = timesObj.optString("صلاة الظهر", city.defaultDhuhr)
                            maghrib = timesObj.optString("صلاة المغرب", city.defaultMaghrib)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            schedulePrayerAlarm(context, 1001, "صلاة الفجر", fajr, city.name)
            schedulePrayerAlarm(context, 1003, "صلاة الظهر", dhuhr, city.name)
            schedulePrayerAlarm(context, 1004, "صلاة المغرب", maghrib, city.name)
        }

        private fun schedulePrayerAlarm(context: Context, reqCode: Int, name: String, timeStr: String, cityName: String) {
            val parts = timeStr.split(":").map { it.trim() }
            if (parts.size < 2) return
            try {
                val hour = parts[0].toInt()
                val minute = parts[1].toInt()

                val calendar = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }

                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
                    action = "com.example.ACTION_PRAYER_ALERT"
                    putExtra("PRAYER_NAME", name)
                    putExtra("CITY_NAME", cityName)
                }

                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    reqCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
                }
            } catch (e: Exception) {
                Log.e("PrayerAlarm", "Failed scheduling alarm for $name at $timeStr", e)
            }
        }
    }
}
