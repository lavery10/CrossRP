package com.criminal.moscow.gui.car_showroom


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.criminal.moscow.SnapShot.Companion.SNAP_CAR
import com.criminal.moscow.SnapShot.Companion.nativeEntitySnapAddToQueue
import com.criminal.moscow.databinding.CarShowroomCarItemBinding
import com.criminal.moscow.gui.util.EasyAnimation.Companion.INSTANCE
import kotlin.jvm.internal.Intrinsics


class CarsAdapter : RecyclerView.Adapter<CarsAdapter.ViewHolder>() {

    class ViewHolder(val bind: CarShowroomCarItemBinding) : RecyclerView.ViewHolder(bind.root)

    var carClickListener: OnCarClickListener? = null
    var color: Int = 1

    interface OnCarClickListener {
        fun onCarClickListener(carInfo: CarInfo)
    }
    val carsList: MutableList<CarInfo> = mutableListOf()
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = CarShowroomCarItemBinding.inflate(inflater, parent, false)

        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return carsList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        with(holder.bind) {
            val carInfo: CarInfo = carsList[position]
            if (Intrinsics.areEqual(carInfo.isChosen as Any?, true as Any)) {
                lightBg.visibility = View.VISIBLE
            } else {
                lightBg.visibility = View.INVISIBLE
            }
            modelName.text = carInfo.modelName

            nativeEntitySnapAddToQueue(position, carIc, SNAP_CAR, carInfo.carId, color, 1, 0.75f, 20.0f, 180.0f, 30.0f)

            INSTANCE.setOnClickListenerWithAnim(carShowroomCarItem){
                carInfo.isChosen = true
                for (carInfo2 in carsList) {
                    if (carInfo2.carId != carInfo.carId) {
                        carInfo2.isChosen = false
                    }
                }

                if (carClickListener == null) {
                    carClickListener = null
                }
                carClickListener!!.onCarClickListener(carInfo)
                notifyDataSetChanged()
            }

        }
    }

    fun addCars(list: MutableList<CarInfo>) {
        val size = carsList.size
        carsList.addAll(list)
        notifyItemRangeInserted(size, carsList.size)
    }

}

