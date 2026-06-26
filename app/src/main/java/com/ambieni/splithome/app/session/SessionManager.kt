package com.ambieni.splithome.app.session

import android.content.Context
import android.content.SharedPreferences

/**
 * Gestisce la persistenza della sessione utente tramite SharedPreferences.
 * Sopravvive alla chiusura e riapertura dell'app.
 */
class SessionManager(context: Context) {

    companion object {
        private const val PREFS_NAME = "splithome_session"
        private const val KEY_USER_ID = "logged_user_id"
        private const val KEY_HOUSEHOLD_ID = "active_household_id"
        private const val NO_VALUE = -1L
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var loggedUserId: Long
        get() = prefs.getLong(KEY_USER_ID, NO_VALUE)
        set(value) = prefs.edit().putLong(KEY_USER_ID, value).apply()

    var activeHouseholdId: Long
        get() = prefs.getLong(KEY_HOUSEHOLD_ID, NO_VALUE)
        set(value) = prefs.edit().putLong(KEY_HOUSEHOLD_ID, value).apply()

    val isLoggedIn: Boolean
        get() = loggedUserId != NO_VALUE

    val hasHousehold: Boolean
        get() = activeHouseholdId != NO_VALUE

    fun logout() {
        prefs.edit().clear().apply()
    }
}
