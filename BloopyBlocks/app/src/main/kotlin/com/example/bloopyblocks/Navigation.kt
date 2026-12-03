package com.example.bloopyblocks

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.bloopyblocks.ui.drawing.DrawRoute
import com.example.bloopyblocks.ui.gallery.GalleryRoute
import com.example.bloopyblocks.ui.main.MainScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bloopyblocks.ui.settings.SettingsScreen
import com.example.bloopyblocks.ui.world.WorldScreen
import com.example.bloopyblocks.ui.world.sampleBlocks
import com.example.bloopyblocks.world.WorldViewModel
import com.example.bloopyblocks.ui.welcome.WelcomeScreen
import com.example.bloopyblocks.ui.world.WorldRoute

@Composable
fun MainNavigation() {
  val backStack = rememberNavBackStack(Welcome)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry <Welcome>{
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
              while (backStack.size > 1)
              {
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
        entry<Settings> {
          // for now the switches only remember while the app is open, saving comes next
          var isSoundOn by remember { mutableStateOf(true) }
          var isVibrationOn by remember { mutableStateOf(true) }

          SettingsScreen(
            isSoundOn = isSoundOn,
            isVibrationOn = isVibrationOn,
            onSoundChange = { isSoundOn = it },
            onVibrationChange = { isVibrationOn = it },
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
