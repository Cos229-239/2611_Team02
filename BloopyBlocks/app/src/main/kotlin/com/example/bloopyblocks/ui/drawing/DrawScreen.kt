package com.example.bloopyblocks.ui.drawing

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.bloopyblocks.BloopyBlocksApplication
import com.example.bloopyblocks.R
import com.example.bloopyblocks.data.BlockRepository
import com.example.bloopyblocks.data.local.BlockEntity
import com.example.bloopyblocks.ui.theme.BloopBodyFont
import com.example.bloopyblocks.ui.theme.BloopCoral
import com.example.bloopyblocks.ui.theme.BloopCream
import com.example.bloopyblocks.ui.theme.BloopCreamDeep
import com.example.bloopyblocks.ui.theme.BloopDark
import com.example.bloopyblocks.ui.theme.BloopIconGray
import com.example.bloopyblocks.ui.theme.BloopTeal
import com.example.bloopyblocks.ui.theme.BloopTitleFont
import java.util.UUID
import kotlinx.coroutines.launch

// bloop's lines, then the words on the buttons
const val DRAW_SAY_OPEN = "Let's draw!"
const val DRAW_SAY_GOING = "Keep going!"
const val DRAW_SAY_FILL = "Tap a spot!"
const val DRAW_SAY_FILLED = "Ooh, nice!"
const val DRAW_WORD_UNDO = "Undo"
const val DRAW_WORD_FILL = "Fill"
const val DRAW_WORD_ERASE = "Erase"

// what bloop says on a cheer, in turn, and on the popup after a good save
val DrawCheers = listOf("I love it!", "So cool!", DRAW_SAY_FILLED)
const val DRAW_SAY_SAVED = "Saved!"

// the words on the two popups and on the button that opens the save one
const val DRAW_WORD_SAVE_BLOCK = "Save Block"
const val DRAW_SAY_NAME = "Name your block"
const val DRAW_SAY_NO_NAME = "Bloops, what should we call it?"
const val DRAW_SAY_FAILED = "Bloops, that didn't save. Try again!"
const val DRAW_WORD_NOT_YET = "Not yet"
const val DRAW_WORD_SAVE = "Save"
const val DRAW_SAY_UNSAVED = "Wait, it's not saved!"
const val DRAW_SAY_LOSE = "If you leave, this block goes away"
const val DRAW_WORD_SAVE_MINE = "Save my block"
const val DRAW_WORD_KEEP = "Keep drawing"
const val DRAW_WORD_LEAVE = "Leave"

const val DRAW_LABEL_BACK = "Back"

@Composable
private fun translatedDrawText(text: String): String = when (text) {
    DRAW_SAY_OPEN -> stringResource(R.string.draw_say_open)
    DRAW_SAY_GOING -> stringResource(R.string.draw_say_going)
    DRAW_SAY_FILL -> stringResource(R.string.draw_say_fill)
    DRAW_SAY_FILLED -> stringResource(R.string.draw_say_filled)
    "I love it!" -> stringResource(R.string.draw_say_love)
    "So cool!" -> stringResource(R.string.draw_say_cool)
    DRAW_SAY_SAVED -> stringResource(R.string.draw_saved)
    DRAW_WORD_UNDO -> stringResource(R.string.world_undo)
    DRAW_WORD_FILL -> stringResource(R.string.draw_fill)
    DRAW_WORD_ERASE -> stringResource(R.string.draw_erase)
    DRAW_WORD_SAVE_BLOCK -> stringResource(R.string.draw_save_block)
    DRAW_SAY_NAME -> stringResource(R.string.draw_name_block)
    DRAW_SAY_NO_NAME -> stringResource(R.string.draw_no_name)
    DRAW_SAY_FAILED -> stringResource(R.string.draw_failed)
    DRAW_WORD_NOT_YET -> stringResource(R.string.draw_not_yet)
    DRAW_WORD_SAVE -> stringResource(R.string.common_save)
    DRAW_SAY_UNSAVED -> stringResource(R.string.draw_unsaved)
    DRAW_SAY_LOSE -> stringResource(R.string.draw_leave_warning)
    DRAW_WORD_SAVE_MINE -> stringResource(R.string.draw_save_mine)
    DRAW_WORD_KEEP -> stringResource(R.string.draw_keep)
    DRAW_WORD_LEAVE -> stringResource(R.string.draw_leave)
    DRAW_LABEL_BACK -> stringResource(R.string.settings_back)
    else -> text
}

// the back arrow, pots in a tray row, a pressed piece's shrink, and the fill spread and a color swap in ms
private const val DRAW_BACK_ARROW = "←"
private const val DRAW_POTS_PER_ROW = 4
private const val DRAW_PRESS_SCALE = 0.97f
private const val DRAW_FILL_SPREAD_MS = 250
private const val DRAW_SWAP_MS = 150

// white's spot in the tray, a row is 4 pots and a shade, the gap before the shades is 2.5 of the others
private const val DRAW_WHITE_POT = 7
private const val DRAW_PIECES_ACROSS = 5
private const val DRAW_SHADE_GAP_SCALE = 2.5f
private const val DRAW_GAPS_ACROSS = DRAW_POTS_PER_ROW - 1 + DRAW_SHADE_GAP_SCALE

// which popup is up, how a button looks, and the numbers behind the popups' moves
private const val DRAW_POPUP_NONE = 0
private const val DRAW_POPUP_LEAVE = 1
private const val DRAW_POPUP_SAVE = 2
private const val DRAW_LOOK_WHITE = 0
private const val DRAW_LOOK_TEAL = 1
private const val DRAW_LOOK_OUTLINE = 2
private const val DRAW_LOOK_QUIET = 3
private const val DRAW_POPUP_IN_MS = 200
private const val DRAW_POPUP_OUT_MS = 160
private const val DRAW_SHAKE_STEP_MS = 60
private const val DRAW_PULSE_HALF_MS = 100
private const val DRAW_PULSE_SCALE = 1.03f
private val DrawShakeSwings = listOf(8f, -6f, 4f, -2f, 0f)

