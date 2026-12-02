package com.criminal.moscow.gui.tablet

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object TabletContactsStorage {

    private const val PREF_NAME = "tablet_contacts_prefs"
    private const val KEY_CONTACTS = "contacts"

    fun load(context: Context): MutableList<TabletContact> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_CONTACTS, null) ?: return mutableListOf()

        val result = mutableListOf<TabletContact>()
        try {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)

                val id = obj.optLong("id", System.currentTimeMillis())
                val name = obj.optString("name", "")
                val number = obj.optString("number", "")
                val playerId = obj.optInt("playerId", -1) // 👈 для старых записей будет -1

                result.add(
                    TabletContact(
                        id = id,
                        name = name,
                        number = number,
                        playerId = playerId
                    )
                )
            }
        } catch (_: Exception) {
        }
        return result
    }

    fun save(context: Context, contacts: List<TabletContact>) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val arr = JSONArray()

        contacts.forEach { c ->
            val obj = JSONObject()
            obj.put("id", c.id)
            obj.put("name", c.name)
            obj.put("number", c.number)
            obj.put("playerId", c.playerId) // 👈 сохраняем ID владельца
            arr.put(obj)
        }

        prefs.edit().putString(KEY_CONTACTS, arr.toString()).apply()
    }
}
