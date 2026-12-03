package com.example.bloopyblocks.world

import com.example.bloopyblocks.data.WorldMode

// Bloop's lines on the world screen, all pre-written so no AI or typing is involved
const val BLOOP_SAY_PICK = "Pick a block to start building!"
const val BLOOP_SAY_PLACE = "Tap the grid to place it!"
const val BLOOP_SAY_NICE = "Ooh, nice!"
const val BLOOP_SAY_TOWN = "Nice town! Want to add a bridge?"
const val BLOOP_SAY_TAKE_OUT = "Tap a block to take it out."
const val BLOOP_SAY_NOTHING = "Nothing to take out yet!"

// how many placed blocks it takes before Bloop calls the world a town
const val BLOOP_TOWN_SIZE = 8

// Picks the line that fits what the world looks like right now.
// Take out mode is checked first, then how full the world is, then whether a block is picked.
fun bloopLine(mode: WorldMode, selectedBlockId: String?, placedCount: Int): String {
    if (mode == WorldMode.TAKE_OUT) {
        return if (placedCount > 0) BLOOP_SAY_TAKE_OUT else BLOOP_SAY_NOTHING
    }
    if (placedCount >= BLOOP_TOWN_SIZE) return BLOOP_SAY_TOWN
    if (placedCount > 0) return BLOOP_SAY_NICE
    if (selectedBlockId == null) return BLOOP_SAY_PICK
    return BLOOP_SAY_PLACE
}
