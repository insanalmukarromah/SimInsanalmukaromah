package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AdzanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerKey = intent.getStringExtra(AdzanNotificationManager.EXTRA_PRAYER_KEY) ?: "subuh"
        val prayerLabel = intent.getStringExtra(AdzanNotificationManager.EXTRA_PRAYER_LABEL) ?: "Sholat"
        val timeText = intent.getStringExtra(AdzanNotificationManager.EXTRA_TIME_TEXT) ?: "--:--"
        val cityName = intent.getStringExtra(AdzanNotificationManager.EXTRA_CITY_NAME) ?: "KOTA BANDUNG"

        AdzanNotificationManager.showAdzanNotification(
            context = context,
            prayerKey = prayerKey,
            prayerLabel = prayerLabel,
            timeText = timeText,
            cityName = cityName
        )
    }
}
