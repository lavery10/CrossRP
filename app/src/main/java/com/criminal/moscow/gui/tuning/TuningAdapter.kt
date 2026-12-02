package com.criminal.moscow.gui.tuning

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.criminal.moscow.R
import com.criminal.moscow.databinding.TuningNeonTypeItemBinding
import com.criminal.moscow.gui.util.EasyAnimation.Companion.INSTANCE
import kotlin.jvm.internal.Intrinsics


class TuningAdapter(COMPORATOR: TuningAdapterCOMPORATOR = TuningAdapterCOMPORATOR()) : ListAdapter<TuningItem, TuningAdapter.ViewHolder>(COMPORATOR) {

    class ViewHolder(val bind: TuningNeonTypeItemBinding) : RecyclerView.ViewHolder(bind.root)

    var itemClickListener: OnItemClickListener? = null

    interface OnItemClickListener {
        fun onItemClickListener(tuningItem: TuningItem?)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = TuningNeonTypeItemBinding.inflate(inflater, parent, false)

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        with(holder.bind) {
            val tuningItems = getItem(position) as TuningItem
            if (tuningItem.isPressed) {
                mainContainer.setBackgroundResource(R.drawable.tuning_neon_type_item_pressed_bg)
            } else {
                mainContainer.setBackgroundResource(R.drawable.tuning_neon_type_item_not_pressed_bg)
            }
            name.text = tuningItems.name
            if (tuningItems.installed == 1) {
                installedIc.visibility = View.VISIBLE
            } else {
                installedIc.visibility = View.GONE
            }
            INSTANCE.setOnClickListenerWithAnim(tuningItem) {
                val currentList: List<TuningItem> = currentList
                for (tuningItem2 in currentList) {
                    tuningItem2.isPressed = tuningItem2.type == tuningItems.type
                }

                if (itemClickListener == null) {
                    itemClickListener = null
                }

                this@TuningAdapter.itemClickListener?.onItemClickListener(tuningItems)
                notifyDataSetChanged()
            }

        }
    }
}