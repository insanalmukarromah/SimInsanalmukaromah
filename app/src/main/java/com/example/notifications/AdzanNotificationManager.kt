package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.remote.PrayerJadwalDto
import com.example.domain.PrayerTimeHelper
import java.util.Calendar

enum class AdzanPrayer(
    val key: String,
    val label: String,
    val requestCode: Int
) {
    SUBUH("subuh", "Subuh", 2101),
    SYURUQ("terbit", "Syuruq", 2102),
    DZUHUR("dzuhur", "Dzuhur", 2103),
    ASHAR("ashar", "Ashar", 2104),
    MAGHRIB("maghrib", "Maghrib", 2105),
    ISYA("isya", "Isya", 2106)
}

data class AdzanSettings(
    val masterEnabled: Boolean = false,
    val enabledPrayerKeys: Set<String> = AdzanPrayer.entries.map { it.key }.toSet()
)

data class ScheduledAdzanSlot(
    val prayer: AdzanPrayer,
    val timeText: String,
    val triggerAtMillis: Long
)

class AdzanPreferencesStore(context: Context? = null) {
    private val prefs = context?.applicationContext?.getSharedPreferences(
        "adzan_notification_prefs",
        Context.MODE_PRIVATE
    )

    fun loadSettings(): AdzanSettings {
        val p = prefs ?: return AdzanSettings()
        val defaultKeys = AdzanPrayer.entries.map { it.key }.toSet()
        val stored = p.getStringSet(KEY_ENABLED_PRAYERS, defaultKeys) ?: defaultKeys
        return AdzanSettings(
            masterEnabled = p.getBoolean(KEY_MASTER_ENABLED, false),
            enabledPrayerKeys = stored.toSet()
        )
    }

    fun saveSettings(settings: AdzanSettings) {
        prefs?.edit()
            ?.putBoolean(KEY_MASTER_ENABLED, settings.masterEnabled)
            ?.putStringSet(KEY_ENABLED_PRAYERS, settings.enabledPrayerKeys)
            ?.apply()
    }

    private companion object {
        const val KEY_MASTER_ENABLED = "master_enabled"
        const val KEY_ENABLED_PRAYERS = "enabled_prayers"
    }
}

object AdzanNotificationManager {
    const val CHANNEL_ID = "adzan_kemenag_channel"
    const val EXTRA_PRAYER_KEY = "extra_prayer_key"
    const val EXTRA_PRAYER_LABEL = "extra_prayer_label"
    const val EXTRA_TIME_TEXT = "extra_time_text"
    const val EXTRA_CITY_NAME = "extra_city_name"

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) != null) return
            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Notifikasi Adzan & Waktu Sholat",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Pengingat waktu sholat Subuh, Syuruq, Dzuhur, Ashar, Maghrib, dan Isya (Kemenag RI)."
                enableVibration(true)
                setSound(soundUri, attrs)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun buildAdzanTriggerSchedule(
        jadwal: PrayerJadwalDto,
        enabledKeys: Set<String>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<ScheduledAdzanSlot> {
        val baseCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return AdzanPrayer.entries
            .filter { it.key in enabledKeys }
            .mapNotNull { prayer ->
                val rawTime = when (prayer) {
                    AdzanPrayer.SUBUH -> jadwal.subuh
                    AdzanPrayer.SYURUQ -> jadwal.terbit
                    AdzanPrayer.DZUHUR -> jadwal.dzuhur
                    AdzanPrayer.ASHAR -> jadwal.ashar
                    AdzanPrayer.MAGHRIB -> jadwal.maghrib
                    AdzanPrayer.ISYA -> jadwal.isya
                }
                val mins = PrayerTimeHelper.parseMinutesOfDay(rawTime) ?: return@mapNotNull null
                val targetCal = (baseCal.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, mins / 60)
                    set(Calendar.MINUTE, mins % 60)
                    if (timeInMillis <= nowMillis + 15_000L) {
                        add(Calendar.DAY_OF_MONTH, 1)
                    }
                }
                ScheduledAdzanSlot(
                    prayer = prayer,
                    timeText = rawTime,
                    triggerAtMillis = targetCal.timeInMillis
                )
            }
    }

    fun syncAlarms(
        context: Context,
        jadwal: PrayerJadwalDto?,
        cityName: String,
        settings: AdzanSettings
    ): Int {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelAllAlarms(context, alarmManager)

        if (!settings.masterEnabled || jadwal == null || !hasNotificationPermission(context)) {
            return 0
        }

        val triggers = buildAdzanTriggerSchedule(jadwal, settings.enabledPrayerKeys)
        triggers.forEach { slot ->
            val intent = Intent(context, AdzanAlarmReceiver::class.java).apply {
                putExtra(EXTRA_PRAYER_KEY, slot.prayer.key)
                putExtra(EXTRA_PRAYER_LABEL, slot.prayer.label)
                putExtra(EXTRA_TIME_TEXT, slot.timeText)
                putExtra(EXTRA_CITY_NAME, cityName)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                slot.prayer.requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, slot.triggerAtMillis, pi)
        }
        return triggers.size
    }

    private fun cancelAllAlarms(context: Context, alarmManager: AlarmManager) {
        AdzanPrayer.entries.forEach { prayer ->
            val intent = Intent(context, AdzanAlarmReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                prayer.requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                alarmManager.cancel(pi)
                pi.cancel()
            }
        }
    }

    fun showAdzanNotification(
        context: Context,
        prayerKey: String,
        prayerLabel: String,
        timeText: String,
        cityName: String
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (prayerKey == AdzanPrayer.SYURUQ.key) {
            "Waktu Syuruq ($timeText) — Kemenag RI"
        } else {
            "Adzan $prayerLabel ($timeText) — Kemenag RI"
        }
        val body = if (prayerKey == AdzanPrayer.SYURUQ.key) {
            "Matahari terbit (Syuruq) untuk wilayah $cityName telah tiba."
        } else {
            "Telah masuk waktu sholat $prayerLabel untuk wilayah $cityName. Mari tunaikan sholat tepat waktu."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.logo_insan_al_mukaromah)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        val notifId = AdzanPrayer.entries.firstOrNull { it.key == prayerKey }?.requestCode ?: 2199
        try {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        } catch (_: SecurityException) {
            // Ignored if permission was revoked at runtime
        }
    }
}
