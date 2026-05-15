package com.example.proyectointegrador.data.auth

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

private const val AUTH_PREFS = "auth_prefs"

val Context.authDataStore by preferencesDataStore(name = AUTH_PREFS)

object AuthPrefsKeys {
    val Email = stringPreferencesKey("email")
    val PasswordHash = stringPreferencesKey("password_hash")
    val SessionEmail = stringPreferencesKey("session_email")
}
