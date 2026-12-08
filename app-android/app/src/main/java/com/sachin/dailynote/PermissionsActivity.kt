package com.sachin.dailynote

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class PermissionsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_permissions)

        findViewById<Button>(R.id.btnNotif).setOnClickListener {
            if (Build.VERSION.SDK_INT >= 33) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7)
            } else {
                openAppSettings()
            }
        }
        findViewById<Button>(R.id.btnExact).setOnClickListener {
            if (Build.VERSION.SDK_INT >= 31) {
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
            } else {
                openAppSettings()
            }
        }
        findViewById<Button>(R.id.btnFull).setOnClickListener {
            if (Build.VERSION.SDK_INT >= 34) {
                startActivity(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:$packageName")))
            } else {
                openAppSettings()
            }
        }
        findViewById<Button>(R.id.btnBattery).setOnClickListener {
            if (Build.VERSION.SDK_INT >= 23) {
                startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName")))
            }
        }
        findViewById<Button>(R.id.btnTest2).setOnClickListener {
            AlarmScheduler.scheduleIn(this, 0)
            android.widget.Toast.makeText(this, "Alarm in 10 seconds. Lock the screen.", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    private fun openAppSettings() {
        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
    }

    override fun onResume() {
        super.onResume()
        val nm = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        val notifOn = if (Build.VERSION.SDK_INT >= 33)
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        else nm.areNotificationsEnabled()

        val am = getSystemService(ALARM_SERVICE) as AlarmManager
        val exactOn = if (Build.VERSION.SDK_INT >= 31) am.canScheduleExactAlarms() else true

        val pm = getSystemService(POWER_SERVICE) as PowerManager
        val batteryOn = pm.isIgnoringBatteryOptimizations(packageName)

        findViewById<TextView>(R.id.stNotif).text = if (notifOn) "Allowed" else "Not allowed"
        findViewById<TextView>(R.id.stExact).text = if (exactOn) "Allowed" else "Not allowed"
        findViewById<TextView>(R.id.stFull).text = "Open the switch below and allow full screen"
        findViewById<TextView>(R.id.stBattery).text = if (batteryOn) "Unrestricted" else "Restricted"
    }
}
