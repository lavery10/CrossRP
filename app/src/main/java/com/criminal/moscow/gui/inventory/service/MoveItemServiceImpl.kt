package com.criminal.moscow.gui.inventory.service

import com.criminal.launcher.utils.JsonUtilKt
import com.criminal.moscow.NativeGuiManager
import com.criminal.moscow.gui.NativeGui
import com.criminal.moscow.gui.inventory.data.InnerMoveItem
import com.criminal.moscow.gui.inventory.data.InventoryDataKt
import com.criminal.moscow.gui.inventory.data.InventoryItemType
import com.criminal.moscow.gui.inventory.data.InventoryZoneInfo
import com.criminal.moscow.gui.inventory.data.InventoryResultItem
import kotlin.jvm.internal.Intrinsics

class MoveItemServiceImpl {
    private val notCombineTypes: List<InventoryItemType> =
        listOf<InventoryItemType>(InventoryItemType.SKIN, InventoryItemType.ACCESSORY)

    fun moveItem(
        inventoryZoneInfo: InventoryZoneInfo,
        inventoryZoneInfo2: InventoryZoneInfo,
        list: MutableList<InventoryResultItem>,
        list2: MutableList<InventoryResultItem>
    ) {
        val list3: MutableList<InventoryResultItem> = list
        val list4: MutableList<InventoryResultItem> = list2

      if (list3[inventoryZoneInfo.index].id != 0 || list3[inventoryZoneInfo.index].count != 0 || list4[inventoryZoneInfo2.index].id != 0 || list4[inventoryZoneInfo2.index].count != 0) {
            val itemTypeById: InventoryItemType? =
                InventoryItemType.getItemTypeById(list3[inventoryZoneInfo.index].typeId)
            if (itemTypeById == null) {
                val moveItemServiceImpl = this
                println("неизвестный тип захваченого предмета")
                //NotificationUtils.INSTANCE.showNotification("Неизвестный тип захваченного предмета!", NoticeType.ERROR, 5)
                return
            }
            val itemTypeById2: InventoryItemType? =
                InventoryItemType.getItemTypeById(list4[inventoryZoneInfo2.index].typeId)
            if (itemTypeById2 == null) {
                val moveItemServiceImpl2 = this
                println("неизвестный тип захваченого предмета")
                return
                //NotificationUtils.INSTANCE.showNotification("Неизвестный тип предмета!", NoticeType.ERROR, 5)return
            }
            val name: String = inventoryZoneInfo2.inventoryType.name
            if (!Intrinsics.areEqual(name as Any, "ACCESSORY" as Any)) {
                Intrinsics.areEqual(name as Any, "INVENTORY" as Any)
            } else if (itemTypeById != InventoryItemType.ACCESSORY) {
                println("1 Невозможно переместить предмет этого типа")
                //NotificationUtils.INSTANCE.showNotification("Невозможно переместить предмет этого типа!", NoticeType.ERROR, 5)
                return
            }
            val name2: String = inventoryZoneInfo.inventoryType.name
            if (!Intrinsics.areEqual(name2 as Any, "ACCESSORY" as Any)) {
                Intrinsics.areEqual(name2 as Any, "INVENTORY" as Any)
            } else if (list4[inventoryZoneInfo2.index].id != 0 || itemTypeById2 == InventoryItemType.SKIN || itemTypeById2 == InventoryItemType.ACCESSORY) {
                //NotificationUtils.`showNotification$default`(NotificationUtils.INSTANCE, "Невозможно заменить на предмет этого типа!", NoticeType.ERROR, 0, 4, null as Any?)
                println("2 Невозможно переместить предмет этого типа")
                return
            }
            if (list3[inventoryZoneInfo.index].id != list4[inventoryZoneInfo.index].id || notCombineTypes.contains(
                    itemTypeById
                ) || notCombineTypes.contains(itemTypeById2)
            ) {
                if (list4[inventoryZoneInfo.index].id == 0 && list4[inventoryZoneInfo.index].id == 0) {
                    InventoryDataKt.toEmptyInventoryItem(list3[inventoryZoneInfo.index])
                    val inventoryResultItem: InventoryResultItem =
                        list4[inventoryZoneInfo2.index]
                    inventoryResultItem.id = list3[inventoryZoneInfo.index].id
                    inventoryResultItem.title =list3[inventoryZoneInfo.index].title
                    inventoryResultItem.description = list3[inventoryZoneInfo.index].description
                    inventoryResultItem.gameId = list3[inventoryZoneInfo.index].gameId
                    inventoryResultItem.droppable = list3[inventoryZoneInfo.index].droppable
                    inventoryResultItem.count = list3[inventoryZoneInfo.index].count
                    inventoryResultItem.typeId = list3[inventoryZoneInfo.index].typeId
                    inventoryResultItem.property = list3[inventoryZoneInfo.index].property
                    println("zoneinfo index " + inventoryZoneInfo.index + " zoninfo2 index " + inventoryZoneInfo2.index + " zoneinfo type " + inventoryZoneInfo.inventoryType.typeId + " zoneinfo2 type " + inventoryZoneInfo2.inventoryType.typeId)
//                    RPCNotifier.INSTANCE.notifyServer(UIElementID.INVENTORY, 0, JsonUtilKt.toStringJson(InnerMoveItem(
//                                inventoryZoneInfo.index,
//                                inventoryZoneInfo2.index,
//                                inventoryZoneInfo.inventoryType.typeId,
//                                inventoryZoneInfo2.inventoryType.typeId
//                            )
//                        )
//                    )
                    NativeGuiManager.onSendDataServer(2, JsonUtilKt.toStringJson(
                        InnerMoveItem(5,
                            inventoryZoneInfo.index,
                            inventoryZoneInfo2.index,
                            inventoryZoneInfo.inventoryType.typeId,
                            inventoryZoneInfo2.inventoryType.typeId)))
                    return
                }
                val inventoryResultItem2: InventoryResultItem = list3[inventoryZoneInfo.index]
                inventoryResultItem2.id = list4[inventoryZoneInfo2.index].id
                inventoryResultItem2.title = list4[inventoryZoneInfo2.index].title
                inventoryResultItem2.description = list4[inventoryZoneInfo2.index].description
                inventoryResultItem2.gameId = list4[inventoryZoneInfo2.index].gameId
                inventoryResultItem2.droppable = list4[inventoryZoneInfo2.index].droppable
                inventoryResultItem2.count = list4[inventoryZoneInfo2.index].count
                inventoryResultItem2.typeId = list4[inventoryZoneInfo2.index].typeId
                inventoryResultItem2.property = list4[inventoryZoneInfo2.index].property
                val inventoryResultItem3: InventoryResultItem = list4[inventoryZoneInfo2.index]
                inventoryResultItem3.id = list3[inventoryZoneInfo.index].id
                inventoryResultItem3.title = list3[inventoryZoneInfo.index].title
                inventoryResultItem3.description = list3[inventoryZoneInfo.index].description
                inventoryResultItem3.gameId = list3[inventoryZoneInfo.index].gameId
                inventoryResultItem3.droppable = list3[inventoryZoneInfo.index].droppable
                inventoryResultItem3.count = list3[inventoryZoneInfo.index].count
                inventoryResultItem3.typeId = list3[inventoryZoneInfo.index].typeId
                inventoryResultItem3.property = list3[inventoryZoneInfo.index].property
//                RPCNotifier.INSTANCE.notifyServer(UIElementID.INVENTORY, 0, JsonUtilKt.toStringJson(
//                    InnerMoveItem(
//                            inventoryZoneInfo.index,
//                            inventoryZoneInfo2.index,
//                            inventoryZoneInfo.inventoryType.typeId,
//                            inventoryZoneInfo2.inventoryType.typeId
//                        )
//                    )
//                )

                NativeGuiManager.onSendDataServer(2, JsonUtilKt.toStringJson(
                    InnerMoveItem(5,
                        inventoryZoneInfo.index,
                        inventoryZoneInfo2.index,
                        inventoryZoneInfo.inventoryType.typeId,
                        inventoryZoneInfo2.inventoryType.typeId)))
                println("two zoneinfo index " + inventoryZoneInfo.index + " zoninfo2 index " + inventoryZoneInfo2.index + " zoneinfo type " + inventoryZoneInfo.inventoryType.typeId + " zoneinfo2 type " + inventoryZoneInfo2.inventoryType.typeId)

            } else if (inventoryZoneInfo.index != inventoryZoneInfo2.index) {
                if (list4[inventoryZoneInfo2.index].count + list3[inventoryZoneInfo.index].count <= MAX_COUNT_SLOT) {
                    InventoryDataKt.toEmptyInventoryItem(list3[inventoryZoneInfo.index])
                    val inventoryResultItem4: InventoryResultItem =
                        list4[inventoryZoneInfo2.index]
                    inventoryResultItem4.id = list3[inventoryZoneInfo.index].id
                    inventoryResultItem4.title = list3[inventoryZoneInfo.index].title
                    inventoryResultItem4.description = list3[inventoryZoneInfo.index].description
                    inventoryResultItem4.gameId = list3[inventoryZoneInfo.index].gameId
                    inventoryResultItem4.droppable = list3[inventoryZoneInfo.index].droppable
                    inventoryResultItem4.count = list3[inventoryZoneInfo.index].count + list4[inventoryZoneInfo2.index].count
                    inventoryResultItem4.typeId = list3[inventoryZoneInfo.index].typeId
                    inventoryResultItem4.property = list3[inventoryZoneInfo.index].property
                    println("tree zoneinfo index " + inventoryZoneInfo.index + " zoninfo2 index " + inventoryZoneInfo2.index + " zoneinfo type " + inventoryZoneInfo.inventoryType.typeId + " zoneinfo2 type " + inventoryZoneInfo2.inventoryType.typeId)

                    //RPCNotifier.INSTANCE.notifyServer(UIElementID.INVENTORY, 0, JsonUtilKt.toStringJson(InnerMoveItem(inventoryZoneInfo.index, inventoryZoneInfo2.index, inventoryZoneInfo.inventoryType.typeId, inventoryZoneInfo2.inventoryType.typeId)))
                    NativeGuiManager.onSendDataServer(2, JsonUtilKt.toStringJson(
                        InnerMoveItem(5,inventoryZoneInfo.index, inventoryZoneInfo2.index, inventoryZoneInfo.inventoryType.typeId, inventoryZoneInfo2.inventoryType.typeId)))
                    return
                }

            }
        }
    }

    fun emptyInventoryItem(): InventoryResultItem {
        return InventoryResultItem(
            0,
            "",
            false,
            0,
            0,
            "",
            "",
            0
        )
    }




    companion object {

        val MAX_COUNT_SLOT = 99
    }
}
