package com.precisiontime.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.RemoteViews
import android.view.View
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * Time Widget Provider
 * Провайдер виджета времени
 */
class TimeWidgetProvider : AppWidgetProvider() {

    companion object {
        private const val ACTION_UPDATE_TIME = "com.precisiontime.widget.UPDATE_TIME"
        private const val ACTION_SYNC_TIME = "com.precisiontime.widget.SYNC_TIME"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val handler = Handler(Looper.getMainLooper())
    private var updateRunnable: Runnable? = null

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        when (intent.action) {
            ACTION_UPDATE_TIME -> {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val thisWidget = ComponentName(context, TimeWidgetProvider::class.java)
                val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
                onUpdate(context, appWidgetManager, appWidgetIds)
            }
            ACTION_SYNC_TIME -> {
                syncTime(context)
            }
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        // Первая синхронизация при включении виджета
        syncTime(context)
        // Запускаем периодические обновления
        scheduleUpdates(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        // Останавливаем обновления
        updateRunnable?.let { handler.removeCallbacks(it) }
    }

    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val prefs = WidgetPreferences(context)
        val ntpSync = NTPTimeSync(context)
        ntpSync.loadFromPreferences()

        // Получаем точное время
        val preciseTime = ntpSync.getPreciseTime()
        val calendar = Calendar.getInstance().apply {
            timeInMillis = preciseTime
        }

        // Создаем RemoteViews
        val views = RemoteViews(context.packageName, R.layout.widget_time)

        // Форматируем время
        val timeFormat = if (prefs.is24HourFormat) "HH:mm" else "hh:mm"
        val timeFormatter = SimpleDateFormat(timeFormat, Locale.getDefault())
        val timeString = timeFormatter.format(calendar.time)

        views.setTextViewText(R.id.widget_time, timeString)

        // Секунды
        if (prefs.showSeconds) {
            val seconds = String.format(":%02d", calendar.get(Calendar.SECOND))
            views.setTextViewText(R.id.widget_seconds, seconds)
            views.setViewVisibility(R.id.widget_seconds, View.VISIBLE)
        } else {
            views.setViewVisibility(R.id.widget_seconds, View.GONE)
        }

        // Дата
        if (prefs.showDate) {
            val dateFormatter = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
            val dateString = dateFormatter.format(calendar.time)
            views.setTextViewText(R.id.widget_date, dateString)
            views.setViewVisibility(R.id.widget_date, View.VISIBLE)
        } else {
            views.setViewVisibility(R.id.widget_date, View.GONE)
        }

        // Статус синхронизации
        val lastSync = ntpSync.getLastSyncTime()
        if (lastSync > 0) {
            val timeSinceSync = System.currentTimeMillis() - lastSync
            val syncStatus = when {
                timeSinceSync < 60000 -> "● Synced"  // Зеленый индикатор
                timeSinceSync < 3600000 -> "● ${timeSinceSync / 60000}m ago"
                else -> "● ${timeSinceSync / 3600000}h ago"
            }
            views.setTextViewText(R.id.widget_sync_status, syncStatus)
        } else {
            views.setTextViewText(R.id.widget_sync_status, "○ No sync")
        }

        // Настройка кликов
        val configIntent = Intent(context, ConfigActivity::class.java)
        val configPendingIntent = PendingIntent.getActivity(
            context, 0, configIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_time, configPendingIntent)

        // Обновляем виджет
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun scheduleUpdates(context: Context) {
        val prefs = WidgetPreferences(context)
        val updateInterval = prefs.getUpdateInterval()

        updateRunnable?.let { handler.removeCallbacks(it) }

        updateRunnable = object : Runnable {
            override fun run() {
                val intent = Intent(context, TimeWidgetProvider::class.java).apply {
                    action = ACTION_UPDATE_TIME
                }
                context.sendBroadcast(intent)

                handler.postDelayed(this, updateInterval)
            }
        }

        handler.post(updateRunnable!!)
    }

    private fun syncTime(context: Context) {
        scope.launch {
            val ntpSync = NTPTimeSync(context)
            val success = ntpSync.synchronize()

            if (success) {
                // Обновляем виджет после синхронизации
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val thisWidget = ComponentName(context, TimeWidgetProvider::class.java)
                val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
                onUpdate(context, appWidgetManager, appWidgetIds)
            }
        }
    }
}
