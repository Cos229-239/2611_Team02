package com.example.bloopyblocks.world

import com.example.bloopyblocks.data.World
import com.example.bloopyblocks.data.WorldRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// A repository that starts with some saved worlds and really removes them on delete
private class ListWorldRepository(initial: List<World>) : WorldRepository {
    private val worlds = MutableStateFlow(initial)
    override val allWorlds: Flow<List<World>> = worlds
    override suspend fun insertWorld(world: World) {
        worlds.value = worlds.value.filter { it.id != world.id } + world
    }
    override suspend fun deleteWorld(world: World) {
        worlds.value = worlds.value.filter { it.id != world.id }
    }
}

private class DraftMemory : WorldDraftStore {
    var draft: List<String>? = null
    override fun load(): List<String>? = draft
    override fun save(cells: List<String>) { draft = cells }
}

// an 8x8 world with one block in the first cell
private fun world(id: String, name: String, block: String) =
    World(id = id, name = name, width = 8, height = 8, cells = List(64) { if (it == 0) block else "" })

@OptIn(ExperimentalCoroutinesApi::class)
class WorldMyWorldsTest {

    @Before
    fun setUp() { Dispatchers.setMain(UnconfinedTestDispatcher()) }

    @After
    fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun theViewModelListsTheSavedWorlds() {
        val vm = WorldViewModel(ListWorldRepository(listOf(world("a", "Beach", "grass"))))
        assertEquals(listOf("Beach"), vm.savedWorlds.value.map { it.name })
    }

    @Test
    fun openingAWorldShowsItsBlocksAndName() {
        val vm = WorldViewModel(ListWorldRepository(listOf(world("a", "Beach", "grass"))))
        vm.loadWorld("a")
        assertEquals("grass", vm.cells.value[0])
        assertEquals("Beach", vm.currentWorldName.value)
        assertEquals("a", vm.currentWorldId.value)
    }

    @Test
    fun openingAWorldAutosavesItAsTheDraft() {
        val store = DraftMemory()
        val vm = WorldViewModel(ListWorldRepository(listOf(world("a", "Beach", "grass"))), draftStore = store)
        vm.loadWorld("a")
        assertEquals("grass", store.draft?.get(0))
    }

    @Test
    fun openingAnUnknownWorldChangesNothing() {
        val vm = WorldViewModel(ListWorldRepository(listOf(world("a", "Beach", "grass"))))
        vm.selectBlock("sun")
        vm.onCellTapped(1, 0)
        vm.loadWorld("missing")
        assertEquals("sun", vm.cells.value[1])
        assertNull(vm.currentWorldId.value)
    }

    @Test
    fun deletingAWorldRemovesItFromTheList() {
        val repo = ListWorldRepository(listOf(world("a", "Beach", "grass"), world("b", "Castle", "brick")))
        val vm = WorldViewModel(repo)
        vm.deleteWorld("a")
        assertEquals(listOf("Castle"), vm.savedWorlds.value.map { it.name })
    }

    @Test
    fun deletingTheOpenWorldForgetsItsName() {
        val vm = WorldViewModel(ListWorldRepository(listOf(world("a", "Beach", "grass"))))
        vm.loadWorld("a")
        vm.deleteWorld("a")
        assertEquals("", vm.currentWorldName.value)
        assertNull(vm.currentWorldId.value)
    }

    @Test
    fun bloopLineDependsOnWhetherThereAreWorlds() {
        assertEquals(BLOOP_NO_WORLDS, myWorldsLine(0))
        assertEquals(BLOOP_PICK_WORLD, myWorldsLine(3))
    }

    @Test
    fun blockCountOnlyCountsFilledCells() {
        val w = World(id = "a", name = "x", cells = listOf("", "grass", "", "sun"))
        assertEquals(2, blockCount(w))
        assertTrue(blockCount(World()) == 0)
    }
}
