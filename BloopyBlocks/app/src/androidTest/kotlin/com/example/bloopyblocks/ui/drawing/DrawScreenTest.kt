package com.example.bloopyblocks.ui.drawing

import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.DpRect
import androidx.test.espresso.Espresso
import com.example.bloopyblocks.R
import com.example.bloopyblocks.data.BlockRepository
import com.example.bloopyblocks.data.local.BlockEntity
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

// taps and swipes on the whole draw screen, run on the medium phone emulator, a very short one hides Fill under the fold
class DrawScreenTest
{
    // a pretend block store that keeps what the screen saves
    private class FakeBlockRepository : BlockRepository
    {
        // what the screen saved, and the block list it never reads
        val saved = mutableListOf<BlockEntity>()
        override val allBlocks = flowOf(emptyList<BlockEntity>())

        // keeps the block
        override suspend fun insertBlock(block: BlockEntity)
        {
            saved.add(block)
        }

        // the screen never updates a block
        override suspend fun updateBlock(block: BlockEntity)
        {
        }

        // the screen never deletes a block
        override suspend fun deleteBlock(block: BlockEntity)
        {
        }

        // always hands back null, the screen only asks after a save that threw
        override suspend fun getBlockById(id: String): BlockEntity?
        {
            return null
        }
    }

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    // three pot colors as the plain numbers from the design
    private val teal = Color(0xFF42C5B5)
    private val yellow = Color(0xFFFFD166)
    private val coral = Color(0xFFFF7A66)

    // more colors as plain numbers, blue and light blue, dark green, linen, white and the ring
    private val blue = Color(0xFF6C8CFF)
    private val lightBlue = Color(0xFFB3C4FF)
    private val darkGreen = Color(0xFF4E9E3F)
    private val linen = Color(0xFFE7E0D4)
    private val white = Color(0xFFFFFFFF)
    private val ring = Color(0xFF24324A)

    // what the screen remembers, where it saves, and how many times it asked to go home
    private val state = DrawScreenState()
    private val store = FakeBlockRepository()
    private var homeTrips = 0

    // counts a trip home, the screen calls this
    private fun goHome()
    {
        homeTrips++
    }

    // returns a pot's talkback name from the string file, pots go in tray order
    private fun getPotName(index: Int): String
    {
        val names = composeTestRule.activity.resources.getStringArray(R.array.draw_pot_names)
        return names[index]
    }

    // taps the middle of one square
    private fun tapSquare(index: Int)
    {
        composeTestRule.onNodeWithContentDescription(GRID_LABEL).performTouchInput {
            down(getSquareCenter(index, width))
            up()
        }
    }

    // returns the color a square shows, read off a picture of the grid
    private fun readSquareColor(index: Int): Color
    {
        val picture = composeTestRule.onNodeWithContentDescription(GRID_LABEL).captureToImage()
        val center = getSquareCenter(index, picture.width)
        return picture.toPixelMap()[center.x.toInt(), center.y.toInt()]
    }

    // returns the color in the gap between a square and the one to its right
    private fun readGapColor(index: Int): Color
    {
        val picture = composeTestRule.onNodeWithContentDescription(GRID_LABEL).captureToImage()
        val center = getSquareCenter(index, picture.width)
        val next = getSquareCenter(index + 1, picture.width)
        return picture.toPixelMap()[((center.x + next.x) / 2).toInt(), center.y.toInt()]
    }

    // returns the color in the middle of a pot or shade, read off a picture of it
    private fun readPieceColor(name: String): Color
    {
        val picture = composeTestRule.onNodeWithContentDescription(name).captureToImage()
        return picture.toPixelMap()[picture.width / 2, picture.height / 2]
    }

    // returns the color 4.5 dp left of a piece, halfway down, right where its ring would be
    private fun readRingColor(piece: DpRect): Color
    {
        val picture = composeTestRule.onRoot().captureToImage()
        val density = composeTestRule.density.density
        val x = (piece.left.value - 4.5f) * density
        val y = (piece.top.value + piece.bottom.value) / 2 * density
        return picture.toPixelMap()[x.toInt(), y.toInt()]
    }

    // puts the draw screen up
    @Before
    fun setup()
    {
        composeTestRule.setContent {
            DrawScreen(listOf(store), state, ::goHome)
        }
    }

