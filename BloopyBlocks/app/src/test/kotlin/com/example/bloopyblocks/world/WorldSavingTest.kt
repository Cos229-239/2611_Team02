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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// A stand-in for the real Room and Firestore storage, it just remembers every world it is given
private class FakeWorldRepository : WorldRepository {
    val inserted = mutableListOf<World>()
    private val worlds = MutableStateFlow<List<World>>(emptyList())
    override val allWorlds: Flow<List<World>> = worlds

    override suspend fun insertWorld(world: World) {
        inserted.add(world)
        worlds.value = inserted.toList()
    }

    override suspend fun deleteWorld(world: World) {}
}

@OptIn(ExperimentalCoroutinesApi::class)
class WorldSavingTest {

    // saveWorld launches in viewModelScope, so the Main dispatcher is swapped for one that runs right away
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun saveWorld_storesThePlacedBlocksUnderTheName() {
        val repo = FakeWorldRepository()
        val vm = WorldViewModel(repo, WorldGrid(4, 4))
        vm.selectBlock("grass")
        vm.onCellTapped(0, 0)

        vm.saveWorld("My Castle")

        assertEquals(1, repo.inserted.size)
        assertEquals("My Castle", repo.inserted[0].name)
        assertEquals("grass", repo.inserted[0].cells[0])
        assertEquals("My Castle", vm.currentWorldName.value)
        assertNull(vm.saveError.value)
    }

    @Test
    fun saveWorld_blankName_savesNothingAndSetsAnError() {
        val repo = FakeWorldRepository()
        val vm = WorldViewModel(repo, WorldGrid(4, 4))

        vm.saveWorld("   ")

        assertTrue(repo.inserted.isEmpty())
        assertNotNull(vm.saveError.value)
    }

    @Test
    fun saveWorld_twice_keepsTheSameWorldId() {
        val repo = FakeWorldRepository()
        val vm = WorldViewModel(repo, WorldGrid(4, 4))
        vm.selectBlock("grass")
        vm.onCellTapped(0, 0)
        vm.saveWorld("Beach")

        vm.onCellTapped(1, 0)
        vm.saveWorld("Beach")

        assertEquals(2, repo.inserted.size)
        assertEquals(repo.inserted[0].id, repo.inserted[1].id)
    }

    @Test
    fun saveWorld_withoutARepository_setsAnError() {
        val vm = WorldViewModel(null, WorldGrid(4, 4))

        vm.saveWorld("Beach")

        assertNotNull(vm.saveError.value)
    }
}
