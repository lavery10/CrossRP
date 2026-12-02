package com.criminal.moscow.gui.tuning

import androidx.recyclerview.widget.DiffUtil
import kotlin.jvm.internal.Intrinsics



class TuningMenuAdapterCOMPORATOR : DiffUtil.ItemCallback<TuningMenuItem>() {
    override fun areItemsTheSame(oldItem: TuningMenuItem, newItem: TuningMenuItem): Boolean {
        return oldItem.type.type == newItem.type.type
    }

    override fun areContentsTheSame(oldItem: TuningMenuItem, newItem: TuningMenuItem): Boolean {
        return Intrinsics.areEqual(oldItem as Any?, newItem as Any?)
    }
}