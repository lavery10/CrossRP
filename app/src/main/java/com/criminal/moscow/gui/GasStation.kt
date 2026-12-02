package com.criminal.moscow.gui

import android.animation.ValueAnimator
import android.graphics.drawable.Drawable
import android.media.MediaPlayer
import android.os.CountDownTimer
import android.view.View
import android.widget.SeekBar
import android.widget.SeekBar.OnSeekBarChangeListener
import com.criminal.launcher.utils.JsonUtilKt
import com.criminal.moscow.R
import com.criminal.moscow.core.Samp.activity
import com.criminal.moscow.databinding.GasStationLayoutBinding
import com.criminal.moscow.gui.models.FuelInfo
import com.criminal.moscow.gui.models.TankInfo
import com.criminal.moscow.gui.util.EasyAnimation.Companion.INSTANCE
import eightbitlab.com.blurview.RenderScriptBlur
import org.json.JSONObject
import java.util.Locale
import kotlin.jvm.internal.Intrinsics
import kotlin.jvm.internal.Reflection


class GasStation : NativeGui<GasStationLayoutBinding>(Reflection.getOrCreateKotlinClass(GasStationLayoutBinding::class.java), false, false, true, true) {
    var decorView: View = activity.window.decorView
    var background: Drawable = decorView.background

    val gasStationLayoutBinding = getBinding() as GasStationLayoutBinding

    private var currentFuelLevel = 0

    var freeFuelLevel: Int = 0

    var fuelCountToBuy: Int = 0

    var fuelPrice: Int = 0
    private var fullTankAmount = 0
    private var mediaPlayer: MediaPlayer? = null

    private val TURN_ON_GAS_STATION_MP3: Int = R.raw.gas_station

    var sumPrice: Int = 0

    init {
        gasStationLayoutBinding.blurView.setupWith(gasStationLayoutBinding.mainPage, RenderScriptBlur(activity)).setFrameClearDrawable(background).setBlurRadius(20.0f)
        gasStationLayoutBinding.blurAnimView.setupWith(gasStationLayoutBinding.mainPage, RenderScriptBlur(activity)).setFrameClearDrawable(background).setBlurRadius(20.0f)
        gasStationLayoutBinding.fillGasSeekBar.setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {

                gasStationLayoutBinding.seekBarPlusCount.text = "+ $progress "

                gasStationLayoutBinding.gasTankFillUpLevel.text = "$progress л"
                sumPrice = fuelPrice * progress
                gasStationLayoutBinding.sum.text = "$sumPrice ₽"
                fuelCountToBuy = progress
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {

            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {

            }

        })

        INSTANCE.setOnClickListenerWithAnim(gasStationLayoutBinding.fullGasTankButton){
            gasStationLayoutBinding.fillGasSeekBar.progress = freeFuelLevel

        }

        INSTANCE.setOnClickListenerWithAnim(gasStationLayoutBinding.bankCardTypeButton){
            val json = JSONObject()
            json.put("id",2)
            json.put("fuel",fuelCountToBuy)
            json.put("price",sumPrice)
            onSendDataServer(json.toString())
        }

        INSTANCE.setOnClickListenerWithAnim(gasStationLayoutBinding.walletTypeButton){
            val json = JSONObject()
            json.put("id",1)
            json.put("fuel",fuelCountToBuy)
            json.put("price",sumPrice)
            onSendDataServer(json.toString())
        }

        INSTANCE.setOnClickListenerWithAnim(gasStationLayoutBinding.exitButton){
            val json = JSONObject()
            json.put("id",0)
            onSendDataServer(json.toString())
        }
    }

    private fun setFuelType(list: List<FuelInfo>) {

        gasStationLayoutBinding.blurAnimView.visibility = View.GONE
        for (fuelInfo in list) {
            val lowerCase: String = fuelInfo.fuelType.lowercase(Locale.ROOT)
            val hashCode = lowerCase.hashCode()
            if (hashCode != 1817) {
                if (hashCode != 1820) {
                    if (hashCode != 1823) {
                        if (hashCode == 34446 && lowerCase == "дт") {
                            gasStationLayoutBinding.fuelTypeDtPrice.text = fuelInfo.price.toString() + " ₽ / л"
                            if (fuelInfo.isAvailable == 1) {
                                this.fuelPrice = fuelInfo.price
                                gasStationLayoutBinding.fuelTypeDt.setBackgroundResource(R.drawable.gas_station_fuel_type_pressed_bg)
                            } else {
                                gasStationLayoutBinding.fuelTypeDt.setBackgroundResource(R.drawable.gas_station_fuel_type_not_pressed_bg)
                            }
                        }
                    } else if (lowerCase == "98") {
                        gasStationLayoutBinding.fuelType98Price.text = fuelInfo.price.toString() + " ₽ / л"
                        if (fuelInfo.isAvailable == 1) {
                            this.fuelPrice = fuelInfo.price
                            gasStationLayoutBinding.fuelType98.setBackgroundResource(R.drawable.gas_station_fuel_type_pressed_bg)
                        } else {
                            gasStationLayoutBinding.fuelType98.setBackgroundResource(R.drawable.gas_station_fuel_type_not_pressed_bg)
                        }
                    }
                } else if (lowerCase == "95") {
                    gasStationLayoutBinding.fuelType95Price.text = fuelInfo.price.toString() + " ₽ / л"
                    if (fuelInfo.isAvailable == 1) {
                        this.fuelPrice = fuelInfo.price
                        gasStationLayoutBinding.fuelType95.setBackgroundResource(R.drawable.gas_station_fuel_type_pressed_bg)
                    } else {
                        gasStationLayoutBinding.fuelType95.setBackgroundResource(R.drawable.gas_station_fuel_type_not_pressed_bg)
                    }
                }
            } else if (lowerCase == "92") {
                gasStationLayoutBinding.fuelType92Price.text = fuelInfo.price.toString() + " ₽ / л"
                if (fuelInfo.isAvailable == 1) {
                    this.fuelPrice = fuelInfo.price
                    gasStationLayoutBinding.fuelType92.setBackgroundResource(R.drawable.gas_station_fuel_type_pressed_bg)
                } else {
                    gasStationLayoutBinding.fuelType92.setBackgroundResource(R.drawable.gas_station_fuel_type_not_pressed_bg)
                }
            }
        }
    }

