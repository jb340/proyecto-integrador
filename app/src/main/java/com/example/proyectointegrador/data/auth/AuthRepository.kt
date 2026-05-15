package com.example.proyectointegrador.data.auth

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.example.proyectointegrador.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

class AuthRepository(private val dataStore: DataStore<Preferences>) {

    val currentUser: Flow<User?> = dataStore.data.map { prefs ->
        prefs[AuthPrefsKeys.SessionEmail]?.let { User(it) }
    }

    suspend fun isLoggedIn(): Boolean =
        dataStore.data.first()[AuthPrefsKeys.SessionEmail] != null

    suspend fun register(email: String, password: String): Result<User> {
        val normalized = email.trim().lowercase()
        if (!normalized.matches(EMAIL_REGEX)) {
            return Result.failure(IllegalArgumentException("Correo no válido"))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("La contraseña debe tener al menos 6 caracteres"))
        }
        val existingEmail = dataStore.data.first()[AuthPrefsKeys.Email]
        if (existingEmail != null) {
            return Result.failure(IllegalStateException("Ya existe una cuenta registrada en este dispositivo"))
        }
        dataStore.edit { prefs ->
            prefs[AuthPrefsKeys.Email] = normalized
            prefs[AuthPrefsKeys.PasswordHash] = hash(password)
            prefs[AuthPrefsKeys.SessionEmail] = normalized
        }
        return Result.success(User(normalized))
    }

    suspend fun login(email: String, password: String): Result<User> {
        val normalized = email.trim().lowercase()
        val prefs = dataStore.data.first()
        val storedEmail = prefs[AuthPrefsKeys.Email]
        val storedHash = prefs[AuthPrefsKeys.PasswordHash]
        if (storedEmail == null || storedHash == null) {
            return Result.failure(IllegalStateException("No hay cuenta registrada. Regístrate primero."))
        }
        if (storedEmail != normalized || storedHash != hash(password)) {
            return Result.failure(IllegalArgumentException("Credenciales incorrectas"))
        }
        dataStore.edit { it[AuthPrefsKeys.SessionEmail] = normalized }
        return Result.success(User(normalized))
    }

    suspend fun logout() {
        dataStore.edit { it.remove(AuthPrefsKeys.SessionEmail) }
    }

    private fun hash(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
