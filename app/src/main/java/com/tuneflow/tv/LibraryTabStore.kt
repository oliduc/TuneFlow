package com.tuneflow.tv

import android.content.Context

/** Remembers the view of the library shown last, from one start of the application to the next. */
internal class LibraryTabStore(context: Context) {
    private val preferences = context.getSharedPreferences("tuneflow_library", Context.MODE_PRIVATE)

    fun load(): LibraryTab = LibraryTab.entries.firstOrNull { it.name == preferences.getString(KEY, null) } ?: LibraryTab.Albums

    fun save(tab: LibraryTab) {
        preferences.edit().putString(KEY, tab.name).apply()
    }

    private companion object {
        const val KEY = "tab"
    }
}
