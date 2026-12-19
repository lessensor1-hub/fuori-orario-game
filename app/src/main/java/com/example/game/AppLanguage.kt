package com.example.game

enum class AppLanguage(val code: String, val label: String) {
    IT("IT", "Italiano"),
    EN("EN", "English");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: IT
    }
}

data class BilingualText(val it: String, val en: String) {
    fun get(lang: AppLanguage): String = if (lang == AppLanguage.IT) it else en
}

object AppCopy {
    fun t(lang: AppLanguage, it: String, en: String): String =
        if (lang == AppLanguage.IT) it else en
}
