package com.waautosender.app

import android.content.Context
import android.content.SharedPreferences

class SettingsManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var phoneNumber: String
        get() = prefs.getString(KEY_PHONE_NUMBER, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PHONE_NUMBER, value).apply()

    var message: String
        get() = prefs.getString(KEY_MESSAGE, "") ?: ""
        set(value) = prefs.edit().putString(KEY_MESSAGE, value).apply()

    var messageCount: Int
        get() = prefs.getInt(KEY_MESSAGE_COUNT, 5)
        set(value) = prefs.edit().putInt(KEY_MESSAGE_COUNT, value).apply()

    var delaySeconds: Int
        get() = prefs.getInt(KEY_DELAY_SECONDS, 3)
        set(value) = prefs.edit().putInt(KEY_DELAY_SECONDS, value).apply()

    companion object {
        private const val PREFS_NAME = "wa_auto_sender_prefs"
        private const val KEY_PHONE_NUMBER = "phone_number"
        private const val KEY_MESSAGE = "message"
        private const val KEY_MESSAGE_COUNT = "message_count"
        private const val KEY_DELAY_SECONDS = "delay_seconds"
    }
}
