package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BigDataReverseGeocodeDto(
    @Json(name = "latitude") val latitude: Double? = null,
    @Json(name = "longitude") val longitude: Double? = null,
    @Json(name = "city") val city: String? = null,
    @Json(name = "locality") val locality: String? = null,
    @Json(name = "principalSubdivision") val principalSubdivision: String? = null,
    @Json(name = "countryName") val countryName: String? = null,
    @Json(name = "countryCode") val countryCode: String? = null,
    @Json(name = "continent") val continent: String? = null,
    @Json(name = "localityInfo") val localityInfo: BigDataLocalityInfo? = null
)

@JsonClass(generateAdapter = true)
data class BigDataLocalityInfo(
    @Json(name = "administrative") val administrative: List<BigDataAdminItem>? = null,
    @Json(name = "informative") val informative: List<BigDataAdminItem>? = null
)

@JsonClass(generateAdapter = true)
data class BigDataAdminItem(
    @Json(name = "name") val name: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "order") val order: Int? = null
)

@JsonClass(generateAdapter = true)
data class NominatimReverseResponse(
    @Json(name = "display_name") val displayName: String? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "address") val address: NominatimAddress? = null
)

@JsonClass(generateAdapter = true)
data class NominatimAddress(
    @Json(name = "city") val city: String? = null,
    @Json(name = "town") val town: String? = null,
    @Json(name = "village") val village: String? = null,
    @Json(name = "municipality") val municipality: String? = null,
    @Json(name = "suburb") val suburb: String? = null,
    @Json(name = "county") val county: String? = null,
    @Json(name = "state") val state: String? = null,
    @Json(name = "region") val region: String? = null,
    @Json(name = "country") val country: String? = null,
    @Json(name = "country_code") val countryCode: String? = null,
    @Json(name = "body_of_water") val bodyOfWater: String? = null,
    @Json(name = "sea") val sea: String? = null,
    @Json(name = "bay") val bay: String? = null
)

@JsonClass(generateAdapter = true)
data class IpLocationDto(
    @Json(name = "latitude") val latitude: Double? = null,
    @Json(name = "longitude") val longitude: Double? = null,
    @Json(name = "city") val city: String? = null,
    @Json(name = "region") val region: String? = null,
    @Json(name = "country_name") val countryName: String? = null,
    @Json(name = "country") val country: String? = null,
    @Json(name = "lat") val lat: Double? = null,
    @Json(name = "lon") val lon: Double? = null
)

@JsonClass(generateAdapter = true)
data class OpenMeteoGeocodingResponse(
    @Json(name = "results") val results: List<OpenMeteoGeoResult>? = null
)

@JsonClass(generateAdapter = true)
data class OpenMeteoGeoResult(
    @Json(name = "id") val id: Long? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "latitude") val latitude: Double? = null,
    @Json(name = "longitude") val longitude: Double? = null,
    @Json(name = "country") val country: String? = null,
    @Json(name = "admin1") val admin1: String? = null
)
