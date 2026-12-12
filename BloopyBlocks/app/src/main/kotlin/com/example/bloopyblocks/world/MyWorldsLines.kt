package com.example.bloopyblocks.world

import com.example.bloopyblocks.data.World

const val BLOOP_NO_WORLDS = "No saved worlds yet. Build something and save it!"
const val BLOOP_PICK_WORLD = "Tap a world to open it!"

// What Bloop says at the top of the My worlds popup
fun myWorldsLine(worldCount: Int): String =
    if (worldCount == 0) BLOOP_NO_WORLDS else BLOOP_PICK_WORLD

// How many cells of a saved world hold a block (empty cells are "")
fun blockCount(world: World): Int = world.cells.count { it.isNotEmpty() }
