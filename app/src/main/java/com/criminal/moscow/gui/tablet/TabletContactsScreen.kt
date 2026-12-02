// Created by CROSS
package com.criminal.moscow.gui.tablet

import android.view.LayoutInflater
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.criminal.moscow.R
import com.criminal.moscow.core.Samp
import com.criminal.moscow.gui.tablet.phone.TabletKeyboardAdapter

class TabletContactsScreen(
    private val activity: Samp
) {

    val root: ConstraintLayout =
        LayoutInflater.from(activity).inflate(R.layout.tablet_contact_main, null) as ConstraintLayout

    private val contactsList: RecyclerView = root.findViewById(R.id.contacts_list)
    private val phoneNumberText: TextView = root.findViewById(R.id.phone_number)
    private val addContactButton: ImageView = root.findViewById(R.id.add_contact_button)

    private val backButton: ImageView = root.findViewById(R.id.back_button)
    private val backButtonText: TextView = root.findViewById(R.id.back_button_text)

    private val keyboard: RecyclerView = root.findViewById(R.id.tablet_keyboard)

    private val contacts: MutableList<TabletContact> =
        TabletContactsStorage.load(activity)

    private lateinit var contactsAdapter: ContactsAdapter
    private lateinit var keyboardAdapter: TabletKeyboardAdapter

    private external fun nativeRequestContactByNumber(number: String)

    init {
        setupRecycler()
        setupKeyboard()
        setupButtons()
        updatePhoneNumber("")
        root.visibility = View.GONE
    }

    private fun setupRecycler() {
        contactsAdapter = ContactsAdapter(
            items = contacts,
            onItemClick = { contact ->
                hide()
                contactsAdapter.setSelectedContact(contact.id)
                Samp.showCallContactStatic(
                    contact.name,
                    contact.number,
                    contact.playerId
                )
            },
            onInfoClick = { contact ->
                hide()
                contactsAdapter.setSelectedContact(contact.id)
                Samp.showCallContactStatic(
                    contact.name,
                    contact.number,
                    contact.playerId
                )
            },
            onItemLongClick = { contact ->
                contactsAdapter.removeContact(contact)
                TabletContactsStorage.save(activity, contacts)
                Toast.makeText(
                    activity,
                    "Контакт «${contact.name}» удалён",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        contactsList.layoutManager = LinearLayoutManager(activity)
        contactsList.adapter = contactsAdapter
    }

    private fun setupKeyboard() {
        if (keyboard.layoutManager !is GridLayoutManager) {
            keyboard.layoutManager = GridLayoutManager(activity, 3)
        }

        keyboardAdapter = TabletKeyboardAdapter(
            onDigit = { digit -> appendDigit(digit) },
            onBackspace = { deleteLastDigit() },
            onClear = { clearNumber() }
        )

        keyboard.adapter = keyboardAdapter
        keyboard.itemAnimator = null
    }

    private fun setupButtons() {
        val backClick = View.OnClickListener { v ->
            animateClick(v) {
                hide()
            }
        }
        backButton.setOnClickListener(backClick)
        backButtonText.setOnClickListener(backClick)

        addContactButton.setOnClickListener { v ->
            animateClick(v) {
                val number = phoneNumberText.text.toString().trim()

                if (!isValidNumber(number)) {
                    Toast.makeText(activity, "Введите корректный номер телефона", Toast.LENGTH_SHORT).show()
                    return@animateClick
                }

                if (contacts.any { it.number == number }) {
                    Toast.makeText(activity, "Такой номер уже есть в контактах", Toast.LENGTH_SHORT).show()
                    return@animateClick
                }

                try {
                    activity.goVibrate(20)
                } catch (_: Throwable) {}

                try {
                    nativeRequestContactByNumber(number)
                } catch (t: Throwable) {
                    Toast.makeText(activity, "Ошибка запроса номера", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun isValidNumber(number: String): Boolean {
        if (number.length !in 3..12) return false
        return number.all { it.isDigit() }
    }

    fun clearNumber() {
        updatePhoneNumber("")
    }

    fun setNumber(number: String) {
        updatePhoneNumber(number)
    }

    fun appendDigit(digit: Char) {
        if (!digit.isDigit()) return
        val current = phoneNumberText.text.toString()
        updatePhoneNumber(current + digit)
    }

    fun deleteLastDigit() {
        val current = phoneNumberText.text.toString()
        if (current.isNotEmpty()) {
            updatePhoneNumber(current.substring(0, current.length - 1))
        }
    }

    fun getCurrentNumber(): String = phoneNumberText.text.toString()

    private fun updatePhoneNumber(number: String) {
        phoneNumberText.text = number
    }

    fun onContactResolvedFromServer(
        number: String,
        nameFromServer: String?,
        exists: Boolean,
        ownerId: Int
    ) {
        if (!exists) {
            Toast.makeText(activity, "Абонент с таким номером не найден", Toast.LENGTH_SHORT).show()
            return
        }

        if (contacts.any { it.number == number }) {
            Toast.makeText(activity, "Этот контакт уже есть в списке", Toast.LENGTH_SHORT).show()
            return
        }

        val finalName = nameFromServer?.takeIf { it.isNotBlank() } ?: number

        val contact = TabletContact(
            id = System.currentTimeMillis(),
            name = finalName,
            number = number,
            playerId = ownerId
        )

        contactsAdapter.addContact(contact)
        TabletContactsStorage.save(activity, contacts)

        Toast.makeText(activity, "Контакт «$finalName» добавлен", Toast.LENGTH_SHORT).show()
    }

    fun show() {
        contacts.clear()
        contacts.addAll(TabletContactsStorage.load(activity))
        contactsAdapter.notifyDataSetChanged()

        try {
            root.setBackgroundColor(0x99000000.toInt())
        } catch (_: Throwable) {}

        root.clearAnimation()
        root.visibility = View.VISIBLE
        root.alpha = 0f
        root.translationY = 32f

        contactsList.alpha = 0f
        contactsList.translationY = 16f

        keyboard.alpha = 0f
        keyboard.translationY = 24f

        root.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(200)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()

        contactsList.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(220)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()

        keyboard.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(40)
            .setDuration(220)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()
    }

    fun hide() {
        root.clearAnimation()
        root.animate()
            .alpha(0f)
            .translationY(24f)
            .setDuration(160)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                root.alpha = 1f
                root.translationY = 0f
                root.visibility = View.GONE
            }
            .start()
    }

    private fun animateClick(view: View, onEnd: () -> Unit) {
        view.animate().cancel()
        view.animate()
            .scaleX(0.94f)
            .scaleY(0.94f)
            .setDuration(80)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(80)
                    .setInterpolator(AccelerateDecelerateInterpolator())
                    .withEndAction { onEnd() }
                    .start()
            }
            .start()
    }
}
