package com.example.bloopyblocks.ui.drawing

import androidx.compose.animation.core.EaseOut
import com.example.bloopyblocks.data.BlockRepository
import com.example.bloopyblocks.data.local.BlockEntity
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

// undo goes back this many steps, and a block's name holds this many letters
const val DRAW_UNDO_MAX = 50
const val DRAW_NAME_MAX = 16

// the erase pot is the last one in the tray, and every pot has this many shades
const val DRAW_ERASE_POT = 11
const val DRAW_SHADE_COUNT = 3

// a popping square gets a tenth bigger at the top of its pop, and a pop takes this long in ms
const val DRAW_POP_GROW = 0.1f
const val DRAW_POP_MS = 240

// bloop cheers on every third stroke that put paint down, his words stay this long and his hop takes this long in ms
const val DRAW_CHEER_EVERY = 3
const val DRAW_CHEER_MS = 1700
const val DRAW_HOP_MS = 620

// the Saved! jump in ms, and how long the saved popup stays before home
const val DRAW_JUMP_MS = 900
const val DRAW_SAVED_MS = 1100

// the pictures bloop wears, at rest, while a finger paints, and the three in a hop or jump
const val DRAW_BLOOP_REST = 0
const val DRAW_BLOOP_WATCH = 1
const val DRAW_BLOOP_CROUCH = 2
const val DRAW_BLOOP_CHEER = 3
const val DRAW_BLOOP_LAND = 4

// the rows of a move's table, its moments 0 to 1, then wide, tall and dp up at each
const val DRAW_MOVE_TIMES = 0
const val DRAW_MOVE_WIDE = 1
const val DRAW_MOVE_TALL = 2
const val DRAW_MOVE_UP = 3

// the moments in a move where bloop leaves the ground and where he's back on it
private const val DRAW_MOVE_TAKEOFF = 1
private const val DRAW_MOVE_TOUCHDOWN = 3

// how long a save can take before the phone copy gets checked, in ms
private const val DRAW_SAVE_WAIT_MS = 5000L

// the hop on a cheer, he squashes down, goes up stretched, lands wide and settles
val DrawHop = listOf(
    listOf(0f, 0.18f, 0.5f, 0.8f, 1f),
    listOf(1f, 1.12f, 0.94f, 1.08f, 1f),
    listOf(1f, 0.86f, 1.08f, 0.92f, 1f),
    listOf(0f, 0f, 16f, 0f, 0f)
)

// the bigger Saved! jump, with one small bounce after he lands
val DrawJump = listOf(
    listOf(0f, 0.14f, 0.42f, 0.66f, 0.82f, 1f),
    listOf(1f, 1.18f, 0.9f, 1.14f, 0.97f, 1f),
    listOf(1f, 0.8f, 1.14f, 0.86f, 1.04f, 1f),
    listOf(0f, 0f, 34f, 0f, 6f, 0f)
)

// the 12 pots in tray order, each pot's own color, teal to pink, then 0 for erase
val DrawPotColors = listOf(
    0xFF42C5B5.toInt(), 0xFFFFD166.toInt(), 0xFFFF7A66.toInt(), 0xFF6C8CFF.toInt(),
    0xFFC98A5B.toInt(), 0xFF7CCB6B.toInt(), 0xFF222226.toInt(), 0xFFFFFFFF.toInt(),
    0xFFB48CFF.toInt(), 0xFFFF9F45.toInt(), 0xFFFF8FC0.toInt(), 0
)

