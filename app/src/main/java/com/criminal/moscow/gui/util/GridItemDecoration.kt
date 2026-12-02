package com.criminal.moscow.gui.util

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import kotlin.jvm.internal.Intrinsics


class GridItemDecoration(
    private val itemWidthPercent: Float,
    private val itemHeightPercent: Float,
    private val marginRightPercent: Float,
    private val marginLeftPercent: Float,
    private val marginBottomPercent: Float
) :
    ItemDecoration() {
    override fun getItemOffsets(
        rect: Rect,
        view: View,
        recyclerView: RecyclerView,
        state: RecyclerView.State
    ) {
        val width = recyclerView.width
        val height = recyclerView.height
        val f = width.toFloat()
        val i = (this.itemWidthPercent * f).toInt()
        val f2 = height.toFloat()
        val i2 = (this.itemHeightPercent * f2).toInt()
        val layoutManager = recyclerView.layoutManager
        Intrinsics.checkNotNull(
            layoutManager,
            "null cannot be cast to non-null type androidx.recyclerview.widget.GridLayoutManager"
        )
        val childAdapterPosition = recyclerView.getChildAdapterPosition(view)
        val spanCount = (layoutManager as GridLayoutManager).spanCount
        val adapter = recyclerView.adapter
        val itemCount = adapter?.itemCount ?: 0
        var z = true
        val z2 = childAdapterPosition % spanCount == 0
        val z3 = (childAdapterPosition + 1) % spanCount == 0
        if (childAdapterPosition < itemCount - (itemCount % spanCount)) {
            z = false
        }
        if (z2) {
            rect.left = 0
        } else {
            rect.left = (this.marginLeftPercent * f).toInt()
        }
        if (z3) {
            rect.right = 0
        } else {
            rect.right = (f * this.marginRightPercent).toInt()
        }
        if (!z) {
            rect.bottom = (f2 * this.marginBottomPercent).toInt()
        } else {
            rect.bottom = 0
        }
        view.layoutParams.width = i
        view.layoutParams.height = i2
    }

}
