package com.example.bloopyblocks.ui.gallery

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.flowWithLifecycle
import com.example.bloopyblocks.BloopyBlocksApplication
import com.example.bloopyblocks.R
import com.example.bloopyblocks.data.Block
import com.example.bloopyblocks.data.BlockRepository
import com.example.bloopyblocks.data.local.BlockEntity
import com.example.bloopyblocks.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@Composable
fun GalleryRoute(
    onNewBlock: () -> Unit,
    onBlockSelected: (Block) -> Unit,
    onBuild: () -> Unit,
    onDraw: () -> Unit,
    onBackToHome: () -> Unit
) {
    val application = LocalContext.current.applicationContext as BloopyBlocksApplication
    val appContainer = application.appContainer
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var blocks by remember { mutableStateOf<List<Block>?>(null) }
    var blockRepository by remember { mutableStateOf<BlockRepository?>(null) }
    var loadFailed by remember { mutableStateOf(false) }
    var retryCount by remember { mutableStateOf(0) }

    LaunchedEffect(appContainer, lifecycle, retryCount) {
        loadFailed = false
        try {
            val repository = appContainer.getBlockRepository()
            blockRepository = repository
            repository.allBlocks.flowWithLifecycle(lifecycle).collect { savedBlocks ->
                blocks = savedBlocks
                    .map { block ->
                        Block(
                            id = block.id,
                            name = block.name,
                            pixels = block.pixels
                        )
                    }
                    .filter { block -> block.isValid() }
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            loadFailed = true
        }
    }

    val savedBlocks = blocks
    when {
        loadFailed -> {
            Column(
                modifier = Modifier.fillMaxSize()
                    .background(BloopCream)
                    .safeDrawingPadding()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(stringResource(R.string.gallery_load_error), color = BloopDark)
                TextButton(onClick = { retryCount += 1 }) {
                    Text(stringResource(R.string.gallery_try_again))
                }
                TextButton(onClick = onBackToHome) {
                    Text(stringResource(R.string.gallery_back_home))
                }
            }
        }
        savedBlocks == null -> {
            Box(
                modifier = Modifier.fillMaxSize().background(BloopCream),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BloopTeal)
            }
        }
        else -> {
            GalleryScreen(
                blocks = savedBlocks,
                onNewBlock = onNewBlock,
                onBlockSelected = onBlockSelected,
                onBuild = onBuild,
                onDraw = onDraw,
                onBackToHome = onBackToHome,
                onRenameBlock = { block: Block, newName: String ->
                    val repository = blockRepository
                        ?: throw IllegalStateException("Block storage is unavailable.")
                    repository.updateBlock(
                        BlockEntity(id = block.id, name = newName, pixels = block.pixels)
                    )
                },
                onDeleteBlock = { block: Block ->
                    val repository = blockRepository
                        ?: throw IllegalStateException("Block storage is unavailable.")
                    repository.deleteBlock(
                        BlockEntity(id = block.id, name = block.name, pixels = block.pixels)
                    )
                }
            )
        }
    }
}


