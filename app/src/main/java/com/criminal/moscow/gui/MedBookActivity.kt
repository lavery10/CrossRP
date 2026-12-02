package com.criminal.moscow.gui

import android.app.Activity
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import com.criminal.moscow.R

// data model
data class MedBook(
    val serial: String = "",
    val validUntil: String = "",
    val surname: String = "",
    val name: String = "",
    val skinBase64: String? = null,
    val sealDrawableName: String? = null,
    val show: Boolean = true
)

class MedBookManager(private val activity: Activity, private val root: ConstraintLayout) {

    // view references (по id из вашего xml)
    private val medBookContainer: ConstraintLayout = root.findViewById(R.id.med_book_container)
    private val closeCard: CardView = root.findViewById(R.id.close_med_book_id)
    private val serialTv: TextView = root.findViewById(R.id.serial_number)
    private val validUntilTv: TextView = root.findViewById(R.id.valid_until)
    private val surnameTv: TextView = root.findViewById(R.id.surname)
    private val nameTv: TextView = root.findViewById(R.id.name)
    private val skinImage: ImageView = root.findViewById(R.id.skin_image)
    private val sealImage: ImageView? = findOptionalImageView(root, R.drawable.med_book_seal, "med_book_seal")

    init {
        closeCard.setOnClickListener {
            hide()
        }
        medBookContainer.visibility = View.GONE
    }

    fun show(medBook: MedBook) {
        activity.runOnUiThread {
            if (!medBook.show) {
                hide()
                return@runOnUiThread
            }

            serialTv.text = medBook.serial.ifEmpty { " -----" }
            validUntilTv.text = medBook.validUntil.ifEmpty { "-" }
            surnameTv.text = medBook.surname.ifEmpty { "-" }
            nameTv.text = medBook.name.ifEmpty { "-" }

            medBook.skinBase64?.let {
                try {
                    val bytes = Base64.decode(it, Base64.DEFAULT)
                    val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    skinImage.setImageBitmap(bmp)
                } catch (e: Exception) {
                    skinImage.setImageDrawable(null)
                }
            } ?: run {
                skinImage.setImageDrawable(null)
            }

            medBook.sealDrawableName?.let { name ->
                val resId = activity.resources.getIdentifier(name, "drawable", activity.packageName)
                if (resId != 0) {
                    sealImage?.setImageResource(resId)
                }
            }

            medBookContainer.visibility = View.VISIBLE
        }
    }

    fun hide() {
        activity.runOnUiThread {
            medBookContainer.visibility = View.GONE
        }
    }

    fun toggle() {
        activity.runOnUiThread {
            medBookContainer.visibility =
                if (medBookContainer.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }
    }

    companion object {
    }
}
private fun findOptionalImageView(root: ConstraintLayout, defaultRes: Int, name: String): ImageView? {
    val id = root.context.resources.getIdentifier(name, "id", root.context.packageName)
    return if (id != 0 && root.findViewById<View?>(id) is ImageView) {
        root.findViewById(id)
    } else {
        null
    }
}
