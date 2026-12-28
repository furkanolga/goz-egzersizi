package com.furkanolga.gozegzersizi

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.drawable.Icon
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager

class ScreenTimerService : Service() {

    companion object {
        const val INTERVAL_SECONDS = 1200 // 20 dakika kesintisiz aktif ekran suresi

        const val CHANNEL_STATUS = "goz_status_channel"
        const val CHANNEL_ALERT = "goz_alert_channel"
        const val NOTIF_ID_STATUS = 1001
        const val NOTIF_ID_ALERT = 1002

        const val ACTION_START_OR_RESUME = "com.furkanolga.gozegzersizi.START_OR_RESUME"
        const val ACTION_PAUSE = "com.furkanolga.gozegzersizi.PAUSE"
        const val ACTION_TOGGLE_PAUSE = "com.furkanolga.gozegzersizi.TOGGLE_PAUSE"
        const val ACTION_RESET = "com.furkanolga.gozegzersizi.RESET"
        const val ACTION_SNOOZE_5_MIN = "com.furkanolga.gozegzersizi.SNOOZE_5_MIN"
        const val ACTION_TEST_NOW = "com.furkanolga.gozegzersizi.TEST_NOW"
        const val ACTION_STOP_SERVICE = "com.furkanolga.gozegzersizi.STOP_SERVICE"

        const val BROADCAST_TICK = "com.furkanolga.gozegzersizi.TICK"
        const val EXTRA_ACTIVE_SEC = "extra_active_sec"
        const val EXTRA_IS_PAUSED = "extra_is_paused"
        const val EXTRA_IS_RUNNING = "extra_is_running"

        @Volatile
        var isRunning: Boolean = false
            private set

        @Volatile
        var isPaused: Boolean = false
            private set

        @Volatile
        var activeSeconds: Int = 0
            private set
    }

    private val handler = Handler(Looper.getMainLooper())
    private var isTickerScheduled = false

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (!isRunning || isPaused || !isScreenInteractive()) {
                isTickerScheduled = false
                return
            }

            activeSeconds += 1
            broadcastState()

            if (activeSeconds % 60 == 0) {
                updateForegroundStatusNotification()
            }

            if (activeSeconds >= INTERVAL_SECONDS) {
                activeSeconds = 0
                updateForegroundStatusNotification()
                triggerEyeBreakAlert(forceBonus = false)
            }

