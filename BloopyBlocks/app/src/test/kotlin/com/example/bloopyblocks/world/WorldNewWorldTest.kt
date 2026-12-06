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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Remembers every world it is given, like the fake in the saving tests
private class RecordingWorldRepository : WorldRepository {
    val inserted = mutableListOf<World>()
    private val worlds = MutableStateFlow<List<World>>(emptyList())
    override val allWorlds: Flow<List<World>> = worlds

    override suspend fun insertWorld(world: World) {
        inserted.add(world)
        worlds.value = inserted.toList()
    }

    override suspend fun deleteWorld(world: World) {}
}

// Keeps the autosaved draft in memory
private class MemoryDraftStore : WorldDraftStore {
    var draft: List<String>? = null
    override fun load(): List<String>? = draft
    override fun save(cells: List<String>) { draft = cells }
}

@OptIn(ExperimentalCoroutinesApi::class)
class WorldNewWorldTest {

    @Before
    fun setUp() { Dispatchers.setMain(UnconfinedTestDispatcher()) }

    @After
    fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun clearEmptiesEveryCell() {
        val grid = WorldGrid(2, 2)
        grid.place(0, 0, "a")
        grid.place(1, 1, "b")
        assertTrue(grid.clear())
        assertTrue(grid.snapshot().all { it.isEmpty() })
    }

    @Test
    fun clearOnAnEmptyGridChangesNothing() {
        val grid = WorldGrid(2, 2)
        assertFalse(grid.clear())
        assertFalse(grid.undo())
    }

    @Test
    fun undoBringsTheClearedWorldBack() {
        val vm = WorldViewModel(grid = WorldGrid(4, 4))
        vm.selectBlock("grass")
        vm.onCellTapped(0, 0)
        vm.onCellTapped(1, 0)
        vm.newWorld()
        assertTrue(vm.cells.value.all { it.isEmpty() })
        vm.undo()
        assertEquals("grass", vm.cells.value[0])
        assertEquals("grass", vm.cells.value[1])
    }

    @Test
    fun newWorldAutosavesTheEmptyGrid() {
        val store = MemoryDraftStore()
        val vm = WorldViewModel(grid = WorldGrid(4, 4), draftStore = store)
        vm.selectBlock("grass")
        vm.onCellTapped(0, 0)
        vm.newWorld()
        assertTrue(store.draft!!.all { it.isEmpty() })
    }

    @Test
    fun savingAfterNewWorldMakesANewWorldNotAnOverwrite() {
        val repo = RecordingWorldRepository()
        val vm = WorldViewModel(repo, WorldGrid(4, 4))
        vm.selectBlock("grass")
        vm.onCellTapped(0, 0)
        vm.saveWorld("First")

        vm.newWorld()
        assertEquals("", vm.currentWorldName.value)
        assertNull(vm.currentWorldId.value)

        vm.onCellTapped(1, 1)
        vm.saveWorld("Second")

        assertEquals(2, repo.inserted.size)
        assertNotEquals(repo.inserted[0].id, repo.inserted[1].id)
    }
}
