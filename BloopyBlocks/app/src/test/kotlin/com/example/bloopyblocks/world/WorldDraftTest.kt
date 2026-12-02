package com.example.bloopyblocks.world

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Keeps the draft in memory so the tests don't need a phone
private class FakeDraftStore(var draft: List<String>? = null) : WorldDraftStore {
    override fun load(): List<String>? = draft
    override fun save(cells: List<String>) { draft = cells }
}

class WorldDraftTest {

    @Test
    fun placingABlockAutosavesTheDraft() {
        val store = FakeDraftStore()
        val vm = WorldViewModel(grid = WorldGrid(4, 4), draftStore = store)
        vm.selectBlock("blk_1")
        vm.onCellTapped(1, 1)
        assertEquals("blk_1", store.draft?.get(1 * 4 + 1))
    }

    @Test
    fun aNewViewModelGetsTheDraftBack() {
        val store = FakeDraftStore()
        val first = WorldViewModel(grid = WorldGrid(4, 4), draftStore = store)
        first.selectBlock("blk_1")
        first.onCellTapped(2, 0)
        // leaving the screen throws the first view model away, a new one opens
        val second = WorldViewModel(grid = WorldGrid(4, 4), draftStore = store)
        assertEquals("blk_1", second.cells.value[2])
    }

    @Test
    fun undoIsAutosavedToo() {
        val store = FakeDraftStore()
        val vm = WorldViewModel(grid = WorldGrid(4, 4), draftStore = store)
        vm.selectBlock("blk_1")
        vm.onCellTapped(0, 0)
        vm.undo()
        assertEquals("", store.draft?.get(0))
    }

    @Test
    fun aDraftThatDoesNotFitTheGridIsIgnored() {
        val store = FakeDraftStore(draft = listOf("blk_1", "blk_2"))
        val vm = WorldViewModel(grid = WorldGrid(4, 4), draftStore = store)
        assertTrue(vm.cells.value.all { it.isEmpty() })
    }

    @Test
    fun noDraftStoreStillWorks() {
        val vm = WorldViewModel(grid = WorldGrid(4, 4))
        vm.selectBlock("blk_1")
        vm.onCellTapped(0, 0)
        assertEquals("blk_1", vm.cells.value[0])
    }

    @Test
    fun loadRejectsTheWrongSizeAndClearsUndo() {
        val grid = WorldGrid(2, 2)
        grid.place(0, 0, "blk_1")
        assertFalse(grid.load(listOf("a")))
        assertTrue(grid.load(listOf("a", "", "", "b")))
        assertFalse(grid.undo())
        assertEquals("b", grid.get(1, 1))
    }

    @Test
    fun encodeAndDecodeKeepEmptyCells() {
        val cells = listOf("", "blk_1", "", "")
        assertEquals(cells, decodeDraft(encodeDraft(cells)))
    }
}
