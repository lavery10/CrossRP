package com.criminal.moscow.gui.inventory.utils

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import kotlin.jvm.internal.Intrinsics

object InventoryUtilsKt {
    fun setAllConstraintLayoutsBackground(viewGroup: ViewGroup, i: Int) {
        val childCount = viewGroup.childCount
        for (i2 in 0..<childCount) {
            val childAt = viewGroup.getChildAt(i2)
            if (childAt is ConstraintLayout) {
                childAt.setBackgroundResource(i)
            }
        }
    }

    fun setAllTextViewsVisible(view: View?) {
        if (view is ViewGroup) {

            val childCount = view.childCount
            for (i in 0..<childCount) {
                val childAt = view.getChildAt(i)
                if (childAt is TextView) {
                    childAt.visibility = 0
                }
            }
        }
    }

    fun setTranslationWithOffset(activity: Activity, view: View, view2: View, i: Int, z: Boolean) {
        val f: Float
        val iArr = IntArray(2)
        view2.getLocationOnScreen(iArr)
        val f2 = iArr[1].toFloat()
        val dimensionPixelSize = activity.resources.getDimensionPixelSize(i)
        f = if (z) {
            (((iArr[0].toFloat()) + (view2.width.toFloat())) - (view.width.toFloat())) - (dimensionPixelSize.toFloat())
        } else {
            (dimensionPixelSize.toFloat()) + (iArr[0].toFloat())
        }
        view.translationX = f
        view.translationY = f2 + (dimensionPixelSize.toFloat())
    }
}
