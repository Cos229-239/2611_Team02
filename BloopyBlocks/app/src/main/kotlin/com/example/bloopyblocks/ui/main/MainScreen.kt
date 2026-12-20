package com.example.bloopyblocks.ui.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.bloopyblocks.Draw
import com.example.bloopyblocks.Gallery
import com.example.bloopyblocks.MyWorlds
import com.example.bloopyblocks.R
import com.example.bloopyblocks.World
import com.example.bloopyblocks.data.DefaultDataRepository
import com.example.bloopyblocks.ui.theme.BloopBodyFont
import com.example.bloopyblocks.ui.theme.BloopCream
import com.example.bloopyblocks.ui.theme.BloopDark
import com.example.bloopyblocks.ui.theme.BloopGrass
import com.example.bloopyblocks.ui.theme.BloopGray
import com.example.bloopyblocks.ui.theme.BloopIconGray
import com.example.bloopyblocks.ui.theme.BloopSky
import com.example.bloopyblocks.ui.theme.BloopTeal
import com.example.bloopyblocks.ui.theme.BloopTitleFont
import com.example.bloopyblocks.ui.theme.BloopyBlocksTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.bloopyblocks.BloopyBlocksApplication
import com.example.bloopyblocks.Settings
import com.example.bloopyblocks.data.Block
import com.example.bloopyblocks.data.BlockRepository
import com.example.bloopyblocks.data.local.BlockEntity
import com.example.bloopyblocks.ui.world.WorldGridView
import com.example.bloopyblocks.ui.world.sampleBlocks
import com.example.bloopyblocks.world.PrefsWorldDraftStore

