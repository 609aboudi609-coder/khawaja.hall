package com.example.data

import android.content.Context
import androidx.room.withTransaction
import com.example.data.local.BuffetCategory
import com.example.data.local.BuffetItemEntity
import com.example.data.local.DebtEntity
import com.example.data.local.DebtPaymentEntity
import com.example.data.local.DeviceCategory
import com.example.data.local.DeviceEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.KhawajaDatabase
import com.example.data.local.ReservationEntity
import com.example.data.local.ReservationStatus
import com.example.data.local.SessionEntity
import com.example.data.local.SessionOrderEntity
import com.example.data.local.SessionStatus
import com.example.data.local.SettingsEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentMatchEntity
import com.example.data.local.TournamentStatus
import com.example.util.Formatters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.ceil
import kotlin.math.log2
import kotlin.math.pow

class KhawajaRepository(
    private val db: KhawajaDatabase,
) {
    private val dao = db.dao()

    val devices: Flow<List<DeviceEntity>> = dao.observeDevices()
    val activeSessions: Flow<List<SessionEntity>> = dao.observeActiveSessions()
    val allSessions: Flow<List<SessionEntity>> = dao.observeAllSessions()
    val allSessionOrders: Flow<List<SessionOrderEntity>> = dao.observeAllSessionOrders()
    val buffetItems: Flow<List<BuffetItemEntity>> = dao.observeBuffetItems()
    val debts: Flow<List<DebtEntity>> = dao.observeDebts()
    val debtPayments: Flow<List<DebtPaymentEntity>> = dao.observeDebtPayments()
    val reservations: Flow<List<ReservationEntity>> = dao.observeReservations()
    val tournaments: Flow<List<TournamentEntity>> = dao.observeTournaments()
    val allTournamentMatches: Flow<List<TournamentMatchEntity>> = dao.observeAllTournamentMatches()
    val expenses: Flow<List<ExpenseEntity>> = dao.observeExpenses()
    val settings: Flow<SettingsEntity> = dao.observeSettings().map { it ?: SettingsEntity() }

    /** Seed clean initial lounge layout, buffet menu, and SYP prices only once */
    suspend fun ensureSeeded() {
        db.withTransaction {
            if (dao.getSettingsOnce() == null) {
                dao.upsertSettings(SettingsEntity())
            }
            if (dao.getDevicesOnce().isEmpty()) {
                dao.insertDevices(
                    listOf(
                        DeviceEntity(
                            name = "جهاز بلايستيشن 1",
                            category = DeviceCategory.PLAYSTATION,
                            zone = "PS_ZONE",
                            sortOrder = 1,
                        ),
                        DeviceEntity(
                            name = "جهاز بلايستيشن 2",
                            category = DeviceCategory.PLAYSTATION,
                            zone = "PS_ZONE",
                            sortOrder = 2,
                        ),
                        DeviceEntity(
                            name = "جهاز عجلة القيادة - سباق",
                            category = DeviceCategory.WHEEL,
                            zone = "SIM_ZONE",
                            sortOrder = 3,
                        ),
                        DeviceEntity(
                            name = "طاولة فيشة",
                            category = DeviceCategory.FOOSBALL,
                            zone = "TABLES_ZONE",
                            sortOrder = 4,
                        ),
                        DeviceEntity(
                            name = "طاولة بلياردو 1",
                            category = DeviceCategory.BILLIARDS,
                            zone = "TABLES_ZONE",
                            sortOrder = 5,
                        ),
                        DeviceEntity(
                            name = "طاولة بلياردو 2",
                            category = DeviceCategory.BILLIARDS,
                            zone = "TABLES_ZONE",
                            sortOrder = 6,
                        ),
                    )
                )
            }
            if (dao.getBuffetItemsOnce().isEmpty()) {
                dao.insertBuffetItems(
                    listOf(
                        BuffetItemEntity(name = "قهوة عربية", category = BuffetCategory.COFFEE, priceSyp = 4000L),
                        BuffetItemEntity(name = "قهوة فرنسية", category = BuffetCategory.COFFEE, priceSyp = 5000L),
                        BuffetItemEntity(name = "شاي بالنعناع", category = BuffetCategory.COFFEE, priceSyp = 2500L),
                        BuffetItemEntity(name = "نسكافيه", category = BuffetCategory.COFFEE, priceSyp = 5000L),
                        BuffetItemEntity(name = "كولا باردة", category = BuffetCategory.DRINKS, priceSyp = 4000L),
                        BuffetItemEntity(name = "مشروب طاقة", category = BuffetCategory.DRINKS, priceSyp = 9000L),
                        BuffetItemEntity(name = "عصير فريش", category = BuffetCategory.DRINKS, priceSyp = 6000L),
                        BuffetItemEntity(name = "مياه معدنية", category = BuffetCategory.DRINKS, priceSyp = 2000L),
                        BuffetItemEntity(name = "شيبس كبير", category = BuffetCategory.SNACKS, priceSyp = 3500L),
                        BuffetItemEntity(name = "مكسرات مشكلة", category = BuffetCategory.SNACKS, priceSyp = 8000L),
                    )
                )
            }
        }
    }

    // --- Devices ---
    suspend fun saveDevice(id: Long?, name: String, category: String, imagePath: String? = null): Long {
        val zone = DeviceCategory.zoneFor(category)
        return if (id == null || id == 0L) {
            val nextOrder = (dao.getDevicesOnce().maxOfOrNull { it.sortOrder } ?: 0) + 1
            dao.insertDevice(
                DeviceEntity(
                    name = name.trim(),
                    category = category,
                    zone = zone,
                    sortOrder = nextOrder,
                    imagePath = imagePath,
                )
            )
        } else {
            val existing = dao.getDevicesOnce().find { it.id == id } ?: return 0L
            dao.updateDevice(
                existing.copy(
                    name = name.trim(),
                    category = category,
                    zone = zone,
                    imagePath = imagePath,
                )
            )
            id
        }
    }

    suspend fun updateDeviceImage(deviceId: Long, newImagePath: String?) {
        val existing = dao.getDevicesOnce().find { it.id == deviceId } ?: return
        if (existing.imagePath != newImagePath) {
            com.example.util.LocalImageStore.deleteFileQuietly(existing.imagePath)
        }
        dao.updateDevice(existing.copy(imagePath = newImagePath))
    }

    suspend fun deleteDevice(deviceId: Long): Result<Unit> {
        val active = dao.getActiveSessionForDevice(deviceId)
        if (active != null) {
            return Result.failure(IllegalStateException("لا يمكن حذف جهاز عليه جلسة مفتوحة"))
        }
        val existing = dao.getDevicesOnce().find { it.id == deviceId }
        com.example.util.LocalImageStore.deleteFileQuietly(existing?.imagePath)
        dao.deleteDeviceById(deviceId)
        return Result.success(Unit)
    }

    // --- Sessions ---
    suspend fun startSession(
        device: DeviceEntity,
        customerName: String,
        plannedDurationMinutes: Int?,
        settings: SettingsEntity,
    ): Result<Long> {
        if (dao.getActiveSessionForDevice(device.id) != null) {
            return Result.failure(IllegalStateException("الجهاز مشغول حالياً"))
        }
        val now = System.currentTimeMillis()
        val id = dao.insertSession(
            SessionEntity(
                deviceId = device.id,
                customerName = customerName.trim().ifEmpty { "زبون" },
                startTimeMs = now,
                plannedDurationMinutes = plannedDurationMinutes?.takeIf { it > 0 },
                hourlyRateSnapshot = settings.rateForCategory(device.category),
                dateKey = Formatters.todayDateKey(),
            )
        )
        return Result.success(id)
    }

    suspend fun extendSession(sessionId: Long, extraMinutes: Int) {
        val s = dao.getSessionById(sessionId) ?: return
        val base = s.plannedDurationMinutes ?: ((System.currentTimeMillis() - s.startTimeMs) / 60000L).toInt()
        dao.updateSession(
            s.copy(
                plannedDurationMinutes = (base + extraMinutes).coerceAtLeast(5),
                warned5Min = false,
                warnedExpired = false,
            )
        )
    }

    suspend fun markSessionWarned(sessionId: Long, warned5Min: Boolean, warnedExpired: Boolean) {
        val s = dao.getSessionById(sessionId) ?: return
        if (s.warned5Min == warned5Min && s.warnedExpired == warnedExpired) return
        dao.updateSession(s.copy(warned5Min = warned5Min, warnedExpired = warnedExpired))
    }

    suspend fun transferSession(sessionId: Long, targetDevice: DeviceEntity, settings: SettingsEntity): Result<Unit> {
        if (dao.getActiveSessionForDevice(targetDevice.id) != null) {
            return Result.failure(IllegalStateException("الجهاز المستهدف مشغول حالياً"))
        }
        val s = dao.getSessionById(sessionId) ?: return Result.failure(IllegalStateException("الجلسة غير موجودة"))
        dao.updateSession(
            s.copy(
                deviceId = targetDevice.id,
                hourlyRateSnapshot = settings.rateForCategory(targetDevice.category),
            )
        )
        return Result.success(Unit)
    }

    suspend fun addOrderToSession(sessionId: Long, item: BuffetItemEntity, quantity: Int = 1) {
        db.withTransaction {
            val session = dao.getSessionById(sessionId) ?: return@withTransaction
            val existingOrders = dao.getOrdersForSession(sessionId)
            val match = existingOrders.find { it.itemId == item.id && it.unitPriceSyp == item.priceSyp }
            if (match != null) {
                dao.updateSessionOrder(match.copy(quantity = match.quantity + quantity))
            } else {
                dao.insertSessionOrder(
                    SessionOrderEntity(
                        sessionId = sessionId,
                        itemId = item.id,
                        itemName = item.name,
                        unitPriceSyp = item.priceSyp,
                        quantity = quantity,
                        addedAtMs = System.currentTimeMillis(),
                    )
                )
            }
            val newOrdersTotal = dao.getOrdersForSession(sessionId).sumOf { it.unitPriceSyp * it.quantity }
            dao.updateSession(session.copy(ordersTotalSyp = newOrdersTotal))
        }
    }

    suspend fun adjustOrderQuantity(orderId: Long, sessionId: Long, delta: Int) {
        db.withTransaction {
            val orders = dao.getOrdersForSession(sessionId)
            val target = orders.find { it.id == orderId } ?: return@withTransaction
            val nextQty = target.quantity + delta
            if (nextQty <= 0) {
                dao.deleteSessionOrderById(orderId)
            } else {
                dao.updateSessionOrder(target.copy(quantity = nextQty))
            }
            val session = dao.getSessionById(sessionId) ?: return@withTransaction
            val newOrdersTotal = dao.getOrdersForSession(sessionId).sumOf { it.unitPriceSyp * it.quantity }
            dao.updateSession(session.copy(ordersTotalSyp = newOrdersTotal))
        }
    }

    suspend fun closeSession(
        sessionId: Long,
        deviceName: String,
        asDebt: Boolean,
        debtPhone: String = "",
        discountSyp: Long = 0L,
        settings: SettingsEntity,
        nowMs: Long = System.currentTimeMillis(),
    ): Result<SessionEntity> {
        return db.withTransaction {
            val session = dao.getSessionById(sessionId)
                ?: return@withTransaction Result.failure(IllegalStateException("الجلسة غير موجودة"))
            val elapsedSec = ((nowMs - session.startTimeMs) / 1000L).coerceAtLeast(1L)
            val rawTimeCharge = Formatters.calculateTimeChargeSyp(
                elapsedSeconds = elapsedSec,
                hourlyRateSyp = session.hourlyRateSnapshot,
                minBillingMinutes = settings.minBillingMinutes,
                roundingStepSyp = settings.roundingStepSyp,
            )
            val ordersTotal = dao.getOrdersForSession(sessionId).sumOf { it.unitPriceSyp * it.quantity }
            val safeDiscount = discountSyp.coerceIn(0L, rawTimeCharge + ordersTotal)
            val finalTotal = (rawTimeCharge + ordersTotal - safeDiscount).coerceAtLeast(0L)
            val dateKey = Formatters.todayDateKey()

            val updated = session.copy(
                endTimeMs = nowMs,
                timeChargeSyp = rawTimeCharge,
                ordersTotalSyp = ordersTotal,
                totalSyp = finalTotal,
                status = if (asDebt) SessionStatus.CLOSED_DEBT else SessionStatus.CLOSED_CASH,
                dateKey = dateKey,
            )
            dao.updateSession(updated)

            if (asDebt && finalTotal > 0L) {
                val timeRatio = if (rawTimeCharge + ordersTotal > 0L) {
                    (rawTimeCharge - safeDiscount).coerceAtLeast(0L)
                } else 0L
                val desc = buildString {
                    append(deviceName)
                    if (rawTimeCharge > 0 && ordersTotal > 0) append(" • وقت لعب + طلبات")
                    else if (ordersTotal > 0) append(" • طلبات مقصف")
                    else append(" • وقت لعب")
                }
                dao.insertDebt(
                    DebtEntity(
                        customerName = session.customerName,
                        phone = debtPhone.trim(),
                        dateKey = dateKey,
                        createdAtMs = nowMs,
                        description = desc,
                        timePortionSyp = timeRatio,
                        buffetPortionSyp = (finalTotal - timeRatio).coerceAtLeast(0L),
                        originalAmountSyp = finalTotal,
                    )
                )
            }
            Result.success(updated)
        }
    }

    // --- Buffet ---
    suspend fun saveBuffetItem(
        id: Long?,
        name: String,
        category: String,
        priceSyp: Long,
        imagePath: String? = null,
    ) {
        if (id == null || id == 0L) {
            dao.insertBuffetItem(
                BuffetItemEntity(
                    name = name.trim(),
                    category = category,
                    priceSyp = priceSyp.coerceAtLeast(0L),
                    imagePath = imagePath,
                )
            )
        } else {
            val existing = dao.getBuffetItemsOnce().find { it.id == id } ?: return
            if (existing.imagePath != imagePath) {
                com.example.util.LocalImageStore.deleteFileQuietly(existing.imagePath)
            }
            dao.updateBuffetItem(
                existing.copy(
                    name = name.trim(),
                    category = category,
                    priceSyp = priceSyp.coerceAtLeast(0L),
                    imagePath = imagePath,
                )
            )
        }
    }

    suspend fun toggleBuffetItemAvailability(item: BuffetItemEntity) {
        dao.updateBuffetItem(item.copy(isAvailable = !item.isAvailable))
    }

    suspend fun deleteBuffetItem(id: Long) {
        val existing = dao.getBuffetItemsOnce().find { it.id == id }
        com.example.util.LocalImageStore.deleteFileQuietly(existing?.imagePath)
        dao.deleteBuffetItemById(id)
    }

    // --- Debts ---
    suspend fun addManualDebt(
        customerName: String,
        phone: String,
        description: String,
        amountSyp: Long,
        timePortionSyp: Long,
        buffetPortionSyp: Long,
    ) {
        dao.insertDebt(
            DebtEntity(
                customerName = customerName.trim(),
                phone = phone.trim(),
                dateKey = Formatters.todayDateKey(),
                createdAtMs = System.currentTimeMillis(),
                description = description.trim().ifEmpty { "حساب آجل" },
                timePortionSyp = timePortionSyp,
                buffetPortionSyp = buffetPortionSyp,
                originalAmountSyp = amountSyp.coerceAtLeast(1L),
            )
        )
    }

    suspend fun recordDebtPayment(debtId: Long, amountSyp: Long) {
        db.withTransaction {
            val debt = dao.getDebtsOnce().find { it.id == debtId } ?: return@withTransaction
            val pay = amountSyp.coerceIn(1L, debt.remainingSyp)
            val now = System.currentTimeMillis()
            val newPaid = debt.paidAmountSyp + pay
            val settled = newPaid >= debt.originalAmountSyp
            dao.updateDebt(debt.copy(paidAmountSyp = newPaid, isSettled = settled))
            dao.insertDebtPayment(
                DebtPaymentEntity(
                    debtId = debtId,
                    amountSyp = pay,
                    dateKey = Formatters.todayDateKey(),
                    paidAtMs = now,
                )
            )
        }
    }

    suspend fun deleteDebt(debtId: Long) = dao.deleteDebtById(debtId)

    // --- Reservations with Conflict Detection ---
    suspend fun createReservation(
        device: DeviceEntity,
        customerName: String,
        phone: String,
        dateKey: String,
        startMinutesOfDay: Int,
        durationMinutes: Int,
        depositSyp: Long,
        notes: String,
    ): Result<Long> {
        val existing = dao.getReservationsForDeviceDate(device.id, dateKey)
        val conflict = existing.find {
            Formatters.doTimeRangesOverlap(
                startA = startMinutesOfDay,
                durationA = durationMinutes,
                startB = it.startMinutesOfDay,
                durationB = it.durationMinutes,
            )
        }
        if (conflict != null) {
            val range = Formatters.formatTimeRange(conflict.startMinutesOfDay, conflict.durationMinutes)
            return Result.failure(
                IllegalStateException("تعارض حجز! الجهاز محجوز لـ «${conflict.customerName}» ($range)")
            )
        }
        val id = dao.insertReservation(
            ReservationEntity(
                deviceId = device.id,
                deviceName = device.name,
                customerName = customerName.trim(),
                phone = phone.trim(),
                dateKey = dateKey,
                startMinutesOfDay = startMinutesOfDay,
                durationMinutes = durationMinutes,
                depositSyp = depositSyp.coerceAtLeast(0L),
                status = ReservationStatus.UPCOMING,
                notes = notes.trim(),
            )
        )
        return Result.success(id)
    }

    suspend fun cancelReservation(id: Long) {
        val existing = dao.getReservationsOnce().find { it.id == id } ?: return
        dao.updateReservation(existing.copy(status = ReservationStatus.CANCELLED))
    }

    suspend fun seatReservation(reservation: ReservationEntity, settings: SettingsEntity): Result<Long> {
        val device = dao.getDevicesOnce().find { it.id == reservation.deviceId }
            ?: return Result.failure(IllegalStateException("الجهاز غير موجود"))
        val res = startSession(
            device = device,
            customerName = reservation.customerName,
            plannedDurationMinutes = reservation.durationMinutes,
            settings = settings,
        )
        if (res.isSuccess) {
            dao.updateReservation(reservation.copy(status = ReservationStatus.SEATED))
        }
        return res
    }

    suspend fun deleteReservation(id: Long) = dao.deleteReservationById(id)

    // --- Tournaments (Random Draw Knockout Bracket) ---
    suspend fun createTournamentWithRandomDraw(
        name: String,
        gameType: String,
        participantsInput: List<String>,
    ): Result<Long> {
        val cleaned = participantsInput.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (cleaned.size < 2) {
            return Result.failure(IllegalStateException("أدخل اسمين على الأقل لإجراء القرعة"))
        }
        val shuffled = cleaned.shuffled()
        val power = ceil(log2(shuffled.size.toDouble())).toInt().coerceAtLeast(1)
        val bracketSize = 2.0.pow(power).toInt()
        val totalRounds = power

        return db.withTransaction {
            val tId = dao.insertTournament(
                TournamentEntity(
                    name = name.trim().ifEmpty { "بطولة ${DeviceCategory.labelAr(gameType)}" },
                    gameType = gameType,
                    dateKey = Formatters.todayDateKey(),
                    status = TournamentStatus.ACTIVE,
                    bracketSize = bracketSize,
                )
            )
            // Build seeded bracket slots with BYEs spread evenly
            val slots = MutableList<String?>(bracketSize) { null }
            shuffled.forEachIndexed { idx, player -> slots[idx] = player }

            // Generate all matches across all rounds
            val matches = mutableListOf<TournamentMatchEntity>()
            val firstRoundMatches = bracketSize / 2
            for (i in 0 until firstRoundMatches) {
                val p1 = slots[i * 2]
                val p2 = slots[i * 2 + 1]
                val autoWinner = when {
                    p1 != null && p2 == null -> p1
                    p1 == null && p2 != null -> p2
                    else -> null
                }
                matches.add(
                    TournamentMatchEntity(
                        tournamentId = tId,
                        round = 0,
                        matchIndex = i,
                        player1 = p1,
                        player2 = p2,
                        winner = autoWinner,
                    )
                )
            }
            for (round in 1 until totalRounds) {
                val count = bracketSize / 2.0.pow(round + 1).toInt()
                for (i in 0 until count) {
                    matches.add(
                        TournamentMatchEntity(
                            tournamentId = tId,
                            round = round,
                            matchIndex = i,
                        )
                    )
                }
            }
            dao.insertTournamentMatches(matches)

            // Propagate any BYE winners into round 1
            val inserted = dao.getMatchesForTournament(tId)
            inserted.filter { it.round == 0 && it.winner != null }.forEach { byeMatch ->
                propagateWinnerInternal(tId, byeMatch)
            }
            Result.success(tId)
        }
    }

    suspend fun recordMatchResult(
        tournamentId: Long,
        matchId: Long,
        score1: Int,
        score2: Int,
        forcedWinner: String? = null,
    ): Result<Unit> {
        return db.withTransaction {
            val matches = dao.getMatchesForTournament(tournamentId)
            val match = matches.find { it.id == matchId }
                ?: return@withTransaction Result.failure(IllegalStateException("المباراة غير موجودة"))
            val p1 = match.player1 ?: return@withTransaction Result.failure(IllegalStateException("بانتظار اللاعب الأول"))
            val p2 = match.player2 ?: return@withTransaction Result.failure(IllegalStateException("بانتظار اللاعب الثاني"))
            val winner = forcedWinner ?: when {
                score1 > score2 -> p1
                score2 > score1 -> p2
                else -> return@withTransaction Result.failure(IllegalStateException("لا يمكن التعادل في خروج المغلوب، حدّد الفائز"))
            }
            val updatedMatch = match.copy(score1 = score1, score2 = score2, winner = winner)
            dao.updateTournamentMatch(updatedMatch)
            propagateWinnerInternal(tournamentId, updatedMatch)
            Result.success(Unit)
        }
    }

    private suspend fun propagateWinnerInternal(tournamentId: Long, match: TournamentMatchEntity) {
        val winner = match.winner ?: return
        val allMatches = dao.getMatchesForTournament(tournamentId)
        val maxRound = allMatches.maxOfOrNull { it.round } ?: 0
        if (match.round == maxRound) {
            val tournament = dao.getTournamentsOnce().find { it.id == tournamentId } ?: return
            dao.updateTournament(tournament.copy(status = TournamentStatus.COMPLETED, winnerName = winner))
            return
        }
        val nextMatchIndex = match.matchIndex / 2
        val nextMatch = allMatches.find { it.round == match.round + 1 && it.matchIndex == nextMatchIndex } ?: return
        val isFirstSlot = match.matchIndex % 2 == 0
        val updatedNext = if (isFirstSlot) {
            nextMatch.copy(player1 = winner)
        } else {
            nextMatch.copy(player2 = winner)
        }
        dao.updateTournamentMatch(updatedNext)
    }

    suspend fun deleteTournament(tournamentId: Long) {
        db.withTransaction {
            dao.deleteMatchesForTournament(tournamentId)
            dao.deleteTournamentById(tournamentId)
        }
    }

    // --- Expenses ---
    suspend fun addExpense(dateKey: String, category: String, title: String, amountSyp: Long) {
        dao.insertExpense(
            ExpenseEntity(
                dateKey = dateKey,
                category = category,
                title = title.trim(),
                amountSyp = amountSyp.coerceAtLeast(1L),
                createdAtMs = System.currentTimeMillis(),
            )
        )
    }

    suspend fun deleteExpense(id: Long) = dao.deleteExpenseById(id)

    // --- Settings ---
    suspend fun saveSettings(settings: SettingsEntity) {
        dao.upsertSettings(settings.copy(id = 1))
    }

    // --- Backup / Restore ---
    suspend fun exportBackupJson(): String = BackupManager.exportToJson(db)

    suspend fun importBackupJson(context: Context, jsonString: String): Result<Unit> =
        BackupManager.importFromJson(context, db, jsonString)
}