// every pot's three shades light to dark, a row per pot in tray order, then three 0s for erase
val DrawShadeColors = listOf(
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

// which of its three shades is a pot's own color, black's is its darkest and white's its lightest
val DrawOwnShades = listOf(1, 1, 1, 1, 1, 1, 2, 0, 1, 1, 1, 0)

// all 64 squares empty, where every drawing starts
val DrawEmptyGrid = IntArray(GRID_SQUARE_COUNT).toList()

// returns the color a pot paints with in one of its three shades
fun getShadeColor(pot: Int, shade: Int): Int
{
    return DrawShadeColors[pot * DRAW_SHADE_COUNT + shade]
}

// returns a copy with the square at index painted, off the grid changes nothing
fun paintSquare(pixels: List<Int>, index: Int, color: Int): List<Int>
{
    val painted = pixels.toMutableList()
    if (index >= 0 && index < painted.size)
    {
        painted[index] = color
    }
    return painted
}

// returns steps with before added on the end, each step a whole grid
fun addUndoStep(steps: List<List<Int>>, before: List<Int>, after: List<Int>): List<List<Int>>
{
    // a stroke that changed nothing saves no step
    if (before == after)
    {
        return steps
    }
    val added = steps.toMutableList()
    added.add(before)
    // past the limit the oldest step drops off the front
    if (added.size > DRAW_UNDO_MAX)
    {
        added.removeAt(0)
    }
    return added
}

// true when any square has paint, a fully erased grid counts as empty
fun hasDrawing(pixels: List<Int>): Boolean
{
    return pixels != DrawEmptyGrid
}

// returns the squares that got paint between before and after, an erased square doesn't count
fun findPaintedSquares(before: List<Int>, after: List<Int>): List<Int>
{
    val painted = mutableListOf<Int>()
    for (i in 0 until after.size)
    {
        if (after[i] != before[i] && after[i] != 0)
        {
            painted.add(i)
        }
    }
    return painted
}

// returns how much bigger a popping square is right now, part runs 0 to 1 and the pop peaks halfway
fun getPopGrow(part: Float): Float
{
    return sin(part * PI.toFloat()) * DRAW_POP_GROW
}

// returns one of a move's values at part, eased out between the two moments around it
fun getMoveValue(times: List<Float>, values: List<Float>, part: Float): Float
{
    for (i in 1 until times.size)
    {
        if (part < times[i])
        {
            val along = EaseOut.transform((part - times[i - 1]) / (times[i] - times[i - 1]))
            return values[i - 1] + (values[i] - values[i - 1]) * along
        }
    }
    return values.last()
}

// returns the picture bloop wears at part of a move, crouch, cheer, land, then rest once it's over
fun getMovePicture(times: List<Float>, part: Float, rest: Int): Int
{
    if (part >= 1f)
    {
        return rest
    }
    if (part < times[DRAW_MOVE_TAKEOFF])
    {
        return DRAW_BLOOP_CROUCH
    }
    if (part < times[DRAW_MOVE_TOUCHDOWN])
    {
        return DRAW_BLOOP_CHEER
    }
    return DRAW_BLOOP_LAND
}

// returns which cheer bloop is on after this many strokes, count cheers take turns from the third stroke
fun getCheerIndex(strokes: Int, count: Int): Int
{
    return (strokes / DRAW_CHEER_EVERY + count - 1) % count
}

// returns typed with both ends trimmed, only spaces comes back empty
fun cleanBlockName(typed: String): String
{
    return typed.trim()
}

// returns typed cut down to DRAW_NAME_MAX letters
fun limitBlockName(typed: String): String
{
    return typed.take(DRAW_NAME_MAX)
}

// saves the block, true when it lands on the phone, an empty list is false
suspend fun saveBlock(repositories: List<BlockRepository>, block: BlockEntity): Boolean
{
    if (repositories.isEmpty())
    {
        return false
    }
    try
    {
        // the save gets a time limit, the cloud copy can hang offline
        withTimeout(DRAW_SAVE_WAIT_MS)
        {
            repositories[0].insertBlock(block)
        }
        return true
    }
    catch (e: Exception)
    {
        // a cancel from outside gets passed on, a throw or the time limit moves on
        currentCoroutineContext().ensureActive()
    }
    // the phone copy gets written first, so a block found there still counts as saved
    try
    {
        return repositories[0].getBlockById(block.id) != null
    }
    catch (e: Exception)
    {
        currentCoroutineContext().ensureActive()
        return false
    }
}
