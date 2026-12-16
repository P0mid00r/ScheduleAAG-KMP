package com.pomidorka.scheduleaag.schedule

import com.pomidorka.scheduleaag.Strings
import com.pomidorka.scheduleaag.schedule.old.CollegeBuilding
import com.pomidorka.scheduleaag.utils.createHttpClient
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.datetime.LocalDate

class ArchiveSchedule {
    private val client = createHttpClient()

    suspend fun checkStatus(): Boolean {
        return runCatching {
            client.get("$BASE_URL/status").status.isSuccess()
        }.getOrDefault(false)
    }

    suspend fun findScheduleUrl(
        date: LocalDate,
        collegeBuilding: CollegeBuilding,
        scheduleType: ScheduleType
    ): String? {
        val level = getLevel(collegeBuilding, scheduleType)
        val url = "$BASE_URL?date=$date&level=$level"
        val response = client.get(url)
        return if (response.status == HttpStatusCode.OK) {
            response.body()
        } else null
    }

    private fun getLevel(collegeBuilding: CollegeBuilding, scheduleType: ScheduleType): Byte {
        val isDop = scheduleType == ScheduleType.ScheduleDop

        return when (collegeBuilding) {
            CollegeBuilding.First -> if (isDop) 10 else 1
            CollegeBuilding.Second -> if (isDop) 20 else 2
            CollegeBuilding.Third -> if (isDop) 30 else 3
            CollegeBuilding.OPC -> if (isDop) 35 else 5
        }
    }

    companion object {
        private const val BASE_URL = "${Strings.BASE_SERVER_URL}/archive-schedule"
    }
}