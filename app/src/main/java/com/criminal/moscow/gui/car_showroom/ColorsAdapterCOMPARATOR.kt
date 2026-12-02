package com.criminal.moscow.gui.car_showroom

import androidx.recyclerview.widget.DiffUtil
import kotlin.jvm.internal.Intrinsics

class ColorsAdapterCOMPARATOR : DiffUtil.ItemCallback<ColorItem>() {
    override fun areItemsTheSame(colorItem: ColorItem, colorItem2: ColorItem): Boolean {
        Intrinsics.checkNotNullParameter(colorItem, "oldItem")
        Intrinsics.checkNotNullParameter(colorItem2, "newItem")
        return Intrinsics.areEqual(colorItem.color as Any, colorItem2.color as Any)
    }

    override fun areContentsTheSame(colorItem: ColorItem, colorItem2: ColorItem): Boolean {
        Intrinsics.checkNotNullParameter(colorItem, "oldItem")
        Intrinsics.checkNotNullParameter(colorItem2, "newItem")
        return Intrinsics.areEqual(colorItem as Any, colorItem2 as Any)
    }
}
