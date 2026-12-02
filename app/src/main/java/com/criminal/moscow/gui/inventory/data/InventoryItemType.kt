package com.criminal.moscow.gui.inventory.data


enum class InventoryItemType(val id: Int) {
    EMPTY(0),
    ACCESSORY(1),
    MEDICAMENTS(2),
    FOOD(3),
    OTHER(4),
    SKIN(5),
    VIP(6);

    companion object {
        @JvmStatic
        fun getItemTypeById(i: Int): InventoryItemType? {
            for (inventoryItemType in entries) {
                if (inventoryItemType.id == i) {
                    return inventoryItemType
                }
            }
            return null
        }
    }
}