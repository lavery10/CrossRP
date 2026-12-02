package com.criminal.moscow.gui

import com.criminal.moscow.R
import com.criminal.moscow.core.Samp.activity
import com.criminal.moscow.databinding.ActionMenuBinding
import com.criminal.moscow.gui.util.GameActionMenuItem
import kotlin.jvm.internal.Reflection


class GameActionMenu : NativeGui<ActionMenuBinding>(Reflection.getOrCreateKotlinClass(ActionMenuBinding::class.java), false, false, true, true) {
    override fun receivePacket(type: Int, data: String?) {
        TODO("Not yet implemented")
    }

    external fun onClickGameAction(btnid: Int)

    private var inVehicleItems: MutableList<GameActionMenuItem> = mutableListOf()

    val bind: ActionMenuBinding = getBinding() as ActionMenuBinding
    init {
        activity.runOnUiThread {

            inVehicleItems.add(GameActionMenuItem("Открыть /\nзакрыть т/с", R.drawable.action_menu_item_unlock_icon){
            onClickGameAction(1)
            })
            inVehicleItems.add(GameActionMenuItem("Припарковать\nт/с", R.drawable.action_menu_item_parking_icon){
                onClickGameAction(3)
            })
            inVehicleItems.add(GameActionMenuItem("Завести /\nзаглушить", R.drawable.action_menu_item_engine_icon) {
                onClickGameAction(2)
            })
            inVehicleItems.add(GameActionMenuItem("Выкинуть\n пассажира", R.drawable.action_menu_item_eject_icon){
                onClickGameAction(4)
            })

            bind.gameActionMenuView.changeItems(inVehicleItems)

            bind.exitButton.setOnClickListener {
                onClickGameAction(0)
            }
        }
    }
}