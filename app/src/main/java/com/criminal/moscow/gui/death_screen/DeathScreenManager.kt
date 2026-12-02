package com.criminal.moscow.gui.death_screen

import android.graphics.Color
import android.os.CountDownTimer
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.view.View
import android.widget.TextView
import com.criminal.launcher.other.CustomNotifiers
import com.criminal.moscow.R
import com.criminal.moscow.core.Samp
import com.criminal.moscow.databinding.DeathScreenBinding

class DeathScreenManager(
    private val activity: Samp,
    private val binding: DeathScreenBinding
) {

    private var isVisible = false
    private var remainingSeconds: Int = 0
    private var unlockAtMillis: Long = 0L

    private var timer: CountDownTimer? = null
    private var hasVip: Boolean = false
    private var hasCalledMedic: Boolean = false

    private var killerName: String? = null
    private var killerId: Int = -1
    private var killerWeaponId: Int = 0

    private external fun nativeCallMedic()
    private external fun nativeLoseConsciousness()

    fun show(seconds: Int, vip: Boolean, killer: String?, killerId: Int, weaponId: Int) {
        hasVip = vip
        hasCalledMedic = false

        killerName = killer
        this.killerId = killerId
        this.killerWeaponId = weaponId

        val startSeconds = seconds.coerceAtLeast(0)
        unlockAtMillis = System.currentTimeMillis() + startSeconds * 1000L

        updateRemainingFromNow()
        setupVipState()
        setupListeners()
        updateDeathDescription()
        updateButtonsState()

        binding.root.visibility = View.VISIBLE
        isVisible = true

        startTimer()

        Log.d(
            "DeathScreen",
            "🟥 SHOW (seconds=$seconds, vip=$vip, killer=$killerName, id=$killerId, weapon=$weaponId)"
        )
    }

    fun hide() {
        timer?.cancel()
        timer = null

        if (!isVisible) return
        isVisible = false

        binding.root.visibility = View.GONE

        Log.d("DeathScreen", "🟩 HIDE")
    }

    private fun setupVipState() {
        if (hasVip) {
            binding.buyVip.visibility = View.GONE
            binding.buyVipIc.visibility = View.GONE

            binding.boughtVipBg.visibility = View.VISIBLE
            binding.boughtVipText.visibility = View.VISIBLE
            binding.boughtVipIc.visibility = View.VISIBLE
        } else {
            binding.buyVip.visibility = View.VISIBLE
            binding.buyVipIc.visibility = View.VISIBLE

            binding.boughtVipBg.visibility = View.GONE
            binding.boughtVipText.visibility = View.GONE
            binding.boughtVipIc.visibility = View.GONE
        }
    }

    private fun View.setClickWithScale(onClick: () -> Unit) {
        setOnClickListener {
            if (!isEnabled) return@setOnClickListener

            animate()
                .scaleX(0.94f)
                .scaleY(0.94f)
                .setDuration(80)
                .withEndAction {
                    animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(80)
                        .withEndAction { onClick() }
                        .start()
                }
                .start()
        }
    }

    private fun notifyAction(msg: String) {
        CustomNotifiers.show(activity, msg)
        Log.d("DeathScreen", "ℹ️ $msg")
    }

    private fun updateDeathDescription() {
        val name = killerName?.takeIf { it.isNotBlank() }

        if (name == null) {
            binding.deathDescription.setText(R.string.death_screen_death_description_murder_title)
            return
        }

        val weaponName = mapWeaponIdToName(killerWeaponId)

        val baseText = "Вас убил "
        val namePart = if (killerId >= 0) "$name [$killerId]" else name
        val weaponPart = " $weaponName"

        val full = baseText + namePart + weaponPart
        val ssb = SpannableStringBuilder(full)

        val yellow = Color.parseColor("#FFD54F")
        val purple = Color.parseColor("#C158DC")

        val startName = baseText.length
        val endName = startName + namePart.length
        ssb.setSpan(
            ForegroundColorSpan(yellow),
            startName,
            endName,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        val startWeapon = endName
        val endWeapon = full.length
        ssb.setSpan(
            ForegroundColorSpan(purple),
            startWeapon,
            endWeapon,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        binding.deathDescription.text = ssb
    }

    private fun mapWeaponIdToName(id: Int): String {
        return when (id) {
            0 -> "кулаки"
            1 -> "кастет"
            2 -> "дубинка"
            4 -> "нож"
            22 -> "Pistol"
            23 -> "Silenced Pistol"
            24 -> "Desert Eagle"
            25 -> "Shotgun"
            26 -> "Sawn-off"
            27 -> "Combat Shotgun"
            28 -> "Uzi"
            29 -> "MP5"
            30 -> "AK-47"
            31 -> "M4"
            34 -> "Sniper Rifle"
            37 -> "Flamethrower"
            51 -> "Взрыв"
            else -> "оружие $id"
        }
    }

    private fun setupListeners() {
        binding.callMedicBtn.setClickWithScale {
            if (hasCalledMedic) return@setClickWithScale

            notifyAction("Вы вызвали медика")
            hasCalledMedic = true

            try {
                nativeCallMedic()
            } catch (t: Throwable) {
                Log.e("DeathScreen", "nativeCallMedic error: ${t.message}")
            }

            unlockAtMillis += 45_000L
            updateRemainingFromNow()
            updateButtonsState()

            binding.callMedicBtn.isEnabled = false
            binding.callMedicBtn.isClickable = false
            binding.callMedicBtn.alpha = 0.35f

            val redText = "Вызов отправлен!"
            val whiteText = " Ожидайте когда его примут"
            val full = redText + whiteText

            val ssb = SpannableStringBuilder(full)

            val red = Color.parseColor("#FF5252")
            val white = Color.parseColor("#FFFFFF")

            ssb.setSpan(
                ForegroundColorSpan(red),
                0,
                redText.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            ssb.setSpan(
                ForegroundColorSpan(white),
                redText.length,
                full.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            binding.deathDescription.text = ssb
        }

        binding.loseConsciousnessBtn.setClickWithScale {
            if (remainingSeconds > 0) return@setClickWithScale

            notifyAction("Вы потеряли сознание...")

            try {
                nativeLoseConsciousness()
            } catch (t: Throwable) {
                Log.e("DeathScreen", "nativeLoseConsciousness error: ${t.message}")
            }

            Samp.hideDeathScreen()
        }

        binding.buyVip.setClickWithScale {
            notifyAction("Открыт магазин VIP")
        }
    }

    private fun startTimer() {
        timer?.cancel()

        timer = object : CountDownTimer(Long.MAX_VALUE, 1000L) {
            override fun onTick(millis: Long) {
                updateRemainingFromNow()
                updateButtonsState()

                if (remainingSeconds <= 0) {
                    cancel()
                }
            }

            override fun onFinish() {
            }
        }.start()
    }

    private fun updateRemainingFromNow() {
        val diff = unlockAtMillis - System.currentTimeMillis()
        remainingSeconds = if (diff > 0) {
            (diff / 1000L).toInt()
        } else {
            0
        }
    }

    private fun updateButtonsState() {
        val canLose = remainingSeconds <= 0

        setButtonEnabled(binding.loseConsciousnessBtn, canLose)

        val canCallMedic = !hasCalledMedic && isVisible
        setButtonEnabled(binding.callMedicBtn, canCallMedic)

        binding.waitConsciousnessTxt.text =
            if (!canLose)
                "Потерять сознание можно через ${remainingSeconds} с"
            else
                "Потеря сознания доступна"
    }

    private fun setButtonEnabled(view: View, enabled: Boolean) {
        view.isEnabled = enabled
        view.isClickable = enabled
        view.alpha = if (enabled) 1.0f else 0.35f
    }

    private fun setLabelText(tv: TextView, text: String) {
        tv.text = text
    }
}
