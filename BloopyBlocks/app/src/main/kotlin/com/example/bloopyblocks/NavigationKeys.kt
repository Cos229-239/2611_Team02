
package com.example.bloopyblocks

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey
@Serializable data object Draw : NavKey
@Serializable data object Gallery : NavKey
@Serializable data object World : NavKey
@Serializable data object Welcome : NavKey
// the settings screen, opens from the gear on Home
@Serializable data object Settings : NavKey
// the World screen with the My worlds popup already open, opens from the My worlds button on Home
@Serializable data object MyWorlds : NavKey
