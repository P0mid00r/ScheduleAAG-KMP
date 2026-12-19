package com.pomidorka.scheduleaag.utils

import com.pomidorka.scheduleaag.Strings
import com.pomidorka.scheduleaag.data.SettingsData
import com.pomidorka.scheduleaag.data.SettingsRepository
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

class UserCounterReporter {
    private val client = createHttpClient()

    suspend fun reportUserUuid() {
        val platform = currentPlatform()
        val isNotCreatedUuid = SettingsData.deviceUuid == null

        if (isNotCreatedUuid) {
            val uuid = createUuid()
            SettingsData.deviceUuid = uuid
            SettingsRepository.deviceUuid = uuid
        }

        var isReported = false

        for (i in 1..5) {
            if (!isReported) {
                runCatching {
                    isReported = client.put("$BASE_URL/add?uuid=${SettingsData.deviceUuid}&platform=${platform.type.name}").status.isSuccess()
                }
            } else break
            delay(20.seconds)
        }
    }

    private fun createUuid() = Uuid.random().toString()

    companion object {
        private const val BASE_URL = "${Strings.BASE_SERVER_URL}/user-counter"
    }
}