// Created by CROSS
package com.criminal.moscow.gui.tablet.phone

import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.CountDownTimer
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.Toast
import com.criminal.moscow.R
import com.criminal.moscow.core.Samp
import com.criminal.moscow.databinding.CallContactScreenBinding
import com.criminal.moscow.gui.tablet.TabletContactsStorage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.round

class CallContactScreen(
    private val activity: Samp,
    private val binding: CallContactScreenBinding
) {

    private var contactPlayerId: Int = -1

    private var inCall: Boolean = false
    private var isDialing: Boolean = false

    private var callSeconds: Int = 0
    private var timer: CountDownTimer? = null

    private var receiversRegistered = false

    // 0 – idle, 1 – dialing, 2 – inCall
    private var lastUiState: Int = -1

    private external fun nativeCallPlayer(targetPlayerId: Int)
    private external fun nativeEndCall(targetPlayerId: Int)

    private val timeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: android.content.Context?, intent: Intent?) {
            updateTimeNow()
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: android.content.Context?, intent: Intent?) {
            if (intent != null) {
                updateBatteryFrom(intent)
            }
        }
    }

    fun show(
        name: String,
        number: String,
        playerId: Int
    ) {
        val isSameTargetWithActiveCall =
            contactPlayerId == playerId && (inCall || isDialing)

        if (!isSameTargetWithActiveCall) {
            contactPlayerId = playerId
            inCall = false
            isDialing = false
            callSeconds = 0
            stopTimer()
            lastUiState = -1
        } else {
            contactPlayerId = playerId
        }

        binding.contactName.text = if (name.isNotEmpty()) name else "Неизвестный"
        binding.phoneNumber.text = number
        binding.tvOperator?.text = "Cross Telecom"

        applyStateToUi()
        setupListeners()

        registerTimeAndBattery()
        updateTimeNow()

        binding.root.clearAnimation()
        binding.root.visibility = View.VISIBLE
        binding.root.alpha = 0f
        binding.root.translationY = 32f

        binding.root.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(200)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()

        binding.contactName.animate()
            .alpha(1f)
            .scaleX(1.03f)
            .scaleY(1.03f)
            .setDuration(220)
            .setInterpolator(OvershootInterpolator())
            .withEndAction {
                binding.contactName.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(120)
                    .start()
            }
            .start()
    }

    fun hide() {
        stopTimer()
        unregisterTimeAndBattery()

        binding.root.clearAnimation()
        binding.root.animate()
            .alpha(0f)
            .translationY(24f)
            .setDuration(160)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                binding.root.alpha = 1f
                binding.root.translationY = 0f
                binding.root.visibility = View.GONE
            }
            .start()
    }

    private fun setupListeners() {
        // один общий обработчик для стрелки и текста "контакты"
        val backClick = View.OnClickListener { v ->
            animateClick(v) {
                hide()
            }
        }
        binding.backButton.setOnClickListener(backClick)
        binding.headerTitle.setOnClickListener(backClick)

        binding.callButton.setOnClickListener {
            animateClick(binding.callButton) {
                when {
                    isDialing || inCall -> {
                        cancelOrEndCall()
                    }

                    else -> {
                        if (contactPlayerId == -1) {
                            Toast.makeText(
                                activity,
                                "Абонент оффлайн или ID неизвестен",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@animateClick
                        }

                        try {
                            activity.goVibrate(25)
                        } catch (_: Throwable) {}

                        nativeCallPlayer(contactPlayerId)
                        startDialingUi()
                    }
                }
            }
        }

        binding.smsButton.setOnClickListener {
            animateClick(it) {
                // заглушка под будущий экран SMS
            }
        }

        binding.blackListButton.setOnClickListener {
            animateClick(it) {
                // заглушка под блок-лист
            }
        }

        binding.deleteContactButton.setOnClickListener {
            animateClick(it) {
                deleteContact()
            }
        }

    binding.smsButton.setOnClickListener {
            animateClick(it) {
                // заглушка под будущий экран SMS
            }
        }

        binding.blackListButton.setOnClickListener {
            animateClick(it) {
                // заглушка под блок-лист
            }
        }

        binding.deleteContactButton.setOnClickListener {
            animateClick(it) {
                deleteContact()
            }
        }
    }

    private fun applyStateToUi() {
        val newState = when {
            inCall -> 2
            isDialing -> 1
            else -> 0
        }

        when (newState) {
            2 -> {
                binding.callStatus.visibility = View.VISIBLE
                val m = callSeconds / 60
                val s = callSeconds % 60
                binding.callStatus.text = String.format("Разговор • %02d:%02d", m, s)
                binding.callButtonText.text = "Завершить"
                binding.callButton.setBackgroundResource(R.drawable.tablet_contact_black_list_button_bg)
                if (timer == null) {
                    startTimer()
                }
            }

            1 -> {
                binding.callStatus.visibility = View.VISIBLE
                binding.callStatus.text = "Соединение..."
                binding.callButtonText.text = "Отменить"
                binding.callButton.setBackgroundResource(R.drawable.tablet_contact_black_list_button_bg)
                stopTimer()
            }

            else -> {
                binding.callStatus.visibility = View.GONE
                binding.callStatus.text = "00:00"
                binding.callButtonText.text = "Позвонить"
                binding.callButton.setBackgroundResource(R.drawable.tablet_contact_call_button_bg)
                stopTimer()
            }
        }

        if (newState != lastUiState) {
            lastUiState = newState
            pulseCallButton()
            animateStatusAppearance()
        }
    }

    private fun pulseCallButton() {
        binding.callButton.animate().cancel()
        binding.callButton.scaleX = 0.96f
        binding.callButton.scaleY = 0.96f
        binding.callButton.animate()
            .scaleX(1.02f)
            .scaleY(1.02f)
            .setDuration(140)
            .setInterpolator(OvershootInterpolator())
            .withEndAction {
                binding.callButton.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(100)
                    .start()
            }
            .start()
    }

    private fun animateStatusAppearance() {
        if (binding.callStatus.visibility != View.VISIBLE) return

        binding.callStatus.animate().cancel()
        binding.callStatus.alpha = 0f
        binding.callStatus.translationY = 10f
        binding.callStatus.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(150)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()
    }

    private fun startDialingUi() {
        inCall = false
        isDialing = true
        callSeconds = 0
        applyStateToUi()

        binding.callButtonIcon.animate().cancel()
        binding.callButtonIcon.rotationY = 0f
        binding.callButtonIcon.animate()
            .rotationYBy(180f)
            .setDuration(180)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()
    }

    fun onCallConnectedFromServer() {
        if (binding.root.visibility != View.VISIBLE) {
            inCall = true
            isDialing = false
            callSeconds = 0
            lastUiState = -1
            return
        }

        if (inCall) return

        isDialing = false
        inCall = true
        callSeconds = 0

        binding.callStatus.visibility = View.VISIBLE
        binding.callStatus.text = "Разговор • 00:00"
        binding.callButtonText.text = "Завершить"
        binding.callButton.setBackgroundResource(R.drawable.tablet_contact_black_list_button_bg)

        try {
            activity.goVibrate(20)
        } catch (_: Throwable) {}

        Toast.makeText(activity, "Собеседник принял звонок", Toast.LENGTH_SHORT).show()

        lastUiState = -1
        applyStateToUi()

        binding.root.animate()
            .scaleX(1.02f)
            .scaleY(1.02f)
            .setDuration(140)
            .setInterpolator(OvershootInterpolator())
            .withEndAction {
                binding.root.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(120)
                    .start()
            }
            .start()
    }

    private fun cancelOrEndCall() {
        if (contactPlayerId != -1) {
            nativeEndCall(contactPlayerId)
        }

        try {
            activity.goVibrate(20)
        } catch (_: Throwable) {}

        inCall = false
        isDialing = false
        callSeconds = 0
        lastUiState = -1
        applyStateToUi()

        binding.callButtonIcon.animate().cancel()
        binding.callButtonIcon.rotationY = 0f
        binding.callButtonIcon.animate()
            .rotationYBy(180f)
            .setDuration(160)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                binding.callButtonIcon.rotationY = 0f
            }
            .start()
    }

    private fun startTimer() {
        stopTimer()
        timer = object : CountDownTimer(24L * 60L * 60L * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                if (!inCall) {
                    cancel()
                    return
                }
                callSeconds++
                updateTimerText()
            }

            override fun onFinish() {}
        }.start()
    }

    private fun stopTimer() {
        timer?.cancel()
        timer = null
    }

    private fun updateTimerText() {
        val m = callSeconds / 60
        val s = callSeconds % 60
        binding.callStatus.text = String.format("Разговор • %02d:%02d", m, s)
    }

    private fun deleteContact() {
        val number = binding.phoneNumber.text.toString().trim()
        if (number.isEmpty()) {
            hide()
            return
        }

        val contacts = TabletContactsStorage.load(activity)
        val newList = contacts.filterNot { it.number == number }
        TabletContactsStorage.save(activity, newList)

        Toast.makeText(activity, "Контакт удалён", Toast.LENGTH_SHORT).show()

        hide()
    }

    private fun animateClick(view: View, onEnd: () -> Unit) {
        view.animate().cancel()
        view.animate()
            .scaleX(0.94f)
            .scaleY(0.94f)
            .setDuration(80)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(80)
                    .setInterpolator(AccelerateDecelerateInterpolator())
                    .withEndAction { onEnd() }
                    .start()
            }
            .start()
    }

    private fun registerTimeAndBattery() {
        if (receiversRegistered) return
        try {
            val tf = IntentFilter().apply {
                addAction(Intent.ACTION_TIME_TICK)
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
            }
            activity.registerReceiver(timeReceiver, tf)
        } catch (_: Exception) {}

        try {
            val bf = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val sticky = activity.registerReceiver(batteryReceiver, bf)
            if (sticky != null) updateBatteryFrom(sticky)
        } catch (_: Exception) {}

        receiversRegistered = true
    }

    private fun unregisterTimeAndBattery() {
        if (!receiversRegistered) return
        try {
            activity.unregisterReceiver(timeReceiver)
        } catch (_: Exception) {}
        try {
            activity.unregisterReceiver(batteryReceiver)
        } catch (_: Exception) {}
        receiversRegistered = false
    }

    private fun updateTimeNow() {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        binding.tvTime?.text = sdf.format(Date())
    }

    private fun updateBatteryFrom(intent: Intent) {
        val iv = binding.ivBattery ?: return

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        var pct: Float = 0F
        if (level >= 0 && scale > 0) {
            pct = round(level * 100f / scale)
        }

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL

        if (charging) {
            iv.setImageResource(R.drawable.tablet_battery_charge)
            return
        }

        when {
            pct >= 90 -> iv.setImageResource(R.drawable.tablet_battery_full)
            pct >= 75 -> iv.setImageResource(R.drawable.tablet_battery_75)
            pct >= 50 -> iv.setImageResource(R.drawable.tablet_battery_50)
            pct >= 25 -> iv.setImageResource(R.drawable.tablet_battery_25)
            else      -> iv.setImageResource(R.drawable.tablet_battery_low)
        }
    }

    companion object {
        init {
        }
    }
}
