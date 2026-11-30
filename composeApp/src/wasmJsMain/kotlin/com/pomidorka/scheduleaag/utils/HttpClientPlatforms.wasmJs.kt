package com.pomidorka.scheduleaag.utils

import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders

actual fun createHttpClient(): HttpClient = HttpClient(Js) {
    install(HttpTimeout) {
        requestTimeoutMillis = 4000L
    }

    install(DefaultRequest) {
        header(HttpHeaders.CacheControl, "no-store, no-cache, must-revalidate")
        header(HttpHeaders.Pragma, "no-cache")
    }
}