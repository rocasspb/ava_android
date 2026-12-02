package com.rocasspb.avaawaand.data

import com.rocasspb.avaawaand.api.GeocodingResponse
import com.rocasspb.avaawaand.api.GeocodingService
import com.rocasspb.avaawaand.utils.AvalancheConfig
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GeocodingRepositoryTest {

    private val json = """
        {"type":"FeatureCollection","query":["innsb"],"features":[
          {"id":"place.1","text":"Innsbruck","place_name":"Innsbruck, Tyrol, Austria",
           "center":[11.39,47.27],"bbox":[11.3,47.2,11.5,47.3],"relevance":1},
          {"id":"place.2","text":"NoCenter","place_name":"NoCenter, X"},
          {"id":"poi.3","text":"Hut","place_name":"Hut","center":[10.0,46.0]}
        ]}
    """.trimIndent()

    private class FakeService(val response: GeocodingResponse) : GeocodingService {
        var calls = 0
        var lastQuery: String? = null
        var lastProximity: String? = null
        var lastLanguage: String? = null
        override suspend fun search(
            query: String, key: String, autocomplete: Boolean, limit: Int, language: String?, proximity: String?
        ): GeocodingResponse {
            calls++; lastQuery = query; lastProximity = proximity; lastLanguage = language
            return response
        }
    }

    @Test
    fun parsesResponseDroppingFeaturesWithoutCoordinates() {
        val response = AvalancheConfig.json.decodeFromString<GeocodingResponse>(json)
        val places = response.toPlaceResults()

        assertEquals(listOf("Innsbruck", "Hut"), places.map { it.name })
        val first = places[0]
        assertEquals("Tyrol, Austria", first.subtitle)
        assertEquals(47.27, first.lat, 0.0)
        assertEquals(11.39, first.lon, 0.0)
        assertEquals(listOf(11.3, 47.2, 11.5, 47.3), first.bbox)
        assertEquals("", places[1].subtitle)
        assertNull(places[1].bbox)
    }

    @Test
    fun searchSendsTrimmedQueryLanguageAndLonLatProximity() = runTest {
        val service = FakeService(GeocodingResponse())
        GeocodingRepositoryImpl("key", service).search(" Innsb ", "de", proximityLat = 47.0, proximityLon = 11.0)

        assertEquals("Innsb", service.lastQuery)
        assertEquals("de", service.lastLanguage)
        assertEquals("11.0,47.0", service.lastProximity)
    }

    @Test
    fun shortQueryDoesNotCallTheService() = runTest {
        val service = FakeService(GeocodingResponse())
        val result = GeocodingRepositoryImpl("key", service).search(" a ", "en")

        assertTrue(result.isEmpty())
        assertEquals(0, service.calls)
    }

    @Test
    fun targetZoomFitsBboxAndClamps() {
        fun place(bbox: List<Double>?) = PlaceResult("i", "n", "", 0.0, 0.0, bbox)
        assertEquals(DEFAULT_PLACE_ZOOM, place(null).targetZoom(), 0.0)
        assertEquals(DEFAULT_PLACE_ZOOM, place(listOf(1.0, 1.0, 1.0, 1.0)).targetZoom(), 0.0)
        // tiny bbox -> clamped to max; whole-world bbox -> clamped to min
        assertEquals(MAX_PLACE_ZOOM, place(listOf(0.0, 0.0, 0.0001, 0.0001)).targetZoom(), 0.0)
        assertEquals(MIN_PLACE_ZOOM, place(listOf(-180.0, -80.0, 180.0, 80.0)).targetZoom(), 0.0)
        // 0.2 deg span -> log2(1800) - 0.5 ~= 10.3
        assertEquals(10.3, place(listOf(11.3, 47.2, 11.5, 47.3)).targetZoom(), 0.1)
    }
}
