package com.example.bloopyblocks.ui.world

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bloopyblocks.R
import com.example.bloopyblocks.data.Block
import com.example.bloopyblocks.data.WorldMode
import com.example.bloopyblocks.ui.theme.BloopBodyFont
import com.example.bloopyblocks.ui.theme.BloopCoral
import com.example.bloopyblocks.ui.theme.BloopCream
import com.example.bloopyblocks.ui.theme.BloopDark
import com.example.bloopyblocks.ui.theme.BloopTitleFont
import com.example.bloopyblocks.world.bloopLine
import com.example.bloopyblocks.world.BLOOP_SAY_PICK
import com.example.bloopyblocks.world.BLOOP_SAY_PLACE
import com.example.bloopyblocks.world.BLOOP_SAY_NICE
import com.example.bloopyblocks.world.BLOOP_SAY_TOWN
import com.example.bloopyblocks.world.BLOOP_SAY_TAKE_OUT
import com.example.bloopyblocks.world.BLOOP_SAY_NOTHING
import com.example.bloopyblocks.world.WorldViewModel

@Composable
fun WorldScreen(
    viewModel: WorldViewModel,
    blocks: List<Block>,
    modifier: Modifier = Modifier,
    // true when the kid came from the My worlds button on Home, so the popup starts open
    openMyWorlds: Boolean = false,
    onBack: () -> Unit = {}
) {
    val cells by viewModel.cells.collectAsState()
    val mode by viewModel.mode.collectAsState()
    val selectedId by viewModel.selectedBlockId.collectAsState()
    val savedName by viewModel.currentWorldName.collectAsState()
    val saveError by viewModel.saveError.collectAsState()
    // true while the Save your world popup is open
    var showSave by remember { mutableStateOf(false) }
    // true while the My worlds popup is open
    var showWorlds by remember { mutableStateOf(openMyWorlds) }
    val worlds by viewModel.savedWorlds.collectAsState()
    val blocksById = blocks.associateBy { it.id }
    // empty cells are "", so anything else is a placed block
    val rawLine = bloopLine(mode, selectedId, cells.count { it.isNotEmpty() })
    val line = when (rawLine) {
        BLOOP_SAY_PICK -> stringResource(R.string.world_bloop_pick)
        BLOOP_SAY_PLACE -> stringResource(R.string.world_bloop_place)
        BLOOP_SAY_NICE -> stringResource(R.string.draw_say_filled)
        BLOOP_SAY_TOWN -> stringResource(R.string.world_bloop_town)
        BLOOP_SAY_TAKE_OUT -> stringResource(R.string.world_bloop_take_out)
        BLOOP_SAY_NOTHING -> stringResource(R.string.world_bloop_nothing)
        else -> rawLine
    }

    Column(
        // cream like Home, Draw and My Blocks, the whole screen
        modifier = modifier.fillMaxSize().background(BloopCream).safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BloopRow(line, onBack)

        WorldGridView(
            cells = cells,
            width = viewModel.gridWidth,
            height = viewModel.gridHeight,
            blocks = blocksById,
            onCellTapped = viewModel::onCellTapped,
            // a white board, so the grid lines show up in dark mode too
            modifier = Modifier.fillMaxWidth().background(Color.White)
        )

        // four equal buttons that stay on one line, even with Big text on
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            val small = Modifier.weight(1f).height(WorldButtonHeight)
            WorldButton(stringResource(R.string.world_place), { viewModel.setMode(WorldMode.PLACE) }, small, picked = mode == WorldMode.PLACE, fontSize = 14.sp)
            WorldButton(stringResource(R.string.world_take_out), { viewModel.setMode(WorldMode.TAKE_OUT) }, small, picked = mode == WorldMode.TAKE_OUT, fontSize = 14.sp)
            WorldButton(stringResource(R.string.world_undo), viewModel::undo, small, fontSize = 14.sp)
            WorldButton(stringResource(R.string.world_redo), viewModel::redo, small, fontSize = 14.sp)
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(blocks, key = { it.id }) { block ->
                BlockThumb(block, block.id == selectedId) { viewModel.selectBlock(block.id) }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            // Save only turns on once something is placed, so an empty world can't be saved
            // three equal buttons so the labels fit on one line on a small phone
            val small = Modifier.weight(1f).height(WorldButtonHeight)
            WorldButton(
                text = stringResource(R.string.world_save),
                onClick = { showSave = true },
                modifier = small,
                look = WorldLook.TEAL,
                enabled = cells.any { it.isNotEmpty() },
                fontFamily = BloopTitleFont,
                fontSize = 14.sp
            )

            // clears the grid for a fresh start, Undo can bring it back
            WorldButton(
                text = stringResource(R.string.world_new),
                onClick = viewModel::newWorld,
                modifier = small,
                enabled = cells.any { it.isNotEmpty() } || savedName.isNotEmpty(),
                fontSize = 14.sp
            )

            // opens the list of saved worlds, always on so the empty list can explain itself
            WorldButton(
                text = stringResource(R.string.worlds_title),
                onClick = { showWorlds = true },
                modifier = small,
                fontSize = 14.sp
            )
        }

        // the result of the last save, an error wins over the saved name
        val error = saveError
        if (error != null) {
            Text(
                text = when (error) {
                    "World repository is not available." -> stringResource(R.string.world_repository_error)
                    "Please enter a world name." -> stringResource(R.string.world_enter_name)
                    else -> stringResource(R.string.world_save_error)
                },
                color = BloopCoral,
                fontFamily = BloopBodyFont,
                fontSize = 14.sp
            )
        } else if (savedName.isNotEmpty()) {
            Text(stringResource(R.string.world_saved_as, savedName), color = BloopDark, fontFamily = BloopBodyFont, fontSize = 14.sp)
        }
    }

    if (showSave) {
        SaveWorldDialog(
            onSave = { name ->
                viewModel.saveWorld(name)
                showSave = false
            },
            onCancel = { showSave = false }
        )
    }

    if (showWorlds) {
        MyWorldsDialog(
            worlds = worlds,
            blocks = blocksById,
            onOpen = { world ->
                viewModel.loadWorld(world.id)
                showWorlds = false
            },
            onDelete = { world -> viewModel.deleteWorld(world.id) },
            onClose = { showWorlds = false }
        )
    }
}

