package com.example.vybee

import android.content.Context
import android.content.SharedPreferences
import java.util.Calendar

class DatabaseHelper(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("vybe_db", Context.MODE_PRIVATE)

    fun registerUser(email: String, password: String, name: String): Boolean {
        if (prefs.contains("user_${email}_pass")) return false // Пользователь уже есть
        prefs.edit()
            .putString("user_${email}_pass", password)
            .putString("user_${email}_name", name)
            .putInt("user_${email}_price", 500)
            .putBoolean("logged_in", true)
            .putString("current_email", email)
            .apply()
        return true
    }

    fun loginUser(email: String, password: String): Boolean {
        val savedPass = prefs.getString("user_${email}_pass", null)
        if (savedPass != null && savedPass == password) {
            prefs.edit().putBoolean("logged_in", true).putString("current_email", email).apply()
            return true
        }
        return false
    }

    fun logout() { prefs.edit().putBoolean("logged_in", false).apply() }
    fun isLoggedIn(): Boolean = prefs.getBoolean("logged_in", false)

    fun getMyPrice(): Int {
        val email = prefs.getString("current_email", "") ?: ""
        return prefs.getInt("user_${email}_price", 500)
    }

    fun setMyPrice(newPrice: Int) {
        val email = prefs.getString("current_email", "") ?: ""
        prefs.edit().putInt("user_${email}_price", newPrice).apply()
    }

    // --- ЛОГИКА ЕЖЕДНЕВНОГО БОНУСА ---
    fun canClaimBonus(): Boolean {
        val email = prefs.getString("current_email", "") ?: ""
        val lastClaim = prefs.getLong("user_${email}_last_bonus", 0)

        val today = Calendar.getInstance()
        today.set(Calendar.HOUR_OF_DAY, 0)
        today.set(Calendar.MINUTE, 0)
        today.set(Calendar.SECOND, 0)
        today.set(Calendar.MILLISECOND, 0)
        val startOfDay = today.timeInMillis

        return lastClaim < startOfDay
    }

    fun claimBonus(): Boolean {
        if (!canClaimBonus()) return false
        val email = prefs.getString("current_email", "") ?: ""
        prefs.edit().putLong("user_${email}_last_bonus", System.currentTimeMillis()).apply()
        return true
    }
}