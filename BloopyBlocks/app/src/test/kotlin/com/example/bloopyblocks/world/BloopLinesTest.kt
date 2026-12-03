package com.example.bloopyblocks.world

import com.example.bloopyblocks.data.WorldMode
import org.junit.Assert.assertEquals
import org.junit.Test

class BloopLinesTest {

    @Test
    fun placeMode_noBlockPicked_asksToPickOne() {
        assertEquals(BLOOP_SAY_PICK, bloopLine(WorldMode.PLACE, null, 0))
    }

    @Test
    fun placeMode_blockPicked_emptyWorld_asksToTapGrid() {
        assertEquals(BLOOP_SAY_PLACE, bloopLine(WorldMode.PLACE, "grass", 0))
    }

    @Test
    fun placeMode_fewBlocksPlaced_cheersThemOn() {
        assertEquals(BLOOP_SAY_NICE, bloopLine(WorldMode.PLACE, "grass", 1))
        assertEquals(BLOOP_SAY_NICE, bloopLine(WorldMode.PLACE, "grass", BLOOP_TOWN_SIZE - 1))
    }

    @Test
    fun placeMode_enoughBlocksPlaced_callsItATown() {
        assertEquals(BLOOP_SAY_TOWN, bloopLine(WorldMode.PLACE, "grass", BLOOP_TOWN_SIZE))
    }

    @Test
    fun takeOutMode_withBlocks_explainsTakingOut() {
        assertEquals(BLOOP_SAY_TAKE_OUT, bloopLine(WorldMode.TAKE_OUT, "grass", 3))
    }

    @Test
    fun takeOutMode_emptyWorld_saysNothingToTakeOut() {
        assertEquals(BLOOP_SAY_NOTHING, bloopLine(WorldMode.TAKE_OUT, null, 0))
    }
}
