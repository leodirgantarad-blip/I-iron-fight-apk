package com.ironfight.server.regions

import kotlinx.serialization.Serializable

@Serializable
data class RegionInfo(
    val code: String,
    val name: String,
    val online: Boolean,
    val datacenter: String
)

/** Katalog region. Hanya region milik server ini (REGION) yang online. */
object RegionCatalog {
    private val known = listOf(
        Triple("ASIA", "Asia", "Singapore"),
        Triple("US", "United States", "Virginia"),
        Triple("EU", "Europe", "Frankfurt"),
        Triple("OCE", "Oceania", "Sydney")
    )

    fun list(ownRegion: String): List<RegionInfo> = known.map { (code, name, dc) ->
        RegionInfo(code = code, name = name, online = code == ownRegion, datacenter = dc)
    }
}
