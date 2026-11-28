package com.tuneflow.feature.browse

import android.content.Context

/** Remembers the order last chosen on the Albums screen. */
interface AlbumSortStore {
    fun load(): AlbumSort

    fun save(sort: AlbumSort)
}

class InMemoryAlbumSortStore(
    private var sort: AlbumSort = AlbumSort.DEFAULT,
) : AlbumSortStore {
    override fun load(): AlbumSort = sort

    override fun save(sort: AlbumSort) {
        this.sort = sort
    }
}

class SharedPreferencesAlbumSortStore(context: Context) : AlbumSortStore {
    private val preferences = context.getSharedPreferences("tuneflow_album_preferences", Context.MODE_PRIVATE)

    override fun load(): AlbumSort {
        val saved = preferences.getString(KEY_SORT, null)
        return AlbumSort.entries.firstOrNull { it.name == saved } ?: AlbumSort.DEFAULT
    }

    override fun save(sort: AlbumSort) {
        preferences.edit().putString(KEY_SORT, sort.name).apply()
    }

    private companion object {
        const val KEY_SORT = "album_sort"
    }
}
