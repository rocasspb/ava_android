package com.rocasspb.avaawaand.data

import com.rocasspb.avaawaand.api.GeocodingClient
import com.rocasspb.avaawaand.api.GeocodingFeature
import com.rocasspb.avaawaand.api.GeocodingResponse
import com.rocasspb.avaawaand.api.GeocodingService

data class PlaceResult(
    val id: String,
    val name: String,
    /** Rest of the hierarchy, e.g. "Tyrol, Austria"; empty if none. */
    val subtitle: String,
    val lat: Double,
    val lon: Double,
    /** [west, south, east, north] */
    val bbox: List<Double>? = null
)

/** Zoom that frames the place: fits its bbox when it has one, else a city-level default. */
fun PlaceResult.targetZoom(): Double {
    val b = bbox ?: return DEFAULT_PLACE_ZOOM
    val span = maxOf(b[2] - b[0], b[3] - b[1])
    if (span <= 0.0) return DEFAULT_PLACE_ZOOM
    return (kotlin.math.log2(360.0 / span) - 0.5).coerceIn(MIN_PLACE_ZOOM, MAX_PLACE_ZOOM)
}

const val DEFAULT_PLACE_ZOOM = 12.0
const val MIN_PLACE_ZOOM = 4.0
const val MAX_PLACE_ZOOM = 14.0

interface GeocodingRepository {
    /** Returns places matching a (partial) name; too-short queries return an empty list without a request. */
    suspend fun search(
        query: String,
        language: String,
        proximityLat: Double? = null,
        proximityLon: Double? = null
    ): List<PlaceResult>
}

const val MIN_QUERY_LENGTH = 2

/** Maps a geocoding response to places, dropping features without usable coordinates or name. */
fun GeocodingResponse.toPlaceResults(): List<PlaceResult> =
    features.mapIndexedNotNull { i, f -> f.toPlaceResult(i) }

internal fun GeocodingFeature.toPlaceResult(index: Int): PlaceResult? {
    val lon = center?.getOrNull(0)?.takeIf { it.isFinite() } ?: return null
    val lat = center.getOrNull(1)?.takeIf { it.isFinite() } ?: return null
    val full = placeName ?: text.orEmpty()
    val name = text?.takeIf { it.isNotBlank() } ?: full.substringBefore(',').trim()
    if (name.isEmpty()) return null
    val subtitle = if (full.startsWith(name)) full.removePrefix(name).trimStart(',', ' ') else full
    val box = bbox?.takeIf { it.size == 4 && it.all { v -> v.isFinite() } }
    return PlaceResult(id ?: "$lon,$lat,$index", name, subtitle, lat, lon, box)
}

class GeocodingRepositoryImpl(
    private val apiKey: String,
    private val service: GeocodingService = GeocodingClient.service
) : GeocodingRepository {
    override suspend fun search(
        query: String,
        language: String,
        proximityLat: Double?,
        proximityLon: Double?
    ): List<PlaceResult> {
        val q = query.trim()
        if (q.length < MIN_QUERY_LENGTH) return emptyList()
        val proximity = if (proximityLat != null && proximityLon != null) "$proximityLon,$proximityLat" else null
        return service.search(q, apiKey, language = language, proximity = proximity).toPlaceResults()
    }
}