    // a pot tap picks the color, a tap on the grid paints with it, and erase paints empty
    @Test
    fun potsPaintAndErase()
    {
        composeTestRule.onNodeWithContentDescription(getPotName(0)).assertIsSelected()
        composeTestRule.onNodeWithText(DRAW_SAY_OPEN).assertExists()
        composeTestRule.onNodeWithText(DRAW_WORD_UNDO).assertIsNotEnabled()
        composeTestRule.onNodeWithContentDescription(getPotName(2)).performClick()
        composeTestRule.onNodeWithContentDescription(getPotName(2)).assertIsSelected()
        composeTestRule.onNodeWithContentDescription(getPotName(0)).assertIsNotSelected()
        tapSquare(0)
        assertEquals(coral, readSquareColor(0))
        composeTestRule.onNodeWithText(DRAW_SAY_GOING).assertExists()
        composeTestRule.onNodeWithContentDescription(DRAW_WORD_ERASE).performClick()
        tapSquare(0)
        assertEquals(GridEmptySquare, readSquareColor(0))
    }

    // a shade paints and the pot wears it, a new pot starts back in its own color, and fill takes the shade too
    @Test
    fun shadesPaintAndThePotWearsThem()
    {
        composeTestRule.onNodeWithContentDescription("Plain teal").assertIsSelected()
        composeTestRule.onNodeWithContentDescription(getPotName(3)).performClick()
        composeTestRule.onNodeWithContentDescription("Plain blue").assertIsSelected()
        tapSquare(0)
        assertEquals(blue, readSquareColor(0))
        composeTestRule.onNodeWithContentDescription("Light blue").performClick()
        composeTestRule.onNodeWithContentDescription("Light blue").assertIsSelected()
        composeTestRule.onNodeWithContentDescription("Plain blue").assertIsNotSelected()
        composeTestRule.onNodeWithContentDescription(getPotName(3)).assertIsSelected()
        assertEquals(lightBlue, readPieceColor(getPotName(3)))
        // painting over plain blue with light blue has to take, it's a new color now
        tapSquare(0)
        assertEquals(lightBlue, readSquareColor(0))
        composeTestRule.onNodeWithContentDescription(getPotName(5)).performClick()
        composeTestRule.onNodeWithContentDescription("Plain green").assertIsSelected()
        assertEquals(blue, readPieceColor(getPotName(3)))
        composeTestRule.onNodeWithContentDescription("Dark green").performClick()
        composeTestRule.onNodeWithText(DRAW_WORD_FILL).performClick()
        tapSquare(1)
        assertEquals(darkGreen, readSquareColor(63))
    }

    // erase has no shades to pick and no square wears a ring, and a pot brings them back
    @Test
    fun eraseHasNoShadesToPick()
    {
        // everything that picks like a radio button, the 12 pots and 3 shades
        val picks = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
        composeTestRule.onAllNodes(picks).assertCountEquals(15)
        val lightTealBox = composeTestRule.onNodeWithContentDescription("Light teal").getUnclippedBoundsInRoot()
        val plainTealBox = composeTestRule.onNodeWithContentDescription("Plain teal").getUnclippedBoundsInRoot()
        assertEquals(ring, readRingColor(plainTealBox))
        composeTestRule.onNodeWithContentDescription(DRAW_WORD_ERASE).performClick()
        composeTestRule.onAllNodes(picks).assertCountEquals(12)
        assertEquals(white, readRingColor(lightTealBox))
        assertEquals(white, readRingColor(plainTealBox))
        composeTestRule.onNodeWithContentDescription(getPotName(0)).performClick()
        composeTestRule.onNodeWithContentDescription("Plain teal").assertIsSelected()
    }

    // white's pot and own shade wear a linen rim, read 3 px in from the left, and it paints plain white
    @Test
    fun whiteHasARim()
    {
        val pot = composeTestRule.onNodeWithContentDescription(getPotName(7)).captureToImage()
        assertEquals(linen, pot.toPixelMap()[3, pot.height / 2])
        composeTestRule.onNodeWithContentDescription(getPotName(7)).performClick()
        val shade = composeTestRule.onNodeWithContentDescription("Plain white").captureToImage()
        assertEquals(linen, shade.toPixelMap()[3, shade.height / 2])
        assertEquals(white, shade.toPixelMap()[shade.width / 2, shade.height / 2])
        tapSquare(0)
        assertEquals(white, readSquareColor(0))
    }

    // a painted square pops when the finger lifts, big enough to cover the gap beside it, then it settles back
    @Test
    fun paintedSquarePopsOnLift()
    {
        composeTestRule.mainClock.autoAdvance = false
        tapSquare(0)
        composeTestRule.mainClock.advanceTimeBy(120)
        assertEquals(teal, readGapColor(0))
        // the pop started one frame in, so 112 of its 240 ms have run
        assertEquals(112f / 240f, state.pop.value, 0.01f)
        composeTestRule.mainClock.advanceTimeBy(400)
        assertEquals(GridCardWhite, readGapColor(0))
        // the next stroke pops too, and only its own square
        tapSquare(18)
        composeTestRule.mainClock.advanceTimeBy(120)
        assertEquals(teal, readGapColor(18))
        assertEquals(GridCardWhite, readGapColor(0))
    }