// The back arrow, Bloop and his speech bubble in one row, like the Draw screen's top row.
// The bubble takes the room that's left and wraps long lines
@Composable
private fun BloopRow(line: String, onBack: () -> Unit) {
    val backDescription = stringResource(R.string.settings_back)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // takes the kid back to Home, TalkBack reads it as "Back", a white square like the Draw screen's
        WorldButton(
            text = "←",
            onClick = onBack,
            modifier = Modifier.size(WorldButtonHeight).semantics { contentDescription = backDescription },
            fontSize = 22.sp,
            baselineShift = BaselineShift(0.27f)
        )
        Image(
            painter = painterResource(R.drawable.bloop_clapping),
            contentDescription = null,
            modifier = Modifier.size(60.dp)
        )
        // the bubble hugs its words and takes the room that's left
        WorldBubble(text = line, modifier = Modifier.weight(1f, fill = false))
    }
}

// A small tappable picture of one block, with a thicker teal border when it is selected
@Composable
private fun BlockThumb(block: Block, selected: Boolean, onClick: () -> Unit) {
    Canvas(
        modifier = Modifier
            .size(56.dp)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) Color(0xFF42C5B5) else Color(0x33000000)
            )
            .clickable(onClick = onClick)
    ) {
        drawBlock(block, 0f, 0f, size.width, size.height)
    }
}

@Preview(showBackground = true)
@Composable
private fun WorldScreenPreview() {
    val blocks = listOf(
        Block("grass", "Grass", List(64) { if (it < 16) 0xFF7CCB6B.toInt() else 0xFFC98A5B.toInt() }),
        Block("sun", "Sun", List(64) { 0xFFFFD166.toInt() }),
        Block("brick", "Brick", List(64) { 0xFFFF7A66.toInt() })
    )
    WorldScreen(viewModel = WorldViewModel(), blocks = blocks)
}
