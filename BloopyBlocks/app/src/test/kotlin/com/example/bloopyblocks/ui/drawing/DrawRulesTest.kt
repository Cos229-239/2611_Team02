package com.example.bloopyblocks.ui.drawing

import com.example.bloopyblocks.data.BlockRepository
import com.example.bloopyblocks.data.local.BlockEntity
import java.io.Serializable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// painting, undo steps, anything drawn, the pop, bloop's moves, the block's name, and the save
class DrawRulesTest
{
    // a pretend block store that keeps what's saved and can throw or hang
    private class FakeBlockRepository : BlockRepository
    {
        // every block saved so far
        val saved = mutableListOf<BlockEntity>()

        // flip one so a save throws before it lands, or lands then hangs
        var throwBeforeSave = false
        var hangAfterSave = false

        // the save never reads this
        override val allBlocks: Flow<List<BlockEntity>> = flowOf(emptyList())

        // saves the block, a switch can throw first or hang after
        override suspend fun insertBlock(block: BlockEntity)
        {
            if (throwBeforeSave)
            {
                throw Exception()
            }
            saved.add(block)
            if (hangAfterSave)
            {
                awaitCancellation()
            }
        }

        // the save never updates a block
        override suspend fun updateBlock(block: BlockEntity)
        {
        }

        // the save never deletes one either
        override suspend fun deleteBlock(block: BlockEntity)
        {
        }

        // returns the saved block with this id, or null like the real one
        override suspend fun getBlockById(id: String): BlockEntity?
        {
            for (i in 0 until saved.size)
            {
                if (saved[i].id == id)
                {
                    return saved[i]
                }
            }
            return null
        }
    }

    // teal from the first pot, and a grid with square 0 painted teal
    private val teal = DrawPotColors[0]
    private val painted = paintSquare(DrawEmptyGrid, 0, teal)

    // the block the save tests use, and the fake it goes to
    private val block = BlockEntity("block-1", "Heart", painted)
    private val fake = FakeBlockRepository()

    // the first step holds the grid from before the stroke, a stroke that changed nothing adds no step
    @Test
    fun undoStepKeepsTheGridFromBefore()
    {
        assertEquals(listOf(DrawEmptyGrid), addUndoStep(emptyList(), DrawEmptyGrid, painted))
        assertEquals(listOf(DrawEmptyGrid), addUndoStep(listOf(DrawEmptyGrid), painted, painted))
    }

    // past 50 the oldest step drops, and the steps can be kept for a phone turn
    @Test
    fun undoStopsAt50()
    {
        var steps = addUndoStep(emptyList(), painted, DrawEmptyGrid)
        for (i in 0 until DRAW_UNDO_MAX)
        {
            steps = addUndoStep(steps, DrawEmptyGrid, painted)
        }
        assertEquals(50, steps.size)
        assertEquals(DrawEmptyGrid, steps[0])
        assertTrue(steps is Serializable)
    }

    // an empty grid has no drawing, a painted square does, erasing takes it back
    @Test
    fun erasedDrawingIsEmpty()
    {
        assertFalse(hasDrawing(DrawEmptyGrid))
        assertTrue(hasDrawing(painted))
        assertFalse(hasDrawing(paintSquare(painted, 0, DrawPotColors[DRAW_ERASE_POT])))
    }

    // every square that got paint pops, an erased one and one left alone don't
    @Test
    fun onlyPaintedSquaresPop()
    {
        assertEquals(listOf(0, 1), findPaintedSquares(DrawEmptyGrid, paintSquare(painted, 1, teal)))
        assertEquals(emptyList<Int>(), findPaintedSquares(painted, DrawEmptyGrid))
        assertEquals(emptyList<Int>(), findPaintedSquares(painted, painted))
    }