@Composable
fun MainScreen(
    onItemClick: (NavKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current.applicationContext
    val appContainer = (context as BloopyBlocksApplication).appContainer
    // the world the kid is building right now, saved on the phone by the World screen
    val worldCells = remember { PrefsWorldDraftStore(context).load() }
    var repository by remember {
        mutableStateOf<BlockRepository?>(null)
    }
    var authError by remember {
        mutableStateOf<String?>(null)
    }
    LaunchedEffect(Unit) {
        try {
            repository = appContainer.getBlockRepository()
        } catch (exception: Exception) {
            authError = exception.message
        }
    }
    val currentRepository = repository
    when {
        authError != null -> {
            Text(stringResource(R.string.main_repository_error))
        }

        currentRepository == null -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        else -> {
            val viewModel: MainScreenViewModel = viewModel {
                MainScreenViewModel(currentRepository)
            }

            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            when (val state = uiState) {
                MainScreenUiState.Loading -> {
                    Box(
                        modifier = modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is MainScreenUiState.Success -> {
                    MainScreen(data = state.data, worldCells = worldCells, modifier = modifier, onItemClick = onItemClick)
                }

                is MainScreenUiState.Error -> {
                    Text(stringResource(R.string.main_loading_error))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainScreen(
    data: List<BlockEntity>,
    modifier: Modifier = Modifier,
    onItemClick: (NavKey) -> Unit = {},
    // the cells of the kid's current world, or null if they haven't built yet
    worldCells: List<String>? = null
) {
    val worldDescription = stringResource(R.string.main_world_accessibility)
    Scaffold(
        modifier = modifier,
        containerColor = backgroundColor(),
        bottomBar = {
            NavigationBar(containerColor = cardColor(), tonalElevation = 0.dp) {
                NavigationBarItem(
                    selected = false,
onClick = {onItemClick(World) },
                    icon = { Icon(painterResource(R.drawable.ic_build), contentDescription = stringResource(R.string.gallery_build)) },
                    label = { Text(stringResource(R.string.gallery_build), fontFamily = BloopBodyFont) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { onItemClick(Draw) },
                    icon = { Icon(painterResource(R.drawable.ic_draw), contentDescription = stringResource(R.string.gallery_draw)) },
                    label = { Text(stringResource(R.string.gallery_draw), fontFamily = BloopBodyFont) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { onItemClick(Gallery) },
                    icon = { Icon(painterResource(R.drawable.ic_blocks), contentDescription = stringResource(R.string.gallery_title)) },
                    label = { Text(stringResource(R.string.gallery_title), fontFamily = BloopBodyFont) }
                )
            }
        },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.app_name), fontFamily = BloopTitleFont) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = backgroundColor(),
                    titleContentColor = textColor()
                ),
                // gear on the top right, opens the settings screen
                actions = {
                    IconButton(onClick = { onItemClick(Settings) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_settings),
                            contentDescription = stringResource(R.string.settings_title),
                            tint = textColor()
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        // App Content

        Column(
            modifier = Modifier.padding(innerPadding).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.main_world),
                fontSize = 28.sp,
                fontFamily = BloopTitleFont,
                fontWeight = FontWeight.SemiBold,
                color = textColor(),
                modifier = Modifier.padding(24.dp, 16.dp)
            )
            Text(
                // shows how many blocks are saved, or asks to draw the first one
                text = when (data.size) {
                    0 -> stringResource(R.string.main_first_block)
                    else -> androidx.compose.ui.res.pluralStringResource(R.plurals.main_blocks_count, data.size, data.size)
                },
                fontSize = 14.sp,
                fontFamily = BloopBodyFont,
                color = BloopGray,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Box(
                modifier = Modifier
                  .padding(horizontal = 24.dp)
                  .fillMaxWidth()
                  .height(180.dp)
                  .clip(RoundedCornerShape(20.dp))
                  .background(BloopSky),
                contentAlignment = Alignment.BottomCenter
            ) {


                    // the kid's world if they've built something, otherwise the empty sky and grass
                    if (worldCells != null && worldCells.any { it.isNotEmpty() }) {
                        // the kid's drawn blocks plus the ready-made ones, so every placed block can be found
                        val allBlocks = data
                            .filter { it.pixels.size == 64 }
                            .map { Block(id = it.id, name = it.name, pixels = it.pixels) } + sampleBlocks
                        WorldGridView(
                            cells = worldCells,
                            width = 8,
                            height = worldCells.size / 8,
                            blocks = allBlocks.associateBy { it.id },
                            // tapping the world opens World so the kid can keep building
                            onCellTapped = { _, _ -> onItemClick(World) },
                            modifier = Modifier
                                .fillMaxHeight()
                                .semantics { contentDescription = worldDescription }
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .background(BloopGrass)
                        )
                    }

            }
            Row(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.bloop),
                    contentDescription = stringResource(R.string.gallery_bloop_description),
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = stringResource(R.string.main_bloop_message),
                    fontSize = 13.sp,
                    fontFamily = BloopBodyFont,
                    color = textColor(),
                    modifier = Modifier
                      .padding(start = 12.dp)
                      .clip(RoundedCornerShape(12.dp))
                        .background(cardColor())
                      .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            Button(
                modifier = Modifier
                  .padding(horizontal = 24.dp)
                  .fillMaxWidth()
                  .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BloopTeal),
                onClick = { onItemClick(World) }
            ) {
                Text(stringResource(R.string.main_keep_building), fontFamily = BloopTitleFont)
            }
            Box(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .height(55.dp)
            ){
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .offset(y = 3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(BloopTeal)
                )
                Button(
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors= ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = BloopDark
                    ),
                    onClick={onItemClick(Draw)}
                ){
                    Text(stringResource(R.string.main_draw_block), fontFamily = BloopTitleFont)
                }

            }
            Button(
                modifier = Modifier
                  .padding(horizontal = 24.dp)
                  .fillMaxWidth()
                  .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BloopTeal),
                onClick = { onItemClick(Gallery) }
            ) {
                Text(stringResource(R.string.gallery_title), fontFamily = BloopTitleFont)
            }
            // opens the list of saved worlds, same look as Draw a Block
            Box(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .height(55.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .offset(y = 3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(BloopTeal)
                )
                Button(
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = BloopDark
                    ),
                    onClick = { onItemClick(MyWorlds) }
                ) {
                    Text(stringResource(R.string.worlds_title), fontFamily = BloopTitleFont)
                }
            }

            // TODO: Extend app UI with more Jetpack Compose UI elements here

        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.main_hello, name),
        modifier = modifier.padding(16.dp, 16.dp),
        style = MaterialTheme.typography.bodyLarge
    )
}

// dark colors for Home, used when the theme is dark
private val DarkBackground = Color(0xFF1E2433)
private val DarkCard = Color(0xFF2C3345)
private val DarkText = Color(0xFFF5F1E8)

// each one checks if the app is dark right now and gives the right color
@Composable
private fun backgroundColor() = if (isSystemInDarkTheme()) DarkBackground else BloopCream

@Composable
private fun cardColor() = if (isSystemInDarkTheme()) DarkCard else Color.White

@Composable
private fun textColor() = if (isSystemInDarkTheme()) DarkText else BloopDark


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MainScreenPreview() {
    BloopyBlocksTheme { MainScreen(emptyList()) }
}

