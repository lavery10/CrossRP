package com.criminal.moscow.gui.inventory.adapter

import androidx.recyclerview.widget.DiffUtil
import com.criminal.moscow.gui.inventory.data.InventoryResultItem
import kotlin.jvm.internal.Intrinsics

class InventoryItemAdapterCOMPARATOR :
    DiffUtil.ItemCallback<InventoryResultItem?>() {
    override fun areItemsTheSame(
        inventoryResultItem: InventoryResultItem,
        inventoryResultItem2: InventoryResultItem
    ): Boolean {

        return inventoryResultItem.id == inventoryResultItem2.id
    }

    override fun areContentsTheSame(
        inventoryResultItem: InventoryResultItem,
        inventoryResultItem2: InventoryResultItem
    ): Boolean {

        return Intrinsics.areEqual(inventoryResultItem as Any, inventoryResultItem2 as Any)
    }
}