    // bloop leans in while a finger paints, and on the third stroke he hops and his bubble says a cheer for 1700 ms
    @Test
    fun bloopLeansInThenCheersOnTheThirdStroke()
    {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.onNodeWithContentDescription(GRID_LABEL).performTouchInput {
            down(getSquareCenter(0, width))
        }
        composeTestRule.mainClock.advanceTimeBy(400)
        assertTrue(state.isStroking.value)
        assertEquals(1f, state.lean.value, 0.001f)
        composeTestRule.onNodeWithContentDescription(GRID_LABEL).performTouchInput {
            up()
        }
        tapSquare(1)
        composeTestRule.mainClock.advanceTimeBy(400)
        assertFalse(state.isStroking.value)
        composeTestRule.onNodeWithText(DRAW_SAY_GOING).assertExists()
        tapSquare(2)
        // the hop started one frame in, so 304 of its 620 ms have run
        composeTestRule.mainClock.advanceTimeBy(312)
        assertEquals(304f / 620f, state.hop.value, 0.01f)
        composeTestRule.onNodeWithText(DrawCheers[0]).assertExists()
        // the hop is over and his words are still up at 1662 ms, then the standing line comes back
        composeTestRule.mainClock.advanceTimeBy(1350)
        assertEquals(1f, state.hop.value, 0.001f)
        composeTestRule.onNodeWithText(DrawCheers[0]).assertExists()
        composeTestRule.mainClock.advanceTimeBy(80)
        composeTestRule.onNodeWithText(DRAW_SAY_GOING).assertExists()
    }

    // undo takes back one whole stroke, then it has nothing left
    @Test
    fun undoTakesBackOneStroke()
    {
        composeTestRule.onNodeWithContentDescription(GRID_LABEL).performTouchInput {
            down(getSquareCenter(0, width))
            moveTo(getSquareCenter(7, width))
            up()
        }
        composeTestRule.onNodeWithText(DRAW_WORD_UNDO).performClick()
        assertEquals(GridEmptySquare, readSquareColor(0))
        assertEquals(GridEmptySquare, readSquareColor(7))
        composeTestRule.onNodeWithText(DRAW_WORD_UNDO).assertIsNotEnabled()
        composeTestRule.onNodeWithText(DRAW_SAY_OPEN).assertExists()
    }

    // a fill takes the whole patch with the picked pot, then Fill turns itself off
    @Test
    fun fillTakesThePatchThenTurnsOff()
    {
        tapSquare(0)
        tapSquare(1)
        composeTestRule.onNodeWithText(DRAW_WORD_FILL).performClick()
        // a pot tap leaves Fill on
        composeTestRule.onNodeWithContentDescription(getPotName(1)).performClick()
        composeTestRule.onNodeWithText(DRAW_WORD_FILL).assertIsSelected()
        composeTestRule.onNodeWithText(DRAW_SAY_FILL).assertExists()
        tapSquare(0)
        assertEquals(yellow, readSquareColor(0))
        assertEquals(yellow, readSquareColor(1))
        composeTestRule.onNodeWithText(DRAW_WORD_FILL).assertIsNotSelected()
        composeTestRule.onNodeWithText(DRAW_SAY_FILLED).assertExists()
        tapSquare(20)
        composeTestRule.onNodeWithText(DRAW_SAY_GOING).assertExists()
        // undo the stroke and the fill and teal is back, one more takes back the tap on square 1
        composeTestRule.onNodeWithText(DRAW_WORD_UNDO).performClick()
        composeTestRule.onNodeWithText(DRAW_WORD_UNDO).performClick()
        assertEquals(teal, readSquareColor(1))
        composeTestRule.onNodeWithText(DRAW_WORD_UNDO).performClick()
        assertEquals(teal, readSquareColor(0))
        assertEquals(GridEmptySquare, readSquareColor(1))
    }

    // on an empty grid the back button and the phone's back both go home
    @Test
    fun backGoesHomeOnAnEmptyGrid()
    {
        composeTestRule.onNodeWithContentDescription(DRAW_LABEL_BACK).performClick()
        assertEquals(1, homeTrips)
        Espresso.pressBack()
        assertEquals(2, homeTrips)
    }

