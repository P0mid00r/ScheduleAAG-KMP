package com.pomidorka.scheduleaag.schedule

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope

sealed class ScheduleType(val name: String) {
    data object Schedule : ScheduleType("Расписание")
    data object ScheduleDop : ScheduleType("Расписание ДОПов")

    companion object {
        val entries
            get() = listOf(Schedule, ScheduleDop)

        val Saver = object : Saver<MutableState<ScheduleType>, Int> {
            override fun SaverScope.save(value: MutableState<ScheduleType>): Int {
                return entries.indexOf(value.value)
            }

            override fun restore(value: Int): MutableState<ScheduleType> {
                return mutableStateOf(entries[value])
            }
        }
    }
}