package com.criminal.moscow.gui.medicine_game

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.criminal.moscow.R
import com.criminal.moscow.databinding.MedicineGameItemBinding

class MedicineGameAdapter : RecyclerView.Adapter<MedicineGameAdapter.ViewHolder>() {

    private val items = mutableListOf<Int>()

    /**
     * Устанавливаем список типов таблеток (0 / 1 / 2)
     */
    fun setMedicineList(list: List<Int>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        // если пусто — чтобы не словить деление на 0 при % size
        return if (items.isEmpty()) 0 else Int.MAX_VALUE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = MedicineGameItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(position, items)
    }

    class ViewHolder(
        private val binding: MedicineGameItemBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        var itemValue: Int = -1
            private set

        /**
         * position — «бесконечная» позиция,
         * items    — реальный список (0/1/2), по которому крутимся по кругу.
         */
        fun bind(position: Int, items: List<Int>) {
            if (items.isEmpty()) return

            itemValue = items[position % items.size]
            binding.root.tag = itemValue

            val resId = when (itemValue) {
                0 -> R.drawable.medicine_game_yellow_1
                1 -> R.drawable.medicine_game_yellow_2
                2 -> R.drawable.medicine_game_yellow_3
                else -> return
            }

            binding.medicineGameBtn.setImageResource(resId)
        }
    }
}
