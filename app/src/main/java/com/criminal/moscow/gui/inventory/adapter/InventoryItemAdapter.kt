package com.criminal.moscow.gui.inventory.adapter


import android.content.ClipData
import android.view.LayoutInflater
import android.view.View
import android.view.View.DragShadowBuilder
import android.view.ViewGroup
import android.view.ViewParent
import android.widget.ImageView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.criminal.moscow.R
import com.criminal.moscow.SnapShot.Companion.SNAP_OBJ
import com.criminal.moscow.SnapShot.Companion.SNAP_PED
import com.criminal.moscow.SnapShot.Companion.SNAP_TEXTURE
import com.criminal.moscow.SnapShot.Companion.nativeEntitySnapAddToQueue
import com.criminal.moscow.databinding.InventoryItemBinding
import com.criminal.moscow.gui.inventory.data.InventoryItemType
import com.criminal.moscow.gui.inventory.data.InventoryResultItem
import com.criminal.moscow.gui.inventory.data.InventoryType
import com.criminal.moscow.gui.inventory.data.InventoryZoneInfo
import com.criminal.moscow.gui.inventory.utils.InventoryUtilsKt.setAllConstraintLayoutsBackground
import kotlin.jvm.internal.Intrinsics


class InventoryItemAdapter(COMPORATOR: InventoryItemAdapterCOMPARATOR = InventoryItemAdapterCOMPARATOR()) : ListAdapter<InventoryResultItem, InventoryItemAdapter.ViewHolder>(COMPORATOR) {

    var inventoryType: InventoryType? = null
    var onItemDropped: Function3<InventoryItemAdapter?, InventoryItemBinding?, Int?, Unit>? =
        null

    class ViewHolder(val bind: InventoryItemBinding) : RecyclerView.ViewHolder(bind.root)



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = InventoryItemBinding.inflate(inflater, parent, false)

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        onItemDropped?.invoke(this, holder.bind, Integer.valueOf(position))
        with(holder.bind) {
            val inventoryResultItem = getItem(position) as InventoryResultItem
            invItem.tag = inventoryType?.let { InventoryZoneInfo(position, it, false) }

            if (inventoryResultItem.id == 0) {
                itemImg.visibility = View.INVISIBLE
                itemCount.visibility = View.INVISIBLE
            } else {
                itemImg.visibility = View.VISIBLE
                itemCount.visibility = View.VISIBLE
                println("INVENTORY TYPE: " + inventoryResultItem.typeId)
                println("INVENTORY ITEM COUNT: " + inventoryResultItem.count)
                println("INVENTORY GAME ID: " + inventoryResultItem.gameId)

                when(inventoryResultItem.typeId) {
                    InventoryItemType.SKIN.id -> nativeEntitySnapAddToQueue(position, itemImg, SNAP_PED, inventoryResultItem.gameId, 0, 0, 0.82f, 10.0f, 180.0f, 30.0f)
                    InventoryItemType.ACCESSORY.id -> nativeEntitySnapAddToQueue(position, itemImg, SNAP_OBJ, inventoryResultItem.gameId, 0, 0, 0.7f, 0.0f, 180.0f, 90.0f, 0.0f, 0.5f, -1.0f)
                    else -> nativeEntitySnapAddToQueue(position, itemImg, SNAP_TEXTURE, inventoryResultItem.gameId, 0, 0, 0.82f, 10.0f, 180.0f, 30.0f)
                }

            }
            invItem.setOnLongClickListener {
                if (inventoryResultItem.id == 0) {
                    return@setOnLongClickListener false
                }
                itemCount.visibility = View.GONE
                val parent: ViewParent = invItem.parent

                setAllConstraintLayoutsBackground(
                    (parent as ViewGroup),
                    R.drawable.inv_item_def_bg
                )
                invItem.setBackgroundResource(R.drawable.inventory_quick_btn_active_bg)

                startDragAndDrop(it, itemImg)
                return@setOnLongClickListener true
            }
            if (inventoryResultItem.id == 144) {
                itemCount.visibility = View.VISIBLE
                itemCount.text = inventoryResultItem.property
                return
            }
            itemCount.text = inventoryResultItem.count.toString() + " шт."
        }
    }
    private fun startDragAndDrop(view: View, view2: View) {
        val item = ClipData.Item("Your Object")
        view.startDragAndDrop(
            ClipData(view.tag.toString(), arrayOf("text/plain"), item),
            DragShadowBuilder(view2),
            view,
            0
        )
    }

    private fun getSpanIndex(i: Int, gridLayoutManager: GridLayoutManager): Int {
        return i % gridLayoutManager.spanCount
    }

    fun isFirstInRow(i: Int, gridLayoutManager: GridLayoutManager): Boolean {
        return getSpanIndex(i, gridLayoutManager) == 0
    }

    fun isLastInRow(i: Int, gridLayoutManager: GridLayoutManager): Boolean {
        return getSpanIndex(i, gridLayoutManager) == gridLayoutManager.spanCount - 1
    }

    fun isPenultimateInRow(i: Int, gridLayoutManager: GridLayoutManager): Boolean {
        return getSpanIndex(i, gridLayoutManager) == gridLayoutManager.spanCount + -2
    }
}