package com.srihaas.marketwake

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        configureHTTP()
        configureSerialization()
        configureMonitoring()
        configureRouting()
        configureStatusPages()
    }.start(wait = true)
}