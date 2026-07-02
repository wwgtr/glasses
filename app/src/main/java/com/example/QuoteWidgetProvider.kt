package com.example

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.widget.RemoteViews

class QuoteWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
        scheduleNextUpdate(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_UPDATE_HOURLY || intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, QuoteWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId)
            }
            scheduleNextUpdate(context)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        scheduleNextUpdate(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        cancelNextUpdate(context)
    }

    companion object {
        const val ACTION_UPDATE_HOURLY = "com.example.ACTION_UPDATE_HOURLY"

        private fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val quote = try {
                QuotesData.quotes.random()
            } catch (e: Exception) {
                "سِيرَةُ الْمَرْءِ تُنْبِئُ عَنْ سَرِيرَتِهِ."
            }

            val views = RemoteViews(context.packageName, R.layout.quote_widget).apply {
                setTextViewText(R.id.widget_quote_text, quote)
                
                // Clicking the widget opens MainActivity
                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    2002,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_quote_text, pendingIntent)
                setOnClickPendingIntent(R.id.widget_title, pendingIntent)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun scheduleNextUpdate(context: Context) {
            val alarmManager = try {
                context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            } catch (t: Throwable) {
                null
            } ?: return

            val intent = Intent(context, QuoteWidgetProvider::class.java).apply {
                action = ACTION_UPDATE_HOURLY
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                2001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Hourly alarm (60 * 60 * 1000)
            val interval = 60 * 60 * 1000L
            val triggerTime = SystemClock.elapsedRealtime() + interval

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.ELAPSED_REALTIME_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                } else {
                    alarmManager.set(
                        AlarmManager.ELAPSED_REALTIME_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                }
            } catch (e: Throwable) {
                try {
                    alarmManager.set(
                        AlarmManager.ELAPSED_REALTIME_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                } catch (ex: Throwable) {
                    ex.printStackTrace()
                }
            }
        }

        fun cancelNextUpdate(context: Context) {
            val alarmManager = try {
                context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            } catch (t: Throwable) {
                null
            } ?: return

            val intent = Intent(context, QuoteWidgetProvider::class.java).apply {
                action = ACTION_UPDATE_HOURLY
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                2001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            try {
                alarmManager.cancel(pendingIntent)
            } catch (t: Throwable) {
                t.printStackTrace()
            }
        }
    }
}
