package com.example.bloopyblocks

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.bloopyblocks.ui.drawing.DrawRoute
import com.example.bloopyblocks.ui.gallery.GalleryRoute
import com.example.bloopyblocks.ui.main.MainScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bloopyblocks.data.SettingsRepository
import com.example.bloopyblocks.ui.settings.SettingsScreen
import com.example.bloopyblocks.ui.world.WorldScreen
import com.example.bloopyblocks.ui.world.sampleBlocks
import com.example.bloopyblocks.world.WorldViewModel
import com.example.bloopyblocks.ui.welcome.WelcomeScreen
import com.example.bloopyblocks.ui.world.WorldRoute
import kotlinx.coroutines.launch

@Composable
fun MainNavigation() {
  val context = LocalContext.current.applicationContext
  val settingsRepository = remember { SettingsRepository(context) }
  val language by settingsRepository.language.collectAsState(initial = "")
  val isBigText by settingsRepository.isBigText.collectAsState(initial = false)
  val theme by settingsRepository.theme.collectAsState(initial = "")

  LaunchedEffect(language) {
    if (language.isNotEmpty() &&
      AppCompatDelegate.getApplicationLocales().toLanguageTags() != language
    ) {
      AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language))
    }
  }

  // the theme, follows the phone unless the kid picks light or dark
  LaunchedEffect(theme) {
    // waits until the saved theme is read, so the app doesn't flash
    if (theme.isEmpty()) return@LaunchedEffect
    val mode = when (theme) {
      "light" -> AppCompatDelegate.MODE_NIGHT_NO
      "dark" -> AppCompatDelegate.MODE_NIGHT_YES
      else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    }
    // only changes it if it's different, same as the language
    if (AppCompatDelegate.getDefaultNightMode() != mode) {
      AppCompatDelegate.setDefaultNightMode(mode)
    }
  }


  val backStack = rememberNavBackStack(Welcome)
  // big text makes every word in the app 30% bigger
  val density = LocalDensity.current
  CompositionLocalProvider(
    LocalDensity provides Density(
      density.density,
      if (isBigText) density.fontScale * 1.3f else density.fontScale
    )
  ) {

    NavDisplay(
      backStack = backStack,
      onBack = { backStack.removeLastOrNull() },
      entryProvider =
        entryProvider {
          entry<Welcome> {
            WelcomeScreen(
              onStart = {
                backStack.add(Main)
                backStack.remove(Welcome)
              }
            )
          }
          entry<Main> {
            MainScreen(onItemClick = { navKey -> backStack.add(navKey) })
          }
          entry<Draw> {
            // back from draw always lands on main, the same loop the gallery's back to home runs
            DrawRoute {
              while (backStack.size > 1) {
                backStack.removeLastOrNull()
              }
            }
          }
          entry<Gallery> {
            GalleryRoute(
              onNewBlock = { backStack.add(Draw) },
              onBlockSelected = {},
              onBuild = { backStack.add(World) },
              onDraw = { backStack.add(Draw) },
              onBackToHome = {
                while (backStack.size > 1) {
                  backStack.removeLastOrNull()
                }
              },
            )
          }
          entry<World> {
            // back from the world goes to Home, same as Draw and Gallery
            WorldRoute(
              onBack = {
                while (backStack.size > 1) {
                  backStack.removeLastOrNull()
                }
              }
            )
          }
          entry<MyWorlds> {
            // the same World screen, with the My worlds popup open first, back goes to Home
            WorldRoute(
              openMyWorlds = true,
              onBack = {
                while (backStack.size > 1) {
                  backStack.removeLastOrNull()
                }
              }
            )
          }
          entry<Settings> {
            // the switches are read from the phone, so they stay the same after the app closes
            val isSoundOn by settingsRepository.isSoundOn.collectAsState(initial = true)
            val isVibrationOn by settingsRepository.isVibrationOn.collectAsState(initial = true)
            val language by settingsRepository.language.collectAsState(initial = "en")
            val isBigText by settingsRepository.isBigText.collectAsState(initial = false)
            val theme by settingsRepository.theme.collectAsState(initial = "system")
            val scope = rememberCoroutineScope()

            SettingsScreen(
              isSoundOn = isSoundOn,
              isVibrationOn = isVibrationOn,
              // when the kid flips a switch, it gets saved on the phone
              onSoundChange = { scope.launch { settingsRepository.setSoundOn(it) } },
              onVibrationChange = { scope.launch { settingsRepository.setVibrationOn(it) } },
              language = language,
              // saves the picked language, and the app switches to it
              onLanguageChange = { scope.launch { settingsRepository.setLanguage(it) } },
              isBigText = isBigText,
              // big text makes all the words in the app bigger
              onBigTextChange = { scope.launch { settingsRepository.setBigText(it) } },
              theme = theme,
              // the theme picks light, dark, or the same as the phone
              onThemeChange = { scope.launch { settingsRepository.setTheme(it) } },
              // back from settings goes to Home, same as the other screens
              onBack = {
                while (backStack.size > 1) {
                  backStack.removeLastOrNull()
                }
              }
            )
          }
        },
    )
  }
}