@Composable
fun GalleryScreen(
    blocks: List<Block>,
    //waiting on engy and alejandro to connect the drawing screen
    onNewBlock: () -> Unit,
    //waiting on jace to use the selected block in the world
    onBlockSelected: (Block) -> Unit,
    onBuild: () -> Unit,
    onDraw: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier,
    selectedBlockId: String? = null,
    onRenameBlock: suspend (Block, String) -> Unit = { _, _ -> },
    onDeleteBlock: suspend (Block) -> Unit = {}
) {
    var blockToRename by remember { mutableStateOf<Block?>(null) }
    var blockToDelete by remember { mutableStateOf<Block?>(null) }
    var renameText by remember { mutableStateOf("") }
    var actionError by remember { mutableStateOf<String?>(null) }
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    val blockCount: Int = blocks.size
    val countText = pluralStringResource(
        R.plurals.gallery_blocks_created,
        blockCount,
        blockCount
    )
    val renameEmptyError = stringResource(R.string.gallery_rename_empty)
    val renameFailureError = stringResource(R.string.gallery_rename_error)
    val deleteFailureError = stringResource(R.string.gallery_delete_error)
    val bodyStyle: TextStyle = TextStyle(
        fontFamily = BloopBodyFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = BloopDark
    )
    val galleryTypography = MaterialTheme.typography.copy(
        headlineSmall = TextStyle(
            fontFamily = BloopTitleFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp,
            color = BloopDark
        ),
        bodyMedium = bodyStyle,
        labelMedium = bodyStyle,
        labelLarge = TextStyle(
            fontFamily = BloopTitleFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = BloopDark
        )
    )

    MaterialTheme(typography = galleryTypography) {
        Scaffold(
            modifier = modifier,
            containerColor = BloopCream,
            contentColor = BloopDark,
            bottomBar = { GalleryNavigation(onBuild, onDraw) }
        ) { padding: PaddingValues ->
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.gallery_title),
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = countText,
                                modifier = Modifier.padding(top = 4.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = BloopGray
                            )
                        }
                        OutlinedButton(
                            onClick = onBackToHome,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(text = "\u2190", color = BloopDark)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.gallery_back),
                                color = BloopDark,
                                fontFamily = BloopBodyFont
                            )
                        }
                    }
                }
                items(blocks, key = { block: Block -> block.id }) { block: Block ->
                    BlockCard(
                        block = block,
                        isSelected = block.id == selectedBlockId,
                        onClick = { onBlockSelected(block) },
                        onRename = {
                            actionError = null
                            renameText = block.name
                            blockToRename = block
                        },
                        onDelete = {
                            actionError = null
                            blockToDelete = block
                        }
                    )
                }
                item { NewBlockCard(onNewBlock) }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    BloopMessage(blockCount)
                }
            }
        }
    }

    blockToRename?.let { block ->
        GalleryDialog(
            title = stringResource(R.string.gallery_rename_title),
            onDismiss = { blockToRename = null },
            content = {
                Text(
                    text = stringResource(R.string.gallery_rename_prompt, block.name),
                    style = MaterialTheme.typography.bodyMedium,
                    color = BloopDark
                )
                OutlinedTextField(
                    value = renameText,
                    onValueChange = {
                        renameText = it
                        actionError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(stringResource(R.string.gallery_block_name)) },
                    isError = actionError != null,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloopTeal,
                        focusedLabelColor = BloopTeal,
                        cursorColor = BloopDark
                    )
                )
                actionError?.let { error ->
                    Text(error, color = BloopCoral, style = MaterialTheme.typography.bodySmall)
                }
            },
            actions = {
                TextButton(onClick = { blockToRename = null }) {
                    Text(stringResource(R.string.common_cancel), color = BloopGray)
                }
                Button(
                    onClick = {
                        val newName = renameText.trim()
                        if (newName.isEmpty()) {
                            actionError = renameEmptyError
                        } else {
                            coroutineScope.launch {
                                try {
                                    onRenameBlock(block, newName)
                                    blockToRename = null
                                } catch (exception: CancellationException) {
                                    throw exception
                                } catch (exception: Exception) {
                                    actionError = renameFailureError
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BloopTeal)
                ) {
                    Text(stringResource(R.string.common_save), color = BloopDark)
                }
            }
        )
    }

    blockToDelete?.let { block ->
        GalleryDialog(
            title = stringResource(R.string.gallery_delete_title),
            onDismiss = { blockToDelete = null },
            content = {
                Text(
                    text = stringResource(R.string.gallery_delete_prompt, block.name),
                    style = MaterialTheme.typography.bodyMedium,
                    color = BloopDark
                )
                actionError?.let { error ->
                    Text(error, color = BloopCoral, style = MaterialTheme.typography.bodySmall)
                }
            },
            actions = {
                TextButton(onClick = { blockToDelete = null }) {
                    Text(stringResource(R.string.common_cancel), color = BloopGray)
                }
                Button(
                    onClick = {
                        coroutineScope.launch {
                            try {
                                onDeleteBlock(block)
                                blockToDelete = null
                            } catch (exception: CancellationException) {
                                throw exception
                            } catch (exception: Exception) {
                                actionError = deleteFailureError
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BloopCoral)
                ) {
                    Text(stringResource(R.string.common_delete), color = Color.White)
                }
            }
        )
    }
}


private fun Modifier.flatShadow(radius: Dp, depth: Dp): Modifier {
    return this.padding(bottom = depth).drawBehind {
        drawRoundRect(
            color = BloopLinen,
            topLeft = Offset(0f, depth.toPx()),
            size = size,
            cornerRadius = CornerRadius(radius.toPx())
        )
    }
}

@Composable
private fun BlockCard(
    block: Block,
    isSelected: Boolean,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val cardColor: Color = if (isSelected) BloopCreamDeep else Color.White
    var menuExpanded by remember(block.id) { mutableStateOf(false) }
    val actionsDescription = stringResource(R.string.gallery_actions_for, block.name)

    Box(
        modifier = Modifier.fillMaxWidth().flatShadow(radius = 16.dp, depth = 4.dp)
    ) {
        Card(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().semantics { selected = isSelected },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = cardColor,
                contentColor = BloopDark
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BlockArtwork(block)
                Text(
                    text = block.name,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Box(modifier = Modifier.align(Alignment.TopEnd)) {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.size(36.dp).semantics {
                    contentDescription = actionsDescription
                }
            ) {
                Text("⋮", color = BloopDark, fontSize = 22.sp)
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.gallery_rename), fontFamily = BloopBodyFont, color = BloopDark) },
                    onClick = {
                        menuExpanded = false
                        onRename()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.common_delete), fontFamily = BloopBodyFont, color = BloopCoral) },
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    }
                )
            }
        }
    }
}

