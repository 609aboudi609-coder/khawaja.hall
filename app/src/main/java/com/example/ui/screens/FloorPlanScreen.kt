package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DeviceCategory
import com.example.data.local.DeviceEntity
import com.example.data.local.ReservationEntity
import com.example.data.local.SessionEntity
import com.example.data.local.SessionStatus
import com.example.ui.KhawajaAlert
import com.example.ui.KhawajaUiState
import com.example.ui.KhawajaViewModel
import com.example.ui.components.DevicePhotoImage
import com.example.ui.components.SectionHeader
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
import com.example.ui.theme.SurfaceSlate
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrice
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletTournament
import com.example.ui.theme.tabular
import com.example.util.Formatters

@Composable
fun FloorPlanScreen(
    uiState: KhawajaUiState,
    nowMs: Long,
    alerts: List<KhawajaAlert>,
    viewModel: KhawajaViewModel,
    onNavigateBookings: () -> Unit,
    onNavigateTournaments: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val todayKey = remember(nowMs / 60000L) { Formatters.todayDateKey() }
    var selectedDeviceForStart by remember { mutableStateOf<DeviceEntity?>(null) }
    var selectedBusyDeviceId by remember { mutableStateOf<Long?>(null) }

    val availableCount = remember(uiState.devices, uiState.activeSessions) {
        uiState.devices.count { d -> uiState.activeSessions.none { it.deviceId == d.id } }
    }
    val busyCount = uiState.activeSessions.size
    val todayReservationsCount = remember(uiState.reservations, todayKey) {
        uiState.reservations.count { it.dateKey == todayKey && it.status == "UPCOMING" }
    }
    val todayCashIncome = remember(uiState.allSessions, uiState.debtPayments, todayKey) {
        val sessionsCash = uiState.allSessions
            .filter { it.dateKey == todayKey && it.status == SessionStatus.CLOSED_CASH }
            .sumOf { it.totalSyp }
        val debtCollected = uiState.debtPayments
            .filter { it.dateKey == todayKey }
            .sumOf { it.amountSyp }
        sessionsCash + debtCollected
    }

    val psDevices = remember(uiState.devices) { uiState.devices.filter { it.zone == "PS_ZONE" } }
    val simDevices = remember(uiState.devices) { uiState.devices.filter { it.zone == "SIM_ZONE" } }
    val tableDevices = remember(uiState.devices) { uiState.devices.filter { it.zone == "TABLES_ZONE" } }

    // Smart balanced layout for Tables zone: Billiards paired side-by-side, Foosball full-width hero
    val pairedTables = remember(tableDevices) {
        tableDevices.filter { it.category == DeviceCategory.BILLIARDS }
    }
    val wideTables = remember(tableDevices) {
        tableDevices.filter { it.category != DeviceCategory.BILLIARDS }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0E131D), BgObsidian, Color(0xFF080A0E))
                )
            ),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Premium Command Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "صالة الخواجة",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = TextPrimary,
                            )
                            StatusPill(
                                label = "مباشر",
                                accentColor = EmeraldReady,
                                containerColor = EmeraldContainer,
                            )
                        }
                        Text(
                            text = Formatters.formatDateArabic(todayKey),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(
                            onClick = onNavigateBookings,
                            modifier = Modifier.testTag("quick_bookings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = "الحجوزات",
                                tint = AmberWarn,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        IconButton(
                            onClick = onNavigateTournaments,
                            modifier = Modifier.testTag("quick_tournaments_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "البطولات",
                                tint = VioletTournament,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        IconButton(
                            onClick = { viewModel.toggleSound() },
                            modifier = Modifier.testTag("toggle_sound_button"),
                        ) {
                            Icon(
                                imageVector = if (uiState.settings.soundEnabled) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = "التنبيهات الصوتية",
                                tint = if (uiState.settings.soundEnabled) SteelBlue else TextMuted,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            // Live Alerts Banner (5-min warning or expired)
            item {
                AnimatedVisibility(
                    visible = alerts.isNotEmpty(),
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        alerts.forEach { alert ->
                            val accent = if (alert.isExpired) CrimsonBusy else AmberWarn
                            val bg = if (alert.isExpired) CrimsonContainer else AmberContainer
                            Surface(
                                color = bg,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        uiState.activeSessions.find { it.id == alert.id }?.let {
                                            selectedBusyDeviceId = it.deviceId
                                        }
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = if (alert.isExpired) Icons.Rounded.Alarm else Icons.Rounded.Warning,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = alert.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = accent,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = "فتح",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Luxury KPI Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LuxuryKpiTile("فاضي", "$availableCount", EmeraldReady, Modifier.weight(1f))
                    LuxuryKpiTile("مشغول", "$busyCount", CrimsonBusy, Modifier.weight(1f))
                    LuxuryKpiTile("حجوزات", "$todayReservationsCount", AmberWarn, Modifier.weight(1f))
                    LuxuryKpiTile(
                        "دخل اليوم",
                        Formatters.formatAmount(todayCashIncome),
                        SteelBlue,
                        Modifier.weight(1.35f),
                    )
                }
            }

            // Zone 1: PlayStation Stations (2 equal side-by-side cards)
            if (psDevices.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "منطقة البلايستيشن",
                            trailing = {
                                RateBadge(
                                    text = "${Formatters.formatSyp(uiState.settings.playstationRateSyp)} / ساعة",
                                    accent = SteelBlue,
                                )
                            },
                        )
                        BalancedDeviceRows(
                            devices = psDevices,
                            isHeroSingle = false,
                            uiState = uiState,
                            nowMs = nowMs,
                            todayKey = todayKey,
                            onDeviceClick = { dev, ses ->
                                if (ses != null) selectedBusyDeviceId = dev.id else selectedDeviceForStart = dev
                            },
                        )
                    }
                }
            }

            // Zone 2: Racing Wheel Simulator (Full-Width Featured Hero Card)
            if (simDevices.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "ركن المحاكاة والسباق",
                            trailing = {
                                RateBadge(
                                    text = "${Formatters.formatSyp(uiState.settings.wheelRateSyp)} / ساعة",
                                    accent = AmberWarn,
                                )
                            },
                        )
                        BalancedDeviceRows(
                            devices = simDevices,
                            isHeroSingle = true,
                            uiState = uiState,
                            nowMs = nowMs,
                            todayKey = todayKey,
                            onDeviceClick = { dev, ses ->
                                if (ses != null) selectedBusyDeviceId = dev.id else selectedDeviceForStart = dev
                            },
                        )
                    }
                }
            }

            // Zone 3: Tables Zone (Billiards 1 & 2 side-by-side, Foosball full-width hero!)
            if (tableDevices.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "منطقة الطاولات • بلياردو وفيشة",
                            trailing = {
                                RateBadge(
                                    text = "بلياردو ${Formatters.formatAmount(uiState.settings.billiardsRateSyp)} • فيشة ${Formatters.formatAmount(uiState.settings.foosballRateSyp)}",
                                    accent = EmeraldReady,
                                )
                            },
                        )

                        // Row 1: Billiards 1 & Billiards 2 equal side-by-side
                        if (pairedTables.isNotEmpty()) {
                            BalancedDeviceRows(
                                devices = pairedTables,
                                isHeroSingle = false,
                                uiState = uiState,
                                nowMs = nowMs,
                                todayKey = todayKey,
                                onDeviceClick = { dev, ses ->
                                    if (ses != null) selectedBusyDeviceId = dev.id else selectedDeviceForStart = dev
                                },
                            )
                        }

                        // Row 2: Foosball Table full-width featured card (col-span-2)
                        if (wideTables.isNotEmpty()) {
                            BalancedDeviceRows(
                                devices = wideTables,
                                isHeroSingle = true,
                                uiState = uiState,
                                nowMs = nowMs,
                                todayKey = todayKey,
                                onDeviceClick = { dev, ses ->
                                    if (ses != null) selectedBusyDeviceId = dev.id else selectedDeviceForStart = dev
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    // Start Session Sheet
    selectedDeviceForStart?.let { device ->
        val upcomingRes = uiState.upcomingReservationTodayFor(device.id, todayKey)
        StartSessionSheet(
            device = device,
            hourlyRate = uiState.settings.rateForCategory(device.category),
            upcomingReservation = upcomingRes,
            onDismiss = { selectedDeviceForStart = null },
            onStart = { customerName, durationMinutes ->
                viewModel.startSession(device, customerName, durationMinutes)
                selectedDeviceForStart = null
            },
            onSeatReservation = { res ->
                viewModel.seatReservation(res)
                selectedDeviceForStart = null
            },
        )
    }

    // Manage Busy Session Sheet
    selectedBusyDeviceId?.let { devId ->
        val device = uiState.devices.find { it.id == devId }
        val session = uiState.activeSessionFor(devId)
        if (device != null && session != null) {
            val orders = uiState.ordersFor(session.id)
            val freeDevices = uiState.devices.filter { d ->
                d.id != devId && uiState.activeSessions.none { it.deviceId == d.id }
            }
            ManageSessionSheet(
                device = device,
                session = session,
                orders = orders,
                buffetItems = uiState.buffetItems.filter { it.isAvailable },
                freeDevices = freeDevices,
                settings = uiState.settings,
                nowMs = nowMs,
                onDismiss = { selectedBusyDeviceId = null },
                onAddOrder = { item -> viewModel.addOrderToSession(session.id, item, 1) },
                onAdjustOrder = { orderId, delta -> viewModel.adjustOrderQuantity(orderId, session.id, delta) },
                onExtend = { extraMin -> viewModel.extendSession(session.id, extraMin) },
                onTransfer = { target ->
                    viewModel.transferSession(session.id, target)
                    selectedBusyDeviceId = target.id
                },
                onCloseSession = { asDebt, phone, discount ->
                    viewModel.closeSession(session.id, device.name, asDebt, phone, discount)
                    selectedBusyDeviceId = null
                },
            )
        } else {
            selectedBusyDeviceId = null
        }
    }
}

@Composable
private fun LuxuryKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = SurfaceSlate,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.tabular().copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RateBadge(text: String, accent: Color) {
    Surface(
        color = accent.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.SemiBold),
            color = accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** Packs pairs side-by-side cleanly and automatically expands odd trailing cards to full width (no orphans!) */
@Composable
private fun BalancedDeviceRows(
    devices: List<DeviceEntity>,
    isHeroSingle: Boolean,
    uiState: KhawajaUiState,
    nowMs: Long,
    todayKey: String,
    onDeviceClick: (DeviceEntity, SessionEntity?) -> Unit,
) {
    if (isHeroSingle) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            devices.forEach { device ->
                val session = uiState.activeSessionFor(device.id)
                val upcoming = uiState.upcomingReservationTodayFor(device.id, todayKey)
                val ordersCount = session?.let { uiState.ordersFor(it.id).sumOf { o -> o.quantity } } ?: 0
                PremiumDeviceCard(
                    device = device,
                    session = session,
                    upcomingReservation = upcoming,
                    ordersCount = ordersCount,
                    settingsRate = uiState.settings.rateForCategory(device.category),
                    minBillingMinutes = uiState.settings.minBillingMinutes,
                    roundingStepSyp = uiState.settings.roundingStepSyp,
                    nowMs = nowMs,
                    isWideHero = true,
                    onClick = { onDeviceClick(device, session) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    } else {
        val rows = devices.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { pair ->
                if (pair.size == 1) {
                    val device = pair.first()
                    val session = uiState.activeSessionFor(device.id)
                    val upcoming = uiState.upcomingReservationTodayFor(device.id, todayKey)
                    val ordersCount = session?.let { uiState.ordersFor(it.id).sumOf { o -> o.quantity } } ?: 0
                    PremiumDeviceCard(
                        device = device,
                        session = session,
                        upcomingReservation = upcoming,
                        ordersCount = ordersCount,
                        settingsRate = uiState.settings.rateForCategory(device.category),
                        minBillingMinutes = uiState.settings.minBillingMinutes,
                        roundingStepSyp = uiState.settings.roundingStepSyp,
                        nowMs = nowMs,
                        isWideHero = true,
                        onClick = { onDeviceClick(device, session) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        pair.forEach { device ->
                            val session = uiState.activeSessionFor(device.id)
                            val upcoming = uiState.upcomingReservationTodayFor(device.id, todayKey)
                            val ordersCount = session?.let { uiState.ordersFor(it.id).sumOf { o -> o.quantity } } ?: 0
                            PremiumDeviceCard(
                                device = device,
                                session = session,
                                upcomingReservation = upcoming,
                                ordersCount = ordersCount,
                                settingsRate = uiState.settings.rateForCategory(device.category),
                                minBillingMinutes = uiState.settings.minBillingMinutes,
                                roundingStepSyp = uiState.settings.roundingStepSyp,
                                nowMs = nowMs,
                                isWideHero = false,
                                onClick = { onDeviceClick(device, session) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumDeviceCard(
    device: DeviceEntity,
    session: SessionEntity?,
    upcomingReservation: ReservationEntity?,
    ordersCount: Int,
    settingsRate: Long,
    minBillingMinutes: Int,
    roundingStepSyp: Long,
    nowMs: Long,
    isWideHero: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isBusy = session != null
    val elapsedSec = if (session != null) ((nowMs - session.startTimeMs) / 1000L).coerceAtLeast(0L) else 0L
    val plannedMin = session?.plannedDurationMinutes
    val remainingSec = if (plannedMin != null) (plannedMin * 60L) - elapsedSec else null
    val isExpired = remainingSec != null && remainingSec <= 0L
    val isEndingSoon = remainingSec != null && remainingSec in 1..300L

    val liveTimeCharge = if (session != null) {
        Formatters.calculateTimeChargeSyp(
            elapsedSeconds = elapsedSec,
            hourlyRateSyp = session.hourlyRateSnapshot,
            minBillingMinutes = minBillingMinutes,
            roundingStepSyp = roundingStepSyp,
        )
    } else 0L
    val liveTotal = liveTimeCharge + (session?.ordersTotalSyp ?: 0L)

    val statusColor by animateColorAsState(
        targetValue = when {
            isExpired -> CrimsonBusy
            isEndingSoon -> AmberWarn
            isBusy -> CrimsonBusy
            upcomingReservation != null -> AmberWarn
            else -> EmeraldReady
        },
        label = "premiumStatusColor",
    )
    val statusContainer = when {
        isExpired -> CrimsonContainer
        isEndingSoon -> AmberContainer
        isBusy -> CrimsonContainer
        upcomingReservation != null -> AmberContainer
        else -> EmeraldContainer
    }
    val statusLabel = when {
        isExpired -> "انتهى الوقت"
        isEndingSoon -> "تنبيه 5د"
        isBusy -> "مشغول"
        upcomingReservation != null -> "محجوز"
        else -> "فاضي"
    }

    val borderPulse = if (isExpired || isEndingSoon) {
        val transition = rememberInfiniteTransition(label = "cardPulse")
        transition.animateFloat(
            initialValue = 0.45f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
            label = "borderPulseAlpha",
        ).value
    } else 1f

    val cardHeight = if (isWideHero) 216.dp else 224.dp
    val cardBorder = if (isExpired || isEndingSoon) {
        BorderStroke(1.6.dp, statusColor.copy(alpha = borderPulse))
    } else if (isBusy) {
        BorderStroke(1.dp, CrimsonBusy.copy(alpha = 0.45f))
    } else {
        BorderStroke(1.dp, BorderSubtle)
    }

    Surface(
        onClick = onClick,
        color = SurfaceSlate,
        shape = RoundedCornerShape(18.dp),
        border = cardBorder,
        modifier = modifier
            .height(cardHeight)
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = Color.Black,
                spotColor = Color.Black,
            )
            .testTag("device_card_${device.id}"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Full-bleed dark moody photorealistic photography
            DevicePhotoImage(
                category = device.category,
                customImagePath = device.imagePath,
                contentDescription = device.name,
                modifier = Modifier.fillMaxSize(),
            )

            // Smooth cinematic dark bottom scrim for razor-sharp readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Black.copy(alpha = 0.25f),
                                0.38f to Color.Transparent,
                                0.62f to SurfaceSlate.copy(alpha = 0.72f),
                                0.85f to SurfaceSlate.copy(alpha = 0.94f),
                                1.0f to SurfaceSlate,
                            )
                        )
                    )
            )

            // Top Floating Status Pill + Category label
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(11.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = Color(0x990B0D11),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                ) {
                    Text(
                        text = DeviceCategory.labelAr(device.category),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrice,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                StatusPill(
                    label = statusLabel,
                    accentColor = statusColor,
                    containerColor = statusContainer,
                )
            }

            // Bottom Overlaid Typography & Primary CTA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(13.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Text(
                    text = device.name,
                    style = (if (isWideHero) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium)
                        .copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (session != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.Person, null, tint = TextPrice, modifier = Modifier.size(14.dp))
                            Text(
                                text = session.customerName,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = TextPrice,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (ordersCount > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(Icons.Rounded.LocalCafe, null, tint = AmberWarn, modifier = Modifier.size(13.dp))
                                Text(
                                    text = "$ordersCount",
                                    style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = AmberWarn,
                                )
                            }
                        }
                    }

                    // High-contrast frosted live timer & charge pill
                    Surface(
                        color = Color(0xCC0A0D12),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(Icons.Rounded.Schedule, null, tint = statusColor, modifier = Modifier.size(15.dp))
                                val timerText = if (remainingSec != null) {
                                    if (remainingSec >= 0L) Formatters.formatTimer(remainingSec)
                                    else "+${Formatters.formatTimer(-remainingSec)}"
                                } else Formatters.formatTimer(elapsedSec)
                                Text(
                                    text = timerText,
                                    style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = if (isExpired || isEndingSoon) statusColor else TextPrimary,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                            Text(
                                text = Formatters.formatSyp(liveTotal),
                                style = MaterialTheme.typography.labelLarge.tabular().copy(fontWeight = FontWeight.Bold),
                                color = TextPrice,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                } else {
                    if (upcomingReservation != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(Icons.Rounded.EventSeat, null, tint = AmberWarn, modifier = Modifier.size(14.dp))
                            Text(
                                text = "${upcomingReservation.customerName} • ${Formatters.formatMinutesOfDay(upcomingReservation.startMinutesOfDay)}",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = AmberWarn,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    } else {
                        Text(
                            text = "${Formatters.formatSyp(settingsRate)} / ساعة",
                            style = MaterialTheme.typography.labelLarge.tabular().copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrice,
                            maxLines = 1,
                        )
                    }

                    // Crisp Pure White primary CTA button (confirmed by user!)
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = BgObsidian,
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "فتح جلسة",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = BgObsidian,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}