// bloop's lean while a finger paints, in degrees, dp up and ms, then his pictures in the order of the DRAW_BLOOP numbers
private const val DRAW_LEAN_TILT = -8f
private const val DRAW_LEAN_LIFT = 2f
private const val DRAW_LEAN_MS = 200
private val DrawBloopPictures = listOf(
    R.drawable.bloop_clapping, R.drawable.bloop_watching, R.drawable.bloop_crouching, R.drawable.bloop_cheering, R.drawable.bloop_landing
)

// he squashes and tilts from the middle of his feet
private val DrawBloopFeet = TransformOrigin(0.5f, 1f)

// spacing from the design, the margin is also the gap above the tray and the gap is also the tray's padding
private val DrawMargin = 20.dp
private val DrawGap = 12.dp
private val DrawGridMargin = 16.dp
private val DrawPotRowGap = 8.dp
private val DrawTabRoom = 112.dp

// piece sizes, corners, the edge under a raised piece, the bubble's padding and the ring, all from the design
private val DrawTopRowHeight = 68.dp
private val DrawBackSize = 48.dp
private val DrawBloopSize = 60.dp
private val DrawUndoWidth = 84.dp
private val DrawFillWidth = 88.dp
private val DrawFillHeight = 60.dp
private val DrawPotSize = 56.dp
private val DrawPotSmallSize = 48.dp
private val DrawPotRowHeight = 64.dp
private val DrawPieceRadius = 12.dp
private val DrawPieceEdge = 3.dp
private val DrawBubbleRadius = 14.dp
private val DrawBubblePadX = 14.dp
private val DrawBubblePadY = 10.dp
private val DrawRingWidth = 3.dp

// popup sizes from the design, the shell's corner and padding are both 24, then the picture, line, button, and bloop sitting or jumping
private val DrawPopupWidth = 351.dp
private val DrawPopupSide = 30.dp
private val DrawPopupPad = 24.dp
private val DrawPopupGap = 16.dp
private val DrawPictureSize = 112.dp
private val DrawPictureRadius = 6.dp
private val DrawLineHeight = 22.dp
private val DrawPopButtonHeight = 52.dp
private val DrawSitSize = 88.dp
private val DrawSitDrop = 16.dp
private val DrawJumpSize = 96.dp

// the darker teal under a main button, the team's colors don't have it yet
private val DrawTealEdge = Color(0xFF2A9D8F)

// the body words are nunito bold 16 in dark, the back arrow is bigger and lifted to sit centered
private val DrawTextStyle = TextStyle(color = BloopDark, fontSize = 16.sp, fontFamily = BloopBodyFont, letterSpacing = 0.sp, lineHeight = 20.sp)
private val DrawArrowStyle = DrawTextStyle.copy(fontSize = 22.sp, baselineShift = BaselineShift(0.27f))

// titles and the teal and outline buttons are fredoka, and a popup's line sits centered
private val DrawTitleStyle = DrawTextStyle.copy(fontSize = 22.sp, fontFamily = BloopTitleFont, lineHeight = 26.sp, textAlign = TextAlign.Center)
private val DrawSaveStyle = DrawTextStyle.copy(fontSize = 20.sp, fontFamily = BloopTitleFont)
private val DrawPopStyle = DrawTextStyle.copy(fontFamily = BloopTitleFont)
private val DrawLineStyle = DrawTextStyle.copy(lineHeight = 22.sp, textAlign = TextAlign.Center)

// everything the draw screen remembers besides the drawing
class DrawScreenState
{
    // fill on, just filled, and a fill still spreading
    val isFillOn = mutableStateOf(false)
    val hasJustFilled = mutableStateOf(false)
    val isSpreading = mutableStateOf(false)

    // how far a fill has spread 0 to 1, the grid before this stroke or fill, the fill's squares, and if a stroke is open
    val spread = Animatable(0f)
    var before = DrawEmptyGrid
    var patch = emptyList<Int>()
    val isStroking = mutableStateOf(false)

    // how far a pop has run 0 to 1, and the squares that pop
    val pop = Animatable(0f)
    var popped = emptyList<Int>()

    // bloop's lean, hop and cheer clocks run 0 to 1, and the strokes that put paint down
    val lean = Animatable(0f)
    val hop = Animatable(1f)
    val cheer = Animatable(1f)
    val strokes = mutableIntStateOf(0)

    // a good save swaps the save popup to bloop and Saved!, its show, his jump and its stay run 0 to 1
    val isSaved = mutableStateOf(false)
    val savedShow = Animatable(0f)
    val jump = Animatable(0f)
    val saved = Animatable(0f)

    // which popup is up, taps behind it, the typed name, the line under the name field, and a save still running
    val popup = mutableIntStateOf(DRAW_POPUP_NONE)
    val pulses = mutableIntStateOf(0)
    val name = mutableStateOf("")
    val line = mutableStateOf("")
    val isSaving = mutableStateOf(false)

    // how far each popup and the line have come in 0 to 1, the popup's pulse, and the field's shake in dp
    val leaveShow = Animatable(0f)
    val saveShow = Animatable(0f)
    val lineShow = Animatable(0f)
    val pulse = Animatable(1f)
    val shake = Animatable(0f)

    // where back, Save Block and Save my block sit, where the save popup grows from, and if Remove animations was on
    var backCenter = Offset.Zero
    var saveCenter = Offset.Zero
    var saveMineCenter = Offset.Zero
    var saveOrigin = Offset.Zero
    var isMotionOff = false
}

// a clock that keeps a fade at full speed when the phone's Remove animations setting is on
private class DrawFullSpeed : MotionDurationScale
{
    override val scaleFactor = 1f
}

