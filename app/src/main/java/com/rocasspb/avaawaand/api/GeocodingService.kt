package com.rocasspb.avaawaand.api

import com.rocasspb.avaawaand.utils.AvalancheConfig
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** MapTiler Geocoding (forward, autocomplete). Response is GeoJSON-like; only the used fields are mapped. */
interface GeocodingService {
    @GET("geocoding/{query}.json")
    suspend fun search(
        @Path("query") query: String,
        @Query("key") key: String,
        @Query("autocomplete") autocomplete: Boolean = true,
        @Query("limit") limit: Int = 8,
        @Query("language") language: String? = null,
        @Query("proximity") proximity: String? = null
    ): GeocodingResponse
}

@Serializable
data class GeocodingResponse(val features: List<GeocodingFeature> = emptyList())

@Serializable
data class GeocodingFeature(
    val id: String? = null,
    val text: String? = null,
    @SerialName("place_name") val placeName: String? = null,
    /** [lon, lat] */
    val center: List<Double>? = null,
    /** [west, south, east, north] */
    val bbox: List<Double>? = null
)

object GeocodingClient {
    private const val BASE_URL = "https://api.maptiler.com/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(AvalancheConfig.json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    val service: GeocodingService by lazy { retrofit.create(GeocodingService::class.java) }
}
