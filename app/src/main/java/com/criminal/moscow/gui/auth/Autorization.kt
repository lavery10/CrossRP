package com.criminal.moscow.gui.auth

import android.view.View
import android.text.Editable
import android.text.TextWatcher
import com.criminal.launcher.services.ActivityService
import com.criminal.launcher.services.impl.ActivityServiceImpl
import com.criminal.moscow.core.Samp.activity
import com.criminal.moscow.databinding.LoginLayoutBinding
import com.criminal.moscow.gui.NativeGui
import com.criminal.moscow.SnapShot
import org.ini4j.Wini
import java.io.File
import java.io.IOException
import kotlin.jvm.internal.Reflection

class Autorization(
    private val isEmail: Boolean,
    private val isAutoAuth: Boolean,
    private val skinId: Int // ← передаётся из C++ (Packet_SpecialCustomRPC)
) : NativeGui<LoginLayoutBinding>(
    Reflection.getOrCreateKotlinClass(LoginLayoutBinding::class.java),
    false, false, true, true
) {

    private val bind: LoginLayoutBinding = getBinding() as LoginLayoutBinding
    private val activityService: ActivityService = ActivityServiceImpl()

    /** Вызов из C++ через JNI */
    external fun onLoginClick(pass: String)

    /** Получение пакетов от C++ (если нужно для RPC) */
    override fun receivePacket(type: Int, data: String?) {
        // Пока не используется, можно применять для событий от сервера
    }

    init {
        activity.runOnUiThread {
            setupNickname()
            setupCharacterPreview()
            setupLoginButton()
            setupPasswordWatcher()
            setupRecoveryLink()
        }
    }

    /** === Отображение ника игрока из settings.ini === */
    private fun setupNickname() {
        val nickname = loadNicknameFromSettings()
        bind.tvNickname.text = nickname
    }

    /** === Отображение предпросмотра персонажа через SnapShot === */
    private fun setupCharacterPreview() {
        try {
            if (skinId in 0..311) {
                SnapShot.enqueuePassportHeadshot(bind.loginPerson, skinId)
            } else {
                bind.loginPerson.setImageResource(android.R.color.transparent)
            }
        } catch (e: UnsatisfiedLinkError) {
            e.printStackTrace()
            // если нативка не подгружена — просто не крашим клиент
            bind.loginPerson.setImageResource(android.R.color.transparent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /** === Кнопка “ВОЙТИ” === */
    private fun setupLoginButton() {
        bind.btnLogin.setOnClickListener {
            val password = bind.passInput.text.toString().trim()
            if (password.length >= 6) {
                onLoginClick(password)
            } else {
                activityService.showErrorMessage("Длина пароля минимум 6 символов", activity)
            }
        }
    }

    /** === Реакция на изменение текста === */
    private fun setupPasswordWatcher() {
        bind.passInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                bind.btnLogin.alpha = if (bind.passInput.text.length >= 6) 1.0f else 0.5f
            }
        })
    }

    /** === Восстановление пароля (если Email) === */
    private fun setupRecoveryLink() {
        bind.tvRecover.visibility = if (isEmail) View.VISIBLE else View.GONE
        bind.tvRecover.setOnClickListener {
            activityService.showErrorMessage(
                "Функция восстановления пароля пока недоступна",
                activity
            )
        }
    }

    /** === Чтение ника из SAMP/settings.ini === */
    private fun loadNicknameFromSettings(): String {
        val iniFile = File(activity.getExternalFilesDir(null), "SAMP/settings.ini")
        return if (iniFile.exists()) {
            try {
                val w = Wini(iniFile)
                w.get("client", "name", String::class.java)?.trim().takeUnless { it.isNullOrBlank() }
                    ?: "Player"
            } catch (e: IOException) {
                e.printStackTrace()
                "Player"
            }
        } else {
            "Player"
        }
    }
}
