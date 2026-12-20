package com.deargormint.android

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.deargormint.android.data.FontChoice
import com.deargormint.android.data.ThemeMode
import com.deargormint.android.ui.DearGormintApp
import com.deargormint.android.ui.theme.DearGormintTheme
import com.deargormint.android.ui.theme.GoogleSansFlexFamily
import com.deargormint.android.ui.theme.PlexFamily

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by viewModel.settings.themeMode.collectAsState()
            val fontChoice by viewModel.settings.fontChoice.collectAsState()
            val darkTheme = when (themeMode) {
                ThemeMode.AUTO -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            LaunchedEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = systemBarStyle(darkTheme),
                    navigationBarStyle = systemBarStyle(darkTheme),
                )
            }
            DearGormintTheme(
                darkTheme = darkTheme,
                fontFamily = when (fontChoice) {
                    FontChoice.PLEX -> PlexFamily
                    FontChoice.GOOGLE_SANS_FLEX -> GoogleSansFlexFamily
                },
            ) {
                DearGormintApp(
                    viewModel = viewModel,
                    themeMode = themeMode,
                    onThemeModeChange = viewModel.settings::setThemeMode,
                    fontChoice = fontChoice,
                    onFontChoiceChange = viewModel.settings::setFontChoice,
                )
            }
        }
    }

    private fun systemBarStyle(darkTheme: Boolean): SystemBarStyle =
        if (darkTheme) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
}
