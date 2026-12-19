package com.pomidorka.scheduleaag.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import com.pomidorka.scheduleaag.data.SettingsData
import com.pomidorka.scheduleaag.schedule.ArchiveSchedule
import com.pomidorka.scheduleaag.schedule.ScheduleType
import com.pomidorka.scheduleaag.schedule.old.CollegeBuilding
import com.pomidorka.scheduleaag.ui.Green
import com.pomidorka.scheduleaag.ui.components.BackgroundCells
import com.pomidorka.scheduleaag.ui.components.GreenButton
import com.pomidorka.scheduleaag.ui.components.NavigationBar
import com.pomidorka.scheduleaag.ui.components.TopAppBar
import com.pomidorka.scheduleaag.ui.components.alertdialogs.*
import com.pomidorka.scheduleaag.ui.navigation.Route
import com.pomidorka.scheduleaag.utils.DateTime
import com.pomidorka.scheduleaag.utils.DateTime.convertMillisToDateRu
import com.pomidorka.scheduleaag.utils.DateTime.getLocalDateFromMillis
import com.pomidorka.scheduleaag.utils.DateTime.getMillisFromDate
import com.pomidorka.scheduleaag.utils.Log
import kotlinx.coroutines.launch

@Composable
fun ArchiveScheduleScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val archiveSchedule = ArchiveSchedule()
    val scope = rememberCoroutineScope()

    var isShowDatePicker by rememberSaveable { mutableStateOf(false) }
    var selectedDateMillis by rememberSaveable { mutableLongStateOf(DateTime.getCurrentMillis()) }

    var collegeBuilding: CollegeBuilding by rememberSaveable(saver = CollegeBuilding.Saver) { mutableStateOf(SettingsData.selectedCollegeBuilding) }
    var scheduleType: ScheduleType by rememberSaveable(saver = ScheduleType.Saver) { mutableStateOf(ScheduleType.Schedule) }

    var isConnected by rememberSaveable { mutableStateOf(false) }
    val checkConnectionLoadingDialogController = LoadingDialogController("Проверка соединения")
    val searchLoadingDialogController = LoadingDialogController("Поиск расписания")
    val notFoundErrorDialogController = ErrorDialogController(onConfirm = {
        it.hideDialog()
    })
    val errorDialogController = ErrorDialogController(onConfirm = {
        it.hideDialog()
        navController.popBackStack()
    })

    CalendarDialog(
        visible = isShowDatePicker,
        date = selectedDateMillis.getLocalDateFromMillis(),
        onDateSelected = {
            selectedDateMillis = it.getMillisFromDate()
            isShowDatePicker = false
        },
        onDismiss = {
            isShowDatePicker = false
        }
    )

    LoadingDialog(checkConnectionLoadingDialogController)
    LoadingDialog(searchLoadingDialogController)
    ErrorDialog(notFoundErrorDialogController)
    ErrorDialog(errorDialogController)

    LaunchedEffect(Unit) {
        if (!isConnected) {
            checkConnectionLoadingDialogController.showDialog()
            isConnected = archiveSchedule.checkStatus()
            checkConnectionLoadingDialogController.hideDialog()
            if (!isConnected) {
                errorDialogController.showDialog("Нету связи с сервером, попробуйте по позже!")
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = "Архив расписания",
                onBackClick = navController::popBackStack
            )
        },
        bottomBar = {
            Column {
                NavigationBar(
                    color = Green,
                )
            }
        }
    ) { paddings ->
        BackgroundCells(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .padding(paddings)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                GreenButton(
                    onClick = {
                        isShowDatePicker = true
                    },
                ) {
                    Text("Дата: ${selectedDateMillis.convertMillisToDateRu()}")
                }

                Box {
                    var expandedDropDownMenu by remember { mutableStateOf(false) }

                    GreenButton(
                        onClick = {
                            expandedDropDownMenu = true
                        },
                    ) {
                        Text("Корпус: ${collegeBuilding.name}")
                    }

                    DropdownMenu(
                        expanded = expandedDropDownMenu,
                        onDismissRequest = { expandedDropDownMenu = false },
                        containerColor = Color.White
                    ) {
                        DropdownMenu(
                            expanded = expandedDropDownMenu,
                            onDismissRequest = { expandedDropDownMenu = false },
                            containerColor = Color.White
                        ) {
                            for (building in CollegeBuilding.entries) {
                                DropdownMenuItem(
                                    text = { Text(collegeBuilding.name) },
                                    onClick = {
                                        collegeBuilding = building
                                        expandedDropDownMenu = false
                                    },
                                )
                            }
                        }
                    }
                }

                Box {
                    var expandedDropDownMenu by remember { mutableStateOf(false) }

                    GreenButton(
                        onClick = {
                            expandedDropDownMenu = true
                        },
                    ) {
                        Text("Вид: ${scheduleType.name}")
                    }

                    DropdownMenu(
                        expanded = expandedDropDownMenu,
                        onDismissRequest = { expandedDropDownMenu = false },
                        containerColor = Color.White
                    ) {
                        DropdownMenuItem(
                            text = { Text(ScheduleType.Schedule.name) },
                            onClick = {
                                scheduleType = ScheduleType.Schedule
                                expandedDropDownMenu = false
                            },
                        )

                        DropdownMenuItem(
                            text = { Text(ScheduleType.ScheduleDop.name) },
                            onClick = {
                                scheduleType = ScheduleType.ScheduleDop
                                expandedDropDownMenu = false
                            },
                        )
                    }
                }

                GreenButton(
                    modifier = Modifier,
                    onClick = {
                        scope.launch {
                            searchLoadingDialogController.showDialog()
                            val date = DateTime.getLocalDateTime(selectedDateMillis).date
                            val url = archiveSchedule.findScheduleUrl(
                                date = date,
                                collegeBuilding = collegeBuilding,
                                scheduleType = scheduleType,
                            )

                            searchLoadingDialogController.hideDialog()

                            if (url != null) {
                                if (url.endsWith(".pdf")) {
                                    Log.info("ArchiveScheduleScreen.kt") { "Архивное расписание: $url" }
                                    navController.navigate(Route.SchedulePdfViewerScreen(url))
                                } else {
                                    notFoundErrorDialogController.showDialog("Расписание с не поддерживаемым форматом файла")
                                }
                            } else {
                                notFoundErrorDialogController.showDialog("Расписание не найденно")
                            }
                        }
                    },
                ) {
                    Text(
                        text = "Открыть расписание"
                    )
                }
            }
        }
    }
}