// what the navigation entry shows, the draw screen with a fresh state and the app's block store
@Composable
fun DrawRoute(onGoHome: () -> Unit)
{
    val context = LocalContext.current.applicationContext
    // a list so nothing is ever null, empty until the store is made and still empty if that fails
    val repositories = remember { mutableStateOf(emptyList<BlockRepository>()) }
    LaunchedEffect(Unit)
    {
        try
        {
            repositories.value = listOf((context as BloopyBlocksApplication).appContainer.getBlockRepository())
        }
        catch (e: Exception)
        {
            // no sign in or no database, Draw still opens and paints and Save shows its fail line
        }
    }
    DrawScreen(repositories.value, remember { DrawScreenState() }, onGoHome)
}

// the screen itself, tests hand it their own block store and state
@Composable
fun DrawScreen(repositories: List<BlockRepository>, state: DrawScreenState, onGoHome: () -> Unit)
{
    // the drawing, the picked pot, its shade and the undo steps live through a turn of the phone, each step is a whole grid
    val pixels = rememberSaveable { mutableStateOf(DrawEmptyGrid) }
    val pot = rememberSaveable { mutableIntStateOf(0) }
    val shade = rememberSaveable { mutableIntStateOf(DrawOwnShades[0]) }
    val steps = rememberSaveable { mutableStateOf(emptyList<List<Int>>()) }
    // the block's id is made once, so a second try at saving uses the same one
    val blockId = rememberSaveable { UUID.randomUUID().toString() }
    // a turn of the phone cuts Saved! short, so the save is remembered and the kid still lands home
    val isDone = rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit)
    {
        if (isDone.value)
        {
            onGoHome()
        }
    }
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // fills the patch around index, the squares land at once and the spread is only what the kid watches, and a pop stops
    fun fill(index: Int, color: Int)
    {
        state.isFillOn.value = false
        state.popped = emptyList()
        state.patch = findFillSquares(pixels.value, index, color)
        // already that color, no step and no buzz
        if (state.patch.isEmpty())
        {
            return
        }
        state.before = pixels.value
        pixels.value = paintPatch(pixels.value, state.patch, state.patch.size, color)
        steps.value = addUndoStep(steps.value, state.before, pixels.value)
        state.hasJustFilled.value = true
        state.isSpreading.value = true
        haptic.performHapticFeedback(HapticFeedbackType.KeyboardTap)
        scope.launch {
            state.spread.animateTo(1f, tween(DRAW_FILL_SPREAD_MS, 0, LinearOutSlowInEasing))
            state.isSpreading.value = false
            state.spread.snapTo(0f)
        }
    }

    // the grid reports one square, painted in an open stroke, or filled from when Fill is on
    fun paint(index: Int)
    {
        val color = getShadeColor(pot.intValue, shade.intValue)
        if (state.isStroking.value)
        {
            pixels.value = paintSquare(pixels.value, index, color)
        }
        else if (state.isFillOn.value)
        {
            fill(index, color)
        }
    }

    // reads the phone's Remove animations setting, a popup and a stroke both ask as they start
    fun readMotion()
    {
        state.isMotionOff = Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }

    // runs a clock from 0 to 1 over time ms at full speed, so it keeps its time with Remove animations on
    fun runClock(clock: Animatable<Float, AnimationVector1D>, time: Int)
    {
        scope.launch(DrawFullSpeed())
        {
            clock.snapTo(0f)
            clock.animateTo(1f, tween(time, 0, LinearEasing))
        }
    }

    // a finger went down to paint, keep the grid from before it, nothing pops while it's down, and bloop stops a hop to lean in
    fun startStroke()
    {
        state.isStroking.value = true
        state.before = pixels.value
        state.hasJustFilled.value = false
        state.popped = emptyList()
        readMotion()
        scope.launch {
            state.hop.snapTo(1f)
            state.lean.snapTo(0f)
            state.lean.animateTo(1f, tween(DRAW_LEAN_MS, 0, EaseOut))
        }
    }

    // the finger lifted, bloop sits back up, a stroke that changed something is one undo step and the squares it painted pop
    fun endStroke()
    {
        state.isStroking.value = false
        steps.value = addUndoStep(steps.value, state.before, pixels.value)
        // a stroke cut short by Fill or a popup doesn't pop, that finger can still be down
        if (state.isFillOn.value || state.popup.intValue != DRAW_POPUP_NONE)
        {
            return
        }
        state.popped = findPaintedSquares(state.before, pixels.value)
        // a stroke that put no paint down pops nothing and doesn't count toward a cheer
        if (state.popped.isEmpty())
        {
            return
        }
        scope.launch {
            state.pop.snapTo(0f)
            state.pop.animateTo(1f, tween(DRAW_POP_MS, 0, LinearEasing))
        }
        // on every third stroke bloop hops and his bubble borrows a cheer
        state.strokes.intValue++
        if (state.strokes.intValue % DRAW_CHEER_EVERY == 0)
        {
            runClock(state.hop, DRAW_HOP_MS)
            runClock(state.cheer, DRAW_CHEER_MS)
        }
    }

    // takes back the last stroke or fill, a stroke still going counts from here and a pop stops
    fun undo()
    {
        pixels.value = steps.value.last()
        steps.value = steps.value.dropLast(1)
        state.before = pixels.value
        state.hasJustFilled.value = false
        state.popped = emptyList()
    }

    // turns Fill on or off
    fun toggleFill()
    {
        state.isFillOn.value = !state.isFillOn.value
    }

    // brings a show amount in or out at full speed, so it still fades with Remove animations on
    fun show(amount: Animatable<Float, AnimationVector1D>, isIn: Boolean)
    {
        var target = 0f
        var time = DRAW_POPUP_OUT_MS
        if (isIn)
        {
            target = 1f
            time = DRAW_POPUP_IN_MS
        }
        scope.launch(DrawFullSpeed())
        {
            amount.animateTo(target, tween(time, 0, LinearOutSlowInEasing))
        }
    }

    // puts one popup up or none, its show amount comes in and the other one's and the name line's go out
    fun setPopup(which: Int)
    {
        // the save popup grows out of Save my block when the leave popup opened it, any other time it's Save Block
        state.saveOrigin = state.saveCenter
        if (state.popup.intValue == DRAW_POPUP_LEAVE)
        {
            state.saveOrigin = state.saveMineCenter
        }
        readMotion()
        state.popup.intValue = which
        show(state.leaveShow, which == DRAW_POPUP_LEAVE)
        show(state.saveShow, which == DRAW_POPUP_SAVE)
        show(state.lineShow, false)
    }

    // the Save Block and Save my block buttons, the save popup opens with an empty name
    fun askName()
    {
        state.name.value = ""
        setPopup(DRAW_POPUP_SAVE)
    }

    // the Keep drawing and Not yet buttons, the popup leaves
    fun closePopup()
    {
        setPopup(DRAW_POPUP_NONE)
    }

    // the Leave button, only while its popup is the one up, a tap as it shrinks away loses nothing
    fun leave()
    {
        if (state.popup.intValue == DRAW_POPUP_LEAVE)
        {
            onGoHome()
        }
    }

    // back from the button or the phone, closes a popup, asks first when there's a drawing, or goes home
    fun goBack()
    {
        if (state.isSaving.value)
        {
            return
        }
        if (state.popup.intValue != DRAW_POPUP_NONE)
        {
            closePopup()
        }
        else if (hasDrawing(pixels.value))
        {
            setPopup(DRAW_POPUP_LEAVE)
        }
        else
        {
            onGoHome()
        }
    }

    // a tap behind a popup gives it one small pulse, with Remove animations on it stays still
    fun nudge()
    {
        state.pulses.intValue++
        scope.launch {
            state.pulse.animateTo(DRAW_PULSE_SCALE, tween(DRAW_PULSE_HALF_MS))
            state.pulse.animateTo(1f, tween(DRAW_PULSE_HALF_MS))
        }
    }

    // typing a name, it stops at 16 letters and the line under the field leaves
    fun type(typed: String)
    {
        state.name.value = limitBlockName(typed)
        show(state.lineShow, false)
    }

    // a Save with no name, the line asks kindly and the field turns coral and shakes, nothing buzzes
    fun remind()
    {
        state.line.value = DRAW_SAY_NO_NAME
        show(state.lineShow, true)
        if (state.isMotionOff)
        {
            return
        }
        scope.launch {
            state.shake.snapTo(0f)
            for (i in 0 until DrawShakeSwings.size)
            {
                state.shake.animateTo(DrawShakeSwings[i], tween(DRAW_SHAKE_STEP_MS, 0, LinearOutSlowInEasing))
            }
        }
    }

    // the popup's Save, a name saves the block once, bloop jumps with Saved! and the kid lands home, a save that fails says so
    fun save()
    {
        if (state.isSaving.value || state.popup.intValue != DRAW_POPUP_SAVE)
        {
            return
        }
        val name = cleanBlockName(state.name.value)
        if (name.isEmpty())
        {
            remind()
            return
        }
        state.isSaving.value = true
        show(state.lineShow, false)
        scope.launch(DrawFullSpeed())
        {
            if (saveBlock(repositories, BlockEntity(blockId, name, pixels.value)))
            {
                // the popup stays for the jump at full speed, so it waits the same with Remove animations on
                isDone.value = true
                state.isSaved.value = true
                show(state.savedShow, true)
                runClock(state.jump, DRAW_JUMP_MS)
                state.saved.animateTo(1f, tween(DRAW_SAVED_MS, 0, LinearEasing))
                onGoHome()
            }
            else
            {
                state.isSaving.value = false
                state.line.value = DRAW_SAY_FAILED
                show(state.lineShow, true)
            }
        }
    }

    // while a fill spreads the grid shows the patch growing out from the tapped square, that square first
    val color = getShadeColor(pot.intValue, shade.intValue)
    var shown = pixels.value
    if (state.isSpreading.value)
    {
        shown = paintPatch(state.before, state.patch, 1 + (state.spread.value * (state.patch.size - 1)).toInt(), color)
    }
    // with Fill on the grid picks one square instead of painting, behind a popup it takes nothing
    val isFree = state.popup.intValue == DRAW_POPUP_NONE
    var mode = GRID_TOUCH_PAINT
    if (state.isFillOn.value)
    {
        mode = GRID_TOUCH_PICK
    }
    if (!isFree)
    {
        mode = GRID_TOUCH_OFF
    }
    // back asks first when there's a drawing, the phone's back too
    BackHandler(true, ::goBack)
    // the page only scrolls when it doesn't fit, so a press shows right away
    val scroll = rememberScrollState()
    // the popups sit outside the phone's bars padding, so the spot they grow from lines up with the buttons
    Box(Modifier.fillMaxSize().background(BloopCream))
    {
        // the top bar's padding sits inside the page, so bloop's hop isn't cut off
        val bars = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(bars))
        {
            // the page is at least the screen's height less the room kept for the tabs, so the spare space lands above Fill
            val pageHeight = maxHeight - DrawTabRoom
            Column(Modifier.fillMaxSize().verticalScroll(scroll, scroll.maxValue > 0))
            {
                Column(Modifier.heightIn(pageHeight).safeDrawingPadding())
                {
                    DrawTopRow(state, getBloopLine(state, pixels.value), steps.value.size > 0 && isFree, isFree, ::goBack, ::undo)
                    // the grid sits centered inside its margin
                    val gridLook = Modifier.align(Alignment.CenterHorizontally).padding(DrawGridMargin, 0.dp)
                    DrawGrid(shown, state.popped, getPopGrow(state.pop.value), color, mode, ::paint, ::startStroke, ::endStroke, gridLook)
                    DrawTray(pot, shade, isFree, Modifier.padding(DrawMargin, DrawMargin, DrawMargin, DrawGap))
                    Spacer(Modifier.weight(1f))
                    // the row keeps room under it for the buttons' edges
                    Row(Modifier.padding(DrawMargin, 0.dp, DrawMargin, GridEdgeHeight), Arrangement.spacedBy(DrawGap))
                    {
                        // the Fill button tells talkback when it's on, Save Block notes where it sits for its popup
                        val fillLook = Modifier
                            .size(DrawFillWidth, DrawFillHeight)
                            .semantics { selected = state.isFillOn.value }
                        val saveLook = Modifier
                            .weight(1f)
                            .height(DrawFillHeight)
                            .onGloballyPositioned { state.saveCenter = it.localToRoot(Offset(it.size.width / 2f, it.size.height / 2f)) }
                        DrawButton(DRAW_WORD_FILL, DrawTextStyle, DRAW_LOOK_WHITE, state.isFillOn.value, isFree, fillLook, ::toggleFill)
                        DrawButton(DRAW_WORD_SAVE_BLOCK, DrawSaveStyle, DRAW_LOOK_TEAL, false, isFree && hasDrawing(pixels.value), saveLook, ::askName)
                    }
                }
                // the room for the tabs gives before anything scrolls
                Spacer(Modifier.weight(1f, false).height(DrawTabRoom))
            }
            // once the page has scrolled, a cream strip keeps it from showing under the phone's top bar
            if (scroll.value > 0)
            {
                Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.safeDrawing).background(BloopCream))
            }
            // nothing behind takes a tap while a fill spreads or a popup is up, a tap there only nudges the popup
            if (state.isSpreading.value || !isFree)
            {
                Box(Modifier.matchParentSize().clearAndSetSemantics { }.clickable(remember { MutableInteractionSource() }, null, true, null, null, ::nudge))
            }
        }
        // a popup stays drawn until it has shrunk or faded all the way out
        if (state.popup.intValue == DRAW_POPUP_LEAVE || state.leaveShow.value > 0f)
        {
            DrawLeavePopup(state, pixels.value, ::askName, ::closePopup, ::leave)
        }
        if (state.isSaved.value)
        {
            DrawSavedPopup(state)
        }
        else if (state.popup.intValue == DRAW_POPUP_SAVE || state.saveShow.value > 0f)
        {
            DrawSavePopup(state, pixels.value, ::type, ::closePopup, ::save)
        }
    }
}

