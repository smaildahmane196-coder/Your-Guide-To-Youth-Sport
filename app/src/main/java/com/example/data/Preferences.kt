package com.example.data

import android.content.Context

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("bechar_youth_prefs", Context.MODE_PRIVATE)

    fun loadLanguage(): AppLanguage {
        val code = prefs.getString(KEY_LANG, AppLanguage.AR.code)
        return if (code == AppLanguage.EN.code) AppLanguage.EN else AppLanguage.AR
    }

    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANG, language.code).apply()
    }

    fun loadFavorites(): Set<String> {
        return prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()
    }

    fun saveFavorites(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITES, ids.toSet()).apply()
    }

    companion object {
        private const val KEY_LANG = "app_language"
        private const val KEY_FAVORITES = "favorite_facility_ids"
    }
}
