package com.criminal.moscow.gui.util

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.criminal.moscow.R
import com.criminal.moscow.databinding.ActionMenuItemBinding


/* compiled from: ActionMenuItemView.kt */
class GameActionMenuItemView : ConstraintLayout {
    var binding: ActionMenuItemBinding? = null
    constructor(context: Context) : super(context) {
        init(context)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init(context)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        init(context)
    }


    fun init(context: Context) {
        val inflate: ActionMenuItemBinding = ActionMenuItemBinding.inflate(
            LayoutInflater.from(context),
            this
        )
        this.binding = inflate
        inflate.root.setBackgroundResource(R.drawable.action_menu_item_bg)
    }



}
