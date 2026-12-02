package com.criminal.moscow.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Handler
import android.os.Looper
import androidx.annotation.RawRes
import kotlin.math.max
import kotlin.math.min

enum class TurnState { OFF, LEFT, RIGHT, HAZARD }

/**
 * Движок поворотников:
 * - всегда играет только один тик (без наложений);
 * - панорама: LEFT/RIGHT смещаются влево/вправо, HAZARD по центру;
 * - громкость: своя в салоне + плавное затухание по дистанции на улице;
 * - мягкий фейд при остановке.
 */
class TurnSignalEngine(
    ctx: Context,
    @RawRes tick1Res: Int,
    @RawRes tick2Res: Int,
    private val tickIntervalMs: Long = 400L,
    private val insideBase: Float = 1.0f,     // громкость в салоне (0..1)
    private val outsideBase: Float = 0.35f,   // базовая громкость вне авто
    private val maxDistanceMeters: Float = 30f // полная тишина дальше этого
) {
    private val handler = Handler(Looper.getMainLooper())
    private var soundPool: SoundPool
    private var disposed = false

    private var tick1Id = 0
    private var tick2Id = 0
    private var nextIsTick1 = true

    private var loopRunnable: Runnable? = null
    private var lastStreamId: Int = 0

    // текущее состояние
    private var isOn = false
    private var state: TurnState = TurnState.OFF
    private var isInside = true
    private var distanceM = 0f

    init {
        val aa = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setAudioAttributes(aa)
            .setMaxStreams(2)
            .build()

        tick1Id = soundPool.load(ctx, tick1Res, /*priority*/1)
        tick2Id = soundPool.load(ctx, tick2Res, /*priority*/1)
    }

    fun release() {
        if (disposed) return
        stopLoop(immediate = true)
        soundPool.release()
        disposed = true
    }

    /**
     * Главный вход: обновляй этим методом при любом изменении
     * - enabled: поворотник по факту должен тикать?
     * - newState: LEFT/RIGHT/HAZARD/OFF
     * - playerInsideVehicle: игрок в салоне?
     * - vehicleDistanceMeters: если снаружи — дистанция до источника (0f если внутри)
     */
    fun update(
        enabled: Boolean,
        newState: TurnState,
        playerInsideVehicle: Boolean,
        vehicleDistanceMeters: Float
    ) {
        isOn = enabled && newState != TurnState.OFF
        state = newState
        isInside = playerInsideVehicle
        distanceM = vehicleDistanceMeters

        if (!isOn) {
            stopLoop(immediate = false)
            return
        }
        startLoopIfNeeded()
    }

    private fun startLoopIfNeeded() {
        if (loopRunnable != null) return
        loopRunnable = object : Runnable {
            override fun run() {
                playOneTick()
                handler.postDelayed(this, tickIntervalMs)
            }
        }
        handler.post(loopRunnable!!)
    }

    private fun stopLoop(immediate: Boolean) {
        loopRunnable?.let { handler.removeCallbacks(it) }
        loopRunnable = null

        if (lastStreamId != 0) {
            if (immediate) {
                soundPool.stop(lastStreamId)
            } else {
                fadeOutAndStop(lastStreamId, 80L)
            }
            lastStreamId = 0
        }
    }

    private fun playOneTick() {
        if (disposed) return

        val (lVol, rVol) = computeVolumes()
        val sampleId = if (nextIsTick1) tick1Id else tick2Id
        nextIsTick1 = !nextIsTick1

        // исключаем накапливание «хора»
        if (lastStreamId != 0) soundPool.stop(lastStreamId)

        lastStreamId = soundPool.play(
            sampleId,
            /* leftVolume  */ lVol,
            /* rightVolume */ rVol,
            /* priority    */ 2,
            /* loop        */ 0,
            /* rate        */ 1f
        )
    }

    /** громкость + панорама */
    private fun computeVolumes(): Pair<Float, Float> {
        val base = if (isInside) insideBase else outsideBase

        // плавное затухание: 0м => 1.0, maxDistance => 0.0
        val t = min(1f, max(0f, distanceM / maxDistanceMeters))
        val distanceAtten = (1f - t) * (1f - 0.15f * t)

        var vol = base * distanceAtten
        vol = vol.coerceIn(0f, 1f)

        return when (state) {
            TurnState.LEFT   -> (vol to (vol * 0.55f))
            TurnState.RIGHT  -> ((vol * 0.55f) to vol)
            TurnState.HAZARD -> (vol to vol)
            TurnState.OFF    -> (0f to 0f)
        }
    }

    private fun fadeOutAndStop(streamId: Int, durationMs: Long) {
        val steps = 3
        val stepDur = durationMs / steps
        for (i in 1..steps) {
            handler.postDelayed({
                val k = 1f - (i / steps.toFloat())
                soundPool.setVolume(streamId, k, k)
                if (i == steps) soundPool.stop(streamId)
            }, i * stepDur)
        }
    }
}