// returns bloop's line for this moment
private fun getBloopLine(state: DrawScreenState, pixels: List<Int>): String
{
    if (state.isFillOn.value)
    {
        return DRAW_SAY_FILL
    }
    if (state.hasJustFilled.value)
    {
        return DRAW_SAY_FILLED
    }
    // a cheer borrows the bubble while its clock runs, Fill's own lines come first
    if (state.cheer.isRunning)
    {
        return DrawCheers[getCheerIndex(state.strokes.intValue, DrawCheers.size)]
    }
    if (hasDrawing(pixels))
    {
        return DRAW_SAY_GOING
    }
    return DRAW_SAY_OPEN
}

// returns pixels with the first count squares of patch painted
private fun paintPatch(pixels: List<Int>, patch: List<Int>, count: Int, color: Int): List<Int>
{
    var painted = pixels
    for (i in 0 until count)
    {
        painted = paintSquare(painted, patch[i], color)
    }
    return painted
}

// the row above the grid, back, bloop with his bubble, and undo pushed to the right
@Composable
private fun DrawTopRow(state: DrawScreenState, line: String, canUndo: Boolean, isFree: Boolean, onBack: () -> Unit, onUndo: () -> Unit)
{
    val backDescription = translatedDrawText(DRAW_LABEL_BACK)
    // bloop and his bubble leave their seat while he sits on the leave popup or jumps on the saved one, their spot is kept
    var seat = 1f
    if (state.popup.intValue == DRAW_POPUP_LEAVE || state.leaveShow.value > 0f || state.isSaved.value)
    {
        seat = 0f
    }
    Row(Modifier.fillMaxWidth().heightIn(DrawTopRowHeight).padding(DrawMargin, 0.dp), Arrangement.spacedBy(DrawGap), Alignment.CenterVertically)
    {
        // the bubble hugs its words and takes the room that's left
        val bubble = Modifier
            .weight(1f)
            .wrapContentWidth(Alignment.Start)
            .alpha(seat)
            .drawBehind { drawRaised(this, GridCardWhite, GridCardEdge, DrawBubbleRadius, DrawPieceEdge) }
            .padding(DrawBubblePadX, DrawBubblePadY)
        // back says its name to talkback and notes where it sits, the leave popup grows out of it
        val backLook = Modifier
            .size(DrawBackSize)
            .semantics { contentDescription = backDescription }
            .onGloballyPositioned { state.backCenter = it.localToRoot(Offset(it.size.width / 2f, it.size.height / 2f)) }
        DrawButton(DRAW_BACK_ARROW, DrawArrowStyle, DRAW_LOOK_WHITE, false, isFree, backLook, onBack)
        // bloop claps at rest, and watches and leans in while a finger paints
        var rest = DRAW_BLOOP_REST
        var lean = 0f
        if (state.isStroking.value)
        {
            rest = DRAW_BLOOP_WATCH
            lean = state.lean.value
        }
        DrawBloop(state, DrawHop, state.hop.value, rest, lean, Modifier.size(DrawBloopSize).alpha(seat))
        Text(translatedDrawText(line), bubble, style = DrawTextStyle)
        DrawButton(DRAW_WORD_UNDO, DrawTextStyle, DRAW_LOOK_WHITE, false, canUndo, Modifier.size(DrawUndoWidth, DrawBackSize), onUndo)
    }
}

