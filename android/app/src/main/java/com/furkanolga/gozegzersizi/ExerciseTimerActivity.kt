package com.furkanolga.gozegzersizi

import android.app.Activity
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.app.Notification
import android.media.AudioManager
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.min
import kotlin.random.Random

class ExerciseTimerActivity : Activity() {

    companion object {
        const val EXTRA_FORCE_BONUS = "extra_force_bonus"
    }

    private val handler = Handler(Looper.getMainLooper())
    private var hasBonus = false
    private var bonusCard: ExerciseCard? = null

    private var currentStage = 1
    private var stageTotal = 25
    private var remaining = 25

    private lateinit var eyebrowView: TextView
    private lateinit var titleView: TextView
    private lateinit var countdownView: TextView
    private lateinit var bodyView: TextView
    private lateinit var hintView: TextView
    private lateinit var progressTrack: FrameLayout
    private lateinit var progressFill: FrameLayout

    private val tickRunnable = object : Runnable {
        override fun run() {
            remaining -= 1

            if (remaining > 0) {
                countdownView.text = remaining.toString()
                updateProgressBar()
                handler.postDelayed(this, 1000L)
                return
            }

            // 1. Asama (tam 25 sn: 5 sn hazirlik + 20 sn odak) tamamlandi:
            // Yeni egzersiz gelse de gelmese de mutlaka bildirim sesi ve bildirim gonder!
            if (currentStage == 1 && remaining == 0) {
                playNotificationChime()

                if (hasBonus && bonusCard != null) {
                    val bonus = bonusCard!!
                    postCompletionNotification(
                        "20-20-20 Tamamlandı • Ek Egzersiz: ${bonus.title}",
                        "Şimdi 20 saniyelik ek egzersiz başladı."
                    )

                    currentStage = 2
                    stageTotal = 20
                    remaining = 20

                    val skyBlue = Color.parseColor("#8CD1FA")
                    eyebrowView.text = bonus.eyebrow
                    eyebrowView.setTextColor(skyBlue)
                    titleView.text = bonus.title
                    countdownView.text = remaining.toString()
                    countdownView.setTextColor(skyBlue)
                    bodyView.text = bonus.body
                    hintView.text = "Ek egzersiz aktif. İsterseniz Atla düğmesiyle hemen kapatabilirsiniz."
                    progressFill.background = roundedRect(skyBlue, dp(4))
                    updateProgressBar(resetZero = true)

                    handler.postDelayed(this, 1000L)
                    return
                } else {
                    postCompletionNotification(
                        "Göz Egzersizi Tamamlandı",
                        "Harika! Gözleriniz dinlendi, çalışmaya dönebilirsiniz."
                    )
                    countdownView.text = "✓"
                    hintView.text = "Harika! Gözleriniz dinlendi, çalışmaya dönebilirsiniz."
                    updateProgressBar(forceFull = true)
                    handler.postDelayed(this, 1000L)
                    return
                }
            }

            if (currentStage == 2 && remaining == 0) {
                playNotificationChime()
                postCompletionNotification(
                    "Ek Egzersiz Tamamlandı",
                    "Gözleriniz dinlendi, çalışmaya dönebilirsiniz."
                )
                countdownView.text = "✓"
                hintView.text = "Harika! Gözleriniz dinlendi, çalışmaya dönebilirsiniz."
                updateProgressBar(forceFull = true)
                handler.postDelayed(this, 1000L)
                return
            }

            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Bildirim cubugundaki bekleyen uyariyi temizle
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(ScreenTimerService.NOTIF_ID_ALERT)

        val forceBonus = intent?.getBooleanExtra(EXTRA_FORCE_BONUS, false) ?: false
        hasBonus = if (forceBonus) true else (Random.nextInt(100) < 50)
        bonusCard = if (hasBonus) ExerciseRepository.pickNonRepeatingBonus(this) else null

        // 1. Asama HER ZAMAN tam 25 saniye (5 sn hazirlik + 20 sn uzak odak)
        stageTotal = 25
        remaining = stageTotal

        buildCardUi()
        playNotificationChime()
        handler.postDelayed(tickRunnable, 1000L)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun buildCardUi() {
        val dm = resources.displayMetrics
        val cardWidthPx = min((dm.widthPixels * 0.90f).toInt(), dp(440))

        val root = FrameLayout(this).apply {
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(20), dp(22), dp(18))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(20).toFloat()
                setColor(Color.parseColor("#F5171C24"))
                setStroke(dp(1), Color.parseColor("#30FFFFFF"))
            }
        }

        eyebrowView = TextView(this).apply {
            text = ExerciseRepository.BASE_RULE.eyebrow
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#F5C76B"))
            gravity = Gravity.CENTER
        }
        card.addView(eyebrowView)

        titleView = TextView(this).apply {
            text = ExerciseRepository.BASE_RULE.title
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(2))
        }
        card.addView(titleView)