    private fun setTankInfo(tankInfo: TankInfo) {
        this.fullTankAmount = tankInfo.fullTankFuelLevel
        this.currentFuelLevel = tankInfo.currentFuelLevel
        gasStationLayoutBinding.tankInfoFullLevel.text = "/" + tankInfo.fullTankFuelLevel.toString()
        gasStationLayoutBinding.tankInfoCurrentLevel.text = tankInfo.currentFuelLevel.toString()
        this.freeFuelLevel = tankInfo.fullTankFuelLevel - tankInfo.currentFuelLevel
        gasStationLayoutBinding.gasTankFreeLevel.text = freeFuelLevel.toString() + " л"
        gasStationLayoutBinding.seekBarAllCount.text = "/ " + freeFuelLevel.toString() + " л"
        gasStationLayoutBinding.seekBarPlusCount.text = "+ 0 "
        gasStationLayoutBinding.gasTankFillUpLevel.text = "0 л"
        gasStationLayoutBinding.sum.text = "0 ₽"
        gasStationLayoutBinding.fillGasSeekBar.max = freeFuelLevel
        gasStationLayoutBinding.fillGasSeekBar.progress = 0
    }

    private fun startFuelAnimation() {
        playSound(this.TURN_ON_GAS_STATION_MP3, false)
        gasStationLayoutBinding.blurAnimView.visibility = View.VISIBLE
        var secondsLeft = 7
        object : CountDownTimer(7000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                gasStationLayoutBinding.secondsLeftTitle.text = formatSeconds(secondsLeft)
                gasStationLayoutBinding.secondsLeftTimer.text = secondsLeft.toString()
                secondsLeft--
            }

            override fun onFinish() {
                stopSound()
                val json = JSONObject()
                json.put("id",3)
                println(json.toString())
                onSendDataServer(json.toString())
            }

        }.start()
        val ofFloat = ValueAnimator.ofFloat(*floatArrayOf(0.0f, 1.0f))
        ofFloat.addUpdateListener {
            val animatedValue: Any = it.getAnimatedValue()
            gasStationLayoutBinding.gasContainer.progress = (animatedValue as Float)
        }
        ofFloat.setDuration(7000)
        ofFloat.start()
    }

    fun formatSeconds(i: Int): String {
        val i2 = i % 10
        val i3 = i % 100
        if (i2 == 1 && i3 != 11) {
            return "секунда"
        }
        if (2 > i2 || i2 >= 5 || (i3 >= 10 && i3 <= 20)) {
            return "секунд"
        }
        return "секунды"
    }

    private fun playSound(i: Int, z: Boolean) {
        this.mediaPlayer = MediaPlayer.create(activity, i)
        if (mediaPlayer == null) {
            mediaPlayer = null
        }
        mediaPlayer!!.isLooping = z

        if (mediaPlayer!!.isPlaying) {
            val mediaPlayer4 = this.mediaPlayer
            if (mediaPlayer4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mediaPlayer")
            } else {
                mediaPlayer = mediaPlayer4
            }
            mediaPlayer!!.pause()
            return
        }
        mediaPlayer!!.start()
    }

    fun stopSound() {
        if (mediaPlayer == null) {
            mediaPlayer = null
        }
        mediaPlayer!!.stop()
    }

    override fun receivePacket(rpcid: Int, data: String?) {
        when(rpcid){
            0 -> {
                setFuelType(JsonUtilKt.toListModel(data, FuelInfo::class.java))
                return
            }
            1 -> {
                setTankInfo((JsonUtilKt.toModel(data, TankInfo::class.java)))
                return
            }
            2 -> {
                startFuelAnimation()
                return
            }
        }
    }

}