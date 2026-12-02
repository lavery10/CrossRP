package com.criminal.moscow.gui.dialogs

import android.view.View
import com.criminal.moscow.databinding.DialogStyleInputBinding
import com.criminal.moscow.gui.NativeGui
import com.criminal.moscow.gui.util.Utils

import kotlin.jvm.internal.Reflection

class DialogStyleInput(var dialogTypeId: Int,var caption: String, var content: String, var leftBtnText: String, var rightBtnText: String) : NativeGui<DialogStyleInputBinding>(Reflection.getOrCreateKotlinClass(DialogStyleInputBinding::class.java), false, false,true, true){
    init {
        kotlin.run {
            if (dialogTypeId == 1) {
                (getBinding() as DialogStyleInputBinding).input.inputType = 1
            } else if (dialogTypeId == 3) {
                (getBinding() as DialogStyleInputBinding).input.inputType = 128
            } else if (dialogTypeId == 6) {
                (getBinding() as DialogStyleInputBinding).input.inputType = 2
            }
            (getBinding() as DialogStyleInputBinding).captionText.text =
                Utils.transfromColors(this.caption)
            (getBinding() as DialogStyleInputBinding).contentText.text = Utils.transfromColors(this.content)
            (getBinding() as DialogStyleInputBinding).leftButtText.text =
                Utils.transfromColors(this.leftBtnText)
            (getBinding() as DialogStyleInputBinding).leftButton.setOnClickListener {
                Dialog.INSTANCE.sendResponse(1, -1, (getBinding() as DialogStyleInputBinding).input.text.toString())
            }
            if (this.rightBtnText.isEmpty()) {
                (getBinding() as DialogStyleInputBinding).rightButton.visibility = View.GONE
                return@run
            }
            (getBinding() as DialogStyleInputBinding).rightButtText.text = Utils.transfromColors(this.rightBtnText)
            (getBinding() as DialogStyleInputBinding).rightButton.setOnClickListener {
                Dialog.INSTANCE.sendResponse(0, -1, (getBinding() as DialogStyleInputBinding).input.text.toString())
            }

        }
    }

    override fun receivePacket(type: Int, data: String?) {
        TODO("Not yet implemented")
    }
}