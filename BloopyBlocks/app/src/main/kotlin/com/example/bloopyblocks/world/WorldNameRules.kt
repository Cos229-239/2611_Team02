package com.example.bloopyblocks.world

// How long a world name can be
const val WORLD_NAME_MAX = 20

// A phone number or similar has this many digits or more, so a name that long in digits is turned away
const val WORLD_NAME_MAX_DIGITS = 6

// Bloop's lines for the Save your world popup
const val WORLD_SAY_GOOD = "Great name!"
const val WORLD_SAY_EMPTY = "What should we call your world?"
const val WORLD_SAY_LONG = "That's a long one! Try a shorter name."
const val WORLD_SAY_PRIVATE = "Let's use a fun name, no emails or numbers!"

enum class WorldNameCheck { OK, EMPTY, TOO_LONG, LOOKS_PRIVATE }

// Checks a world name before it is saved. Kids type these names and they can end up in the cloud,
// so anything that looks like an email or a phone number is turned away.
fun checkWorldName(raw: String): WorldNameCheck {
    val name = raw.trim()
    if (name.isEmpty()) return WorldNameCheck.EMPTY
    if (name.length > WORLD_NAME_MAX) return WorldNameCheck.TOO_LONG
    if ('@' in name || name.count { it.isDigit() } > WORLD_NAME_MAX_DIGITS) return WorldNameCheck.LOOKS_PRIVATE
    return WorldNameCheck.OK
}

// Bloop's line for each result of the check
fun worldNameLine(check: WorldNameCheck): String = when (check) {
    WorldNameCheck.OK -> WORLD_SAY_GOOD
    WorldNameCheck.EMPTY -> WORLD_SAY_EMPTY
    WorldNameCheck.TOO_LONG -> WORLD_SAY_LONG
    WorldNameCheck.LOOKS_PRIVATE -> WORLD_SAY_PRIVATE
}
