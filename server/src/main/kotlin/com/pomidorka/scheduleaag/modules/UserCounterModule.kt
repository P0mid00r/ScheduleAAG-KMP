package com.pomidorka.scheduleaag.modules

import com.pomidorka.scheduleaag.utils.PlatformType
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.*
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.LongAdder
import kotlin.time.Duration.Companion.milliseconds

fun Application.configureUserCounter() {
    val service = UserCounterService()

    routing {
        route("/user-counter") {
            put("/add") {
                val uuid = call.requireQueryParameter("uuid")
                val platform = call.requireQueryParameter("platform")
                val platformType = PlatformType.valueOf(platform)

                service.incrementUser(uuid, platformType)
                call.respond(status = HttpStatusCode.Created, "Uuid added")
            }

            get("/count") {
                call.respond(
                    message = service.statistics(),
                    status = HttpStatusCode.OK
                )
            }
        }
    }
}

private class UserCounterService {
    private val state = UserCounterState()
    private val setUsersUuid = ConcurrentHashMap.newKeySet<String>()
    private val scope = CoroutineScope(Dispatchers.Default)

    init {
        scope.launch {
            withContext(Dispatchers.Default) {
                while (isActive) {
                    val delayMs = millisUntilNextMidnight()
                    println("Следующая очистка статистики через ${delayMs / 1000 / 60} мин.")
                    delay(delayMs.milliseconds)

                    clearCounter()
                }
            }
        }
    }

    private fun millisUntilNextMidnight(zone: ZoneId = ZoneId.of("Asia/Barnaul")): Long {
        val now = ZonedDateTime.now(zone)
        val nextMidnight = now.toLocalDate()
            .plusDays(1)
            .atStartOfDay(zone)
        return Duration.between(now, nextMidnight).toMillis()
    }

    fun incrementUser(uuid: String, platformType: PlatformType) {
        val isContains = !setUsersUuid.add(uuid)
        if (isContains) return

        when (platformType) {
            PlatformType.WEB -> state.webCount.increment()
            PlatformType.Desktop -> state.desktopCount.increment()
            PlatformType.IOS -> state.iosCount.increment()
            PlatformType.Android -> state.androidCount.increment()
        }
    }

    fun statistics(): Map<String, Int> {
        val web = state.webCount.sum().toInt()
        val desktop = state.desktopCount.sum().toInt()
        val ios = state.iosCount.sum().toInt()
        val android = state.androidCount.sum().toInt()

        return mapOf(
            "web" to web,
            "desktop" to desktop,
            "ios" to ios,
            "android" to android,
            "total" to web + desktop + ios + android
        )
    }

    private fun clearCounter() {
        setUsersUuid.clear()
        state.reset()
    }
}

private data class UserCounterState(
    val webCount: LongAdder = LongAdder(),
    val desktopCount: LongAdder = LongAdder(),
    val iosCount: LongAdder = LongAdder(),
    val androidCount: LongAdder = LongAdder(),
) {
    fun reset() {
        webCount.reset()
        desktopCount.reset()
        iosCount.reset()
        androidCount.reset()
    }
}