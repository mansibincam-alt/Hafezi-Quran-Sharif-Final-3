package com.mansibit.hafezi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import com.mansibit.hafezi.data.AppPrefs
import com.mansibit.hafezi.navigation.AppNav
import com.mansibit.hafezi.ui.theme.HafeziTheme
import com.mansibit.hafezi.ui.theme.ThemeRevealState
import com.mansibit.hafezi.ui.theme.themeReveal
import com.mansibit.hafezi.util.AppLang

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AppLang.english = AppPrefs.isEnglish(this)
        setContent {
            val ctx = LocalContext.current
            var night by remember { mutableStateOf(AppPrefs.isNightMode(ctx)) }
            var reveal by remember { mutableStateOf<ThemeRevealState?>(null) }
            HafeziTheme(dark = night) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .themeReveal(reveal) { reveal = null }
                ) {
                    AppNav(
                        night = night,
                        onToggleNight = { origin: Offset ->
                            if (reveal == null) {
                                val target = !night
                                reveal = ThemeRevealState(origin, toDark = target)
                                night = target
                                AppPrefs.setNightMode(ctx, target)
                            }
                        }
                    )
                }
            }
        }
    }
}
