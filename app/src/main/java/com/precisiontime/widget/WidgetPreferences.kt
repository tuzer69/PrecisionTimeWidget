package com.precisiontime.widget

import android.content.Context
import android.content.SharedPreferences

/**
 * Widget preferences manager
 * Управление настройками виджета
 */
class WidgetPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TIME_FORMAT_24H = "time_format_24h"
        private const val KEY_SHOW_SECONDS = "show_seconds"
        private const val KEY_SHOW_DATE = "show_date"
        private const val KEY_AOD_MODE = "aod_mode"
        private const val KEY_BATTERY_SAVER = "battery_saver"
        private const val KEY_SYNC_INTERVAL = "sync_interval"
    }

    // Time format (true = 24h, false = 12h)
    var is24HourFormat: Boolean
        get() = prefs.getBoolean(KEY_TIME_FORMAT_24H, true)
        set(value) = prefs.edit().putBoolean(KEY_TIME_FORMAT_24H, value).apply()

    // Show seconds
    var showSeconds: Boolean
        get() = prefs.getBoolean(KEY_SHOW_SECONDS, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_SECONDS, value).apply()

    // Show date
    var showDate: Boolean
        get() = prefs.getBoolean(KEY_SHOW_DATE, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_DATE, value).apply()

    // Always-On Display mode
    var aodMode: Boolean
        get() = prefs.getBoolean(KEY_AOD_MODE, false)
        set(value) = prefs.edit().putBoolean(KEY_AOD_MODE, value).apply()

    // Battery saver mode
    var batterySaver: Boolean
        get() = prefs.getBoolean(KEY_BATTERY_SAVER, true)
        set(value) = prefs.edit().putBoolean(KEY_BATTERY_SAVER, value).apply()

    // Sync interval in hours
    var syncInterval: Int
        get() = prefs.getInt(KEY_SYNC_INTERVAL, 1)
        set(value) = prefs.edit().putInt(KEY_SYNC_INTERVAL, value).apply()

    /**
     * Get update interval in milliseconds based on settings
     */
    fun getUpdateInterval(): Long {
        return when {
            aodMode && batterySaver -> 60000L  // AOD + battery saver: 1 minute
            aodMode -> 1000L                    // AOD: 1 second
            showSeconds -> 1000L                // Show seconds: 1 second
            else -> 60000L                      // Default: 1 minute
        }
    }

    /**
     * Get sync interval in milliseconds
     */
    fun getSyncIntervalMs(): Long {
        return syncInterval * 60L * 60L * 1000L  // hours to milliseconds
    }
}
