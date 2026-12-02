package com.criminal.moscow.gui.tablet

import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.criminal.moscow.R
import com.criminal.moscow.core.Samp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TabletMainUI(
    private val activity: Samp,
    private val onMusicClick: () -> Unit,
    private val onPhoneClick: () -> Unit
) {

    private val root: ConstraintLayout =
        LayoutInflater.from(activity).inflate(R.layout.tablet_home, null) as ConstraintLayout

    private var attached = false

    private val appsRecycler: RecyclerView = root.findViewById(R.id.apps)
    private val exitButton: View = root.findViewById(R.id.exit_button)

    private val tvTime: TextView? = root.findViewById(R.id.tv_time)
    private val tvOperator: TextView? = root.findViewById(R.id.tv_operator)
    private val ivBattery: ImageView? = root.findViewById(R.id.iv_battery)

    private val appAdapter = TabletAppAdapter(object : TabletAppAdapter.OnItemClickListener {
        override fun onItemClick(position: Int) {
            when (position) {
                0 -> onMusicClick.invoke()
                1 -> {
                    onPhoneClick.invoke()
                    Samp.showTabletContactsStatic()
                }
                else -> {}
            }
        }
    })

    private var receiversRegistered = false

    private val timeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: android.content.Context?, intent: Intent?) {
            updateTimeNow()
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: android.content.Context?, intent: Intent?) {
            if (intent != null) updateBatteryFrom(intent)
        }
    }

    init {
        setupRecycler()
        setupButtons()
        tvOperator?.text = "Cross Telecom"
        root.visibility = View.GONE
        root.isClickable = false
        root.isFocusable = false
    }

    fun show() {
        attachOnce()

        if (root.visibility != View.VISIBLE) {
            root.visibility = View.VISIBLE
            root.isClickable = true
            root.isFocusable = true

            root.alpha = 0f
            root.translationY = 40f
            root.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(180)
                .start()
        }

        registerTimeAndBattery()
        updateTimeNow()
        bringToFront()
    }

    fun hide() {
        if (root.visibility != View.VISIBLE) {
            unregisterTimeAndBattery()
            return
        }

        root.animate()
            .alpha(0f)
            .translationY(40f)
            .setDuration(150)
            .withEndAction {
                root.visibility = View.GONE
                root.isClickable = false
                root.isFocusable = false
                unregisterTimeAndBattery()
            }
            .start()
    }

    fun isVisible(): Boolean =
        root.visibility == View.VISIBLE

    private fun setupRecycler() {
        if (appsRecycler.layoutManager !is GridLayoutManager) {
            appsRecycler.layoutManager = GridLayoutManager(activity, 8)
        }
        appsRecycler.adapter = appAdapter
        appsRecycler.itemAnimator = null
    }

    private fun setupButtons() {
        exitButton.setOnClickListener {
            animateClick(it) { hide() }
        }
    }

    private fun attachOnce() {
        if (attached) return

        val content = activity.findViewById<ViewGroup>(android.R.id.content)
            ?: throw IllegalStateException("Content root not found")

        (root.parent as? ViewGroup)?.removeView(root)

        content.addView(
            root,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        attached = true
    }

    private fun bringToFront() {
        try {
            root.bringToFront()
            root.elevation = 10000f
            root.translationZ = 10000f
            root.requestLayout()
            root.invalidate()
        } catch (_: Exception) {
        }
    }

    private fun animateClick(view: View, onEnd: () -> Unit) {
        view.animate().cancel()
        view.animate()
            .scaleX(0.94f)
            .scaleY(0.94f)
            .setDuration(80)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(80)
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
        try { activity.unregisterReceiver(timeReceiver) } catch (_: Exception) {}
        try { activity.unregisterReceiver(batteryReceiver) } catch (_: Exception) {}
        receiversRegistered = false
    }

    private fun updateTimeNow() {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        tvTime?.text = sdf.format(Date())
    }

    private fun updateBatteryFrom(intent: Intent) {
        val iv = ivBattery ?: return

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        var pct = 0f
        if (level >= 0 && scale > 0) {
            pct = kotlin.math.round(level * 100f / scale)
        }

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL

        if (charging) {
            iv.setImageResource(R.drawable.tablet_battery_charge)
            return
        }

        when {
            pct >= 90f -> iv.setImageResource(R.drawable.tablet_battery_full)
            pct >= 75f -> iv.setImageResource(R.drawable.tablet_battery_75)
            pct >= 50f -> iv.setImageResource(R.drawable.tablet_battery_50)
            pct >= 25f -> iv.setImageResource(R.drawable.tablet_battery_25)
            else       -> iv.setImageResource(R.drawable.tablet_battery_low)
        }
    }
}
