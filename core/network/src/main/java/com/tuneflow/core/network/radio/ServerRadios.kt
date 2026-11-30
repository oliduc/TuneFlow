package com.tuneflow.core.network.radio

import com.tuneflow.core.network.InternetRadioDto

private val WEB_ADDRESS = Regex("(?i)https?://.+")

/** The stations of a music server as the listener keeps them; entries without an address are left out. */
fun serverRadioStations(radios: List<InternetRadioDto>): List<RadioStation> =
    radios.mapNotNull { radio ->
        val address = radio.streamUrl?.trim()?.takeIf(WEB_ADDRESS::matches) ?: return@mapNotNull null
        RadioStation(
            id = radioStationId(address),
            name = radio.name?.trim()?.ifEmpty { null } ?: address,
            streams = listOf(radioStream(address)),
            homepage = radio.homePageUrl?.trim()?.takeIf(WEB_ADDRESS::matches),
        )
    }
