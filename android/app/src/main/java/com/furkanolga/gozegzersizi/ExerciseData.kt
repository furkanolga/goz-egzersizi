package com.furkanolga.gozegzersizi

import android.content.Context
import kotlin.random.Random

data class ExerciseCard(
    val eyebrow: String,
    val title: String,
    val body: String
)

object ExerciseRepository {
    const val PREFS_NAME = "goz_egzersizi_prefs"
    private const val KEY_LAST_BONUS = "last_bonus_idx"

    val BASE_RULE = ExerciseCard(
        eyebrow = "GÖZ EGZERSİZİ ZAMANI (5 SN HAZIRLIK + 20 SN ODAK)",
        title = "20-20-20 Kuralı",
        body = "20-20-20 Kuralı: Bilgisayar veya telefon başında çalışırken 20 dakikada bir gözlerinizi ekrandan ayırıp yaklaşık 6 metre (20 feet) ilerideki bir noktaya 20 saniye odaklanın."
    )

    val BONUS_EXERCISES = listOf(
        ExerciseCard(
            eyebrow = "EK EGZERSİZ • GÖZ KURULUĞU ÖNLEME",
            title = "Bilinçli Göz Kırpma",
            body = "Ekran karşısında göz kırpma sayısı azalır. Gözlerinizi nazikçe tam kapatıp birkaç saniye bekleyin ve ardından açın. Yaklaşık her 10 saniyede bir kırpmaya çalışın."
        ),
        ExerciseCard(
            eyebrow = "EK EGZERSİZ • ODAK ESNEKLİĞİ",
            title = "Yakın ve Uzak Odaklanma",
            body = "Yakınınızdaki bir nesneye (örneğin kalem ucu veya parmağınız) birkaç saniye odaklanın. Ardından daha uzaktaki bir nesneye geçin."
        ),
        ExerciseCard(
            eyebrow = "EK EGZERSİZ • GÖZ KASLARI ESNETME",
            title = "Dört Yönlü Göz Hareketi",
            body = "Başınızı sabit tutarak gözlerinizi yukarı, aşağı, sağa ve sola yavaşça çevirin. Her yönde birkaç saniye durup setler arasında gözlerinizi kapatın."
        )
    )

    fun pickNonRepeatingBonus(context: Context): ExerciseCard {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastIdx = prefs.getInt(KEY_LAST_BONUS, -1)
        val candidates = BONUS_EXERCISES.indices.filter { it != lastIdx }
        val chosenIdx = candidates[Random.nextInt(candidates.size)]
        prefs.edit().putInt(KEY_LAST_BONUS, chosenIdx).apply()
        return BONUS_EXERCISES[chosenIdx]
    }
}