// bloop at part of a move, squashed and tilted from his feet, with Remove animations on he holds still and cheers through it
@Composable
private fun DrawBloop(state: DrawScreenState, move: List<List<Float>>, part: Float, rest: Int, lean: Float, modifier: Modifier)
{
    val times = move[DRAW_MOVE_TIMES]
    var picture = getMovePicture(times, part, rest)
    var look = modifier
    if (state.isMotionOff && part < 1f)
    {
        picture = DRAW_BLOOP_CHEER
    }
    if (!state.isMotionOff)
    {
        look = modifier.graphicsLayer {
            scaleX = getMoveValue(times, move[DRAW_MOVE_WIDE], part)
            scaleY = getMoveValue(times, move[DRAW_MOVE_TALL], part)
            translationY = -(getMoveValue(times, move[DRAW_MOVE_UP], part) + DRAW_LEAN_LIFT * lean) * density
            rotationZ = DRAW_LEAN_TILT * lean
            transformOrigin = DrawBloopFeet
        }
    }
    // his feet stay on the same line whichever picture he wears
    Image(painterResource(DrawBloopPictures[picture]), null, look, Alignment.BottomCenter)
}

// what the save popup turns into after a good save, bloop jumping over Saved!, grown in from the same spot
@Composable
private fun DrawSavedPopup(state: DrawScreenState)
{
    val layer = getPopupLayer(state, state.savedShow.value, state.saveOrigin, false)
    Column(getPopupShell(state, layer), Arrangement.spacedBy(DrawPopupGap), Alignment.CenterHorizontally)
    {
        DrawBloop(state, DrawJump, state.jump.value, DRAW_BLOOP_CHEER, 0f, Modifier.size(DrawJumpSize))
        // talkback says Saved! on its own for a kid who can't see the jump
        Text(translatedDrawText(DRAW_SAY_SAVED), Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }, style = DrawTitleStyle)
    }
}

