package com.criminal.moscow.gui.tablet.phone

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.criminal.moscow.R

class TabletKeyboardAdapter(
    private val onDigit: (Char) -> Unit,
    private val onBackspace: () -> Unit,
    private val onClear: () -> Unit
) : RecyclerView.Adapter<TabletKeyboardAdapter.KeyVH>() {

    // 3х4: 1 2 3 / 4 5 6 / 7 8 9 / CLR 0 ⌫
    private val keys = listOf(
        "1", "2", "3",
        "4", "5", "6",
        "7", "8", "9",
        "CLR", "0", "⌫"
    )

    inner class KeyVH(view: View) : RecyclerView.ViewHolder(view) {
        val root: ConstraintLayout = view.findViewById(R.id.key_root)
        val label: TextView = view.findViewById(R.id.key_label)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KeyVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.tablet_keyboard_item, parent, false)
        return KeyVH(view)
    }

    override fun getItemCount(): Int = keys.size

    override fun onBindViewHolder(holder: KeyVH, position: Int) {
        val key = keys[position]
        holder.label.text = key

        holder.root.setOnClickListener {
            animateClick(holder.root) {
                when (key) {
                    "⌫" -> onBackspace()
                    "CLR" -> onClear()
                    else -> {
                        val ch = key.firstOrNull()
                        if (ch != null && ch.isDigit()) {
                            onDigit(ch)
                        }
                    }
                }
            }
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
}
