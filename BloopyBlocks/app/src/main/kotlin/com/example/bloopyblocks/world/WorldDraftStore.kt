package com.example.bloopyblocks.world

import android.content.Context

// Where the world you're building is kept between screens and app restarts.
// It stays on the phone only: no name, nothing goes to Firestore.
interface WorldDraftStore {
    // The last saved draft, or null if there isn't one
    fun load(): List<String>?
    fun save(cells: List<String>)
}

// One cell per line. An empty cell is an empty line, so the count always matches the grid
fun encodeDraft(cells: List<String>): String = cells.joinToString("\n")

fun decodeDraft(text: String): List<String> = text.split("\n")

// The real store, backed by the phone's small key-value storage (SharedPreferences)
class PrefsWorldDraftStore(context: Context) : WorldDraftStore {
    private val prefs =
        context.applicationContext.getSharedPreferences("world_draft", Context.MODE_PRIVATE)

    override fun load(): List<String>? = prefs.getString(KEY, null)?.let(::decodeDraft)

    override fun save(cells: List<String>) {
        prefs.edit().putString(KEY, encodeDraft(cells)).apply()
    }

    private companion object { const val KEY = "cells" }
}
