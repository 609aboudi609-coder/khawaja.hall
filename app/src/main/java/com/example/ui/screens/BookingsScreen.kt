package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.DeviceEntity
import com.example.data.local.ReservationStatus
import com.example.ui.KhawajaUiState
import com.example.ui.KhawajaViewModel
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonBusy
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.SteelBlue
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceSlate
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tabular
import com.example.util.Formatters

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookingsScreen(
    uiState: KhawajaUiState,
    viewModel: KhawajaViewModel,
    modifier: Modifier = Modifier,
) {
    val todayKey = remember { Formatters.todayDateKey() }
    var selectedDateFilter by remember { mutableStateOf("UPCOMING") }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filtered = remember(uiState.reservations, selectedDateFilter, todayKey) {
        when (selectedDateFilter) {
            "TODAY" -> uiState.reservations.filter { it.dateKey == todayKey && it.status != ReservationStatus.CANCELLED }
            "ALL" -> uiState.reservations
            else -> uiState.reservations.filter { it.status == ReservationStatus.UPCOMING }
        }
    }

    Scaffold(
        containerColor = BgObsidian,
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = AmberWarn,
                contentColor = Color(0xFF1F1502),
                modifier = Modifier
                    .padding(bottom = 78.dp)
                    .testTag("add_booking_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "حجز جديد")
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("الحجوزات الذكية", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text(
                        text = "نظام منع التداخل يمنع برمجياً تسجيل حجزين متعارضين على نفس الجهاز",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedDateFilter == "UPCOMING",
                        onClick = { selectedDateFilter = "UPCOMING" },
                        label = { Text("القادمة (${uiState.reservations.count { it.status == ReservationStatus.UPCOMING }})") },
                    )
                    FilterChip(
                        selected = selectedDateFilter == "TODAY",
                        onClick = { selectedDateFilter = "TODAY" },
                        label = { Text("اليوم") },
                    )
                    FilterChip(
                        selected = selectedDateFilter == "ALL",
                        onClick = { selectedDateFilter = "ALL" },
                        label = { Text("الكل") },
                    )
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.CalendarMonth,
                        title = "لا توجد حجوزات",
                        description = "اضغط + لتسجيل حجز جهاز مع تحديد التاريخ والساعة والمدة والعربون.",
                    )
                }
            } else {
                items(filtered, key = { it.id }) { res ->
                    val (statusLabel, accent, bg) = when (res.status) {
                        ReservationStatus.UPCOMING -> Triple("قادم", AmberWarn, AmberContainer)
                        ReservationStatus.SEATED -> Triple("تم الدخول", EmeraldReady, EmeraldContainer)
                        else -> Triple("ملغي", CrimsonBusy, CrimsonContainer)
                    }
                    Surface(
                        color = SurfaceSlate,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(res.deviceName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(
                                        text = "الزبون: ${res.customerName}" + if (res.phone.isNotBlank()) " • ${res.phone}" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                    )
                                }
                                StatusPill(statusLabel, accent, bg)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(Icons.Rounded.Schedule, null, tint = SteelBlue, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = "${res.dateKey} • ${Formatters.formatTimeRange(res.startMinutesOfDay, res.durationMinutes)}",
                                        style = MaterialTheme.typography.labelMedium.tabular(),
                                        color = SteelBlue,
                                    )
                                }
                            }

                            if (res.depositSyp > 0L) {
                                Text(
                                    text = "العربون المدفوع: ${Formatters.formatSyp(res.depositSyp)}",
                                    style = MaterialTheme.typography.labelMedium.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = EmeraldReady,
                                )
                            }

                            if (res.notes.isNotBlank()) {
                                Text(res.notes, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (res.status == ReservationStatus.UPCOMING) {
                                    OutlinedButton(
                                        onClick = { viewModel.cancelReservation(res.id) },
                                        border = BorderStroke(1.dp, CrimsonBusy.copy(alpha = 0.5f)),
                                        shape = RoundedCornerShape(8.dp),
                                    ) {
                                        Icon(Icons.Rounded.Cancel, null, tint = CrimsonBusy, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("إلغاء", color = CrimsonBusy, style = MaterialTheme.typography.labelMedium)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = { viewModel.seatReservation(res) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldReady,
                                            contentColor = Color(0xFF041F17),
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("بدء الجلسة", style = MaterialTheme.typography.labelMedium)
                                    }
                                } else {
                                    IconButton(onClick = { viewModel.deleteReservation(res.id) }) {
                                        Icon(Icons.Rounded.Delete, "حذف", tint = TextMuted, modifier = Modifier.size(19.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(150.dp)) }
        }
    }

    if (showCreateDialog && uiState.devices.isNotEmpty()) {
        CreateBookingDialog(
            devices = uiState.devices,
            onDismiss = { showCreateDialog = false },
            onSave = { device, name, phone, dateKey, startMin, durMin, deposit, notes, onError ->
                viewModel.createReservation(device, name, phone, dateKey, startMin, durMin, deposit, notes) { res ->
                    res.onSuccess { showCreateDialog = false }
                        .onFailure { onError(it.message ?: "يوجد تعارض زمني مع حجز آخر") }
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateBookingDialog(
    devices: List<DeviceEntity>,
    onDismiss: () -> Unit,
    onSave: (
        device: DeviceEntity,
        name: String,
        phone: String,
        dateKey: String,
        startMin: Int,
        durMin: Int,
        deposit: Long,
        notes: String,
        onError: (String) -> Unit,
    ) -> Unit,
) {
    val today = remember { Formatters.todayDateKey() }
    val dateOptions = remember(today) {
        (0..4).map { offset -> Formatters.offsetDateKey(today, offset) }
    }
    var selectedDevice by remember { mutableStateOf(devices.first()) }
    var customerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var dateKey by remember { mutableStateOf(today) }
    var startHour by remember { mutableIntStateOf(((Formatters.currentMinutesOfDay() / 60) + 1).coerceAtMost(23)) }
    var startMinute by remember { mutableIntStateOf(0) }
    var durationMinutes by remember { mutableIntStateOf(60) }
    var depositText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var conflictError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = { Text("حجز جهاز جديد") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (conflictError != null) {
                    Surface(
                        color = CrimsonContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CrimsonBusy),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, null, tint = CrimsonBusy, modifier = Modifier.size(18.dp))
                            Text(conflictError!!, style = MaterialTheme.typography.bodySmall, color = CrimsonBusy)
                        }
                    }
                }

                Text("اختر الجهاز", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    devices.forEach { d ->
                        FilterChip(
                            selected = selectedDevice.id == d.id,
                            onClick = {
                                selectedDevice = d
                                conflictError = null
                            },
                            label = { Text(d.name, maxLines = 1) },
                        )
                    }
                }

                OutlinedTextField(customerName, { customerName = it }, label = { Text("اسم الزبون") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(phone, { phone = it }, label = { Text("الهاتف (اختياري)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())

                Text("اليوم", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    dateOptions.forEachIndexed { idx, dk ->
                        val label = when (idx) {
                            0 -> "اليوم"
                            1 -> "غداً"
                            else -> dk.takeLast(5)
                        }
                        FilterChip(
                            selected = dateKey == dk,
                            onClick = {
                                dateKey = dk
                                conflictError = null
                            },
                            label = { Text(label) },
                        )
                    }
                }

                // Hour & Minute steppers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("وقت البدء:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = {
                            startHour = (startHour + 23) % 24
                            conflictError = null
                        }) { Text("-س") }
                        Text(
                            text = Formatters.formatMinutesOfDay(startHour * 60 + startMinute),
                            style = MaterialTheme.typography.titleSmall.tabular(),
                            color = SteelBlue,
                        )
                        OutlinedButton(onClick = {
                            startHour = (startHour + 1) % 24
                            conflictError = null
                        }) { Text("+س") }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = startMinute == 0, onClick = { startMinute = 0; conflictError = null }, label = { Text(":00") })
                    FilterChip(selected = startMinute == 30, onClick = { startMinute = 30; conflictError = null }, label = { Text(":30") })
                }

                Text("المدة", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(60, 90, 120, 180).forEach { dur ->
                        FilterChip(
                            selected = durationMinutes == dur,
                            onClick = {
                                durationMinutes = dur
                                conflictError = null
                            },
                            label = { Text(if (dur % 60 == 0) "${dur / 60} س" else "$dur د") },
                        )
                    }
                }

                OutlinedTextField(
                    value = depositText,
                    onValueChange = { depositText = it.filter(Char::isDigit) },
                    label = { Text("العربون المدفوع (ل.س)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(notes, { notes = it }, label = { Text("ملاحظات (اختياري)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        selectedDevice,
                        customerName,
                        phone,
                        dateKey,
                        startHour * 60 + startMinute,
                        durationMinutes,
                        depositText.toLongOrNull() ?: 0L,
                        notes,
                    ) { msg -> conflictError = msg }
                },
                enabled = customerName.isNotBlank(),
            ) {
                Text("تأكيد الحجز")
            }
        },
    )
}
