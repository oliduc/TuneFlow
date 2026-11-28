package com.tuneflow.feature.browse

/** Orders offered on the Albums screen, in the order they are displayed. */
enum class AlbumSort(val label: String) {
    RECENTLY_ADDED("Recent"),
    NAME("Name"),
    ARTIST("Artist"),
    YEAR_NEWEST("Newest"),
    YEAR_OLDEST("Oldest"),
    MOST_PLAYED("Most played"),
    LAST_PLAYED("Last played"),
    ;

    val showsYear: Boolean
        get() = this == YEAR_NEWEST || this == YEAR_OLDEST

    companion object {
        val DEFAULT = YEAR_NEWEST
    }
}
