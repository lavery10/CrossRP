package com.criminal.moscow.gui.tuning

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.criminal.moscow.R
import com.criminal.moscow.databinding.TuningVinylItemBinding
import com.criminal.moscow.gui.util.EasyAnimation
import kotlin.jvm.internal.Intrinsics


class VinylAdapter : RecyclerView.Adapter<VinylAdapter.ViewHolder>() {

    var vinylClickListener: OnVinylClickListener? = null

    interface OnVinylClickListener {
        fun onVinylClickListener(vinylItem: VinylItem?)
    }

    var vinylList: MutableList<VinylItem?> = mutableListOf()
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = TuningVinylItemBinding.inflate(inflater, parent, false)

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val vinylItem = vinylList[position]!!
        with(holder.bind) {
            when (vinylItem.vinylId) {
                0 -> vinylIc.setImageResource(R.drawable.vinyl_0)
                1 -> vinylIc.setImageResource(R.drawable.vinyl_1)
                2 -> vinylIc.setImageResource(R.drawable.vinyl_2)
                3 -> vinylIc.setImageResource(R.drawable.vinyl_3)
                4 -> vinylIc.setImageResource(R.drawable.vinyl_4)
                5 -> vinylIc.setImageResource(R.drawable.vinyl_5)
                6 -> vinylIc.setImageResource(R.drawable.vinyl_6)
                7 -> vinylIc.setImageResource(R.drawable.vinyl_7)
                8 -> vinylIc.setImageResource(R.drawable.vinyl_8)
                9 -> vinylIc.setImageResource(R.drawable.vinyl_9)
                10 -> vinylIc.setImageResource(R.drawable.vinyl_10)
                11 -> vinylIc.setImageResource(R.drawable.vinyl_11)
                12 -> vinylIc.setImageResource(R.drawable.vinyl_12)
                13 -> vinylIc.setImageResource(R.drawable.vinyl_13)
                14 -> vinylIc.setImageResource(R.drawable.vinyl_14)
                15 -> vinylIc.setImageResource(R.drawable.vinyl_15)
                16 -> vinylIc.setImageResource(R.drawable.vinyl_16)
                17 -> vinylIc.setImageResource(R.drawable.vinyl_17)
                18 -> vinylIc.setImageResource(R.drawable.vinyl_19)
                19 -> vinylIc.setImageResource(R.drawable.vinyl_19)
                20 -> vinylIc.setImageResource(R.drawable.vinyl_20)
                21 -> vinylIc.setImageResource(R.drawable.vinyl_21)
                22 -> vinylIc.setImageResource(R.drawable.vinyl_22)
                23 -> vinylIc.setImageResource(R.drawable.vinyl_23)
            }
            installedIc.visibility = if (vinylItem.isInstalled) View.VISIBLE else View.GONE
            EasyAnimation.INSTANCE.setOnClickListenerWithAnim(holder.bind.vinylItem) {

                for (vinylItem2 in vinylList) {
                    if (vinylItem2 != null) {
                        vinylItem2.isPressed = vinylItem2.vinylId == vinylItem.vinylId
                    }
                }
                if (vinylClickListener == null) {
                    vinylClickListener = null
                }
                vinylClickListener!!.onVinylClickListener(vinylItem)
                notifyDataSetChanged()
            }
        }

    }

    override fun getItemCount(): Int {
        return this.vinylList.size
    }

    fun setItems(list: MutableList<VinylItem?>) {
        this.vinylList = list
        notifyDataSetChanged()
    }

    fun getItems(): MutableList<VinylItem?> {
        return this.vinylList
    }

    class ViewHolder(val bind: TuningVinylItemBinding) : RecyclerView.ViewHolder(bind.root)
}