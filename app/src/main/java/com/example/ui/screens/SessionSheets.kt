package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MoreTime
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BuffetCategory
import com.example.data.local.BuffetItemEntity
import com.example.data.local.DeviceEntity
import com.example.data.local.ReservationEntity
import com.example.data.local.SessionEntity
import com.example.data.local.SessionOrderEntity
import com.example.data.local.SettingsEntity
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberBorder
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonBusy
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.SteelBlue
import com.example.ui.theme.SteelContainer
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceSlate
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tabular
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StartSessionSheet(
    device: DeviceEntity,
    hourlyRate: Long,
    upcomingReservation: ReservationEntity?,
    onDismiss: () -> Unit,
    onStart: (customerName: String, plannedMinutes: Int?) -> Unit,
    onSeatReservation: (ReservationEntity) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var customerName by remember { mutableStateOf("") }
    var isTimedMode by remember { mutableStateOf(false) }
    var selectedPresetMinutes by remember { mutableIntStateOf(60) }
    var customMinutesText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceElevated,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = device.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = "سعر الساعة: ${Formatters.formatSyp(hourlyRate)}",
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = EmeraldReady,
                    )
                }
                StatusPill("فاضي", EmeraldReady, EmeraldContainer)
            }

            if (upcomingReservation != null) {
                Surface(
                    color = AmberContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AmberBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.EventSeat, null, tint = AmberWarn, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "يوجد حجز اليوم: ${upcomingReservation.customerName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AmberWarn,
                                )
                            }
                            Text(
                                text = Formatters.formatTimeRange(
                                    upcomingReservation.startMinutesOfDay,
                                    upcomingReservation.durationMinutes,
                                ) + if (upcomingReservation.depositSyp > 0) " • عربون ${Formatters.formatSyp(upcomingReservation.depositSyp)}" else "",
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = TextSecondary,
                            )
                        }
                        Button(
                            onClick = { onSeatReservation(upcomingReservation) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberWarn,
                                contentColor = Color(0xFF1F1502),
                            ),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text("تفعيل الحجز", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text("اسم الزبون أو الطاولة") },
                placeholder = { Text("مثال: أحمد / شباب 1") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("start_session_customer_input"),
            )

            Text(
                text = "نظام احتساب الوقت",
                style = MaterialTheme.typography.titleSmall,
                color = TextSecondary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilterChip(
                    selected = !isTimedMode,
                    onClick = { isTimedMode = false },
                    label = { Text("وقت مفتوح") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SteelContainer,
                        selectedLabelColor = SteelBlue,
                    ),
                    modifier = Modifier.weight(1f),
                )
                FilterChip(
                    selected = isTimedMode,
                    onClick = { isTimedMode = true },
                    label = { Text("وقت محدد (تنازلي)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AmberContainer,
                        selectedLabelColor = AmberWarn,
                    ),
                    modifier = Modifier.weight(1f),
                )
            }

            if (isTimedMode) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(30, 60, 90, 120, 180).forEach { min ->
                        val label = if (min >= 60 && min % 60 == 0) "${min / 60} س" else "$min د"
                        FilterChip(
                            selected = selectedPresetMinutes == min && customMinutesText.isBlank(),
                            onClick = {
                                selectedPresetMinutes = min
                                customMinutesText = ""
                            },
                            label = { Text(label) },
                        )
                    }
                }
                OutlinedTextField(
                    value = customMinutesText,
                    onValueChange = { customMinutesText = it.filter(Char::isDigit) },
                    label = { Text("أو مدة مخصصة بالدقائق") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                val finalMin = customMinutesText.toIntOrNull()?.takeIf { it > 0 } ?: selectedPresetMinutes
                val estimatedCost = ((finalMin / 60.0) * hourlyRate).toLong()
                Text(
                    text = "التكلفة التقديرية: ${Formatters.formatSyp(estimatedCost)} (مع تنبيه صوتي قبل 5 دقائق)",
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = AmberWarn,
                )
            }

            Button(
                onClick = {
                    val planned = if (isTimedMode) {
                        customMinutesText.toIntOrNull()?.takeIf { it > 0 } ?: selectedPresetMinutes
                    } else null
                    onStart(customerName, planned)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldReady,
                    contentColor = Color(0xFF041F17),
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_start_session_button"),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("بدء الجلسة الآن", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ManageSessionSheet(
    device: DeviceEntity,
    session: SessionEntity,
    orders: List<SessionOrderEntity>,
    buffetItems: List<BuffetItemEntity>,
    freeDevices: List<DeviceEntity>,
    settings: SettingsEntity,
    nowMs: Long,
    onDismiss: () -> Unit,
    onAddOrder: (BuffetItemEntity) -> Unit,
    onAdjustOrder: (orderId: Long, delta: Int) -> Unit,
    onExtend: (extraMinutes: Int) -> Unit,
    onTransfer: (DeviceEntity) -> Unit,
    onCloseSession: (asDebt: Boolean, phone: String, discountSyp: Long) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    var buffetFilter by remember { mutableStateOf("ALL") }
    var debtMode by remember { mutableStateOf(false) }
    var debtPhone by remember { mutableStateOf("") }
    var discountText by remember { mutableStateOf("") }

    val elapsedSec = ((nowMs - session.startTimeMs) / 1000L).coerceAtLeast(0L)
    val remainingSec = session.plannedDurationMinutes?.let { (it * 60L) - elapsedSec }
    val timeCharge = Formatters.calculateTimeChargeSyp(
        elapsedSeconds = elapsedSec,
        hourlyRateSyp = session.hourlyRateSnapshot,
        minBillingMinutes = settings.minBillingMinutes,
        roundingStepSyp = settings.roundingStepSyp,
    )
    val ordersTotal = orders.sumOf { it.unitPriceSyp * it.quantity }
    val discountSyp = discountText.toLongOrNull()?.coerceIn(0L, timeCharge + ordersTotal) ?: 0L
    val grandTotal = (timeCharge + ordersTotal - discountSyp).coerceAtLeast(0L)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceElevated,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = device.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = "الزبون: ${session.customerName} • بدأ ${Formatters.formatTimeOnly(session.startTimeMs)}",
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = TextSecondary,
                    )
                }
                val isExpired = remainingSec != null && remainingSec <= 0L
                val isSoon = remainingSec != null && remainingSec in 1..300L
                StatusPill(
                    label = when {
                        isExpired -> "انتهى"
                        isSoon -> "أوشك"
                        else -> "مشغول"
                    },
                    accentColor = if (isSoon) AmberWarn else CrimsonBusy,
                    containerColor = if (isSoon) AmberContainer else CrimsonContainer,
                )
            }

            // Live Summary Strip
            Surface(
                color = BgObsidian,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = if (remainingSec != null) "المتبقي" else "المدة",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                        val tText = if (remainingSec != null) {
                            if (remainingSec >= 0L) Formatters.formatTimer(remainingSec)
                            else "+${Formatters.formatTimer(-remainingSec)}"
                        } else Formatters.formatTimer(elapsedSec)
                        Text(
                            text = tText,
                            style = MaterialTheme.typography.titleLarge.tabular(),
                            color = TextPrimary,
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("الوقت", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = Formatters.formatAmount(timeCharge),
                            style = MaterialTheme.typography.titleMedium.tabular(),
                            color = EmeraldReady,
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("المقصف", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = Formatters.formatAmount(ordersTotal),
                            style = MaterialTheme.typography.titleMedium.tabular(),
                            color = AmberWarn,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("الإجمالي", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = Formatters.formatSyp(grandTotal),
                            style = MaterialTheme.typography.titleMedium.tabular().copy(fontWeight = FontWeight.Bold),
                            color = SteelBlue,
                        )
                    }
                }
            }

            // Quick action tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = SurfaceSlate,
                contentColor = SteelBlue,
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("الطلبات", maxLines = 1) },
                    icon = { Icon(Icons.Rounded.LocalCafe, null, modifier = Modifier.size(18.dp)) },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("وقت/نقل", maxLines = 1) },
                    icon = { Icon(Icons.Rounded.SwapHoriz, null, modifier = Modifier.size(18.dp)) },
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("المحاسبة", maxLines = 1) },
                    icon = { Icon(Icons.Rounded.Payments, null, modifier = Modifier.size(18.dp)) },
                )
            }

            when (selectedTab) {
                0 -> {
                    // Existing Orders on this Session
                    if (orders.isNotEmpty()) {
                        Text(
                            text = "الطلبات المسجّلة على الجلسة",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary,
                        )
                        orders.forEach { order ->
                            Surface(
                                color = SurfaceSlate,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(order.itemName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text(
                                            text = Formatters.formatSyp(order.unitPriceSyp * order.quantity),
                                            style = MaterialTheme.typography.labelSmall.tabular(),
                                            color = AmberWarn,
                                        )
                                    }
                                    IconButton(onClick = { onAdjustOrder(order.id, -1) }) {
                                        Icon(Icons.Rounded.Remove, "إنقاص", tint = CrimsonBusy)
                                    }
                                    Text(
                                        text = "${order.quantity}",
                                        style = MaterialTheme.typography.titleSmall.tabular(),
                                        color = TextPrimary,
                                    )
                                    IconButton(onClick = { onAdjustOrder(order.id, 1) }) {
                                        Icon(Icons.Rounded.Add, "زيادة", tint = EmeraldReady)
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = BorderSubtle)
                    }

                    // Filter chips for quick buffet add
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = buffetFilter == "ALL",
                            onClick = { buffetFilter = "ALL" },
                            label = { Text("الكل") },
                        )
                        BuffetCategory.all.forEach { cat ->
                            FilterChip(
                                selected = buffetFilter == cat,
                                onClick = { buffetFilter = cat },
                                label = { Text(BuffetCategory.labelAr(cat)) },
                            )
                        }
                    }

                    val filteredBuffet = if (buffetFilter == "ALL") buffetItems else buffetItems.filter { it.category == buffetFilter }
                    filteredBuffet.chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            row.forEach { item ->
                                Surface(
                                    onClick = { onAddOrder(item) },
                                    color = SurfaceSlate,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, BorderSubtle),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = Formatters.formatSyp(item.priceSyp),
                                                style = MaterialTheme.typography.labelSmall.tabular(),
                                                color = SteelBlue,
                                            )
                                        }
                                        Icon(Icons.Rounded.Add, null, tint = EmeraldReady, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }

                1 -> {
                    Text(
                        text = "تمديد وقت الجلسة",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(15, 30, 60).forEach { extra ->
                            OutlinedButton(
                                onClick = { onExtend(extra) },
                                border = BorderStroke(1.dp, AmberBorder),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Rounded.MoreTime, null, tint = AmberWarn, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("+$extra د", color = AmberWarn, style = MaterialTheme.typography.labelLarge.tabular())
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "نقل الجلسة إلى جهاز فاضي آخر",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                    if (freeDevices.isEmpty()) {
                        Text(
                            text = "لا توجد أجهزة فاضية حالياً للنقل إليها.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    } else {
                        freeDevices.forEach { target ->
                            Surface(
                                onClick = { onTransfer(target) },
                                color = SurfaceSlate,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(target.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(
                                        text = "نقل هنا",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SteelBlue,
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    OutlinedTextField(
                        value = discountText,
                        onValueChange = { discountText = it.filter(Char::isDigit) },
                        label = { Text("خصم اختياري (ل.س)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FilterChip(
                            selected = !debtMode,
                            onClick = { debtMode = false },
                            label = { Text("قبض نقدي") },
                            leadingIcon = { Icon(Icons.Rounded.Payments, null, modifier = Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldContainer,
                                selectedLabelColor = EmeraldReady,
                                selectedLeadingIconColor = EmeraldReady,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        FilterChip(
                            selected = debtMode,
                            onClick = { debtMode = true },
                            label = { Text("تحويل للديون") },
                            leadingIcon = { Icon(Icons.Rounded.AccountBalanceWallet, null, modifier = Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonContainer,
                                selectedLabelColor = CrimsonBusy,
                                selectedLeadingIconColor = CrimsonBusy,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }

                    if (debtMode) {
                        OutlinedTextField(
                            value = debtPhone,
                            onValueChange = { debtPhone = it },
                            label = { Text("رقم هاتف الزبون (اختياري)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Button(
                        onClick = { onCloseSession(debtMode, debtPhone, discountSyp) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (debtMode) CrimsonBusy else EmeraldReady,
                            contentColor = if (debtMode) Color.White else Color(0xFF041F17),
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("confirm_close_session_button"),
                    ) {
                        Text(
                            text = if (debtMode) {
                                "إغلاق وتحويل ${Formatters.formatSyp(grandTotal)} للديون"
                            } else {
                                "إغلاق وقبض ${Formatters.formatSyp(grandTotal)} نقداً"
                            },
                            style = MaterialTheme.typography.titleMedium.tabular(),
                        )
                    }
                }
            }
        }
    }
}
