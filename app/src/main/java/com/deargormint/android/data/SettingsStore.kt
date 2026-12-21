package com.deargormint.android.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode(val label: String) {
    AUTO("Auto"),
    LIGHT("Light"),
    DARK("Dark"),
    ;

    companion object {
        fun fromName(name: String?): ThemeMode =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: AUTO
    }
}

enum class FontChoice(val label: String) {
    PLEX("IBM Plex"),
    GOOGLE_SANS_FLEX("Google Sans Flex"),
    ;

    companion object {
        fun fromName(name: String?): FontChoice =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: PLEX
    }
}

class SettingsStore(context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    private val _themeMode = MutableStateFlow(
        ThemeMode.fromName(preferences.getString(KEY_THEME_MODE, null)),
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _fontChoice = MutableStateFlow(
        FontChoice.fromName(preferences.getString(KEY_FONT_CHOICE, null)),
    )
    val fontChoice: StateFlow<FontChoice> = _fontChoice.asStateFlow()

    private val _onboardingCompleted = MutableStateFlow(
        preferences.getBoolean(KEY_ONBOARDING_COMPLETED, false),
    )
    val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

    fun completeOnboarding() {
        if (_onboardingCompleted.value) return
        preferences.edit().putBoolean(KEY_ONBOARDING_COMPLETED, true).apply()
        _onboardingCompleted.value = true
    }

    fun setThemeMode(mode: ThemeMode) {
        if (_themeMode.value == mode) return
        preferences.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _themeMode.value = mode
    }

    fun setFontChoice(choice: FontChoice) {
        if (_fontChoice.value == choice) return
        preferences.edit().putString(KEY_FONT_CHOICE, choice.name).apply()
        _fontChoice.value = choice
    }

    private companion object {
        const val PREFERENCES_NAME = "deargormint-settings"
        const val KEY_THEME_MODE = "theme-mode"
        const val KEY_FONT_CHOICE = "font-choice"
        const val KEY_ONBOARDING_COMPLETED = "onboarding-completed"
    }
}
