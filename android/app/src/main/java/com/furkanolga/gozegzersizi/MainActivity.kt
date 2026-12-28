package com.furkanolga.gozegzersizi

import android.Manifest
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.min

class MainActivity : Activity() {

    private lateinit var badgeView: TextView
    private lateinit var elapsedView: TextView
    private lateinit var toggleBtn: Button

    private val tickReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshUi()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()
        buildDashboardUi()

        // Ilk acilista koruma servisi kapaliysa otomatik baslat
        if (!ScreenTimerService.isRunning) {
            sendServiceAction(ScreenTimerService.ACTION_START_OR_RESUME)
        }
    }

    override fun onResume() {
        super.onResume()
        val filter = IntentFilter(ScreenTimerService.BROADCAST_TICK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(tickReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(tickReceiver, filter)
        }
        refreshUi()
    }

    override fun onPause() {
        try {
            unregisterReceiver(tickReceiver)
        } catch (_: Exception) {
        }
        super.onPause()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 2020)
            }
        }
    }

    private fun buildDashboardUi() {
        val dm = resources.displayMetrics
        val contentMaxWidth = min(dm.widthPixels, dp(540))

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#10141B"))
            isFillViewport = true
        }

        val outer = FrameLayout(this).apply {
            setPadding(dp(20), dp(28), dp(20), dp(28))
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }

        val headerTitle = TextView(this).apply {
            text = "Göz Egzersizi Hatırlatıcı"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        container.addView(headerTitle)

        val headerSub = TextView(this).apply {
            text = "Telefon ve Tablet Sürümü • Yalnızca ekran açıkken 20 dk sayar"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTextColor(Color.parseColor("#9BA7B8"))
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, dp(20))
        }
        container.addView(headerSub)

        // Live Timer Card
        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(22), dp(20), dp(22))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(18).toFloat()
                setColor(Color.parseColor("#181E27"))
                setStroke(dp(1), Color.parseColor("#2A3342"))
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        badgeView = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        statusCard.addView(badgeView)

        elapsedView = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 40f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setTextColor(Color.parseColor("#73E0AD"))
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(6))
        }
        statusCard.addView(elapsedView)

        val pocketNote = TextView(this).apply {
            text = "Ekran kilitlendiğinde sayaç otomatik sıfırlanır ve pil tüketmez."
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setTextColor(Color.parseColor("#8A97AA"))
            gravity = Gravity.CENTER
        }
        statusCard.addView(pocketNote)
        container.addView(statusCard)

        // Control Buttons
        toggleBtn = makePrimaryButton("Geçici Duraklat", "#236B52") {
            if (!ScreenTimerService.isRunning) {
                sendServiceAction(ScreenTimerService.ACTION_START_OR_RESUME)
            } else {
                sendServiceAction(ScreenTimerService.ACTION_TOGGLE_PAUSE)
            }
        }
        container.addView(toggleBtn)

        val testBtn = makePrimaryButton("Şimdi Test Et (25 sn + 20 sn Ek Egzersiz)", "#254B73") {
            val i = Intent(this, ExerciseTimerActivity::class.java).apply {
                putExtra(ExerciseTimerActivity.EXTRA_FORCE_BONUS, true)
            }
            startActivity(i)
        }
        container.addView(testBtn)

        val resetBtn = makePrimaryButton("20 Dakikalık Sayacı Sıfırla", "#252C38") {
            sendServiceAction(ScreenTimerService.ACTION_RESET)
        }
        container.addView(resetBtn)

        val stopBtn = makePrimaryButton("Arka Plan Servisini Tamamen Kapat", "#3A2226") {
            sendServiceAction(ScreenTimerService.ACTION_STOP_SERVICE)
        }
        container.addView(stopBtn)

        // Info Card
        val infoCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(16).toFloat()
                setColor(Color.parseColor("#151A22"))
                setStroke(dp(1), Color.parseColor("#242C3A"))
            }
            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            lp.topMargin = dp(20)
            layoutParams = lp
        }

        val infoTitle = TextView(this).apply {
            text = "İki Aşamalı Egzersiz Akışı"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(8))
        }
        infoCard.addView(infoTitle)

        val infoBody = TextView(this).apply {
            text = "1. Temel Kural (Her Zaman 25 sn): Her 20 dakikalık aktif ekran kullanımında 5 sn hazırlık + 20 sn uzak odak (20-20-20 Kuralı) başlar ve bittiğinde mutlaka bildirim çalar.\n\n" +
                "2. Ardışık Ek Egzersiz: Yaklaşık iki molada bir, ilk 25 saniye biter bitmez bildirim sesiyle birlikte aynı pencerede Bilinçli Göz Kırpma, Yakın ve Uzak Odaklanma veya Dört Yönlü Göz Hareketi egzersizlerinden biri 20 saniye süreyle açılır."
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            setTextColor(Color.parseColor("#C6D0DE"))
            setLineSpacing(dp(2).toFloat(), 1.1f)
        }
        infoCard.addView(infoBody)
        container.addView(infoCard)

        outer.addView(
            container,
            FrameLayout.LayoutParams(
                maxOf(dp(260), contentMaxWidth - dp(40)),
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.CENTER_HORIZONTAL
            )
        )
        scroll.addView(outer)
        setContentView(scroll)
    }

    private fun refreshUi() {
        val running = ScreenTimerService.isRunning
        val paused = ScreenTimerService.isPaused
        val sec = ScreenTimerService.activeSeconds
        val mm = sec / 60
        val ss = sec % 60
        elapsedView.text = String.format("%02d:%02d / 20:00", mm, ss)

        when {
            !running -> {
                badgeView.text = "DURUM: KAPALI"
                badgeView.setTextColor(Color.parseColor("#F08C8C"))
                toggleBtn.text = "Hatırlatıcıyı Başlat"
            }
            paused -> {
                badgeView.text = "DURUM: GEÇİCİ DURAKLATILDI"
                badgeView.setTextColor(Color.parseColor("#F5C76B"))
                toggleBtn.text = "Yeniden Devam Et"
            }
            else -> {
                badgeView.text = "DURUM: AKTİF (Ekran açıkken sayıyor)"
                badgeView.setTextColor(Color.parseColor("#73E0AD"))
                toggleBtn.text = "Geçici Duraklat (Film ve Okuma Modu)"
            }
        }
    }

    private fun makePrimaryButton(label: String, bgHex: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(12).toFloat()
                setColor(Color.parseColor(bgHex))
                setStroke(dp(1), Color.parseColor("#38FFFFFF"))
            }
            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(48)
            )
            lp.topMargin = dp(12)
            layoutParams = lp
            setOnClickListener { onClick() }
        }
    }

    private fun sendServiceAction(actionName: String) {
        val intent = Intent(this, ScreenTimerService::class.java).apply {
            action = actionName
        }
        if (actionName == ScreenTimerService.ACTION_STOP_SERVICE && !ScreenTimerService.isRunning) {
            refreshUi()
            return
        }
        startForegroundService(intent)
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}