            handler.postDelayed(this, 1000L)
        }
    }

    private val screenStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    // Ekran kapandiginda sayaci durdur ve sifirla: cepte pil tuketmez ve otmez
                    stopTicker()
                    activeSeconds = 0
                    broadcastState()
                }
                Intent.ACTION_SCREEN_ON -> {
                    if (isRunning && !isPaused) {
                        activeSeconds = 0
                        updateForegroundStatusNotification()
                        startTickerIfNeeded()
                        broadcastState()
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        registerReceiver(screenStateReceiver, filter)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_START_OR_RESUME

        when (action) {
            ACTION_STOP_SERVICE -> {
                stopTicker()
                isRunning = false
                isPaused = false
                activeSeconds = 0
                broadcastState()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_PAUSE -> {
                isPaused = true
                stopTicker()
            }
            ACTION_TOGGLE_PAUSE -> {
                isPaused = !isPaused
                if (isPaused) stopTicker() else startTickerIfNeeded()
            }
            ACTION_RESET -> {
                activeSeconds = 0
                isPaused = false
                startTickerIfNeeded()
            }
            ACTION_SNOOZE_5_MIN -> {
                // 20 dk - 5 dk = 15 dk (900 sn) noktasina cekerek 5 dk aktif kullanim sonra uyarir
                activeSeconds = INTERVAL_SECONDS - 300
                isPaused = false
                cancelAlertNotification()
                startTickerIfNeeded()
            }
            ACTION_TEST_NOW -> {
                triggerEyeBreakAlert(forceBonus = true)
            }
            else -> {
                isPaused = false
            }
        }

        if (!isRunning) {
            isRunning = true
            val notif = buildStatusNotification()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIF_ID_STATUS,
                    notif,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(NOTIF_ID_STATUS, notif)
            }
        } else {
            updateForegroundStatusNotification()
        }

        if (!isPaused && isScreenInteractive()) {
            startTickerIfNeeded()
        }
        broadcastState()

        return START_STICKY
    }

    override fun onDestroy() {
        stopTicker()
        isRunning = false
        broadcastState()
        try {
            unregisterReceiver(screenStateReceiver)
        } catch (_: Exception) {
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startTickerIfNeeded() {
        if (!isTickerScheduled && isRunning && !isPaused && isScreenInteractive()) {
            isTickerScheduled = true
            handler.postDelayed(tickRunnable, 1000L)
        }
    }

    private fun stopTicker() {
        isTickerScheduled = false
        handler.removeCallbacks(tickRunnable)
    }

    private fun isScreenInteractive(): Boolean {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isInteractive
    }

    private fun createNotificationChannels() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val statusChannel = NotificationChannel(
            CHANNEL_STATUS,
            "Aktif Ekran Sayacı (Sessiz)",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Ekran açıkken 20 dakikalık göz molası sayacını arka planda korur."
            setShowBadge(false)
        }

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val alertChannel = NotificationChannel(
            CHANNEL_ALERT,
            "Göz Egzersizi Hatırlatmaları",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "20 dakikalık aktif ekran süresi dolduğunda hafif sesli bildirim gönderir."
            enableVibration(true)
            vibrationPattern = longArrayOf(0L, 120L)
            setSound(soundUri, audioAttrs)
        }

        nm.createNotificationChannel(statusChannel)
        nm.createNotificationChannel(alertChannel)
    }

    private fun buildStatusNotification(): Notification {
        val openMainIntent = Intent(this, MainActivity::class.java)
        val mainPending = PendingIntent.getActivity(
            this,
            0,
            openMainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleIntent = Intent(this, ScreenTimerService::class.java).apply {
            action = ACTION_TOGGLE_PAUSE
        }
        val togglePending = PendingIntent.getService(
            this,
            1,
            toggleIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val testIntent = Intent(this, ScreenTimerService::class.java).apply {
            action = ACTION_TEST_NOW
        }
        val testPending = PendingIntent.getService(
            this,
            2,
            testIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val minutesDone = activeSeconds / 60
        val statusText = if (isPaused) {
            "Duraklatıldı (Film ve okuma modu)"
        } else {
            "Ekran açıkken sayıyor: $minutesDone / 20 dk"
        }
        val toggleLabel = if (isPaused) "Devam Et" else "Duraklat"

        val actionIcon = Icon.createWithResource(this, R.drawable.ic_eye_notif)

        return Notification.Builder(this, CHANNEL_STATUS)
            .setSmallIcon(R.drawable.ic_eye_notif)
            .setContentTitle("Göz Egzersizi Koruması")
            .setContentText(statusText)
            .setContentIntent(mainPending)
            .setOngoing(true)
            .addAction(Notification.Action.Builder(actionIcon, toggleLabel, togglePending).build())
            .addAction(Notification.Action.Builder(actionIcon, "Test Et", testPending).build())
            .build()
    }

    private fun updateForegroundStatusNotification() {
        if (!isRunning) return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID_STATUS, buildStatusNotification())
    }

    private fun triggerEyeBreakAlert(forceBonus: Boolean) {
        val timerIntent = Intent(this, ExerciseTimerActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(ExerciseTimerActivity.EXTRA_FORCE_BONUS, forceBonus)
        }

        val fullScreenPending = PendingIntent.getActivity(
            this,
            10,
            timerIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(this, ScreenTimerService::class.java).apply {
            action = ACTION_SNOOZE_5_MIN
        }
        val snoozePending = PendingIntent.getService(
            this,
            11,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val actionIcon = Icon.createWithResource(this, R.drawable.ic_eye_notif)

        val alertNotif = Notification.Builder(this, CHANNEL_ALERT)
            .setSmallIcon(R.drawable.ic_eye_notif)
            .setContentTitle("Göz Egzersizi Zamanı (20-20-20)")
            .setContentText("25 saniyelik sayacı açmak için dokunun. Yaklaşık 6 metre uzağa odaklanın.")
            .setContentIntent(fullScreenPending)
            .setFullScreenIntent(fullScreenPending, true)
            .setAutoCancel(true)
            .addAction(Notification.Action.Builder(actionIcon, "5 dk Ertele", snoozePending).build())
            .build()

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID_ALERT, alertNotif)

        // Uygulama on plandaysa veya sistem izin veriyorsa sayac kartini dogrudan ac
        try {
            startActivity(timerIntent)
        } catch (_: Exception) {
        }
    }

    private fun cancelAlertNotification() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(NOTIF_ID_ALERT)
    }

    private fun broadcastState() {
        val b = Intent(BROADCAST_TICK).apply {
            setPackage(packageName)
            putExtra(EXTRA_ACTIVE_SEC, activeSeconds)
            putExtra(EXTRA_IS_PAUSED, isPaused)
            putExtra(EXTRA_IS_RUNNING, isRunning)
        }
        sendBroadcast(b)
    }
}
