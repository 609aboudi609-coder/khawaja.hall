package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KhawajaRepository
import com.example.data.local.BuffetItemEntity
import com.example.data.local.DebtEntity
import com.example.data.local.DebtPaymentEntity
import com.example.data.local.DeviceEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.KhawajaDatabase
import com.example.data.local.ReservationEntity
import com.example.data.local.ReservationStatus
import com.example.data.local.SessionEntity
import com.example.data.local.SessionOrderEntity
import com.example.data.local.SettingsEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentMatchEntity
import com.example.util.Formatters
import com.example.util.SoundAlertManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class KhawajaAlert(
    val id: Long,
    val title: String,
    val isExpired: Boolean,
)

data class KhawajaUiState(
    val isReady: Boolean = false,
    val devices: List<DeviceEntity> = emptyList(),
    val activeSessions: List<SessionEntity> = emptyList(),
    val allSessions: List<SessionEntity> = emptyList(),
    val sessionOrders: List<SessionOrderEntity> = emptyList(),
    val buffetItems: List<BuffetItemEntity> = emptyList(),
    val debts: List<DebtEntity> = emptyList(),
    val debtPayments: List<DebtPaymentEntity> = emptyList(),
    val reservations: List<ReservationEntity> = emptyList(),
    val tournaments: List<TournamentEntity> = emptyList(),
    val tournamentMatches: List<TournamentMatchEntity> = emptyList(),
    val expenses: List<ExpenseEntity> = emptyList(),
    val settings: SettingsEntity = SettingsEntity(),
) {
    fun activeSessionFor(deviceId: Long): SessionEntity? =
        activeSessions.find { it.deviceId == deviceId }

    fun ordersFor(sessionId: Long): List<SessionOrderEntity> =
        sessionOrders.filter { it.sessionId == sessionId }

    fun upcomingReservationTodayFor(deviceId: Long, todayKey: String): ReservationEntity? =
        reservations.firstOrNull {
            it.deviceId == deviceId &&
                it.dateKey == todayKey &&
                it.status == ReservationStatus.UPCOMING
        }
}

private data class CoreBundle(
    val devices: List<DeviceEntity>,
    val activeSessions: List<SessionEntity>,
    val allSessions: List<SessionEntity>,
    val sessionOrders: List<SessionOrderEntity>,
    val buffetItems: List<BuffetItemEntity>,
)

private data class FinanceBundle(
    val debts: List<DebtEntity>,
    val debtPayments: List<DebtPaymentEntity>,
    val reservations: List<ReservationEntity>,
    val expenses: List<ExpenseEntity>,
)

private data class MetaBundle(
    val tournaments: List<TournamentEntity>,
    val tournamentMatches: List<TournamentMatchEntity>,
    val settings: SettingsEntity,
)

class KhawajaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = KhawajaDatabase.getInstance(application)
    private val repo = KhawajaRepository(db)
    private val soundManager = SoundAlertManager()

    private val _nowMs = MutableStateFlow(System.currentTimeMillis())
    val nowMs: StateFlow<Long> = _nowMs.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _activeAlerts = MutableStateFlow<List<KhawajaAlert>>(emptyList())
    val activeAlerts: StateFlow<List<KhawajaAlert>> = _activeAlerts.asStateFlow()

    private val coreFlow = combine(
        repo.devices,
        repo.activeSessions,
        repo.allSessions,
        repo.allSessionOrders,
        repo.buffetItems,
    ) { devices, active, all, orders, buffet ->
        CoreBundle(devices, active, all, orders, buffet)
    }

    private val financeFlow = combine(
        repo.debts,
        repo.debtPayments,
        repo.reservations,
        repo.expenses,
    ) { debts, payments, reservations, expenses ->
        FinanceBundle(debts, payments, reservations, expenses)
    }

    private val metaFlow = combine(
        repo.tournaments,
        repo.allTournamentMatches,
        repo.settings,
    ) { tournaments, matches, settings ->
        MetaBundle(tournaments, matches, settings)
    }

    val uiState: StateFlow<KhawajaUiState> = combine(coreFlow, financeFlow, metaFlow) { core, fin, meta ->
        KhawajaUiState(
            isReady = true,
            devices = core.devices,
            activeSessions = core.activeSessions,
            allSessions = core.allSessions,
            sessionOrders = core.sessionOrders,
            buffetItems = core.buffetItems,
            debts = fin.debts,
            debtPayments = fin.debtPayments,
            reservations = fin.reservations,
            tournaments = meta.tournaments,
            tournamentMatches = meta.tournamentMatches,
            expenses = fin.expenses,
            settings = meta.settings,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KhawajaUiState(),
    )

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
        // Live 1-second timer ticker + 5-min warning & expiration sound alerts
        viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                _nowMs.value = now
                checkCountdownAlerts(now)
                delay(1000L)
            }
        }
    }

    private fun checkCountdownAlerts(now: Long) {
        val state = uiState.value
        if (!state.isReady) return
        val alertsToKeep = mutableListOf<KhawajaAlert>()
        for (session in state.activeSessions) {
            val plannedMin = session.plannedDurationMinutes ?: continue
            val elapsedSec = ((now - session.startTimeMs) / 1000L).coerceAtLeast(0L)
            val remainingSec = (plannedMin * 60L) - elapsedSec
            val deviceName = state.devices.find { it.id == session.deviceId }?.name ?: "جهاز"

            if (remainingSec <= 0L) {
                alertsToKeep.add(
                    KhawajaAlert(
                        id = session.id,
                        title = "انتهى وقت $deviceName (${session.customerName})",
                        isExpired = true,
                    )
                )
                if (!session.warnedExpired) {
                    viewModelScope.launch {
                        repo.markSessionWarned(session.id, warned5Min = true, warnedExpired = true)
                    }
                    if (state.settings.soundEnabled) {
                        soundManager.playExpiredAlert(viewModelScope)
                    }
                }
            } else if (remainingSec <= 300L) {
                alertsToKeep.add(
                    KhawajaAlert(
                        id = session.id,
                        title = "متبقي أقل من 5 دقائق: $deviceName (${session.customerName})",
                        isExpired = false,
                    )
                )
                if (!session.warned5Min) {
                    viewModelScope.launch {
                        repo.markSessionWarned(session.id, warned5Min = true, warnedExpired = false)
                    }
                    if (state.settings.soundEnabled) {
                        soundManager.playWarningAlert(viewModelScope)
                    }
                }
            }
        }
        _activeAlerts.value = alertsToKeep
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    private fun notify(msg: String) {
        _snackbarMessage.value = msg
    }

    // --- Sessions ---
    fun startSession(device: DeviceEntity, customerName: String, plannedDurationMinutes: Int?) {
        viewModelScope.launch {
            val result = repo.startSession(device, customerName, plannedDurationMinutes, uiState.value.settings)
            result.onSuccess {
                if (uiState.value.settings.soundEnabled) soundManager.playConfirmBeep(viewModelScope)
                notify("تم بدء الجلسة على ${device.name}")
            }.onFailure { notify(it.message ?: "تعذر بدء الجلسة") }
        }
    }

    fun extendSession(sessionId: Long, extraMinutes: Int) {
        viewModelScope.launch {
            repo.extendSession(sessionId, extraMinutes)
            notify("تم تمديد الوقت +$extraMinutes دقيقة")
        }
    }

    fun transferSession(sessionId: Long, targetDevice: DeviceEntity) {
        viewModelScope.launch {
            val res = repo.transferSession(sessionId, targetDevice, uiState.value.settings)
            res.onSuccess { notify("تم نقل الجلسة إلى ${targetDevice.name}") }
                .onFailure { notify(it.message ?: "تعذر نقل الجلسة") }
        }
    }

    fun addOrderToSession(sessionId: Long, item: BuffetItemEntity, qty: Int = 1) {
        viewModelScope.launch {
            repo.addOrderToSession(sessionId, item, qty)
            if (uiState.value.settings.soundEnabled) soundManager.playConfirmBeep(viewModelScope)
            notify("أُضيف ${item.name} × $qty")
        }
    }

    fun adjustOrderQuantity(orderId: Long, sessionId: Long, delta: Int) {
        viewModelScope.launch {
            repo.adjustOrderQuantity(orderId, sessionId, delta)
        }
    }

    fun closeSession(
        sessionId: Long,
        deviceName: String,
        asDebt: Boolean,
        debtPhone: String = "",
        discountSyp: Long = 0L,
    ) {
        viewModelScope.launch {
            val res = repo.closeSession(
                sessionId = sessionId,
                deviceName = deviceName,
                asDebt = asDebt,
                debtPhone = debtPhone,
                discountSyp = discountSyp,
                settings = uiState.value.settings,
                nowMs = _nowMs.value,
            )
            res.onSuccess { closed ->
                val mode = if (asDebt) "تحويل للديون" else "قبض نقدي"
                notify("تم إغلاق $deviceName • ${Formatters.formatSyp(closed.totalSyp)} ($mode)")
            }.onFailure { notify(it.message ?: "تعذر إغلاق الجلسة") }
        }
    }

    // --- Devices ---
    fun saveDevice(id: Long?, name: String, category: String, imagePath: String? = null) {
        if (name.isBlank()) {
            notify("الرجاء إدخال اسم الجهاز")
            return
        }
        viewModelScope.launch {
            repo.saveDevice(id, name, category, imagePath)
            notify(if (id == null) "تمت إضافة الجهاز بنجاح" else "تم تعديل الجهاز")
        }
    }

    fun updateDeviceImage(deviceId: Long, newImagePath: String?) {
        viewModelScope.launch {
            repo.updateDeviceImage(deviceId, newImagePath)
            notify(if (newImagePath != null) "تم تحديث صورة الجهاز" else "تمت استعادة الصورة الافتراضية")
        }
    }

    fun deleteDevice(deviceId: Long) {
        viewModelScope.launch {
            repo.deleteDevice(deviceId)
                .onSuccess { notify("تم حذف الجهاز") }
                .onFailure { notify(it.message ?: "تعذر الحذف") }
        }
    }

    // --- Buffet ---
    fun saveBuffetItem(id: Long?, name: String, category: String, priceSyp: Long, imagePath: String? = null) {
        if (name.isBlank() || priceSyp <= 0L) {
            notify("أدخل اسم الصنف وسعراً صحيحاً")
            return
        }
        viewModelScope.launch {
            repo.saveBuffetItem(id, name, category, priceSyp, imagePath)
            notify(if (id == null) "تمت إضافة المنتج بنجاح" else "تم تحديث المنتج")
        }
    }

    fun toggleBuffetAvailability(item: BuffetItemEntity) {
        viewModelScope.launch { repo.toggleBuffetItemAvailability(item) }
    }

    fun deleteBuffetItem(id: Long) {
        viewModelScope.launch {
            repo.deleteBuffetItem(id)
            notify("تم حذف الصنف")
        }
    }

    // --- Debts ---
    fun addManualDebt(
        customerName: String,
        phone: String,
        description: String,
        timePortionSyp: Long,
        buffetPortionSyp: Long,
    ) {
        val total = timePortionSyp + buffetPortionSyp
        if (customerName.isBlank() || total <= 0L) {
            notify("أدخل اسم الزبون ومبلغ الدين")
            return
        }
        viewModelScope.launch {
            repo.addManualDebt(customerName, phone, description, total, timePortionSyp, buffetPortionSyp)
            notify("تم تسجيل الدين على $customerName")
        }
    }

    fun payDebt(debtId: Long, amountSyp: Long) {
        if (amountSyp <= 0L) return
        viewModelScope.launch {
            repo.recordDebtPayment(debtId, amountSyp)
            if (uiState.value.settings.soundEnabled) soundManager.playConfirmBeep(viewModelScope)
            notify("تم تسجيل دفعة ${Formatters.formatSyp(amountSyp)} وتحديث الصندوق")
        }
    }

    fun deleteDebt(debtId: Long) {
        viewModelScope.launch {
            repo.deleteDebt(debtId)
            notify("تم حذف السجل")
        }
    }

    // --- Reservations ---
    fun createReservation(
        device: DeviceEntity,
        customerName: String,
        phone: String,
        dateKey: String,
        startMinutesOfDay: Int,
        durationMinutes: Int,
        depositSyp: Long,
        notes: String,
        onResult: (Result<Long>) -> Unit,
    ) {
        if (customerName.isBlank()) {
            val err = Result.failure<Long>(IllegalArgumentException("الرجاء إدخال اسم الزبون"))
            onResult(err)
            return
        }
        viewModelScope.launch {
            val res = repo.createReservation(
                device = device,
                customerName = customerName,
                phone = phone,
                dateKey = dateKey,
                startMinutesOfDay = startMinutesOfDay,
                durationMinutes = durationMinutes,
                depositSyp = depositSyp,
                notes = notes,
            )
            res.onSuccess { notify("تم تأكيد حجز ${device.name}") }
                .onFailure { notify(it.message ?: "يوجد تعارض في الحجز") }
            onResult(res)
        }
    }

    fun seatReservation(reservation: ReservationEntity) {
        viewModelScope.launch {
            repo.seatReservation(reservation, uiState.value.settings)
                .onSuccess { notify("تم بدء جلسة ${reservation.customerName}") }
                .onFailure { notify(it.message ?: "تعذر بدء الجلسة") }
        }
    }

    fun cancelReservation(id: Long) {
        viewModelScope.launch {
            repo.cancelReservation(id)
            notify("تم إلغاء الحجز")
        }
    }

    fun deleteReservation(id: Long) {
        viewModelScope.launch {
            repo.deleteReservation(id)
            notify("تم حذف الحجز")
        }
    }

    // --- Tournaments ---
    fun createTournament(name: String, gameType: String, participants: List<String>, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            repo.createTournamentWithRandomDraw(name, gameType, participants)
                .onSuccess {
                    notify("تم إجراء القرعة وإنشاء جدول البطولة")
                    onDone(true)
                }
                .onFailure {
                    notify(it.message ?: "تعذر إنشاء البطولة")
                    onDone(false)
                }
        }
    }

    fun recordMatchResult(tournamentId: Long, matchId: Long, score1: Int, score2: Int, forcedWinner: String? = null) {
        viewModelScope.launch {
            repo.recordMatchResult(tournamentId, matchId, score1, score2, forcedWinner)
                .onSuccess { notify("تم تسجيل النتيجة وتحديث الجدول") }
                .onFailure { notify(it.message ?: "تعذر حفظ النتيجة") }
        }
    }

    fun deleteTournament(id: Long) {
        viewModelScope.launch {
            repo.deleteTournament(id)
            notify("تم حذف البطولة")
        }
    }

    // --- Expenses ---
    fun addExpense(dateKey: String, category: String, title: String, amountSyp: Long) {
        if (title.isBlank() || amountSyp <= 0L) {
            notify("أدخل وصف المصروف ومبلغاً صحيحاً")
            return
        }
        viewModelScope.launch {
            repo.addExpense(dateKey, category, title, amountSyp)
            notify("تم تسجيل مصروف ${Formatters.formatSyp(amountSyp)}")
        }
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch {
            repo.deleteExpense(id)
            notify("تم حذف المصروف")
        }
    }

    // --- Settings & Sound ---
    fun saveSettings(settings: SettingsEntity) {
        viewModelScope.launch {
            repo.saveSettings(settings)
            notify("تم حفظ الإعدادات والأسعار")
        }
    }

    fun toggleSound() {
        val current = uiState.value.settings
        val next = !current.soundEnabled
        viewModelScope.launch {
            repo.saveSettings(current.copy(soundEnabled = next))
            if (next) soundManager.playConfirmBeep(viewModelScope)
            notify(if (next) "تم تفعيل التنبيهات الصوتية" else "تم كتم التنبيهات الصوتية")
        }
    }

    fun testSoundAlert() {
        soundManager.playWarningAlert(viewModelScope)
    }

    // --- Backup ---
    suspend fun exportBackupJson(): String = repo.exportBackupJson()

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            repo.importBackupJson(getApplication(), json)
                .onSuccess { notify("تمت استعادة النسخة الاحتياطية والصور بنجاح") }
                .onFailure { notify(it.message ?: "فشل استيراد الملف") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }
}
