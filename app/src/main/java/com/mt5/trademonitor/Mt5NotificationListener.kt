package com.mt5.trademonitor

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class Mt5NotificationListener : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {

        // فقط اعلان‌های MetaTrader 5
        if (sbn.packageName != "net.metaquotes.metatrader5") {
            return
        }

        val extras = sbn.notification.extras

        val title = extras.getCharSequence("android.title")
            ?.toString() ?: ""

        val text = extras.getCharSequence("android.text")
            ?.toString() ?: ""

        val bigText = extras.getCharSequence("android.bigText")
            ?.toString() ?: ""

        val notificationText = listOf(title, text, bigText)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString("\n")

        if (notificationText.isBlank()) return

        val preferences = getSharedPreferences(
            "mt5_notifications",
            MODE_PRIVATE
        )

        val key = "${sbn.postTime}_${sbn.id}"

        // جلوگیری از ثبت تکراری
        if (preferences.contains(key)) return

        preferences.edit()
            .putString(key, notificationText)
            .apply()

        Log.d("MT5_MONITOR", notificationText)
    }
}