    // a pop starts flat, is a tenth bigger halfway, and ends flat
    @Test
    fun popPeaksHalfwayThenSettles()
    {
        assertEquals(0f, getPopGrow(0f), 0.001f)
        assertEquals(0.1f, getPopGrow(0.5f), 0.001f)
        assertEquals(0f, getPopGrow(1f), 0.001f)
    }

    // the hop and the jump are the numbers off the design, moments first, then wide, tall and dp up
    @Test
    fun hopAndJumpAreTheDesignsNumbers()
    {
        assertEquals(listOf(0f, 0.18f, 0.5f, 0.8f, 1f), DrawHop[0])
        assertEquals(listOf(1f, 1.12f, 0.94f, 1.08f, 1f), DrawHop[1])
        assertEquals(listOf(1f, 0.86f, 1.08f, 0.92f, 1f), DrawHop[2])
        assertEquals(listOf(0f, 0f, 16f, 0f, 0f), DrawHop[3])
        assertEquals(listOf(0f, 0.14f, 0.42f, 0.66f, 0.82f, 1f), DrawJump[0])
        assertEquals(listOf(1f, 1.18f, 0.9f, 1.14f, 0.97f, 1f), DrawJump[1])
        assertEquals(listOf(1f, 0.8f, 1.14f, 0.86f, 1.04f, 1f), DrawJump[2])
        assertEquals(listOf(0f, 0f, 34f, 0f, 6f, 0f), DrawJump[3])
    }

    // a move's value lands on each moment's number and is eased out in between
    @Test
    fun moveValueHitsItsMoments()
    {
        assertEquals(1f, getMoveValue(DrawHop[0], DrawHop[1], 0f), 0.001f)
        assertEquals(1.12f, getMoveValue(DrawHop[0], DrawHop[1], 0.18f), 0.001f)
        assertEquals(16f, getMoveValue(DrawHop[0], DrawHop[3], 0.5f), 0.001f)
        assertEquals(0f, getMoveValue(DrawHop[0], DrawHop[3], 1f), 0.001f)
        // halfway between two moments he's past the straight 8 dp, that's the ease out
        assertEquals(10.95f, getMoveValue(DrawHop[0], DrawHop[3], 0.34f), 0.1f)
    }

    // he crouches, cheers in the air, lands, then wears the picture he was handed
    @Test
    fun bloopWearsTheRightPicture()
    {
        assertEquals(DRAW_BLOOP_CROUCH, getMovePicture(DrawHop[0], 0.17f, DRAW_BLOOP_REST))
        assertEquals(DRAW_BLOOP_CHEER, getMovePicture(DrawHop[0], 0.18f, DRAW_BLOOP_REST))
        assertEquals(DRAW_BLOOP_CHEER, getMovePicture(DrawHop[0], 0.79f, DRAW_BLOOP_REST))
        assertEquals(DRAW_BLOOP_LAND, getMovePicture(DrawHop[0], 0.8f, DRAW_BLOOP_REST))
        assertEquals(DRAW_BLOOP_REST, getMovePicture(DrawHop[0], 1f, DRAW_BLOOP_REST))
        assertEquals(DRAW_BLOOP_CROUCH, getMovePicture(DrawJump[0], 0.13f, DRAW_BLOOP_CHEER))
        assertEquals(DRAW_BLOOP_CHEER, getMovePicture(DrawJump[0], 0.14f, DRAW_BLOOP_CHEER))
        assertEquals(DRAW_BLOOP_LAND, getMovePicture(DrawJump[0], 0.66f, DRAW_BLOOP_CHEER))
        assertEquals(DRAW_BLOOP_CHEER, getMovePicture(DrawJump[0], 1f, DRAW_BLOOP_CHEER))
    }

    // every third stroke is a cheer and the three take turns
    @Test
    fun cheersTakeTurns()
    {
        assertEquals(0, getCheerIndex(3, 3))
        assertEquals(0, getCheerIndex(5, 3))
        assertEquals(1, getCheerIndex(6, 3))
        assertEquals(2, getCheerIndex(9, 3))
        assertEquals(0, getCheerIndex(12, 3))
    }

