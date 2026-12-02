package com.criminal.moscow.gui.medicine_game

import android.app.Activity
import android.content.Context
import android.graphics.Rect
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import android.view.View
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.criminal.moscow.R
import com.criminal.moscow.core.Samp
import com.criminal.moscow.databinding.MedicineGameBinding
import com.criminal.moscow.gui.util.EasyAnimation
import kotlin.math.abs
import kotlin.random.Random

class MedicineGame(
    private val activity: Activity,
    private val binding: MedicineGameBinding
) {

    private val adapter = MedicineGameAdapter()
    private val medicineList = mutableListOf<Int>()

    private var medicineGameData: MedicineGameData? = null
    private var currentCombinationIndex = 0
    private var successCount = 0
    private var tryCount = 3
    private var lastClickedItemValue: Int? = null

    private var soundPool: SoundPool? = null
    private var soundId: Int = 0
    private var bgPlayer: MediaPlayer? = null

    private val autoScrollHandler = Handler(Looper.getMainLooper())
    private var isAutoScrollRunning = false

    private var isGameFinished = false

    private var roundTimer: CountDownTimer? = null
    private var roundTimeMs: Long = 30_000L

    private var lastLoseReason: LoseReason? = null

    // === защита от двойной отправки результата ===
    private var resultSent = false

    enum class LoseReason {
        TIME,
        ATTEMPTS
    }

    // JNI → отправка результата в C++
    external fun nativeSendResult(success: Boolean)

    init {
        binding.root.visibility = View.VISIBLE
        binding.medicineRc.visibility = View.VISIBLE
        binding.medicineRcClick.visibility = View.VISIBLE

        setupUi()
        setupSound()
        startNewGame()
    }

    fun destroy() {
        Log.d("MedicineGame", "destroy()")
        stopAutoScroll()
        roundTimer?.cancel()
        roundTimer = null

        soundPool?.release()
        soundPool = null

        bgPlayer?.stop()
        bgPlayer?.release()
        bgPlayer = null
    }

    // ---------- ЕДИНАЯ ОТПРАВКА РЕЗУЛЬТАТА ----------

    private fun sendResultOnce(success: Boolean) {
        if (resultSent) {
            Log.d("MedicineGame", "sendResultOnce($success) ignored, already sent")
            return
        }
        resultSent = true
        Log.d("MedicineGame", "sendResultOnce($success) → nativeSendResult")
        try {
            nativeSendResult(success)
        } catch (t: Throwable) {
            Log.e("MedicineGame", "nativeSendResult exception", t)
        }
    }

    // ------------ ЛОГИКА ЗАПУСКА РАУНДА ------------

    private fun startNewGame() {
        isGameFinished = false
        lastLoseReason = null
        resultSent = false   // новый раунд → можно снова отправлять

        roundTimer?.cancel()
        roundTimer = null

        with(binding) {
            gameResultContainer.visibility = View.GONE
            gameResultIcon.visibility = View.GONE
            gameResultTitle.visibility = View.GONE
            gameResultSubtitle.visibility = View.GONE

            flashOverlay.visibility = View.GONE
            flashOverlay.alpha = 0f

            ecgLine.visibility = View.GONE
            ecgLine.alpha = 0f
            ecgLine.translationX = 0f

            medicineTimerTxt.text = "00:30"
        }

        bgPlayer?.setVolume(0.7f, 0.7f)

        val sex = if (Random.nextBoolean()) 0 else 1
        val combination = List(5) { Random.nextInt(0, 3) }

        medicineGameData = MedicineGameData(sex, combination)
        applyGameData()

        binding.medicineRc.post {
            startAutoScroll()
        }

        startRoundTimer()

        Log.d("MedicineGame", "New game: sex=$sex, combination=$combination")
    }

    private fun setupUi() {
        // Кнопка выхода = считаем как провал
        EasyAnimation.INSTANCE.animateClick(binding.exitBtn) {
            Log.d("MedicineGame", "exitBtn clicked → sendResult(false)")
            sendResultOnce(false)
            Samp.hideMedicineGame()
        }

        val layoutManager =
            LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)

        binding.medicineRc.apply {
            adapter = this@MedicineGame.adapter
            this.layoutManager = layoutManager
            visibility = View.VISIBLE
        }

        tryCount = 3
        binding.medicineTryTxt.text = tryCount.toString()

        binding.medicineRcClick.visibility = View.VISIBLE
        binding.medicineRcClick.setOnClickListener {
            onMedicineClick(layoutManager)
        }
    }

    private fun setupSound() {
        soundPool = SoundPool.Builder()
            .setMaxStreams(1)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()

        soundId = soundPool?.load(activity, R.raw.defibrilliator_sound, 1) ?: 0

        bgPlayer = MediaPlayer.create(activity, R.raw.hospital).apply {
            isLooping = true
            setVolume(0.7f, 0.7f)
            start()
        }
    }

    private fun startRoundTimer() {
        roundTimer?.cancel()
        roundTimer = object : CountDownTimer(roundTimeMs, 1_000L) {
            override fun onTick(millisUntilFinished: Long) {
                if (isGameFinished) {
                    cancel()
                    return
                }
                val totalSeconds = millisUntilFinished / 1_000L
                val m = totalSeconds / 60
                val s = totalSeconds % 60
                binding.medicineTimerTxt.text = String.format("%02d:%02d", m, s)
            }

            override fun onFinish() {
                if (isGameFinished) return
                binding.medicineTimerTxt.text = "00:00"
                tryCount = 0
                binding.medicineTryTxt.text = tryCount.toString()
                lastLoseReason = LoseReason.TIME
                onGameLose()
            }
        }.start()
    }

    // ------------ КЛИК ПО ЛЕНТЕ ------------

    private fun onMedicineClick(layoutManager: LinearLayoutManager) {
        if (isGameFinished) return

        val centerView = findViewClosestToTarget(layoutManager) ?: return
        val position = binding.medicineRc.getChildAdapterPosition(centerView)
        if (position == RecyclerView.NO_POSITION) return

        val holder =
            binding.medicineRc.getChildViewHolder(centerView) as? MedicineGameAdapter.ViewHolder
                ?: return

        val itemValue = holder.itemValue
        val targetView: ImageView = binding.medicineTarget

        val overlap = calculateOverlapPercentage(centerView, targetView)

        Log.d("MedicineGame", "Clicked item=$itemValue, overlap=$overlap")

        lastClickedItemValue = itemValue

        val data = medicineGameData
        if (data == null || tryCount <= 0 || successCount >= 5) return

        val expectedValue = data.combination.getOrNull(currentCombinationIndex)

        soundPool?.play(soundId, 1f, 1f, 0, 0, 1f)

        val isSuccess =
            overlap >= 0.6f && expectedValue != null && itemValue == expectedValue

        Log.d("MedicineGame", "isSuccess=$isSuccess, expected=$expectedValue")

        incrementOrDecrement(isSuccess)

        binding.medicineRcClick.isClickable = false
    }

    // ------------ АВТОСКРОЛЛ ------------

    private val autoScrollRunnable = object : Runnable {
        override fun run() {
            if (!isAutoScrollRunning) return
            binding.medicineRc.scrollBy(4, 0)
            autoScrollHandler.postDelayed(this, 16L)
        }
    }

    private fun startAutoScroll() {
        if (isAutoScrollRunning) return
        isAutoScrollRunning = true
        autoScrollHandler.post(autoScrollRunnable)
    }

    private fun stopAutoScroll() {
        isAutoScrollRunning = false
        autoScrollHandler.removeCallbacks(autoScrollRunnable)
    }

    private fun findViewClosestToTarget(layoutManager: LinearLayoutManager): View? {
        val first = layoutManager.findFirstVisibleItemPosition()
        val last = layoutManager.findLastVisibleItemPosition()
        if (first == RecyclerView.NO_POSITION || last == RecyclerView.NO_POSITION) return null

        val targetRect = Rect()
        if (!binding.medicineTarget.getGlobalVisibleRect(targetRect)) return null
        val targetCenterX = targetRect.centerX()

        var closestView: View? = null
        var minDistance = Int.MAX_VALUE
        val childRect = Rect()

        for (i in first..last) {
            val child = layoutManager.findViewByPosition(i) ?: continue
            if (!child.getGlobalVisibleRect(childRect)) continue
            val childCenterX = childRect.centerX()
            val distance = abs(childCenterX - targetCenterX)
            if (distance < minDistance) {
                minDistance = distance
                closestView = child
            }
        }
        return closestView
    }

    // ------------ ПРИМЕНЕНИЕ ДАННЫХ ИГРЫ ------------

    private fun applyGameData() {
        val data = medicineGameData ?: return

        val pedRes = when (data.sex) {
            0 -> R.drawable.medicine_game_men
            1 -> R.drawable.medicine_game_women
            else -> R.drawable.medicine_game_men
        }
        binding.medicinePed.setImageResource(pedRes)

        successCount = 0
        binding.medicineSuccessTxt.text = "$successCount/5"

        tryCount = 3
        binding.medicineTryTxt.text = tryCount.toString()

        currentCombinationIndex = 0
        updateMedicineTarget()

        medicineList.clear()
        medicineList.addAll(data.combination)
        medicineList.shuffle()
        adapter.setMedicineList(medicineList)

        binding.medicineRcClick.isClickable = true
        binding.medicineRc.visibility = View.VISIBLE
        binding.medicineRcClick.visibility = View.VISIBLE
    }

    private fun updateMedicineTarget() {
        val combination = medicineGameData?.combination ?: return

        if (currentCombinationIndex >= combination.size) {
            stopAutoScroll()
            binding.medicineRcClick.isClickable = false
            if (!isGameFinished && successCount >= 5) {
                onGameWin()
            }
            return
        }

        val value = combination[currentCombinationIndex]
        val resId = when (value) {
            0 -> R.drawable.medicine_game_blue_1
            1 -> R.drawable.medicine_game_blue_2
            2 -> R.drawable.medicine_game_blue_3
            else -> return
        }

        binding.medicineTarget.setImageResource(resId)
    }

    private fun incrementOrDecrement(isSuccess: Boolean) {
        Log.d("MedicineGame", "incrementOrDecrement(isSuccess=$isSuccess) before: success=$successCount, tries=$tryCount")

        if (isSuccess) {
            successCount++
            binding.medicineSuccessTxt.text = "$successCount/5"

            val resId = when (lastClickedItemValue) {
                0 -> R.drawable.medicine_game_green_1
                1 -> R.drawable.medicine_game_green_2
                2 -> R.drawable.medicine_game_green_3
                else -> return
            }

            binding.medicineTarget.setImageResource(resId)

            Handler(Looper.getMainLooper()).postDelayed({
                currentCombinationIndex++
                updateMedicineTarget()
                binding.medicineRcClick.isClickable =
                    (tryCount > 0 && successCount < 5)
            }, 1000L)
        } else {
            tryCount--
            binding.medicineTryTxt.text = tryCount.toString()

            vibrateError(short = true)

            val resId = when (lastClickedItemValue) {
                0 -> R.drawable.medicine_game_red_1
                1 -> R.drawable.medicine_game_red_2
                2 -> R.drawable.medicine_game_red_3
                else -> return
            }

            binding.medicineTarget.setImageResource(resId)

            Handler(Looper.getMainLooper()).postDelayed({
                if (tryCount <= 0 && successCount < 5) {
                    lastLoseReason = LoseReason.ATTEMPTS
                    onGameLose()
                } else {
                    updateMedicineTarget()
                    binding.medicineRcClick.isClickable =
                        (tryCount > 0 && successCount < 5)
                }
            }, 1000L)
        }

        Log.d("MedicineGame", "incrementOrDecrement() after: success=$successCount, tries=$tryCount, finished=$isGameFinished")

        if (!isGameFinished) {
            when {
                successCount >= 5 -> onGameWin()
                tryCount <= 0 && successCount < 5 -> {
                    if (lastLoseReason == null) {
                        lastLoseReason = LoseReason.ATTEMPTS
                    }
                    onGameLose()
                }
            }
        }
    }

    // ------------ РЕЗУЛЬТАТ: ПОБЕДА / ПРОИГРЫШ ------------

    private fun onGameWin() {
        if (isGameFinished) return
        isGameFinished = true

        Log.d("MedicineGame", "onGameWin(): sendResultOnce(true)")
        sendResultOnce(true)

        stopAutoScroll()
        roundTimer?.cancel()
        roundTimer = null

        binding.medicineRcClick.isClickable = false

        playFlash(intense = true)

        EasyAnimation.INSTANCE.scaleAndFadeAnimation(
            binding.medicineTarget,
            true,
            250L,
            end = null,
            start = null
        )

        EasyAnimation.INSTANCE.scaleAndFadeAnimation(
            binding.medicinePed,
            true,
            300L,
            end = null,
            start = null
        )

        showEcgResult(isWin = true)

        showResultOverlay(
            isWin = true,
            title = "РЕАНИМАЦИЯ УСПЕШНА",
            subtitle = "Пациент стабилен",
            iconRes = R.drawable.medicine_game_green_2
        )

        Handler(Looper.getMainLooper()).postDelayed({
            Samp.hideMedicineGame()
        }, 1500L)
    }

    private fun onGameLose() {
        if (isGameFinished) return
        isGameFinished = true

        Log.d("MedicineGame", "onGameLose(): sendResultOnce(false)")
        sendResultOnce(false)

        stopAutoScroll()
        roundTimer?.cancel()
        roundTimer = null

        binding.medicineRcClick.isClickable = false

        playFlash(intense = false)

        vibrateError(short = false)

        showEcgResult(isWin = false)

        val subtitle = when (lastLoseReason) {
            LoseReason.TIME -> "Реанимация затянулась — время вышло"
            LoseReason.ATTEMPTS -> "Слишком много ошибок, пациент не выдержал"
            else -> "Пациент не выжил…"
        }

        showResultOverlay(
            isWin = false,
            title = "РЕАНИМАЦИЯ НЕУДАЧНА",
            subtitle = subtitle,
            iconRes = R.drawable.medicine_game_red_2
        )

        Handler(Looper.getMainLooper()).postDelayed({
            Samp.hideMedicineGame()
        }, 1500L)
    }

    private fun playFlash(intense: Boolean) { /* твоя реализация */ }

    private fun showEcgResult(isWin: Boolean) { /* твоя реализация */ }

    private fun showResultOverlay(
        isWin: Boolean,
        title: String,
        subtitle: String,
        iconRes: Int
    ) {
        with(binding) {
            gameResultContainer.visibility = View.VISIBLE
            gameResultIcon.setImageResource(iconRes)

            gameResultTitle.text = title
            gameResultSubtitle.text = subtitle

            gameResultIcon.visibility = View.VISIBLE
            gameResultTitle.visibility = View.VISIBLE
            gameResultSubtitle.visibility = View.VISIBLE

            EasyAnimation.INSTANCE.scaleAndFadeAnimation(
                gameResultContainer,
                true,
                300L,
                start = null,
                end = null
            )
        }

        bgPlayer?.setVolume(0.35f, 0.35f)
    }

    // ------------ ВСПОМОГАТЕЛЬНОЕ ------------

    private fun calculateOverlapPercentage(view1: View, view2: View): Float {
        val rect1 = Rect()
        val rect2 = Rect()
        if (!view1.getGlobalVisibleRect(rect1) || !view2.getGlobalVisibleRect(rect2)) return 0f

        val intersection = Rect()
        val hasIntersection = intersection.setIntersect(rect1, rect2)
        if (!hasIntersection) return 0f

        val overlapWidth = intersection.width().toFloat()
        val totalWidth = rect1.width().toFloat().coerceAtLeast(1f)
        return overlapWidth / totalWidth
    }

    private fun vibrateError(short: Boolean) {
        try {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = activity.getSystemService(VibratorManager::class.java)
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                activity.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            vibrator ?: return

            val duration = if (short) 120L else 300L

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = VibrationEffect.createOneShot(
                    duration,
                    VibrationEffect.DEFAULT_AMPLITUDE
                )
                vibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(duration)
            }
        } catch (_: Throwable) {
        }
    }

    data class MedicineGameData(
        val sex: Int,
        val combination: List<Int>
    )
}
