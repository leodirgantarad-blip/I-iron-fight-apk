package com.ironfight.server.regions

import io.ktor.server.application.*
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get

fun Route.regionRoutes(ownRegion: String) {
    get("/regions") {
        call.respond(RegionCatalog.list(ownRegion))
    }
}
