package com.example.practica2

import android.content.Context

object SessionManager {
    private const val PREF = "practica2_prefs"
    private const val KEY = "jwt_token"

    fun saveToken(ctx: Context, token: String) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(KEY, token).apply()
    }

    fun getToken(ctx: Context): String? =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY, null)

    fun clearToken(ctx: Context) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().remove(KEY).apply()
    }

    fun isLoggedIn(ctx: Context) = getToken(ctx) != null
    fun bearerToken(ctx: Context) = "Bearer ${getToken(ctx)}"
}