@Composable
private fun GalleryDialog(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
    actions: @Composable RowScope.() -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = Color.White,
        titleContentColor = BloopDark,
        textContentColor = BloopDark,
        title = {
            Text(title, fontFamily = BloopTitleFont, fontSize = 22.sp, color = BloopDark)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                content = actions
            )
        },
        dismissButton = {}
    )
}

@Composable
private fun BlockArtwork(block: Block) {
    if (!block.isValid()) {
        return
    }
    val artworkDescription = stringResource(R.string.gallery_artwork_description, block.name)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(Color.White)
            .semantics {
                contentDescription = artworkDescription
            }
    ) {
        val cellWidth: Float = size.width / 8f
        val cellHeight: Float = size.height / 8f
        val emptyGap: Float = minOf(cellWidth, cellHeight) / 47f
        val emptyRadius: Float = minOf(cellWidth, cellHeight) * 4f / 47f

        for (row: Int in 0 until 8) {
            for (column: Int in 0 until 8) {
                val pixel: Int = block.pixels[row * 8 + column]
                val inset: Float = if (pixel == 0) emptyGap else 0f
                val radius: Float = if (pixel == 0) emptyRadius else 0f
                val pixelColor: Color = if (pixel == 0) BloopLinen else Color(pixel)

                drawRoundRect(
                    color = pixelColor,
                    topLeft = Offset(
                        column * cellWidth + inset,
                        row * cellHeight + inset
                    ),
                    size = Size(
                        cellWidth - inset * 2f,
                        cellHeight - inset * 2f
                    ),
                    cornerRadius = CornerRadius(radius)
                )
            }
        }
    }
}

@Composable
private fun NewBlockCard(onClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .aspectRatio(0.9f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .drawBehind {
                val borderWidth: Float = 2.dp.toPx()
                drawRoundRect(
                    color = BloopTeal,
                    topLeft = Offset(borderWidth / 2f, borderWidth / 2f),
                    size = Size(size.width - borderWidth, size.height - borderWidth),
                    cornerRadius = CornerRadius(16.dp.toPx()),
                    style = Stroke(
                        width = borderWidth,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(6.dp.toPx(), 4.dp.toPx())
                        )
                    )
                )
            }
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "+",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = stringResource(R.string.gallery_new_block),
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center
        )
    }
}

