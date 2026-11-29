package com.tuneflow.core.network.radio

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.JsonParseException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.radioDataStore by preferencesDataStore(name = "tuneflow_radio_stations")

/** The listener's own stations, in the order chosen, kept on the device. */
interface RadioStations {
    val stations: Flow<List<RadioStation>>

    suspend fun change(transform: (List<RadioStation>) -> List<RadioStation>)
}

class RadioStationsStore(private val context: Context) : RadioStations {
    override val stations: Flow<List<RadioStation>> =
        context.radioDataStore.data
            .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
            .map { it.stations() }

    override suspend fun change(transform: (List<RadioStation>) -> List<RadioStation>) {
        context.radioDataStore.edit { preferences ->
            preferences[KEY] = Gson().toJson(StoredStations(transform(preferences.stations())))
        }
    }

    private fun Preferences.stations(): List<RadioStation> = decodeStations(this[KEY])

    private companion object {
        val KEY = stringPreferencesKey("stations_json")
    }
}

internal data class StoredStations(val stations: List<RadioStation>? = null)

internal fun decodeStations(json: String?): List<RadioStation> =
    try {
        json?.let { Gson().fromJson(it, StoredStations::class.java) }?.stations.orEmpty().filter { it.streams.isNotEmpty() }
    } catch (_: JsonParseException) {
        emptyList()
    }
