
package com.criminal.moscow.gui

import android.util.Log
import android.view.View
import com.criminal.moscow.core.Samp
import com.criminal.moscow.databinding.LicenseBinding
import org.json.JSONObject

class LicenseList(
    private val activity: Samp,
    private val binding: LicenseBinding
) {
    private val root: View = binding.root

    init {
        binding.exitButton.setOnClickListener {
            activity.runOnUiThread {
                Samp.nativeSendLicenseListClose()
                hide()
            }
        }
    }
    fun handleJsonUpdate(json: String) {
        activity.runOnUiThread {
            try {
                val j = JSONObject(json)
                val show = j.optBoolean("show", true)

                if (!show) {
                    hide()
                    return@runOnUiThread
                }

                val nickname = j.optString("nickname", "N/A")
                val driverStatus = j.optString("driverStatus", "N/A")
                val weaponStatus = j.optString("weaponStatus", "N/A")
                val businessStatus = "Отсутствует"

                show(nickname, driverStatus, weaponStatus, businessStatus)

            } catch (e: Exception) {
                Log.e("LicenseList", "JSON parsing error: $e. Received: $json")
            }
        }
    }
    fun show(
        nickname: String,
        driverStatus: String,
        weaponStatus: String,
        businessStatus: String
    ) {
        activity.runOnUiThread {
            binding.nickname.text = nickname
            binding.driverLicenseTxt.text = driverStatus
            binding.gunLicenseTxt.text = weaponStatus
            binding.businessLicenseTxt.text = businessStatus
            root.visibility = View.VISIBLE
            activity.bringUiElementToFront(root)
        }
    }

    fun hide() {
        activity.runOnUiThread {
            root.visibility = View.GONE
        }
    }
}