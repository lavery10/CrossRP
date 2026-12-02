package com.criminal.moscow.gui.tuning

import androidx.recyclerview.widget.DiffUtil
import kotlin.jvm.internal.Intrinsics




class TuningAdapterCOMPORATOR : DiffUtil.ItemCallback<TuningItem>()  {
    override fun areItemsTheSame(oldItem: TuningItem, newItem: TuningItem): Boolean {
        return oldItem.type == newItem.type
    }

    override fun areContentsTheSame(oldItem: TuningItem, newItem: TuningItem): Boolean {
        return Intrinsics.areEqual(oldItem as Any?, newItem as Any?)
    }
}