package com.example.bloopyblocks.world

import org.junit.Assert.assertEquals
import org.junit.Test

class WorldNameRulesTest {

    @Test
    fun normalName_isOk() {
        assertEquals(WorldNameCheck.OK, checkWorldName("My Castle"))
    }

    @Test
    fun emptyOrBlankName_isEmpty() {
        assertEquals(WorldNameCheck.EMPTY, checkWorldName(""))
        assertEquals(WorldNameCheck.EMPTY, checkWorldName("     "))
    }

    @Test
    fun spacesAroundName_areIgnored() {
        assertEquals(WorldNameCheck.OK, checkWorldName("   Beach   "))
    }

    @Test
    fun nameAtTheLimit_isOkAndOneOverIsTooLong() {
        assertEquals(WorldNameCheck.OK, checkWorldName("a".repeat(WORLD_NAME_MAX)))
        assertEquals(WorldNameCheck.TOO_LONG, checkWorldName("a".repeat(WORLD_NAME_MAX + 1)))
    }

    @Test
    fun nameWithAtSign_looksPrivate() {
        assertEquals(WorldNameCheck.LOOKS_PRIVATE, checkWorldName("sam@mail.com"))
    }

    @Test
    fun nameWithPhoneNumberSizedDigits_looksPrivate() {
        assertEquals(WorldNameCheck.LOOKS_PRIVATE, checkWorldName("8605551234"))
    }

    @Test
    fun nameWithAFewDigits_isOk() {
        assertEquals(WorldNameCheck.OK, checkWorldName("Castle 2"))
        assertEquals(WorldNameCheck.OK, checkWorldName("Town 123456"))
    }

    @Test
    fun everyResult_hasItsOwnLine() {
        assertEquals(WORLD_SAY_GOOD, worldNameLine(WorldNameCheck.OK))
        assertEquals(WORLD_SAY_EMPTY, worldNameLine(WorldNameCheck.EMPTY))
        assertEquals(WORLD_SAY_LONG, worldNameLine(WorldNameCheck.TOO_LONG))
        assertEquals(WORLD_SAY_PRIVATE, worldNameLine(WorldNameCheck.LOOKS_PRIVATE))
    }
}
