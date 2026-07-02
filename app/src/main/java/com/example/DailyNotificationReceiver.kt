package com.example

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import java.util.Calendar

class DailyNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val sharedPref = SecurePrefs.getSecurePrefs(context, "app_settings")
            val hour = sharedPref.getInt("notification_hour", 9)
            val isEnabled = sharedPref.getBoolean("notifications_enabled", true)
            rescheduleNotification(context, hour, isEnabled)
            return
        }

        // Trigger Notification
        showQuoteNotification(context)

        // Reschedule next exact alarm automatically
        val sharedPref = SecurePrefs.getSecurePrefs(context, "app_settings")
        val hour = sharedPref.getInt("notification_hour", 9)
        val isEnabled = sharedPref.getBoolean("notifications_enabled", true)
        rescheduleNotification(context, hour, isEnabled)
    }

    fun showQuoteNotification(context: Context) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "imam_ali_daily_quotes"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "مقولات وحكم الإمام علي",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "قناة مخصصة لإظهار حكمة يومية للإمام علي عليه السلام"
                enableLights(true)
                lightColor = android.graphics.Color.parseColor("#FFD700")
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Pick random quote
        val randomQuoteText = try {
            QuotesData.quotes.random()
        } catch (e: Exception) {
            "سِيرَةُ الْمَرْءِ تُنْبِئُ عَنْ سَرِيرَتِهِ."
        }

        // Record shown notification Text into local SharedPreferences history cache
        addNotificationToHistory(context, randomQuoteText)

        // Prepend the mandatory prefix: "قال الإمام علي ﴿؏﴾"
        val fullQuoteText = "قال الإمام علي ﴿؏﴾:\n$randomQuoteText"

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(com.example.R.drawable.ic_notification)
            .setContentTitle("حكمة اليوم ﴿؏﴾")
            .setContentText(fullQuoteText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(fullQuoteText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setLights(android.graphics.Color.parseColor("#FFD700"), 1000, 1000)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(101, notification)
    }

    companion object {
        fun showTestNotification(context: Context) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channelId = "imam_ali_daily_quotes"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    channelId,
                    "مقولات وحكم الإمام علي",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "قناة مخصصة لإظهار حكمة يومية للإمام علي عليه السلام"
                    enableLights(true)
                    lightColor = android.graphics.Color.parseColor("#FFD700")
                    enableVibration(true)
                }
                notificationManager.createNotificationChannel(channel)
            }

            val randomQuoteText = try {
                QuotesData.quotes.random()
            } catch (e: Exception) {
                "سِيرَةُ الْمَرْءِ تُنْبِئُ عَنْ سَرِيرَتِهِ."
            }

            addNotificationToHistory(context, randomQuoteText)

            val fullQuoteText = "قال الإمام علي ﴿؏﴾:\n$randomQuoteText"

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(com.example.R.drawable.ic_notification)
                .setContentTitle("حكمة اليوم ﴿؏﴾ - إشعار تجريبي فوري")
                .setContentText(fullQuoteText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(fullQuoteText))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setLights(android.graphics.Color.parseColor("#FFD700"), 1000, 1000)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .build()

            notificationManager.notify(202, notification)
        }

        fun getNotificationHistory(context: Context): List<String> {
            val sharedPref = SecurePrefs.getSecurePrefs(context, "app_secure_metrics")
            val raw = sharedPref.getString("notification_history_v2", "") ?: ""
            if (raw.isBlank()) return emptyList()
            // Split by separator
            return raw.split("###_###").filter { it.isNotBlank() }
        }

        fun addNotificationToHistory(context: Context, quoteText: String) {
            val history = getNotificationHistory(context).toMutableList()
            if (!history.contains(quoteText)) {
                history.add(0, quoteText)
                val trimmed = if (history.size > 30) history.take(30) else history
                val sharedPref = SecurePrefs.getSecurePrefs(context, "app_secure_metrics")
                sharedPref.edit().putString("notification_history_v2", trimmed.joinToString("###_###")).apply()
            }
        }

        fun rescheduleNotification(context: Context, hourOfDelivery: Int, isEnabled: Boolean) {
            val alarmManager = try {
                context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            } catch (t: Throwable) {
                null
            } ?: return

            val sharedPref = SecurePrefs.getSecurePrefs(context, "app_settings")
            val count = try {
                sharedPref.getInt("notification_count_per_day", 1).coerceIn(1, 5)
            } catch (e: Throwable) {
                Integer.parseInt(sharedPref.getString("notification_count_per_day", "1") ?: "1").coerceIn(1, 5)
            }

            // Cancel any potential existing scheduled alarms (up to 10 matching requests)
            for (i in 0 until 10) {
                val intent = Intent(context, DailyNotificationReceiver::class.java)
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    1001 + i,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                try {
                    alarmManager.cancel(pendingIntent)
                } catch (t: Throwable) {
                    t.printStackTrace()
                }
            }

            if (!isEnabled) {
                return
            }

            // Distribute & schedule "count" alarms nicely throughout the 24 hour day
            for (i in 0 until count) {
                val intent = Intent(context, DailyNotificationReceiver::class.java).apply {
                    putExtra("alarm_index", i)
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    1001 + i,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                // Divide 24 hours into "count" distributed hourly segments starting from hourOfDelivery
                val targetHour = (hourOfDelivery + i * (24 / count)) % 24

                val calendar = Calendar.getInstance().apply {
                    timeInMillis = System.currentTimeMillis()
                    set(Calendar.HOUR_OF_DAY, targetHour)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    
                    if (timeInMillis <= System.currentTimeMillis()) {
                        add(Calendar.DAY_OF_YEAR, 1)
                    }
                }

                val triggerTime = calendar.timeInMillis

                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerTime,
                            pendingIntent
                        )
                    } else {
                        alarmManager.set(
                            AlarmManager.RTC_WAKEUP,
                            triggerTime,
                            pendingIntent
                        )
                    }
                } catch (e: Throwable) {
                    e.printStackTrace()
                    try {
                        alarmManager.set(
                            AlarmManager.RTC_WAKEUP,
                            triggerTime,
                            pendingIntent
                        )
                    } catch (ex: Throwable) {
                        ex.printStackTrace()
                    }
                }
            }
        }
    }
}
