package com.criminal.moscow.gui.inventory.data

import kotlin.jvm.internal.Intrinsics



object InventoryDataKt {
    fun toEmptyInventoryItem(inventoryResultItem: InventoryResultItem): InventoryResultItem {
        inventoryResultItem.id = 0
        inventoryResultItem.title = ""
        inventoryResultItem.description = ""
        inventoryResultItem.gameId = -1
        inventoryResultItem.droppable = false
        inventoryResultItem.count = 0
        inventoryResultItem.typeId - 0
        return inventoryResultItem
    }
}