    // with a drawing back asks first, the phone's back too, every other button keeps the drawing, and only Leave goes home
    @Test
    fun leavePopupKeepsTheDrawing()
    {
        tapSquare(0)
        Espresso.pressBack()
        composeTestRule.onNodeWithText(DRAW_SAY_UNSAVED).assertExists()
        Espresso.pressBack()
        composeTestRule.onNodeWithText(DRAW_SAY_UNSAVED).assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription(DRAW_LABEL_BACK).performClick()
        composeTestRule.onNodeWithText(DRAW_WORD_KEEP).performClick()
        composeTestRule.onNodeWithText(DRAW_SAY_UNSAVED).assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription(DRAW_LABEL_BACK).performClick()
        composeTestRule.onNodeWithText(DRAW_WORD_SAVE_MINE).performClick()
        composeTestRule.onNodeWithText(DRAW_SAY_NAME).assertExists()
        composeTestRule.onNodeWithText(DRAW_WORD_NOT_YET).performClick()
        composeTestRule.onNodeWithText(DRAW_SAY_NAME).assertDoesNotExist()
        assertEquals(teal, readSquareColor(0))
        composeTestRule.onNodeWithContentDescription(DRAW_LABEL_BACK).performClick()
        assertEquals(0, homeTrips)
        composeTestRule.onNodeWithText(DRAW_WORD_LEAVE).performClick()
        assertEquals(1, homeTrips)
    }

    // no name saves nothing and asks kindly, a name saves one block even on a double tap, then home
    @Test
    fun saveNeedsANameThenSavesOnce()
    {
        composeTestRule.onNodeWithText(DRAW_WORD_SAVE_BLOCK).assertIsNotEnabled()
        tapSquare(0)
        composeTestRule.onNodeWithText(DRAW_WORD_SAVE_BLOCK).performClick()
        composeTestRule.onNode(hasSetTextAction()).assertIsFocused()
        composeTestRule.onNodeWithText(DRAW_WORD_SAVE).performClick()
        composeTestRule.onNodeWithText(DRAW_SAY_NO_NAME).assertExists()
        assertEquals(0, store.saved.size)
        composeTestRule.onNode(hasSetTextAction()).performTextInput("Heart")
        composeTestRule.onNodeWithText(DRAW_SAY_NO_NAME).assertDoesNotExist()
        // two taps with no frame between them, so only the screen's own check stops the second save
        composeTestRule.onNodeWithText(DRAW_WORD_SAVE).performTouchInput {
            down(center)
            up()
            down(center)
            up()
        }
        composeTestRule.waitForIdle()
        assertEquals(1, store.saved.size)
        assertEquals("Heart", store.saved[0].name)
        assertEquals(teal, Color(store.saved[0].pixels[0]))
        assertEquals(1, homeTrips)
    }

    // after a good save bloop jumps on the popup with Saved! for 1100 ms, and only then the kid lands home
    @Test
    fun savedPopupStaysForTheJumpThenHome()
    {
        tapSquare(0)
        composeTestRule.onNodeWithText(DRAW_WORD_SAVE_BLOCK).performClick()
        composeTestRule.onNode(hasSetTextAction()).performTextInput("Heart")
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.onNodeWithText(DRAW_WORD_SAVE).performClick()
        // the jump is 464 of its 900 ms in
        composeTestRule.mainClock.advanceTimeBy(466)
        assertEquals(464f / 900f, state.jump.value, 0.01f)
        composeTestRule.mainClock.advanceTimeBy(594)
        composeTestRule.onNodeWithText(DRAW_SAY_SAVED).assertExists()
        composeTestRule.onNodeWithText(DRAW_WORD_SAVE).assertDoesNotExist()
        assertEquals(0, homeTrips)
        composeTestRule.mainClock.advanceTimeBy(100)
        assertEquals(1, homeTrips)
    }

    // behind a popup the buttons are off, and a tap there only pulses the popup
    @Test
    fun behindAPopupNothingWorks()
    {
        tapSquare(0)
        composeTestRule.onNodeWithContentDescription(DRAW_LABEL_BACK).performClick()
        composeTestRule.onNodeWithContentDescription(DRAW_LABEL_BACK).assertIsNotEnabled()
        composeTestRule.onNodeWithText(DRAW_WORD_UNDO).assertIsNotEnabled()
        composeTestRule.onNodeWithText(DRAW_WORD_FILL).assertIsNotEnabled()
        composeTestRule.onNodeWithText(DRAW_WORD_SAVE_BLOCK).assertIsNotEnabled()
        composeTestRule.onNodeWithContentDescription(getPotName(2)).assertIsNotEnabled()
        composeTestRule.onNodeWithContentDescription("Light teal").assertIsNotEnabled()
        composeTestRule.onNodeWithText(DRAW_WORD_UNDO).performClick()
        assertEquals(1, state.pulses.intValue)
    }
}
