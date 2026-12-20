package com.example.bloopyblocks.ui.world

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.bloopyblocks.R
import com.example.bloopyblocks.data.Block
import com.example.bloopyblocks.data.World
import com.example.bloopyblocks.ui.theme.BloopBodyFont
import com.example.bloopyblocks.ui.theme.BloopCoral
import com.example.bloopyblocks.ui.theme.BloopCreamDeep
import com.example.bloopyblocks.ui.theme.BloopDark
import com.example.bloopyblocks.ui.theme.BloopSky
import com.example.bloopyblocks.ui.theme.BloopTitleFont
import com.example.bloopyblocks.world.blockCount
import com.example.bloopyblocks.world.myWorldsLine
import com.example.bloopyblocks.world.BLOOP_NO_WORLDS
import com.example.bloopyblocks.world.BLOOP_PICK_WORLD

// The My worlds popup: tap a world to open it, Delete asks first
@Composable
fun MyWorldsDialog(
    worlds: List<World>,
    blocks: Map<String, Block>,
    onOpen: (World) -> Unit,
    onDelete: (World) -> Unit,
    onClose: () -> Unit
) {
    Dialog(onDismissRequest = onClose) {
        MyWorldsCard(worlds = worlds, blocks = blocks, onOpen = onOpen, onDelete = onDelete, onClose = onClose)
    }
}

// The popup's content on its own, so it can be previewed without opening a window
@Composable
fun MyWorldsCard(
    worlds: List<World>,
    blocks: Map<String, Block>,
    onOpen: (World) -> Unit,
    onDelete: (World) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    // the world waiting for a yes or no before it is deleted
    var toDelete by remember { mutableStateOf<World?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(24.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = stringResource(R.string.worlds_title), color = BloopDark, fontFamily = BloopTitleFont, fontSize = 22.sp)

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.bloop),
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = when (myWorldsLine(worlds.size)) {
                    BLOOP_NO_WORLDS -> stringResource(R.string.worlds_empty)
                    BLOOP_PICK_WORLD -> stringResource(R.string.worlds_pick)
                    else -> myWorldsLine(worlds.size)
                },
                color = BloopDark,
                fontFamily = BloopBodyFont,
                fontSize = 15.sp,
                modifier = Modifier
                    .weight(1f)
                    .background(BloopCreamDeep, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }

        // scrolls when there are many worlds, the popup never grows past this height
        LazyColumn(
            modifier = Modifier.heightIn(max = 320.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(worlds, key = { it.id }) { world ->
                WorldRow(world = world, blocks = blocks, onOpen = { onOpen(world) }, onDelete = { toDelete = world })
            }
        }

        if (worlds.isNotEmpty()) {
            Text(
                text = stringResource(R.string.worlds_replace_warning),
                color = BloopDark,
                fontFamily = BloopBodyFont,
                fontSize = 13.sp
            )
        }

        WorldButton(
            text = stringResource(R.string.worlds_close),
            onClick = onClose,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            look = WorldLook.OUTLINE,
            fontFamily = BloopTitleFont,
            fontSize = 16.sp
        )
    }

    // the yes or no card before a world is deleted, same look as the other popups
    toDelete?.let { world ->
        Dialog(onDismissRequest = { toDelete = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.worlds_delete_title, world.name),
                    color = BloopDark,
                    fontFamily = BloopTitleFont,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.worlds_delete_warning),
                    color = BloopDark,
                    fontFamily = BloopBodyFont,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
                // Keep is the safe main button, Delete is the quiet one in red
                WorldButton(
                    text = stringResource(R.string.worlds_keep),
                    onClick = { toDelete = null },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    look = WorldLook.TEAL,
                    fontFamily = BloopTitleFont,
                    fontSize = 18.sp
                )
                WorldButton(
                    text = stringResource(R.string.common_delete),
                    onClick = {
                        onDelete(world)
                        toDelete = null
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    look = WorldLook.WHITE,
                    fontFamily = BloopTitleFont,
                    fontSize = 16.sp,
                    textColor = BloopCoral
                )
            }
        }
    }
}

// One saved world: its name and how many blocks are in it. Tapping the row opens it
@Composable
private fun WorldRow(world: World, blocks: Map<String, Block>, onOpen: () -> Unit, onDelete: () -> Unit) {
    val deleteDescription = stringResource(R.string.worlds_delete_accessibility, world.name)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BloopCreamDeep, RoundedCornerShape(14.dp))
            .clickable(onClickLabel = stringResource(R.string.worlds_open_accessibility, world.name), onClick = onOpen)
            .padding(start = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // a small picture of the world, drawn by the same grid view the World screen uses.
        // No grid lines and not tappable, so a tap on it opens the world like the rest of the row
        WorldGridView(
            cells = world.cells,
            width = world.width,
            height = world.height,
            blocks = blocks,
            showGridLines = false,
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(BloopSky)
        )
        Column(modifier = Modifier.weight(1f).padding(vertical = 10.dp)) {
            Text(world.name, color = BloopDark, fontFamily = BloopTitleFont, fontSize = 17.sp)
            Text(pluralStringResource(R.plurals.worlds_block_count, blockCount(world), blockCount(world)), color = BloopDark, fontFamily = BloopBodyFont, fontSize = 13.sp)
        }
        TextButton(
            onClick = onDelete,
            modifier = Modifier.semantics { contentDescription = deleteDescription }
        ) { Text(stringResource(R.string.common_delete), color = BloopCoral, fontFamily = BloopBodyFont) }
    }
}

@Preview(showBackground = true)
@Composable
private fun MyWorldsCardPreview() {
    MyWorldsCard(
        worlds = listOf(
            World(id = "1", name = "Beach", cells = List(64) { if (it > 55) "grass" else "" }),
            World(id = "2", name = "Castle", cells = List(64) { if (it % 9 == 0) "brick" else "" })
        ),
        blocks = sampleBlocks.associateBy { it.id },
        onOpen = {}, onDelete = {}, onClose = {},
        modifier = Modifier.padding(16.dp)
    )
}
