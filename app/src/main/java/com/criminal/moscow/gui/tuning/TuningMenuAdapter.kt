package com.criminal.moscow.gui.tuning


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.criminal.moscow.R
import com.criminal.moscow.databinding.TuningMenuItemBinding
import com.criminal.moscow.gui.util.EasyAnimation.Companion.INSTANCE
import kotlin.jvm.internal.Intrinsics




class TuningMenuAdapter(COMPORATOR: TuningMenuAdapterCOMPORATOR = TuningMenuAdapterCOMPORATOR()) : ListAdapter<TuningMenuItem, TuningMenuAdapter.ViewHolder>(COMPORATOR) {
    class ViewHolder(val bind: TuningMenuItemBinding) : RecyclerView.ViewHolder(bind.root)

    var menuClickListener: OnMenuClickListener? = null

    interface OnMenuClickListener {
        fun onMenuClickListener(tuningMenuType: TuningMenuType?)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = TuningMenuItemBinding.inflate(inflater, parent, false)

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        with(holder.bind) {
            val tuningMenuItems = getItem(position) as TuningMenuItem
            if (tuningMenuItems.isPressed) {
                tuningMenuItem.setBackgroundResource(R.drawable.tuning_menu_item_pressed_bg)
            } else {
                tuningMenuItem.setBackgroundResource(R.drawable.tuning_menu_item_not_pressed_bg)
            }
            when (tuningMenuItems.type.ordinal) {
                0 -> {
                    menuItemName.text = "Тип неона"
                    menuItemIc.setImageResource(R.drawable.tuning_menu_neon_type_ic)
                }

                1 -> {
                    menuItemName.text = "Цвет неона"
                    menuItemIc.setImageResource(R.drawable.tuning_menu_neon_color_ic)
                }

                2 -> {
                    menuItemName.text = "Цвет фар"
                    menuItemIc.setImageResource(R.drawable.tuning_menu_headlights_ic)
                }

                3 -> {
                    menuItemName.text = "Тонировка"
                    menuItemIc.setImageResource(R.drawable.tuning_menu_tinting_ic)
                }

                4 -> {
                    menuItemName.text = "Покраска кузова"
                    menuItemIc.setImageResource(R.drawable.tuning_menu_body_painting_ic)
                }

                5 -> {
                    menuItemName.text = "Покраска дисков"
                    menuItemIc.setImageResource(R.drawable.tuning_menu_wheels_painting_ic)
                }

                6 -> {
                    menuItemName.text = "Винилы"
                    menuItemIc.setImageResource(R.drawable.tuning_menu_wheels_vinyls_ic)
                }

                7 -> {
                    menuItemName.text = "Стробоскопы"
                    menuItemIc.setImageResource(R.drawable.tuning_menu_wheels_stroboscopes_ic)
                }

                8 -> {
                    menuItemName.text = "Нитро"
                    menuItemIc.setImageResource(R.drawable.tuning_menu_wheels_nitro_ic)
                }
            }
           INSTANCE.setOnClickListenerWithAnim(tuningMenuItem) {
               val currentList: List<TuningMenuItem> = currentList

               for (tuningMenuItem2 in currentList) {
                   tuningMenuItem2.isPressed = tuningMenuItem2.type == tuningMenuItems.type
               }

               if (menuClickListener == null) {
                   menuClickListener = null
               }
               menuClickListener!!.onMenuClickListener(tuningMenuItems.type)
               notifyDataSetChanged()
           }


        }
    }
}