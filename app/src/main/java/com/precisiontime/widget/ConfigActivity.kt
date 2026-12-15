package com.precisiontime.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * Configuration Activity
 * Активити настроек виджета
 */
class ConfigActivity : AppCompatActivity() {

    private lateinit var prefs: WidgetPreferences
    private lateinit var ntpSync: NTPTimeSync

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_config)

        prefs = WidgetPreferences(this)
        ntpSync = NTPTimeSync(this)
        ntpSync.loadFromPreferences()

        setupViews()
        loadSettings()
        updateLastSyncText()
    }

    private fun setupViews() {
        // Time Format
        val timeFormatGroup = findViewById<RadioGroup>(R.id.time_format_group)
        timeFormatGroup.setOnCheckedChangeListener { _, checkedId ->
            prefs.is24HourFormat = (checkedId == R.id.format_24h)
            updateWidget()
        }

        // Show Seconds
        val showSecondsSwitch = findViewById<SwitchMaterial>(R.id.show_seconds_switch)
        showSecondsSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.showSeconds = isChecked
            updateWidget()
        }

        // Show Date
        val showDateSwitch = findViewById<SwitchMaterial>(R.id.show_date_switch)
        showDateSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.showDate = isChecked
            updateWidget()
        }

        // AOD Mode
        val aodModeSwitch = findViewById<SwitchMaterial>(R.id.aod_mode_switch)
        aodModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.aodMode = isChecked
            updateWidget()
        }

        // Battery Saver
        val batterySaverSwitch = findViewById<SwitchMaterial>(R.id.battery_saver_switch)
        batterySaverSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.batterySaver = isChecked
            updateWidget()
        }

        // Sync Interval
        val syncIntervalGroup = findViewById<RadioGroup>(R.id.sync_interval_group)
        syncIntervalGroup.setOnCheckedChangeListener { _, checkedId ->
            prefs.syncInterval = when (checkedId) {
                R.id.sync_1h -> 1
                R.id.sync_6h -> 6
                R.id.sync_24h -> 24
                else -> 1
            }
        }

        // Sync Button
        val syncButton = findViewById<MaterialButton>(R.id.sync_button)
        syncButton.setOnClickListener {
            performSync()
        }
    }

    private fun loadSettings() {
        // Time Format
        val timeFormatGroup = findViewById<RadioGroup>(R.id.time_format_group)
        timeFormatGroup.check(if (prefs.is24HourFormat) R.id.format_24h else R.id.format_12h)

        // Switches
        findViewById<SwitchMaterial>(R.id.show_seconds_switch).isChecked = prefs.showSeconds
        findViewById<SwitchMaterial>(R.id.show_date_switch).isChecked = prefs.showDate
        findViewById<SwitchMaterial>(R.id.aod_mode_switch).isChecked = prefs.aodMode
        findViewById<SwitchMaterial>(R.id.battery_saver_switch).isChecked = prefs.batterySaver

        // Sync Interval
        val syncIntervalGroup = findViewById<RadioGroup>(R.id.sync_interval_group)
        syncIntervalGroup.check(when (prefs.syncInterval) {
            1 -> R.id.sync_1h
            6 -> R.id.sync_6h
            24 -> R.id.sync_24h
            else -> R.id.sync_1h
        })
    }

    private fun updateWidget() {
        val appWidgetManager = AppWidgetManager.getInstance(this)
        val thisWidget = ComponentName(this, TimeWidgetProvider::class.java)
        val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)

        val intent = Intent(this, TimeWidgetProvider::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, appWidgetIds)
        }
        sendBroadcast(intent)
    }

    private fun performSync() {
        val syncButton = findViewById<MaterialButton>(R.id.sync_button)
        val statusText = findViewById<TextView>(R.id.status_text)

        syncButton.isEnabled = false
        statusText.text = getString(R.string.syncing)

        lifecycleScope.launch {
            val success = ntpSync.synchronize()

            runOnUiThread {
                syncButton.isEnabled = true

                if (success) {
                    statusText.text = getString(R.string.sync_success)
                    Toast.makeText(
                        this@ConfigActivity,
                        R.string.sync_success,
                        Toast.LENGTH_SHORT
                    ).show()
                    updateLastSyncText()
                    updateWidget()
                } else {
                    statusText.text = getString(R.string.sync_failed)
                    Toast.makeText(
                        this@ConfigActivity,
                        R.string.sync_failed,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun updateLastSyncText() {
        val lastSyncText = findViewById<TextView>(R.id.last_sync_text)
        val lastSync = ntpSync.getLastSyncTime()

        if (lastSync > 0) {
            val formatter = SimpleDateFormat("HH:mm:ss, MMM d", Locale.getDefault())
            val timeString = formatter.format(Date(lastSync))
            lastSyncText.text = getString(R.string.last_sync, timeString)
        } else {
            lastSyncText.text = getString(R.string.last_sync, "Never")
        }
    }
}
