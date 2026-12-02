package com.criminal.moscow.gui

import android.app.Activity
import android.util.Log
import androidx.constraintlayout.widget.ConstraintLayout
import org.json.JSONObject

object MedBookBridge {
    private var manager: MedBookManager? = null

    // Инициализируйте manager один раз из вашей Activity / View, передав activity и root layout
    fun init(activity: Activity, rootLayout: ConstraintLayout) {
        manager = MedBookManager(activity, rootLayout)
    }

    /**
     * ТОЧКА ВХОДА из native/RPC: сюда приходит JSON строка.
     * Пример JSON:
     * {
     *   "serial":"№ 000001",
     *   "validUntil":"16.02.2024",
     *   "surname":"Иванов",
     *   "name":"Иван",
     *   "skinBase64":"<base64 image>",
     *   "sealDrawableName":"med_book_seal",
     *   "show":true
     * }
     */
    @JvmStatic
    fun onMedBookJson(json: String) {
        try {
            val j = JSONObject(json)
            val med = MedBook(
                serial = j.optString("serial", ""),
                validUntil = j.optString("validUntil", ""),
                surname = j.optString("surname", ""),
                name = j.optString("name", ""),
                skinBase64 = if (j.has("skinBase64")) j.optString("skinBase64", null) else null,
                sealDrawableName = j.optString("sealDrawableName", null),
                show = j.optBoolean("show", true)
            )
            manager?.show(med) ?: run {
                Log.w("MedBookBridge", "MedBookManager not initialized. Drop packet.")
            }
        } catch (e: Exception) {
            Log.e("MedBookBridge", "Bad medbook json: $e")
        }
    }
}