// the popup that asks before a kid leaves with a drawing, bloop sits on its top edge
@Composable
private fun DrawLeavePopup(state: DrawScreenState, pixels: List<Int>, onSave: () -> Unit, onKeep: () -> Unit, onLeave: () -> Unit)
{
    val button = Modifier.fillMaxWidth().height(DrawPopButtonHeight)
    // bloop sits on the top edge, a tap on him goes nowhere, the same as a tap on the popup
    val sit = Modifier.zIndex(1f).offset(0.dp, DrawSitDrop).size(DrawSitSize).pointerInput(Unit)
    {
    }
    Column(getPopupLayer(state, state.leaveShow.value, state.backCenter, true), Arrangement.Top, Alignment.CenterHorizontally)
    {
        Image(painterResource(R.drawable.bloop_watching), null, sit)
        Column(getPopupShell(state, Modifier), Arrangement.spacedBy(DrawPopupGap), Alignment.CenterHorizontally)
        {
            Text(translatedDrawText(DRAW_SAY_UNSAVED), style = DrawTitleStyle)
            DrawPicture(pixels)
            Text(translatedDrawText(DRAW_SAY_LOSE), style = DrawLineStyle)
            // the Save my block button notes where it sits, the save popup grows out of it
            val saveLook = button.onGloballyPositioned { state.saveMineCenter = it.localToRoot(Offset(it.size.width / 2f, it.size.height / 2f)) }
            DrawButton(DRAW_WORD_SAVE_MINE, DrawPopStyle, DRAW_LOOK_TEAL, false, true, saveLook, onSave)
            DrawButton(DRAW_WORD_KEEP, DrawPopStyle, DRAW_LOOK_OUTLINE, false, true, button, onKeep)
            DrawButton(DRAW_WORD_LEAVE, DrawPopStyle, DRAW_LOOK_QUIET, false, true, button, onLeave)
        }
    }
}

// the popup that names the block and saves it, with the picture, the name field, its line, Not yet and Save
@Composable
private fun DrawSavePopup(state: DrawScreenState, pixels: List<Int>, onType: (String) -> Unit, onNotYet: () -> Unit, onSave: () -> Unit)
{
    val focus = remember { FocusRequester() }
    // the keyboard opens with the popup
    LaunchedEffect(Unit)
    {
        focus.requestFocus()
    }
    // with no name the field turns coral as its line comes in, and shakes
    var coral = 0f
    if (state.line.value == DRAW_SAY_NO_NAME)
    {
        coral = state.lineShow.value
    }
    val fieldColor = lerp(BloopCreamDeep, BloopCoral, coral)
    val field = Modifier
        .fillMaxWidth()
        .height(DrawBackSize)
        .offset(state.shake.value.dp, 0.dp)
        .drawBehind { drawRaised(this, fieldColor, fieldColor, DrawPieceRadius, 0.dp) }
        .focusRequester(focus)
    Column(getPopupShell(state, getPopupLayer(state, state.saveShow.value, state.saveOrigin, true)), Arrangement.spacedBy(DrawPopupGap), Alignment.CenterHorizontally)
    {
        Text(translatedDrawText(DRAW_SAY_NAME), style = DrawTitleStyle)
        DrawPicture(pixels)
        // the padding sits inside the field, so a tap anywhere on it lands in the name
        BasicTextField(state.name.value, onType, field, textStyle = DrawTextStyle, singleLine = true, cursorBrush = SolidColor(BloopDark), decorationBox = { text ->
            Box(Modifier.padding(DrawBubblePadX, 0.dp), Alignment.CenterStart)
            {
                text()
            }
        })
        // the line's spot is always kept so the popup never jumps, its words go once it has faded
        var line = ""
        if (state.lineShow.value > 0f)
        {
            line = translatedDrawText(state.line.value)
        }
        Text(line, Modifier.heightIn(DrawLineHeight).alpha(state.lineShow.value), style = DrawLineStyle)
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(DrawGap))
        {
            val button = Modifier.weight(1f).height(DrawPopButtonHeight)
            DrawButton(DRAW_WORD_NOT_YET, DrawPopStyle, DRAW_LOOK_OUTLINE, false, !state.isSaving.value, button, onNotYet)
            DrawButton(DRAW_WORD_SAVE, DrawPopStyle, DRAW_LOOK_TEAL, false, !state.isSaving.value, button, onSave)
        }
    }
}

