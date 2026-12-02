package com.criminal.moscow.gui.inventory.data

import lombok.Data

@Data
class InventoryResultItem(var count: Int, var description: String, var droppable: Boolean, var id: Int, var gameId: Int, var property: String, var title: String, var typeId: Int)