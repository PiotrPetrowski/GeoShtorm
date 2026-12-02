package com.example.ui.components

import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.MapTileIndex

enum class MapLayerType(
    val labelRu: String,
    val iconEmoji: String
) {
    GOOGLE_HYBRID("Google Спутник (с домами)", "🛰️"),
    GOOGLE_STREETS("Карта с домами и улицами", "🏙️"),
    ESRI_SATELLITE("Esri Спутник HD", "🌍"),
    OSM_MAPNIK("OSM Стандарт", "🗺️")
}

object MarineMapLayers {

    val GOOGLE_HYBRID_SATELLITE = object : OnlineTileSourceBase(
        "GoogleHybrid",
        0, 20, 256, ".jpg",
        arrayOf(
            "https://mt0.google.com/vt/lyrs=y&hl=ru",
            "https://mt1.google.com/vt/lyrs=y&hl=ru",
            "https://mt2.google.com/vt/lyrs=y&hl=ru",
            "https://mt3.google.com/vt/lyrs=y&hl=ru"
        )
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            val zoom = MapTileIndex.getZoom(pMapTileIndex)
            val x = MapTileIndex.getX(pMapTileIndex)
            val y = MapTileIndex.getY(pMapTileIndex)
            val baseUrl = baseUrl
            return "$baseUrl&x=$x&y=$y&z=$zoom"
        }
    }

    val GOOGLE_STREETS_BUILDINGS = object : OnlineTileSourceBase(
        "GoogleStreets",
        0, 20, 256, ".png",
        arrayOf(
            "https://mt0.google.com/vt/lyrs=m&hl=ru",
            "https://mt1.google.com/vt/lyrs=m&hl=ru",
            "https://mt2.google.com/vt/lyrs=m&hl=ru",
            "https://mt3.google.com/vt/lyrs=m&hl=ru"
        )
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            val zoom = MapTileIndex.getZoom(pMapTileIndex)
            val x = MapTileIndex.getX(pMapTileIndex)
            val y = MapTileIndex.getY(pMapTileIndex)
            val baseUrl = baseUrl
            return "$baseUrl&x=$x&y=$y&z=$zoom"
        }
    }

    val ESRI_SATELLITE = object : OnlineTileSourceBase(
        "EsriSatellite",
        0, 19, 256, ".jpg",
        arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/")
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            val zoom = MapTileIndex.getZoom(pMapTileIndex)
            val x = MapTileIndex.getX(pMapTileIndex)
            val y = MapTileIndex.getY(pMapTileIndex)
            return "$baseUrl$zoom/$y/$x"
        }
    }

    val OSM_MAPNIK = org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK
}
