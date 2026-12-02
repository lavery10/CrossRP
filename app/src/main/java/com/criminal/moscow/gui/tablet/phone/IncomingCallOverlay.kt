// Created by CROSS
package com.criminal.moscow.gui.tablet.phone

import android.media.MediaPlayer
import android.os.CountDownTimer
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import com.criminal.moscow.R
import com.criminal.moscow.core.Samp
import com.criminal.moscow.databinding.IncomingCallBinding

class IncomingCallOverlay(
    private val activity: Samp,
    private val binding: IncomingCallBinding
) {

    private var callerId: Int = -1
    private var listenersSet = false
    private var isIncoming: Boolean = false
    private var callActive: Boolean = false
    private var callSeconds: Int = 0
    private var timer: CountDownTimer? = null
    private var ringtonePlayer: MediaPlayer? = null

    private external fun nativeAcceptCall(callerId: Int)
    private external fun nativeDeclineCall(callerId: Int)

    fun show(id: Int, name: String, incoming: Boolean = true) {
        callerId = id
        isIncoming = incoming
        callActive = false
        callSeconds = 0

        stopTimer()
        stopRingtone()

        binding.contactName.text = name.ifBlank { "Абонент" }
        binding.subscriberTv.text = if (incoming) {
            "Входящий вызов"
        } else {
            "Исходящий вызов"
        }

        binding.callTimer.visibility = View.GONE
        binding.callTimer.text = "00:00"

        binding.phone.visibility = View.VISIBLE

        binding.acceptBtn.visibility = if (incoming) View.VISIBLE else View.GONE
        binding.acceptBtn.isEnabled = incoming

        binding.incomingCallCard.post {
            binding.incomingCallCard.alpha = 0f
            binding.incomingCallCard.translationX = -binding.incomingCallCard.width * 0.4f
            binding.incomingCallCard.translationY = 0f
            binding.incomingCallCard.scaleX = 0.9f
            binding.incomingCallCard.scaleY = 0.9f

            binding.incomingCallCard.animate()
                .alpha(1f)
                .translationX(0f)
                .scaleX(1.03f)
                .scaleY(1.03f)
                .setDuration(220)
                .setInterpolator(OvershootInterpolator())
                .withEndAction {
                    binding.incomingCallCard.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(120)
                        .setInterpolator(AccelerateDecelerateInterpolator())
                        .start()
                }
                .start()
        }

        pulseButton(binding.rejectBtn, delay = 30L)
        if (incoming) {
            pulseButton(binding.acceptBtn, delay = 60L)
        }

        if (incoming) {
            startRingtone()
        }

        try {
            activity.goVibrate(50)
        } catch (_: Throwable) { }

        setupListenersOnce()
    }

    fun hide() {
        if (binding.phone.visibility != View.VISIBLE) {
            return
        }

        callActive = false
        stopTimer()
        stopRingtone()

        binding.incomingCallCard.animate()
            .alpha(0f)
            .translationX(-binding.incomingCallCard.width * 0.3f)
            .setDuration(150)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                binding.phone.visibility = View.GONE
            }
            .start()
    }

    fun onCallConnectedFromServer() {
        stopRingtone()

        if (!callActive) {
            binding.subscriberTv.text = "Разговор"
            binding.callTimer.visibility = View.VISIBLE

            startCallTimer()

            binding.acceptBtn.visibility = View.GONE

            try {
                activity.goVibrate(40)
            } catch (_: Throwable) { }

            binding.incomingCallCard.animate()
                .scaleX(1.04f)
                .scaleY(1.04f)
                .setDuration(160)
                .setInterpolator(OvershootInterpolator())
                .withEndAction {
                    binding.incomingCallCard.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(120)
                        .setInterpolator(AccelerateDecelerateInterpolator())
                        .start()
                }
                .start()
        }
    }

    private fun startCallTimer() {
        callActive = true
        callSeconds = 0
        stopTimer()

        binding.callTimer.text = "00:00"
        binding.callTimer.alpha = 0f
        binding.callTimer.scaleX = 0.9f
        binding.callTimer.scaleY = 0.9f
        binding.callTimer.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(160)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()

        timer = object : CountDownTimer(Long.MAX_VALUE, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                if (!callActive) {
                    cancel()
                    return
                }
                callSeconds++
                val m = callSeconds / 60
                val s = callSeconds % 60
                binding.callTimer.text = String.format("%02d:%02d", m, s)

                binding.callTimer.animate().cancel()
                binding.callTimer.scaleX = 1.0f
                binding.callTimer.scaleY = 1.0f
                binding.callTimer.animate()
                    .scaleX(1.06f)
                    .scaleY(1.06f)
                    .setDuration(90)
                    .setInterpolator(AccelerateDecelerateInterpolator())
                    .withEndAction {
                        binding.callTimer.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(90)
                            .start()
                    }
                    .start()
            }

            override fun onFinish() { }
        }.start()
    }

    private fun stopTimer() {
        timer?.cancel()
        timer = null
    }

    private fun startRingtone() {
        if (ringtonePlayer != null) return

        ringtonePlayer = MediaPlayer.create(activity, R.raw.incoming_call)?.apply {
            isLooping = true
            start()
        }
    }

    private fun stopRingtone() {
        try {
            ringtonePlayer?.apply {
                stop()
                release()
            }
        } catch (_: Throwable) {
        } finally {
            ringtonePlayer = null
        }
    }

    private fun pulseButton(view: View, delay: Long = 0L) {
        view.animate().cancel()
        view.scaleX = 0.9f
        view.scaleY = 0.9f
        view.alpha = 0.9f
        view.animate()
            .setStartDelay(delay)
            .scaleX(1.05f)
            .scaleY(1.05f)
            .alpha(1f)
            .setDuration(200)
            .setInterpolator(OvershootInterpolator())
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(140)
                    .setInterpolator(AccelerateDecelerateInterpolator())
                    .start()
            }
            .start()
    }

    private fun setupListenersOnce() {
        if (listenersSet) return
        listenersSet = true

        binding.acceptBtn.setOnClickListener {
            if (callerId != -1) {
                try {
                    activity.goVibrate(30)
                } catch (_: Throwable) { }
                pulseButton(binding.acceptBtn)
                nativeAcceptCall(callerId)
            }
        }

        binding.rejectBtn.setOnClickListener {
            if (callerId != -1) {
                try {
                    activity.goVibrate(30)
                } catch (_: Throwable) { }
                pulseButton(binding.rejectBtn)
                nativeDeclineCall(callerId)
            }
            callActive = false
            stopTimer()
            stopRingtone()
            hide()
        }
    }
}
