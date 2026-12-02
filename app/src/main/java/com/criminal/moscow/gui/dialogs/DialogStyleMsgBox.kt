package com.criminal.moscow.gui.dialogs

import android.view.View
import com.criminal.moscow.databinding.DialogStyleMsgboxBinding
import com.criminal.moscow.gui.NativeGui
import com.criminal.moscow.gui.util.Utils
import kotlin.jvm.internal.Reflection

class DialogStyleMsgBox(var caption: String, var content: String, var leftBtnText: String, var rightBtnText: String) : NativeGui<DialogStyleMsgboxBinding>(Reflection.getOrCreateKotlinClass(DialogStyleMsgboxBinding::class.java), false, false,true, true) {
    val bind: DialogStyleMsgboxBinding = getBinding() as DialogStyleMsgboxBinding
    init {
        run {
            bind.captionText.text = Utils.transfromColors(caption)
            bind.contentText.text = Utils.transfromColors(content)
            bind.leftButtText.text = Utils.transfromColors(leftBtnText)
            bind.leftButton.setOnClickListener {
                Dialog.INSTANCE.sendResponse(1, -1, "");
            }

            if (rightBtnText.isEmpty()) {
                (getBinding() as DialogStyleMsgboxBinding).rightButton.visibility = View.GONE
                return@run
            }
            bind.rightButtText.text = Utils.transfromColors(rightBtnText)
            bind.rightButton.setOnClickListener {
                Dialog.INSTANCE.sendResponse(0, -1, "");
            }
        }
    }
    override fun receivePacket(type: Int, data: String?) {
        TODO("Not yet implemented")
    }
}