// the drawing as a small picture, the real grid shrunk with touch off and talkback skipping it
@Composable
private fun DrawPicture(pixels: List<Int>)
{
    // the grid asks for its three handlers, with touch off it never calls them
    fun skipSquare(index: Int)
    {
    }

    // the same, for a stroke's start and end
    fun skipStroke()
    {
    }

    Box(Modifier.size(DrawPictureSize).clip(RoundedCornerShape(DrawPictureRadius)).clearAndSetSemantics { })
    {
        val small = Modifier.scale(DrawPictureSize / GridMaxWidth).requiredSize(GridMaxWidth)
        DrawGrid(pixels, emptyList(), 0f, 0, GRID_TOUCH_OFF, ::skipSquare, ::skipStroke, ::skipStroke, small)
    }
}

// returns the full screen layer a popup sits centered in, grown from its opener or faded, isAboveKeys keeps it clear of the keyboard
private fun getPopupLayer(state: DrawScreenState, amount: Float, origin: Offset, isAboveKeys: Boolean): Modifier
{
    val layer = Modifier.fillMaxSize().graphicsLayer {
        if (state.isMotionOff)
        {
            alpha = amount
        }
        else
        {
            scaleX = amount
            scaleY = amount
            transformOrigin = TransformOrigin(origin.x / size.width, origin.y / size.height)
        }
    }
    if (isAboveKeys)
    {
        return layer.safeDrawingPadding().wrapContentSize(Alignment.Center)
    }
    // the saved popup sits in the screen's middle, so the closing keyboard doesn't slide it
    return layer.systemBarsPadding().wrapContentSize(Alignment.Center)
}

// returns a popup's own look on modifier, white on a dark edge, it pulses on a tap behind it and swallows a tap on it
private fun getPopupShell(state: DrawScreenState, modifier: Modifier): Modifier
{
    val shell = modifier
        .padding(DrawPopupSide, 0.dp)
        .widthIn(0.dp, DrawPopupWidth)
        .scale(state.pulse.value)
        .drawBehind { drawRaised(this, GridCardWhite, BloopDark, DrawPopupPad, GridEdgeHeight) }
        .pointerInput(Unit)
        {
        }
    return shell.padding(DrawPopupPad)
}

// the white tray under the grid, 12 pots in 3 rows of 4, and the picked pot's 3 shades in a column on the right
@Composable
private fun DrawTray(pot: MutableIntState, shade: MutableIntState, isFree: Boolean, modifier: Modifier)
{
    val card = modifier
        .drawBehind { drawRaised(this, GridCardWhite, GridCardEdge, GridCardRadius, GridEdgeHeight) }
        .padding(DrawGap)
    BoxWithConstraints(card)
    {
        // the room left after the pieces is shared out as gaps, the one before the shades is the wide one
        val size = getPieceSize(maxWidth)
        val gap = (maxWidth - size * DRAW_PIECES_ACROSS) / DRAW_GAPS_ACROSS
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically)
        {
            Column(Modifier, Arrangement.spacedBy(DrawPotRowGap))
            {
                for (row in 0 until DrawPotColors.size / DRAW_POTS_PER_ROW)
                {
                    Row(Modifier.height(DrawPotRowHeight), Arrangement.spacedBy(gap), Alignment.CenterVertically)
                    {
                        for (col in 0 until DRAW_POTS_PER_ROW)
                        {
                            DrawPot(row * DRAW_POTS_PER_ROW + col, pot, shade, isFree, size)
                        }
                    }
                }
            }
            Column(Modifier, Arrangement.spacedBy(DrawPotRowGap))
            {
                for (slot in 0 until DRAW_SHADE_COUNT)
                {
                    DrawShade(slot, pot, shade, isFree, size)
                }
            }
        }
    }
}

// returns how big a pot or shade is, 56 until the gaps across would get tighter than the rows' gap, then 48
private fun getPieceSize(width: Dp): Dp
{
    if ((width - DrawPotSize * DRAW_PIECES_ACROSS) / DRAW_GAPS_ACROSS < DrawPotRowGap)
    {
        return DrawPotSmallSize
    }
    return DrawPotSize
}

// one paint pot, a tap picks it in its own color, the picked one wears the ring and its shade, gray behind a popup
@Composable
private fun DrawPot(index: Int, pot: MutableIntState, shade: MutableIntState, isFree: Boolean, size: Dp)
{
    val potNames = stringArrayResource(R.array.draw_pot_names)
    val source = remember { MutableInteractionSource() }
    val isPicked = pot.intValue == index
    var color = getSquareColor(DrawPotColors[index])
    if (isPicked)
    {
        color = getSquareColor(getShadeColor(index, shade.intValue))
    }
    // a change of shade fades from the old color to the new, a popup grays it right away
    var face = animateColorAsState(color, tween(DRAW_SWAP_MS)).value
    if (!isFree)
    {
        face = BloopIconGray
    }
    var scale = 1f
    if (source.collectIsPressedAsState().value)
    {
        scale = DRAW_PRESS_SCALE
    }

    // picks this pot, back in its own color
    fun pick()
    {
        pot.intValue = index
        shade.intValue = DrawOwnShades[index]
    }

    val hasRim = index == DRAW_WHITE_POT && isFree
    val look = Modifier
        .size(size)
        .scale(scale)
        .drawBehind { drawPiece(this, face, true, isPicked && isFree, hasRim) }
        .selectable(isPicked, source, null, isFree, Role.RadioButton, ::pick)
        .semantics { contentDescription = potNames[index] }
    Box(look, Alignment.Center)
    {
        // big text on a small pot stays one line and spills past the circle a little instead of getting cut
        if (index == DRAW_ERASE_POT)
        {
            val word = Modifier.wrapContentWidth(Alignment.CenterHorizontally, true)
            Text(translatedDrawText(DRAW_WORD_ERASE), word, style = DrawTextStyle, softWrap = false, maxLines = 1)
        }
    }
}

