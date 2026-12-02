package com.criminal.moscow.gui.util

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import com.criminal.moscow.gui.util.EasyAnimation.Companion.INSTANCE
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexWrap
import com.google.android.flexbox.FlexboxLayout
import com.google.android.flexbox.JustifyContent
import com.criminal.moscow.R
import com.criminal.moscow.databinding.ActionMenuItemBinding

class GameActionMenuView : FlexboxLayout {
    private var items: MutableList<GameActionMenuItem>? = null

    constructor(context: Context) : super(context) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        init()
    }


    /* JADX INFO: super call moved to the top of the method (can break code semantics) */
    fun init() {
        this.items = mutableListOf()
        setLayoutParams(FlexboxLayout.LayoutParams(-2, -1))
        flexWrap = FlexWrap.WRAP
        flexDirection = FlexDirection.COLUMN
        justifyContent = JustifyContent.CENTER
    }

    fun getItems(): MutableList<GameActionMenuItem>? {
        return this.items
    }

    fun setItems(list: MutableList<GameActionMenuItem>?) {
        this.items = list
    }

    fun changeItems(list: MutableList<GameActionMenuItem>?) {
        this.items = list
        removeAllViews()
        for (parentForSubCategories in items!!) {
            parentForSubCategories.setParentForSubCategories()
        }
        var i = 0
        for (next in items!!) {
            val i2 = i + 1
            if (i < 0) {
                //throwIndexOverflow()
            }
            addMenuItemView(next, i, true)
            i = i2
        }
    }

    private fun addMenuItemView(gameActionMenuItem: GameActionMenuItem, i: Int, z: Boolean) {
        val context: Context = context

        val gameActionMenuItemView2 = GameActionMenuItemView(context)
        gameActionMenuItemView2.layoutParams = createLayoutParams(i, z)
        gameActionMenuItemView2.binding?.icon?.setImageResource(gameActionMenuItem.icon)
        gameActionMenuItemView2.binding?.caption?.text = gameActionMenuItem.caption
        val view: View = gameActionMenuItemView2
        INSTANCE.setOnClickListenerWithAnim(view) {
                gameActionMenuItem.clickAction?.invoke()

        }
        if(gameActionMenuItem.tagForView != null) {
            if (gameActionMenuItem.tagForView?.length!! > 0) {
                gameActionMenuItemView2.tag = gameActionMenuItem.tagForView
            }
        }
        addView(view)
        gameActionMenuItem.view = gameActionMenuItemView2
        openAnim(view, i)
    }

    private fun createLayoutParams(i: Int, z: Boolean): FlexboxLayout.LayoutParams {
        val i2: Int = if (z) R.dimen._45sdp else R.dimen._40sdp
        val i3: Int = R.dimen._2sdp
        val i4: Int = R.dimen._3sdp
        val i5 = if (z) 5 else 6
        val layoutParams: FlexboxLayout.LayoutParams = FlexboxLayout.LayoutParams(
            resources.getDimensionPixelSize(i2),
            resources.getDimensionPixelSize(i2)
        )
        layoutParams.setMarginStart(resources.getDimensionPixelSize(i3))
        layoutParams.topMargin = resources.getDimensionPixelSize(i4)
        layoutParams.isWrapBefore = i % i5 == 0 && i != 0
        return layoutParams
    }

    /* access modifiers changed from: private */
    fun toggleSubCategories(gameActionMenuItem: GameActionMenuItem, z: Boolean) {
        var subCategories: List<GameActionMenuItem>? = null
        if (gameActionMenuItem.isSelected) {
            updateSelectState(gameActionMenuItem, false)
            removeSubCategoriesView(gameActionMenuItem)
            return
        }
        if (z) {
            for (removeSubCategoriesView in items!!) {
                removeSubCategoriesView(removeSubCategoriesView)
            }
        }
        val parentItem = gameActionMenuItem.parentItem
        if (!(parentItem == null || (parentItem.subCategories.also {
                subCategories = it
            }) == null)) {
            for (removeSubCategoriesView2 in subCategories!!) {
                removeSubCategoriesView(removeSubCategoriesView2)
            }
        }
        updateSelectState(gameActionMenuItem, true)
        gameActionMenuItem.hrView = addHrView()
        var i = 0
        for (next in gameActionMenuItem.subCategories!!) {
            val i2 = i + 1
            if (i < 0) {
                //throwIndexOverflow()
            }
            addMenuItemView(next, i, false)
            i = i2
        }
    }

    private fun addHrView(): ImageView {
        val imageView = ImageView(context)
        val layoutParams: FlexboxLayout.LayoutParams = FlexboxLayout.LayoutParams(-2, -1)
        layoutParams.setMargins(
            imageView.resources.getDimensionPixelSize(R.dimen._12sdp),
            0,
            imageView.resources.getDimensionPixelSize(R.dimen._8sdp),
            0
        )
        layoutParams.setWrapBefore(true)
        imageView.layoutParams = layoutParams
        imageView.setImageResource(R.drawable.action_menu_hr_line)
        addView(imageView)
        return imageView
    }

    private fun openAnim(view: View, i: Int) {
        view.translationX = -(resources.displayMetrics.widthPixels.toFloat())
        view.alpha = 0.0f
        view.animate().translationX(0.0f).alpha(1.0f).setStartDelay((i.toLong()) * 20)
            .setDuration(200).start()
    }

    private fun updateSelectState(gameActionMenuItem: GameActionMenuItem, z: Boolean) {
        var binding: ActionMenuItemBinding? = null
        val view: GameActionMenuItemView? = gameActionMenuItem.view
        if (view != null && (view.binding.also {
                if (it != null) {
                    binding = it
                }
            }) != null) {
            gameActionMenuItem.isSelected = z
            val i = if (z || gameActionMenuItem.isActive) -665797 else -2631721
            val str = if (z || gameActionMenuItem.isActive) "#ffFACA41" else "#ffffffff"
            binding?.caption?.setTextColor(i)
            binding?.icon?.setImageTintList(ColorStateList.valueOf(Color.parseColor(str)))
        }
    }

    private fun removeSubCategoriesView(gameActionMenuItem: GameActionMenuItem?) {
        for (gameActionMenuItem2 in gameActionMenuItem?.subCategories!!) {
            removeSubCategoriesView(gameActionMenuItem2)
            val view: GameActionMenuItemView? = gameActionMenuItem2.view
            if (view != null) {
                removeView(view)
            }
            gameActionMenuItem2.view = null as GameActionMenuItemView?
        }
        val hrView: ImageView? = gameActionMenuItem.hrView
        if (hrView != null) {
            removeView(hrView)
        }
        gameActionMenuItem.hrView = null as ImageView?
        updateSelectState(gameActionMenuItem, false)
    }


}
