package com.mansibit.hafezi.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mansibit.hafezi.ui.audio.AudioScreen
import com.mansibit.hafezi.ui.bookmark.BookmarkScreen
import com.mansibit.hafezi.ui.dua.DuaScreen
import com.mansibit.hafezi.ui.home.HomeScreen
import com.mansibit.hafezi.ui.lastread.LastReadScreen
import com.mansibit.hafezi.ui.para.ParaListScreen
import com.mansibit.hafezi.ui.qibla.QiblaScreen
import com.mansibit.hafezi.ui.quick.QuickSurahsScreen
import com.mansibit.hafezi.ui.reading.ReadingScreen
import com.mansibit.hafezi.ui.search.PageSearchScreen
import com.mansibit.hafezi.ui.settings.SettingsScreen
import com.mansibit.hafezi.ui.splash.SplashScreen
import com.mansibit.hafezi.ui.surah.SurahListScreen
import com.mansibit.hafezi.ui.tasbeeh.TasbeehScreen

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val SURAHS = "surahs"
    const val PARAS = "paras"
    const val SEARCH = "search"
    const val LAST_READ = "last_read"
    const val BOOKMARKS = "bookmarks"
    const val SETTINGS = "settings"
    const val TASBEEH = "tasbeeh"
    const val DUA = "dua"
    const val QIBLA = "qibla"
    const val QUICK = "quick"
    const val AUDIO = "audio"
    const val READING = "reading/{page}"
    fun reading(page: Int) = "reading/$page"
}

@Composable
fun AppNav(night: Boolean, onToggleNight: (Offset) -> Unit) {
    val nav = rememberNavController()
    val open: (String) -> Unit = { route -> nav.navigate(route) }
    val openPage: (Int) -> Unit = { page -> nav.navigate(Routes.reading(page)) }
    val back: () -> Unit = { nav.popBackStack() }

    NavHost(navController = nav, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(onFinished = {
                nav.navigate(Routes.HOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
            })
        }
        composable(Routes.HOME) {
            HomeScreen(
                night = night,
                onToggleNight = onToggleNight,
                onNavigate = open,
                onOpenPage = openPage
            )
        }
        composable(Routes.SURAHS) {
            SurahListScreen(
                onBack = back,
                onOpenPage = openPage,
                onSwitch = { nav.navigate(Routes.PARAS) { popUpTo(Routes.SURAHS) { inclusive = true } } }
            )
        }
        composable(Routes.PARAS) {
            ParaListScreen(
                onBack = back,
                onOpenPage = openPage,
                onSwitch = { nav.navigate(Routes.SURAHS) { popUpTo(Routes.PARAS) { inclusive = true } } }
            )
        }
        composable(Routes.SEARCH) { PageSearchScreen(onBack = back, onOpenPage = openPage) }
        composable(Routes.LAST_READ) { LastReadScreen(onBack = back, onOpenPage = openPage) }
        composable(Routes.BOOKMARKS) { BookmarkScreen(onBack = back, onOpenPage = openPage) }
        composable(Routes.SETTINGS) {
            SettingsScreen(night = night, onToggleNight = { onToggleNight(Offset.Unspecified) }, onBack = back)
        }
        composable(Routes.TASBEEH) { TasbeehScreen(onBack = back) }
        composable(Routes.DUA) { DuaScreen(onBack = back) }
        composable(Routes.QIBLA) { QiblaScreen(onBack = back) }
        composable(Routes.AUDIO) { AudioScreen(onBack = back) }
        composable(Routes.QUICK) { QuickSurahsScreen(onBack = back, onOpenPage = openPage) }
        composable(
            route = Routes.READING,
            arguments = listOf(navArgument("page") { type = NavType.IntType })
        ) { entry ->
            ReadingScreen(
                startPage = entry.arguments?.getInt("page") ?: 1,
                onBack = back
            )
        }
    }
}
