package com.example.hackathon.data.permission

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

object PermissionManager {

  fun getRequiredPermissions(): Array<String> = buildList {
    add(Manifest.permission.CAMERA)
    add(Manifest.permission.RECORD_AUDIO)
    add(Manifest.permission.ACCESS_FINE_LOCATION)
    add(Manifest.permission.ACCESS_COARSE_LOCATION)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      add(Manifest.permission.POST_NOTIFICATIONS)
    }
  }.toTypedArray()

  fun hasPermission(context: Context, permission: String): Boolean {
    return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
  }

  fun hasAllPermissions(context: Context): Boolean {
    return getRequiredPermissions().all { hasPermission(context, it) }
  }

  fun hasLocationPermission(context: Context): Boolean {
    return hasPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ||
      hasPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
  }

  fun hasAudioPermission(context: Context): Boolean {
    return hasPermission(context, Manifest.permission.RECORD_AUDIO)
  }

  fun hasCameraPermission(context: Context): Boolean {
    return hasPermission(context, Manifest.permission.CAMERA)
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      hasPermission(context, Manifest.permission.POST_NOTIFICATIONS)
    } else {
      true
    }
  }

  fun hasSmsPermission(context: Context): Boolean {
    return hasPermission(context, Manifest.permission.SEND_SMS)
  }

  fun hasExactAlarmPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
    return alarmManager.canScheduleExactAlarms()
  }
}
