package com.pomidorka.scheduleaag.schedule

sealed class ScheduleType(val name: String) {
    data object Schedule : ScheduleType("Расписание")
    data object ScheduleDop : ScheduleType("Расписание ДОПов")
}