        countdownView = TextView(this).apply {
            text = remaining.toString()
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 52f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setTextColor(Color.parseColor("#73E0AD"))
            gravity = Gravity.CENTER
        }
        card.addView(countdownView)

        bodyView = TextView(this).apply {
            text = ExerciseRepository.BASE_RULE.body
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            setTextColor(Color.parseColor("#EBEFF5"))
            gravity = Gravity.CENTER
            setLineSpacing(dp(2).toFloat(), 1.08f)
            setPadding(0, dp(4), 0, dp(8))
        }
        card.addView(bodyView)

        hintView = TextView(this).apply {
            text = if (hasBonus) {
                "25 sn sonunda bildirim çalacak ve kısa ek egzersize geçilecek."
            } else {
                "25 sn sonunda bitiş bildirimi ve sesi çalacak."
            }
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
            setTextColor(Color.parseColor("#9EC7F2"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(10))
        }
        card.addView(hintView)

        progressTrack = FrameLayout(this).apply {
            background = roundedRect(Color.parseColor("#2D3542"), dp(4))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(7)
            )
        }
        progressFill = FrameLayout(this).apply {
            background = roundedRect(Color.parseColor("#73E0AD"), dp(4))
            layoutParams = FrameLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT)
        }
        progressTrack.addView(progressFill)
        card.addView(progressTrack)

        val btnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, 0)
        }

        val snoozeBtn = makeActionButton("5 dk Ertele") {
            val s = Intent(this, ScreenTimerService::class.java).apply {
                action = ScreenTimerService.ACTION_SNOOZE_5_MIN
            }
            startForegroundService(s)
            finish()
        }

        val spacer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(12), dp(1))
        }

        val skipBtn = makeActionButton("Atla") {
            finish()
        }

        btnRow.addView(snoozeBtn)
        btnRow.addView(spacer)
        btnRow.addView(skipBtn)
        card.addView(btnRow)

        root.addView(
            card,
            FrameLayout.LayoutParams(cardWidthPx, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER)
        )
        setContentView(root)
    }

    private fun makeActionButton(label: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(10).toFloat()
                setColor(Color.parseColor("#2A313E"))
                setStroke(dp(1), Color.parseColor("#4B5669"))
            }
            layoutParams = LinearLayout.LayoutParams(0, dp(40), 1f)
            setOnClickListener { onClick() }
        }
    }

    private fun updateProgressBar(resetZero: Boolean = false, forceFull: Boolean = false) {
        val totalW = progressTrack.width
        if (totalW <= 0) return
        val newW = when {
            resetZero -> 0
            forceFull -> totalW
            else -> ((stageTotal - remaining).toFloat() / stageTotal.toFloat() * totalW).toInt()
        }
        val lp = progressFill.layoutParams
        lp.width = newW
        progressFill.layoutParams = lp
    }

    private fun playNotificationChime() {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(applicationContext, uri)
            if (ringtone != null) {
                ringtone.play()
                return
            }
        } catch (_: Exception) {
        }
        try {
            val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 65)
            tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 160)
            handler.postDelayed({ tg.release() }, 280L)
        } catch (_: Exception) {
        }
    }

    private fun postCompletionNotification(title: String, body: String) {
        try {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val n = Notification.Builder(this, ScreenTimerService.CHANNEL_ALERT)
                .setSmallIcon(R.drawable.ic_eye_notif)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setTimeoutAfter(5000L)
                .build()
            nm.notify(ScreenTimerService.NOTIF_ID_ALERT + 1, n)
        } catch (_: Exception) {
        }
    }

    private fun roundedRect(color: Int, radiusPx: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusPx.toFloat()
            setColor(color)
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}