// one of the picked pot's shades, a tap picks it and it wears the ring, under erase it's an empty square
@Composable
private fun DrawShade(slot: Int, pot: MutableIntState, shade: MutableIntState, isFree: Boolean, size: Dp)
{
    val shadeNames = stringArrayResource(R.array.draw_shade_names)
    val source = remember { MutableInteractionSource() }
    val hasShades = pot.intValue != DRAW_ERASE_POT
    val isPicked = hasShades && shade.intValue == slot
    val paintColor = getShadeColor(pot.intValue, slot)
    // a new pot's shades fade in over the old ones, a popup grays them right away
    var face = animateColorAsState(getSquareColor(paintColor), tween(DRAW_SWAP_MS)).value
    if (!isFree)
    {
        face = BloopIconGray
    }
    var scale = 1f
    if (source.collectIsPressedAsState().value)
    {
        scale = DRAW_PRESS_SCALE
    }

    // picks this shade
    fun pick()
    {
        shade.intValue = slot
    }

    val hasRim = paintColor == DrawPotColors[DRAW_WHITE_POT] && isFree
    var look = Modifier
        .size(size)
        .scale(scale)
        .drawBehind { drawPiece(this, face, false, isPicked && isFree, hasRim) }
    // erase has no shades, so its squares take no taps and talkback skips them
    if (hasShades)
    {
        look = look
            .selectable(isPicked, source, null, isFree, Role.RadioButton, ::pick)
            .semantics { contentDescription = shadeNames[pot.intValue * DRAW_SHADE_COUNT + slot] }
    }
    Box(look)
}

// one raised button, teal on a dark edge when picked, gray and sunk flat when it can't be tapped
@Composable
private fun DrawButton(text: String, style: TextStyle, look: Int, isPicked: Boolean, isEnabled: Boolean, modifier: Modifier, onClick: () -> Unit)
{
    val source = remember { MutableInteractionSource() }
    var fill = GridCardWhite
    var edge = GridCardEdge
    var radius = DrawPieceRadius
    var rest = DrawPieceEdge
    // the popup looks are rounder, quiet stays on linen, outline sits on teal, teal is on a darker and taller edge
    if (look != DRAW_LOOK_WHITE)
    {
        radius = GridCardRadius
    }
    if (look == DRAW_LOOK_OUTLINE)
    {
        edge = BloopTeal
    }
    if (look == DRAW_LOOK_TEAL)
    {
        fill = BloopTeal
        edge = DrawTealEdge
        rest = GridEdgeHeight
    }
    var lift = rest
    var scale = 1f
    if (isPicked)
    {
        fill = BloopTeal
        edge = BloopDark
    }
    if (!isEnabled)
    {
        fill = BloopIconGray
        lift = 0.dp
    }
    // a press drops it onto its edge and shrinks it a touch
    if (source.collectIsPressedAsState().value)
    {
        lift = 0.dp
        scale = DRAW_PRESS_SCALE
    }
    // a change of look fades from the old colors to the new
    val shownFill = animateColorAsState(fill, tween(DRAW_SWAP_MS))
    val shownEdge = animateColorAsState(edge, tween(DRAW_SWAP_MS))
    val look = modifier
        .scale(scale)
        .offset(0.dp, rest - lift)
        .drawBehind { drawRaised(this, shownFill.value, shownEdge.value, radius, lift) }
        .clickable(source, null, isEnabled, null, Role.Button, onClick)
    Box(look, Alignment.Center)
    {
        Text(translatedDrawText(text), style = style)
    }
}

// draws a raised piece, the edge is the same shape moved down and the fill covers the rest of it
private fun drawRaised(scope: DrawScope, fill: Color, edge: Color, radius: Dp, edgeHeight: Dp)
{
    val corner = CornerRadius(toPx(scope, radius), toPx(scope, radius))
    scope.drawRoundRect(edge, Offset(0f, toPx(scope, edgeHeight)), scope.size, corner)
    scope.drawRoundRect(fill, Offset(0f, 0f), scope.size, corner)
}

// draws a pot or shade, a pot is a square rounded all the way, picked gets a dark ring, white a linen rim
private fun drawPiece(scope: DrawScope, color: Color, isRound: Boolean, isPicked: Boolean, hasRim: Boolean)
{
    var corner = toPx(scope, GridSquareRadius)
    if (isRound)
    {
        corner = scope.size.width / 2
    }
    val ring = toPx(scope, DrawRingWidth)
    val rim = toPx(scope, DrawPieceEdge)
    if (isPicked)
    {
        drawSquare(scope, BloopDark, corner, ring * 2)
        drawSquare(scope, GridCardWhite, corner, ring)
    }
    // the white pot sits on its edge, but the edge would poke into the ring so a picked one doesn't
    if (isRound && hasRim && !isPicked)
    {
        scope.drawCircle(GridCardEdge, scope.size.width / 2, Offset(scope.center.x, scope.center.y + rim))
    }
    if (hasRim)
    {
        drawSquare(scope, GridCardEdge, corner, 0f)
        drawSquare(scope, color, corner, -rim)
    }
    else
    {
        drawSquare(scope, color, corner, 0f)
    }
}

// draws a rounded square grow px bigger than the piece on every side, its corner grows with it
private fun drawSquare(scope: DrawScope, color: Color, corner: Float, grow: Float)
{
    val side = scope.size.width + grow * 2
    scope.drawRoundRect(color, Offset(-grow, -grow), Size(side, side), CornerRadius(corner + grow, corner + grow))
}
