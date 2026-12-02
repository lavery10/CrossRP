package com.criminal.moscow.gui

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Rect
import android.view.View
import android.view.ViewTreeObserver
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.criminal.moscow.core.Samp.activity
import com.criminal.moscow.databinding.SpeedometerNewBinding
import com.criminal.moscow.gui.util.EasyAnimation.Companion.INSTANCE
import kotlin.jvm.internal.Reflection
import kotlin.math.max

class SpeedometerNew : NativeGui<SpeedometerNewBinding>(
    Reflection.getOrCreateKotlinClass(SpeedometerNewBinding::class.java),
    true, true, true, true
) {

    // ====== Native / External ======
    private external fun nativeGetMaxSpeed(): Int
    external fun sendClick(clickId: Int)

    // ====== UI Bindings ======
    val bind: SpeedometerNewBinding = getBinding() as SpeedometerNewBinding

    // ====== Consts ======
    private val BUTTON_ENGINE: Int = 0
    private val BUTTON_LIGHT: Int = 1
    private val BUTTON_TURN_LEFT: Int = 2
    private val BUTTON_TURN_RIGHT: Int = 3
    private val BUTTON_TURN_ALL: Int = 4
    private val BUTTON_DOOR: Int = 5

    enum class eTurnLightState {
        TURNLIGHT_OFF,
        TURNLIGHT_LEFT,
        TURNLIGHT_RIGHT,
        TURNLIGHT_ALL
    }

    // ====== State ======
    private var currentHPProgress = 0
    private var maxHp = 1000
    private var maxTankLevel = 100

    // Управление видимостью
    private var isUserToggleOn: Boolean = true           // последнее состояние tempToggle
    @Volatile private var isImeVisible: Boolean = false  // видна ли системная клавиатура

    // Для fallback-детекции клавиатуры
    private var globalLayoutListener: ViewTreeObserver.OnGlobalLayoutListener? = null

    init {
        activity.runOnUiThread {
            // Первичная инициализация UI
            if (SpeedometerStatic.currentFuelProgress != -1) {
                bind.fuelText.text = "${SpeedometerStatic.currentFuelProgress} Л"
                bind.fuelProgress.progress = SpeedometerStatic.currentFuelProgress
            }

            INSTANCE.setOnClickListenerWithAnim(bind.leftTurnLight) { sendClick(BUTTON_TURN_LEFT) }
            INSTANCE.setOnClickListenerWithAnim(bind.rightTurnLight) { sendClick(BUTTON_TURN_RIGHT) }
            INSTANCE.setOnClickListenerWithAnim(bind.emergency) { sendClick(BUTTON_TURN_ALL) }
            INSTANCE.setOnClickListenerWithAnim(bind.lights) { sendClick(BUTTON_LIGHT) }
            INSTANCE.setOnClickListenerWithAnim(bind.speedLayout) { sendClick(6) }

            bind.speed.setMaxSpeed(nativeGetMaxSpeed())

            // Стартовая видимость
            applyVisibility()

            // Запускаем слежение за появлением/скрытием клавиатуры (Только здесь, без CriminalHud)
            startKeyboardWatchers()
        }
    }

    override fun receivePacket(type: Int, data: String?) {
        // TODO: обработка пакетов при необходимости
    }

    // ====== Публичный API (совместимость с прежним кодом) ======
    /**
     * Пользовательский тумблер показа спидометра.
     * Теперь учитывает и то, что клавиатура может быть видна.
     */
    fun tempToggle(toggle: Boolean) {
        isUserToggleOn = toggle
        applyVisibility()
    }

    // ====== Видимость ======
    private fun applyVisibility() {
        // Спидометр видим, только если включён пользователем и НЕ видна клавиатура
        val shouldBeVisible = isUserToggleOn && !isImeVisible
        activity.runOnUiThread {
            bind.speedometerMainLayout.visibility = if (shouldBeVisible) View.VISIBLE else View.GONE
        }
    }

    // ====== Детекция клавиатуры (IME) — только в этом классе ======
    private fun startKeyboardWatchers() {
        // 1) Современный способ — через WindowInsets
        val content = activity.findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(content) { v, insets ->
            val imeNowVisible = insets.isVisible(WindowInsetsCompat.Type.ime())
            if (imeNowVisible != isImeVisible) {
                isImeVisible = imeNowVisible
                applyVisibility()
            }
            insets
        }

        // 2) Fallback — через GlobalLayout (на случай старых девайсов/кастомных окружений)
        val rootView = content.rootView
        val gl = ViewTreeObserver.OnGlobalLayoutListener {
            val r = Rect()
            rootView.getWindowVisibleDisplayFrame(r)

            val screenHeight = rootView.height
            val visibleHeight = r.height()
            val heightDiff = screenHeight - visibleHeight

            // Эвристика: если разница больше 18% высоты экрана — считаем, что клавиатура видна
            val threshold = (screenHeight * 0.18f).toInt()
            val imeVisibleHeuristic = heightDiff > max(200, threshold)

            if (imeVisibleHeuristic != isImeVisible) {
                isImeVisible = imeVisibleHeuristic
                applyVisibility()
            }
        }
        rootView.viewTreeObserver.addOnGlobalLayoutListener(gl)
        globalLayoutListener = gl
    }

    // Можно вызвать из onDestroy(), если у вас есть жизненный цикл
    @Suppress("unused")
    private fun stopKeyboardWatchers() {
        val content = activity.findViewById<View>(android.R.id.content)
        val rootView = content.rootView
        globalLayoutListener?.let {
            rootView.viewTreeObserver.removeOnGlobalLayoutListener(it)
        }
        globalLayoutListener = null
        ViewCompat.setOnApplyWindowInsetsListener(content, null)
    }

    // ====== Обновления UI ======
    private fun updateSpeed(speed: Int, hp: Int, engine: Int, light: Int, lock: Int, turnlight: Int) {
        activity.runOnUiThread {
            val healthPercent: Int = ((hp.toFloat() * 100.0f) / maxHp).toInt()

            bind.speed.setCurrentSpeed(speed)

            if (this.currentHPProgress != hp) {
                this.currentHPProgress = hp
                bind.healthProgress.max = maxHp
                bind.healthProgress.progress = hp
                bind.healthText.text = "$healthPercent%"
            }

            // Фары
            if (light == 0) {
                bind.lights.imageTintList = null
                bind.lightsIcon.imageTintList = null
            } else {
                val on = ColorStateList.valueOf(Color.parseColor("#FBEF6F"))
                bind.lights.imageTintList = on
                bind.lightsIcon.imageTintList = on
            }

            // Двигатель
            bind.engineIcon.imageTintList =
                if (engine == 0) null else ColorStateList.valueOf(Color.parseColor("#B9FF55"))

            // Двери (замок)
            bind.doorIcon.imageTintList =
                if (lock == 0) null else ColorStateList.valueOf(Color.parseColor("#FBDB6F"))
        }
    }

    private fun updateFuel(fuel: Int) {
        activity.runOnUiThread {
            if (SpeedometerStatic.currentFuelProgress != fuel) {
                SpeedometerStatic.currentFuelProgress = fuel
                bind.fuelText.text = "$fuel Л"
                bind.fuelProgress.progress = fuel
            }
        }
    }

    private fun setMaxCarValues(maxHp: Int, maxTank: Int) {
        activity.runOnUiThread {
            this.maxHp = maxHp
            this.maxTankLevel = maxTank
            bind.fuelProgress.max = maxTank
            bind.healthProgress.max = maxHp
        }
    }

    fun updateTurn(isTurn: Boolean, turnLightState: Int) {
        activity.runOnUiThread {
            if (!isTurn || turnLightState == eTurnLightState.TURNLIGHT_OFF.ordinal) {
                bind.emergency.imageTintList = null
                bind.rightTurnLight.imageTintList = null
                bind.leftTurnLight.imageTintList = null
            } else if (turnLightState == eTurnLightState.TURNLIGHT_LEFT.ordinal) {
                bind.leftTurnLight.imageTintList = ColorStateList.valueOf(Color.parseColor("#FBDB6F"))
            } else if (turnLightState == eTurnLightState.TURNLIGHT_RIGHT.ordinal) {
                bind.rightTurnLight.imageTintList = ColorStateList.valueOf(Color.parseColor("#FBDB6F"))
            } else if (turnLightState == eTurnLightState.TURNLIGHT_ALL.ordinal) {
                bind.emergency.imageTintList = ColorStateList.valueOf(Color.parseColor("#FF4646"))
            }
        }
    }
}
