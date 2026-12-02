// Created by CROSS
package com.criminal.moscow.gui.tablet

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.criminal.moscow.R

class ContactsAdapter(
    private val items: MutableList<TabletContact>,
    private val onItemClick: (TabletContact) -> Unit,
    private val onInfoClick: (TabletContact) -> Unit,
    private val onItemLongClick: (TabletContact) -> Unit
) : RecyclerView.Adapter<ContactsAdapter.ViewHolder>() {

    private var selectedId: Long? = null

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val root: View = view.findViewById(R.id.contact_item)
        val name: TextView = view.findViewById(R.id.contact_name)
        val number: TextView = view.findViewById(R.id.contact_number)
        val infoBtn: ImageView = view.findViewById(R.id.contact_info_button)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.tablet_contact_item, parent, false)
        return ViewHolder(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val contact = items[position]

        holder.name.text = contact.name
        holder.number.text = contact.number

        val isSelected = selectedId != null && selectedId == contact.id
        holder.root.alpha = if (isSelected) 1.0f else 0.85f
        holder.root.scaleX = if (isSelected) 1.02f else 1.0f
        holder.root.scaleY = if (isSelected) 1.02f else 1.0f
        holder.root.elevation = if (isSelected) 6f else 0f

        if (holder.root.tag != true) {
            holder.root.tag = true
            holder.root.alpha = 0f
            holder.root.translationY = 16f
            holder.root.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(180)
                .setInterpolator(AccelerateDecelerateInterpolator())
                .start()
        }

        holder.root.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                animateItemClick(holder.root)
                setSelectedContact(items[pos].id)
                onItemClick(items[pos])
            }
        }

        holder.infoBtn.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                animateItemClick(holder.root)
                setSelectedContact(items[pos].id)
                onInfoClick(items[pos])
            }
        }

        holder.root.setOnLongClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                animateLongClick(holder.root)
                onItemLongClick(items[pos])
            }
            true
        }
    }

    private fun animateItemClick(view: View) {
        view.animate().cancel()
        view.animate()
            .scaleX(0.96f)
            .scaleY(0.96f)
            .setDuration(80)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                view.animate()
                    .scaleX(1.02f)
                    .scaleY(1.02f)
                    .setDuration(100)
                    .setInterpolator(AccelerateDecelerateInterpolator())
                    .withEndAction {
                        view.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(80)
                            .start()
                    }
                    .start()
            }
            .start()
    }

    private fun animateLongClick(view: View) {
        view.animate().cancel()
        view.animate()
            .scaleX(0.92f)
            .scaleY(0.92f)
            .alpha(0.7f)
            .setDuration(90)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(120)
                    .setInterpolator(AccelerateDecelerateInterpolator())
                    .start()
            }
            .start()
    }

    fun setSelectedContact(id: Long) {
        val old = selectedId
        selectedId = id

        if (old != null) {
            val oldIndex = items.indexOfFirst { it.id == old }
            if (oldIndex >= 0) notifyItemChanged(oldIndex)
        }

        val newIndex = items.indexOfFirst { it.id == id }
        if (newIndex >= 0) notifyItemChanged(newIndex)
    }

    fun addContact(contact: TabletContact) {
        items.add(contact)
        notifyItemInserted(items.size - 1)
    }

    fun removeContact(contact: TabletContact) {
        val index = items.indexOfFirst { it.id == contact.id }
        if (index >= 0) {
            items.removeAt(index)
            notifyItemRemoved(index)
        }
    }
}