    // the 12 pots' shades are the design's numbers, erase is last with none, and each pot's own color is one of its shades
    @Test
    fun shadesAreTheDesignsNumbers()
    {
        val design = listOf(
            0xFFA6E6DC.toInt(), 0xFF42C5B5.toInt(), 0xFF2A9D8F.toInt(),
            0xFFFFE9AD.toInt(), 0xFFFFD166.toInt(), 0xFFE0A526.toInt(),
            0xFFFFB7AA.toInt(), 0xFFFF7A66.toInt(), 0xFFD64A38.toInt(),
            0xFFB3C4FF.toInt(), 0xFF6C8CFF.toInt(), 0xFF3F5BD6.toInt(),
            0xFFE6BB98.toInt(), 0xFFC98A5B.toInt(), 0xFF8F5A33.toInt(),
            0xFFB8E8AC.toInt(), 0xFF7CCB6B.toInt(), 0xFF4E9E3F.toInt(),
            0xFF8C8C93.toInt(), 0xFF55555B.toInt(), 0xFF222226.toInt(),
            0xFFFFFFFF.toInt(), 0xFFCDD3DE.toInt(), 0xFFA9B1BF.toInt(),
            0xFFDCC8FF.toInt(), 0xFFB48CFF.toInt(), 0xFF7E55D6.toInt(),
            0xFFFFCF9E.toInt(), 0xFFFF9F45.toInt(), 0xFFD9741A.toInt(),
            0xFFFFC6E0.toInt(), 0xFFFF8FC0.toInt(), 0xFFD65A96.toInt(),
            0, 0, 0
        )
        assertEquals(design, DrawShadeColors)
        assertEquals(0xFFB3C4FF.toInt(), getShadeColor(3, 0))
        assertEquals(listOf(1, 1, 1, 1, 1, 1, 2, 0, 1, 1, 1, 0), DrawOwnShades)
        assertEquals(12, DrawPotColors.size)
        assertEquals(11, DRAW_ERASE_POT)
        for (pot in 0 until 12)
        {
            assertEquals(DrawPotColors[pot], getShadeColor(pot, DrawOwnShades[pot]))
        }
    }

    // painting changes one square, and a square off the grid changes nothing
    @Test
    fun paintChangesOneSquare()
    {
        assertEquals(0, painted[1])
        assertEquals(teal, paintSquare(DrawEmptyGrid, 63, teal)[63])
        assertEquals(DrawEmptyGrid, paintSquare(DrawEmptyGrid, -1, teal))
        assertEquals(DrawEmptyGrid, paintSquare(DrawEmptyGrid, GRID_SQUARE_COUNT, teal))
    }

    // ends get trimmed, only spaces is no name, a long name stops at 16
    @Test
    fun nameIsTrimmedAndCut()
    {
        assertEquals("Heart", cleanBlockName("  Heart "))
        assertEquals("", cleanBlockName("   "))
        assertEquals("abcdefghijklmnop", limitBlockName("abcdefghijklmnopqrst"))
    }

    // a good save is true and the block lands as it was handed in
    @Test
    fun goodSaveIsTrue()
    {
        runTest {
            assertTrue(saveBlock(listOf(fake), block))
            assertEquals(listOf(block), fake.saved)
        }
    }

    // the block lands, the cloud hangs, after 5 seconds it still counts as saved
    @Test
    fun hangAfterSavingIsTrue()
    {
        runTest {
            fake.hangAfterSave = true
            assertTrue(saveBlock(listOf(fake), block))
        }
    }

    // a throw before the block lands is false, so is no repository
    @Test
    fun failedSaveIsFalse()
    {
        runTest {
            fake.throwBeforeSave = true
            assertFalse(saveBlock(listOf(fake), block))
            assertFalse(saveBlock(emptyList(), block))
        }
    }
}
