// backend/src/main/kotlin/Routing.kt
package com.srihaas.marketwake

import services.MorningBriefService
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing

fun Application.configureRouting() {
    val morningBriefService = MorningBriefService()

    routing {
        get("/health") {
            call.respondText(
                """{"status":"ok","service":"MarketWake Backend","version":"0.1.0"}""",
                contentType = ContentType.Application.Json,
                status = HttpStatusCode.OK
            )
        }

        get("/morning-brief") {
            call.respond(morningBriefService.generate())
        }
    }
}