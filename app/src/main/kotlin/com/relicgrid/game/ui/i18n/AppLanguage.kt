package com.relicgrid.game.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

enum class AppLanguage(val code: String, val nativeName: String) {
    ENGLISH("en", "English"),
    FRENCH("fr", "Français"),
    GERMAN("de", "Deutsch"),
    SPANISH("es", "Español"),
    TURKISH("tr", "Türkçe"),
    RUSSIAN("ru", "Русский"),
    HINDI("hi", "हिन्दी"),
    CHINESE("zh", "中文");

    companion object {
        fun resolve(savedCode: String, deviceLocale: Locale = Locale.getDefault()): AppLanguage {
            if (savedCode.isNotBlank()) {
                entries.firstOrNull { it.code.equals(savedCode, ignoreCase = true) }?.let { return it }
            }
            val sysLang = deviceLocale.language.lowercase(Locale.US)
            return entries.firstOrNull { it.code == sysLang } ?: ENGLISH
        }
    }
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }
val LocalStrings = staticCompositionLocalOf<AtlasStrings> { stringsFor(AppLanguage.ENGLISH) }
