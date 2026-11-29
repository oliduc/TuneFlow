package com.tuneflow.core.network.radio

/** The changes made to the listener's own list of stations. */
object RadioStationList {
    /** Adds the stations not listed yet, at the end. */
    fun add(
        current: List<RadioStation>,
        added: List<RadioStation>,
    ): List<RadioStation> =
        added.fold(current) { list, station ->
            if (station.streams.isEmpty() || list.any { it.matches(station) }) list else list + station
        }

    fun remove(
        current: List<RadioStation>,
        station: RadioStation,
    ): List<RadioStation> = current.filterNot { it.matches(station) }

    /** Moves a station [step] places further down, or up when negative. */
    fun move(
        current: List<RadioStation>,
        id: String,
        step: Int,
    ): List<RadioStation> {
        val from = current.indexOfFirst { it.id == id }
        if (from < 0) return current
        val to = (from + step).coerceIn(0, current.lastIndex)
        return current.toMutableList().apply { add(to, removeAt(from)) }
    }

    fun update(
        current: List<RadioStation>,
        id: String,
        change: (RadioStation) -> RadioStation,
    ): List<RadioStation> = current.map { if (it.id == id) change(it) else it }
}
