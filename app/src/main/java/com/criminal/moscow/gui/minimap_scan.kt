// Echo Cross
// Telegram: @tasjJson
package com.criminal.moscow.gui.minimap_scan

import android.app.Activity
import android.os.CountDownTimer
import android.view.View
import com.criminal.moscow.core.Samp
import com.criminal.moscow.databinding.MinimapScanBinding
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class MinimapScanGame(
    private val activity: Activity,
    private val binding: MinimapScanBinding
) {

    private val totalDurationMs = 45_000L
    private var timer: CountDownTimer? = null
    private var finished = false
    private var resultSent = false

    external fun nativeSendResult(success: Boolean)

    init {
        binding.root.visibility = View.VISIBLE
        binding.layoutMinimapScan.visibility = View.VISIBLE

        // Стартовые значения
        binding.layoutMinimapScan.alpha = 0f
        binding.textMinimapProgress.text = "0%"
        binding.textMinimapHint.text = "Сканирование организма…"
        binding.textMinimapStage.text = "Анализ жизненных показателей…"

        // Прогресс-бар заполняем слева направо
        binding.viewMinimapProgressFill.apply {
            pivotX = 0f
            scaleX = 0f
        }

        // Анимация плавного появления
        binding.layoutMinimapScan.animate()
            .alpha(1f)
            .setDuration(250L)
            .start()

        binding.exitBtn.setOnClickListener {
            finish(false)
        }

        startScan()
    }

    fun destroy() {
        timer?.cancel()
        timer = null
    }

    private fun startScan() {
        if (finished) return

        val root = binding.layoutMinimapScan
        val ped = binding.medicinePed
        val heart = binding.lottieMinimapHeart
        val glow = binding.viewHeartGlow
        val hint = binding.textMinimapHint
        val stageText = binding.textMinimapStage
        val progressText = binding.textMinimapProgress
        val progressFill = binding.viewMinimapProgressFill

        timer = object : CountDownTimer(totalDurationMs, 40L) {
            override fun onTick(msLeft: Long) {
                if (finished) return

                val elapsed = totalDurationMs - msLeft
                val t = (elapsed.toFloat() / totalDurationMs).coerceIn(0f, 1f)

                // Процент 0–100
                val percent = ((elapsed * 100f) / totalDurationMs)
                    .toInt()
                    .coerceIn(0, 99)
                progressText.text = "$percent%"

                // Стадии
                stageText.text = when {
                    t < 0.33f -> "Анализ жизненных показателей…"
                    t < 0.66f -> "Проверка сердечного ритма…"
                    else -> "Формирование диагноза…"
                }

                // Прогресс-бар (scaleX от 0 до 1)
                progressFill.scaleX = t

                // Пульсации (частый и медленный синус)
                val pulseFast = (sin(t * 6f * PI.toFloat()) + 1f) / 2f
                val pulseSlow = (sin(t * 2f * PI.toFloat()) + 1f) / 2f

                // Пед дышит и пульсирует
                val pedScale = 1f + pulseSlow * 0.05f
                ped.scaleX = pedScale
                ped.scaleY = pedScale
                ped.alpha = 0.9f + pulseSlow * 0.1f

                // Glow — сильнее пульс
                val glowScale = 1.1f + pulseFast * 0.25f
                glow.scaleX = glowScale
                glow.scaleY = glowScale
                glow.alpha = 0.35f + pulseFast * 0.45f

                // Сердце — скорость и скейл
                try {
                    heart.speed = 0.9f + pulseFast * 0.6f
                    val heartScale = 1f + pulseFast * 0.15f
                    heart.scaleX = heartScale
                    heart.scaleY = heartScale
                    heart.alpha = 0.85f + pulseFast * 0.15f
                } catch (_: Throwable) {
                }

                // Текст процента — лёгкая пульсация
                val percentScale = 1f + pulseFast * 0.08f
                progressText.scaleX = percentScale
                progressText.scaleY = percentScale

                // Хинт — "дышит"
                hint.alpha = 0.55f + pulseSlow * 0.4f

                // Лёгкое затемнение по фазе
                val overlayAlpha = 0.85f + pulseSlow * 0.15f
                root.setBackgroundColor(
                    ((overlayAlpha * 255).toInt() shl 24) or 0x000000
                )

                // Небольшой "шейк" под конец (последние 10 секунд)
                val remainingSec = msLeft / 1000f
                if (remainingSec <= 10f) {
                    val shakePhase = ((10f - remainingSec) / 10f).coerceIn(0f, 1f)
                    val maxShake = 6f * shakePhase

                    root.translationX = (Random.nextFloat() - 0.5f) * 2f * maxShake
                    root.translationY = (Random.nextFloat() - 0.5f) * 2f * maxShake

                    if (percent >= 96) {
                        hint.text = "Завершение сканирования…"
                    }
                } else {
                    root.translationX = 0f
                    root.translationY = 0f
                }
            }

            override fun onFinish() {
                if (finished) return

                binding.textMinimapProgress.text = "100%"
                binding.textMinimapHint.text = "Сканирование завершено"
                binding.textMinimapStage.text = "Данные зафиксированы"

                // Немного подчёркиваем финал
                binding.textMinimapProgress.animate()
                    .scaleX(1.2f)
                    .scaleY(1.2f)
                    .setDuration(130L)
                    .withEndAction {
                        binding.textMinimapProgress.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(130L)
                            .start()
                    }
                    .start()

                flashAndFinish()
            }
        }.start()
    }

    private fun flashAndFinish() {
        val root = binding.layoutMinimapScan

        root.animate()
            .alpha(1f)
            .setDuration(80L)
            .withEndAction {
                root.animate()
                    .alpha(0f)
                    .setDuration(260L)
                    .withEndAction {
                        finish(true)
                    }
                    .start()
            }
            .start()
    }

    private fun finish(success: Boolean) {
        if (finished) return
        finished = true

        sendResultOnce(success)

        binding.layoutMinimapScan.animate()
            .alpha(0f)
            .setDuration(200L)
            .withEndAction {
                Samp.hideMinimapScanGame()
            }
            .start()
    }

    private fun sendResultOnce(success: Boolean) {
        if (resultSent) return
        resultSent = true
        try {
            nativeSendResult(success)
        } catch (_: Throwable) {
        }
    }
}
