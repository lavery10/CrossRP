package com.criminal.launcher.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.criminal.launcher.adapter.ServersAdapter.ServersViewHolder
import com.criminal.launcher.domain.enums.NativeStorageElements
import com.criminal.launcher.services.model.Servers
import com.criminal.launcher.storage.NativeStorage
import com.criminal.moscow.R
import com.criminal.moscow.databinding.ItemServerBinding


class ServersAdapter(var context: Context, var slist: List<Servers>) : RecyclerView.Adapter<ServersViewHolder?>() {
    private var selectedItem = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServersViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemServerBinding.inflate(inflater, parent, false)
        if(NativeStorage.getClientProperty(NativeStorageElements.SERVER, context) != null)
            selectedItem = NativeStorage.getClientProperty(NativeStorageElements.SERVER, context).toInt()

        return ServersViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ServersViewHolder, position: Int) {
        val servers = slist[position]
        with(holder.bind) {
            firstName.text = servers.name

            if(selectedItem == position && selectedItem != -1) {
                backColor.setBackgroundResource(R.drawable.back_server_select)
                textSelect.text = "ВЫБРАН"
                textSelect.setTextColor(Color.GREEN)
            } else {
                backColor.setBackgroundResource(R.drawable.back_server_not_select)
                textSelect.text = "ВЫБРАТЬ"
                textSelect.setTextColor(Color.RED)
            }

            if (servers.action) {
                secondName.text = "(X2 АКЦИИ)"
            } else {
                secondName.text = ""
            }
            online.text = servers.online.toString() + "/"
            onlineTotal.text = servers.maxonline.toString()

            container.setOnClickListener {
                selectedItem = position
                notifyDataSetChanged()
                NativeStorage.addClientProperty(
                    NativeStorageElements.SERVER,
                    position.toString(),
                    context
                )
            }
        }
    }


    override fun getItemCount(): Int {
        return slist.size
    }

    class ServersViewHolder(val bind: ItemServerBinding) : RecyclerView.ViewHolder(bind.root)

}
