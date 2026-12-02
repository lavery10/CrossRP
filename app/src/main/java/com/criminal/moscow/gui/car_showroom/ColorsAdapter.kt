package com.criminal.moscow.gui.car_showroom

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.criminal.moscow.databinding.CarShowroomColorItemBinding
import com.criminal.moscow.gui.util.EasyAnimation.Companion.INSTANCE


class ColorsAdapter(COMPORATOR: ColorsAdapterCOMPARATOR = ColorsAdapterCOMPARATOR()) : ListAdapter<ColorItem, ColorsAdapter.ViewHolder>(COMPORATOR) {


    var colorClickListener: OnColorClickListener? = null
    interface OnColorClickListener {
        fun onColorClickListener(str: Int)
    }

    class ViewHolder(val bind: CarShowroomColorItemBinding) : RecyclerView.ViewHolder(bind.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = CarShowroomColorItemBinding.inflate(inflater, parent, false)

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        with(holder.bind) {
            val colorItem = getItem(position) as ColorItem
            carShowroomColorItem.backgroundTintList =
                ColorStateList.valueOf(Color.parseColor(colorItem.color))

            INSTANCE.setOnClickListenerWithAnim(carShowroomColorItem) {

                if (colorClickListener == null) {
                    colorClickListener = null
                }
                colorClickListener!!.onColorClickListener(colorItem.colori)
            }
        }

    }
}