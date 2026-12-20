package com.example.bloopyblocks.ui.world

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bloopyblocks.R
import com.example.bloopyblocks.data.Block
import com.example.bloopyblocks.data.WorldMode
import com.example.bloopyblocks.ui.theme.BloopBodyFont
import com.example.bloopyblocks.ui.theme.BloopCoral
import com.example.bloopyblocks.ui.theme.BloopDark
import com.example.bloopyblocks.ui.theme.BloopLinen
import com.example.bloopyblocks.ui.theme.BloopTeal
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
        modifier = modifier.safeDrawingPadding().padding(16.dp),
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
            val tightTop = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
            ModeButton(stringResource(R.string.world_place), mode == WorldMode.PLACE, Modifier.weight(1f)) { viewModel.setMode(WorldMode.PLACE) }
            ModeButton(stringResource(R.string.world_take_out), mode == WorldMode.TAKE_OUT, Modifier.weight(1f)) { viewModel.setMode(WorldMode.TAKE_OUT) }
            OutlinedButton(onClick = viewModel::undo, contentPadding = tightTop, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.world_undo), maxLines = 1)
            }
            OutlinedButton(onClick = viewModel::redo, contentPadding = tightTop, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.world_redo), maxLines = 1)
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(blocks, key = { it.id }) { block ->
                BlockThumb(block, block.id == selectedId) { viewModel.selectBlock(block.id) }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            // Save only turns on once something is placed, so an empty world can't be saved
            // three equal buttons with tight padding so the labels fit on one line on a small phone
            val tight = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
            Button(
                onClick = { showSave = true },
                enabled = cells.any { it.isNotEmpty() },
                colors = ButtonDefaults.buttonColors(containerColor = BloopTeal),
                contentPadding = tight,
                modifier = Modifier.weight(1f)
            ) { Text(stringResource(R.string.world_save), maxLines = 1) }

            // clears the grid for a fresh start, Undo can bring it back
            OutlinedButton(
                onClick = viewModel::newWorld,
                enabled = cells.any { it.isNotEmpty() } || savedName.isNotEmpty(),
                contentPadding = tight,
                modifier = Modifier.weight(1f)
            ) { Text(stringResource(R.string.world_new), maxLines = 1) }

            // opens the list of saved worlds, always on so the empty list can explain itself
            OutlinedButton(
                onClick = { showWorlds = true },
                contentPadding = tight,
                modifier = Modifier.weight(1f)
            ) { Text(stringResource(R.string.worlds_title), maxLines = 1) }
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
            Text(stringResource(R.string.world_saved_as, savedName), color = MaterialTheme.colorScheme.onBackground, fontFamily = BloopBodyFont, fontSize = 14.sp)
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
        // takes the kid back to Home, TalkBack reads it as "Back"
        IconButton(
            onClick = onBack,
            modifier = Modifier.semantics { contentDescription = backDescription }
        ) {
            Text(text = "←", fontSize = 28.sp, color = MaterialTheme.colorScheme.onBackground)
        }
        Image(
            painter = painterResource(R.drawable.bloop_clapping),
            contentDescription = null,
            modifier = Modifier.size(48.dp)
        )
        Text(
            text = line,
            color = BloopDark,
            fontFamily = BloopBodyFont,
            fontSize = 16.sp,
            modifier = Modifier
                .weight(1f, fill = false)
                .background(Color.White, RoundedCornerShape(14.dp))
                .border(1.dp, BloopLinen, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

// The selected mode gets a filled button, the other one is outlined
@Composable
private fun ModeButton(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val tight = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
    if (selected) Button(onClick = onClick, contentPadding = tight, modifier = modifier) { Text(label, maxLines = 1) }
    else OutlinedButton(onClick = onClick, contentPadding = tight, modifier = modifier) { Text(label, maxLines = 1) }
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