//temporary bloop messages
@Composable
private fun BloopMessage(blockCount: Int) {
    val message = stringResource(
        if (blockCount == 0) R.string.gallery_empty_message else R.string.gallery_ready_message
    )

    Row(
        modifier = Modifier.padding(top = 24.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.bloop),
            contentDescription = stringResource(R.string.gallery_bloop_description),
            modifier = Modifier.size(56.dp),
            contentScale = ContentScale.Fit
        )
        Surface(
            modifier = Modifier
                .weight(1f, fill = false)
                .flatShadow(radius = 14.dp, depth = 3.dp),
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            contentColor = BloopDark,
            shadowElevation = 0.dp
        ) {
            Text(
                text = message,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun GalleryNavigation(onBuild: () -> Unit, onDraw: () -> Unit) {
    NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
        NavigationBarItem(
            selected = false,
            onClick = onBuild,
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_build),
                    contentDescription = stringResource(R.string.gallery_build)
                )
            },
            label = {
                Text(stringResource(R.string.gallery_build), style = MaterialTheme.typography.bodyMedium)
            }
        )
        NavigationBarItem(
            selected = false,
            onClick = onDraw,
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_draw),
                    contentDescription = stringResource(R.string.gallery_draw)
                )
            },
            label = {
                Text(stringResource(R.string.gallery_draw), style = MaterialTheme.typography.bodyMedium)
            }
        )
        NavigationBarItem(
            selected = true,
            onClick = {},
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_blocks),
                    contentDescription = stringResource(R.string.gallery_title)
                )
            },
            label = {
                Text(stringResource(R.string.gallery_title), style = MaterialTheme.typography.bodyMedium)
            },
            colors = NavigationBarItemDefaults.colors(
                selectedTextColor = BloopDark,
                indicatorColor = Color.Transparent
            )
        )
    }
}
private fun sampleBlock(name: String, rows: List<String>): Block {
    val pixels: MutableList<Int> = mutableListOf<Int>()
    for (row: String in rows) {
        for (cell: Char in row) {
            val color: Int = when (cell) {
                'y' -> 0xFFFFD166.toInt()
                'r' -> 0xFFFF7A66.toInt()
                'b' -> 0xFFC98A5B.toInt()
                'd' -> 0xFF24324A.toInt()
                'g' -> 0xFF7CCB6B.toInt()
                'p' -> 0xFF6C8CFF.toInt()
                'c' -> 0xFFFFF3D6.toInt()
                else -> 0
            }
            pixels.add(color)
        }
    }
    return Block(id = name, name = name, pixels = pixels)
}

@Preview(showBackground = true, widthDp = 411, heightDp = 914)
@Composable
private fun GalleryScreenPreview() {
    var selectedBlockId: String? by rememberSaveable { mutableStateOf<String?>(null) }
    val blocks: List<Block> = listOf(
        sampleBlock("Pizza", listOf(
            "..yyyy..", ".yyyyyy.", ".yryyry.", "yyyyyyyy",
            "yyryyryy", "yyyyyyyy", "bbbbbbbb", "bbbbbbbb"
        )),
        sampleBlock("Cloud", listOf(
            "........", "........", "..ccc...", ".ccccc..",
            "cccccccc", "cccccccc", "..pppp..", "..pppp.."
        )),
        sampleBlock("Flower", listOf(
            "..rrrr..", ".rrrrrr.", ".rryyrr.", "..ryyr..",
            "...gg...", "..gggg..", "...gg...", "...gg..."
        )),
        sampleBlock("Brick", listOf(
            "bbbbbbbb", "bbbbbbbb", "bbddbbdd", "bbbbbbbb",
            "bbbbbbbb", "ddbbddbb", "bbbbbbbb", "bbbbbbbb"
        )),
        sampleBlock("Star", listOf(
            "...yy...", "...yy...", "yyyyyyyy", ".yyyyyy.",
            "..yyyy..", "..yyyy..", ".yy..yy.", ".y....y."
        )),
        sampleBlock("Heart", listOf(
            ".rr..rr.", "rrrrrrrr", "rrrrrrrr", ".rrrrrr.",
            "..rrrr..", "...rr...", "...rr...", "........"
        ))
    )

    BloopyBlocksTheme {
        GalleryScreen(
            blocks = blocks,
            onNewBlock = {},
            onBlockSelected = { block: Block -> selectedBlockId = block.id },
            onBuild = {},
            onDraw = {},
            onBackToHome = {},
            selectedBlockId = selectedBlockId
        )
    }
}

@Preview(showBackground = true, widthDp = 411, heightDp = 914)
@Composable
private fun EmptyGalleryScreenPreview() {
    BloopyBlocksTheme {
        GalleryScreen(
            blocks = emptyList<Block>(),
            onNewBlock = {},
            onBlockSelected = {},
            onBuild = {},
            onDraw = {},
            onBackToHome = {}
        )
    }
}
