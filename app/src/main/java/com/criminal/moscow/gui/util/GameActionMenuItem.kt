package com.criminal.moscow.gui.util

import android.widget.ImageView

class GameActionMenuItem(var caption: String?, var icon: Int, var clickAction: Function0<Unit>?) {
    var fractions: List<Int>? = null
    var hrView: ImageView? = null
    var isActive: Boolean = false
    var isSelected: Boolean = false
    var parentItem: GameActionMenuItem? = null
    var ranks: List<Int>? = null
    var subCategories: List<GameActionMenuItem>? = null
    var tagForView: String? = null
    var view: GameActionMenuItemView? = null


    fun setParentForSubCategories() {
        if(subCategories != null) {
            for (gameActionMenuItem in subCategories!!) {
                gameActionMenuItem.parentItem = this
                gameActionMenuItem.setParentForSubCategories()
            }
        }
    }

}
