package com.criminal.moscow.gui.car_showroom

import android.view.View
import android.widget.TextView
import com.criminal.launcher.utils.JsonUtilKt
import com.criminal.moscow.databinding.CarShowroomLayoutBinding
import com.criminal.moscow.gui.NativeGui
import com.criminal.moscow.gui.util.EasyAnimation.Companion.INSTANCE
import org.json.JSONObject
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.jvm.internal.Intrinsics
import kotlin.jvm.internal.Reflection


class CarShowroom : NativeGui<CarShowroomLayoutBinding>(Reflection.getOrCreateKotlinClass(CarShowroomLayoutBinding::class.java), false, false, true, true) {

    val carShowroomLayoutBinding = getBinding() as CarShowroomLayoutBinding

    private val carsAdapter: CarsAdapter = CarsAdapter()
    private val colorsAdapter: ColorsAdapter = ColorsAdapter()

    val dec: DecimalFormat = DecimalFormat("###,###,###,###,###", DecimalFormatSymbols(Locale.ENGLISH))
    private var isFirstCars = false

    init {
        isFirstCars = true
        carShowroomLayoutBinding.colorsRc.setAdapter(colorsAdapter)
        carShowroomLayoutBinding.carsRc.setAdapter(carsAdapter)

        colorsAdapter.colorClickListener = object : ColorsAdapter.OnColorClickListener{
            override fun onColorClickListener(str: Int) {
                carsAdapter.color = str
                carsAdapter.notifyDataSetChanged()
                val json = JSONObject()
                json.put("id", 1)
                json.put("data", str)
                onSendDataServer(json.toString())
            }

        }
        carsAdapter.carClickListener = object : CarsAdapter.OnCarClickListener{
            override fun onCarClickListener(carInfo: CarInfo) {
                carShowroomLayoutBinding.capacity.text = carInfo.fuelCapacity.toString() + " литров"
                carShowroomLayoutBinding.speed.text = carInfo.speed.toString() + " км/ч"
                carShowroomLayoutBinding.carPrice.text = "₽ " + dec.format(Integer.valueOf(carInfo.price))
                carShowroomLayoutBinding.trunkCapacity.text = carInfo.trunkCapacity.toString() + " слота(-ов)"
                val json = JSONObject()
                json.put("id", 2)
                json.put("data", carInfo.carId)
                onSendDataServer(json.toString())
            }

        }

        INSTANCE.setOnClickListenerWithAnim(carShowroomLayoutBinding.exitButton) {
            val json = JSONObject()
            json.put("id", 0)
            onSendDataServer(json.toString())
        }

        INSTANCE.setOnClickListenerWithAnim(carShowroomLayoutBinding.testDriveButton) {
            val json = JSONObject()
            json.put("id", 3)
            onSendDataServer(json.toString())
        }

        INSTANCE.setOnClickListenerWithAnim(carShowroomLayoutBinding.buyButton) {
            val json = JSONObject()
            json.put("id", 4)
            onSendDataServer(json.toString())
        }
    }

    private fun addCars(list: MutableList<CarInfo>) {
        if (this.isFirstCars) {
            carShowroomLayoutBinding.capacity.text = list[0].fuelCapacity.toString() + " литров"
            carShowroomLayoutBinding.speed.text = list[0].speed.toString() + " км/ч"
            carShowroomLayoutBinding.carPrice.text = "₽ " + dec.format(Integer.valueOf(list[0].price))
            carShowroomLayoutBinding.trunkCapacity.text = list[0].trunkCapacity.toString() + " слота(-ов)"
            list[0].isChosen = true
            this.isFirstCars = false
        }
        carsAdapter.addCars(list)
    }

    private fun setBalance(money: Int) {
        carShowroomLayoutBinding.balance.text = "₽ " + dec.format(money)
    }

    private fun setCarShowroomClass(showroomInfo: ShowroomInfo) {

        if (showroomInfo.type == ShowRoomType.CAR.ordinal) {
            carShowroomLayoutBinding.carShowroomType.text = "Автосалон"
        } else if (showroomInfo.type == ShowRoomType.MOTO.ordinal) {
            carShowroomLayoutBinding.carShowroomType.text = "Мотосалон"
        }

        if (showroomInfo.level == ShowRoomLevel.HIGH.ordinal) {
            carShowroomLayoutBinding.carShowroomClass.text = "Класс: высокий"
        } else if
                (showroomInfo.level == ShowRoomLevel.MEDIUM.ordinal)
        {
            carShowroomLayoutBinding.carShowroomClass.text = "Класс: средний"
        } else if (showroomInfo.level == ShowRoomLevel.LOW.ordinal)
        {
            carShowroomLayoutBinding.carShowroomClass.text = "Класс: низкий"
        } else if (showroomInfo.level == ShowRoomLevel.NONE.ordinal)
        {
            carShowroomLayoutBinding.carShowroomClass.visibility = View.GONE
        }
    }

    override fun receivePacket(rpcid: Int, data: String?) {
        when(rpcid) {
            0 -> addCars(JsonUtilKt.toListModel(data, CarInfo::class.java))
            1 -> if (data != null) { setBalance(data.toInt()) }
            2 -> setCarShowroomClass(JsonUtilKt.toModel(data, ShowroomInfo::class.java))
            3 -> colorsAdapter.submitList(JsonUtilKt.toListModel(data, ColorItem::class.java))
        }
    }

    enum class ShowRoomType(val type: String) {
        CAR("CAR"),
        MOTO("MOTO");
    }
    enum class ShowRoomLevel(val level: String) {
        HIGH("HIGH"),
        MEDIUM("MEDIUM"),
        LOW("LOW"),
        NONE("NONE");
    }
}