package com.precisiontime.widget

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.commons.net.ntp.NTPUDPClient
import org.apache.commons.net.ntp.TimeInfo
import java.net.InetAddress

/**
 * NTP Time Synchronization Service
 * Синхронизация с атомными часами через NTP серверы
 */
class NTPTimeSync(private val context: Context) {

    companion object {
        private const val TAG = "NTPTimeSync"

        // Список NTP серверов (используем надежные источники)
        private val NTP_SERVERS = listOf(
            "time.google.com",      // Google
            "time.cloudflare.com",  // Cloudflare
            "pool.ntp.org",         // NTP Pool
            "time.nist.gov",        // NIST
            "time.windows.com"      // Microsoft
        )

        private const val TIMEOUT_MS = 5000
    }

    private var timeOffset: Long = 0L
    private var lastSyncTime: Long = 0L

    /**
     * Получить точное время с учетом смещения от NTP
     */
    fun getPreciseTime(): Long {
        return System.currentTimeMillis() + timeOffset
    }

    /**
     * Получить время последней синхронизации
     */
    fun getLastSyncTime(): Long = lastSyncTime

    /**
     * Синхронизировать время с NTP сервером
     */
    suspend fun synchronize(): Boolean = withContext(Dispatchers.IO) {
        val client = NTPUDPClient()
        client.defaultTimeout = TIMEOUT_MS

        try {
            client.open()

            // Пробуем подключиться к серверам по очереди
            for (server in NTP_SERVERS) {
                try {
                    Log.d(TAG, "Attempting to sync with $server")
                    val address = InetAddress.getByName(server)
                    val info: TimeInfo = client.getTime(address)

                    info.computeDetails()
                    val offset = info.offset ?: 0L

                    // Обновляем смещение времени
                    timeOffset = offset
                    lastSyncTime = System.currentTimeMillis()

                    // Сохраняем в SharedPreferences
                    saveToPreferences()

                    Log.i(TAG, "Successfully synced with $server. Offset: ${offset}ms")
                    return@withContext true

                } catch (e: Exception) {
                    Log.w(TAG, "Failed to sync with $server: ${e.message}")
                    continue
                }
            }

            Log.e(TAG, "All NTP servers failed")
            return@withContext false

        } catch (e: Exception) {
            Log.e(TAG, "NTP sync error: ${e.message}", e)
            return@withContext false
        } finally {
            client.close()
        }
    }

    /**
     * Загрузить сохраненное смещение
     */
    fun loadFromPreferences() {
        val prefs = context.getSharedPreferences("ntp_prefs", Context.MODE_PRIVATE)
        timeOffset = prefs.getLong("time_offset", 0L)
        lastSyncTime = prefs.getLong("last_sync", 0L)
    }

    /**
     * Сохранить смещение
     */
    private fun saveToPreferences() {
        val prefs = context.getSharedPreferences("ntp_prefs", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putLong("time_offset", timeOffset)
            putLong("last_sync", lastSyncTime)
            apply()
        }
    }
}
