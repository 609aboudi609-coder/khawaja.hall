package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KhawajaDao {
    // Devices
    @Query("SELECT * FROM devices ORDER BY sortOrder ASC, id ASC")
    fun observeDevices(): Flow<List<DeviceEntity>>

    @Query("SELECT * FROM devices ORDER BY sortOrder ASC, id ASC")
    suspend fun getDevicesOnce(): List<DeviceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: DeviceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevices(devices: List<DeviceEntity>)

    @Update
    suspend fun updateDevice(device: DeviceEntity)

    @Query("DELETE FROM devices WHERE id = :id")
    suspend fun deleteDeviceById(id: Long)

    // Sessions
    @Query("SELECT * FROM sessions WHERE status = 'ACTIVE' ORDER BY startTimeMs ASC")
    fun observeActiveSessions(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions ORDER BY startTimeMs DESC")
    fun observeAllSessions(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions ORDER BY startTimeMs DESC")
    suspend fun getSessionsOnce(): List<SessionEntity>

    @Query("SELECT * FROM sessions WHERE id = :id LIMIT 1")
    suspend fun getSessionById(id: Long): SessionEntity?

    @Query("SELECT * FROM sessions WHERE deviceId = :deviceId AND status = 'ACTIVE' LIMIT 1")
    suspend fun getActiveSessionForDevice(deviceId: Long): SessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<SessionEntity>)

    @Update
    suspend fun updateSession(session: SessionEntity)

    // Session Orders
    @Query("SELECT * FROM session_orders ORDER BY addedAtMs ASC")
    fun observeAllSessionOrders(): Flow<List<SessionOrderEntity>>

    @Query("SELECT * FROM session_orders WHERE sessionId = :sessionId ORDER BY addedAtMs ASC")
    suspend fun getOrdersForSession(sessionId: Long): List<SessionOrderEntity>

    @Query("SELECT * FROM session_orders ORDER BY addedAtMs ASC")
    suspend fun getAllSessionOrdersOnce(): List<SessionOrderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionOrder(order: SessionOrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionOrders(orders: List<SessionOrderEntity>)

    @Update
    suspend fun updateSessionOrder(order: SessionOrderEntity)

    @Query("DELETE FROM session_orders WHERE id = :id")
    suspend fun deleteSessionOrderById(id: Long)

    // Buffet
    @Query("SELECT * FROM buffet_items ORDER BY category ASC, id ASC")
    fun observeBuffetItems(): Flow<List<BuffetItemEntity>>

    @Query("SELECT * FROM buffet_items ORDER BY category ASC, id ASC")
    suspend fun getBuffetItemsOnce(): List<BuffetItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuffetItem(item: BuffetItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuffetItems(items: List<BuffetItemEntity>)

    @Update
    suspend fun updateBuffetItem(item: BuffetItemEntity)

    @Query("DELETE FROM buffet_items WHERE id = :id")
    suspend fun deleteBuffetItemById(id: Long)

    // Debts
    @Query("SELECT * FROM debts ORDER BY isSettled ASC, createdAtMs DESC")
    fun observeDebts(): Flow<List<DebtEntity>>

    @Query("SELECT * FROM debts ORDER BY createdAtMs DESC")
    suspend fun getDebtsOnce(): List<DebtEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebt(debt: DebtEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebts(debts: List<DebtEntity>)

    @Update
    suspend fun updateDebt(debt: DebtEntity)

    @Query("DELETE FROM debts WHERE id = :id")
    suspend fun deleteDebtById(id: Long)

    // Debt Payments
    @Query("SELECT * FROM debt_payments ORDER BY paidAtMs DESC")
    fun observeDebtPayments(): Flow<List<DebtPaymentEntity>>

    @Query("SELECT * FROM debt_payments ORDER BY paidAtMs DESC")
    suspend fun getDebtPaymentsOnce(): List<DebtPaymentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebtPayment(payment: DebtPaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebtPayments(payments: List<DebtPaymentEntity>)

    // Reservations
    @Query("SELECT * FROM reservations ORDER BY dateKey ASC, startMinutesOfDay ASC")
    fun observeReservations(): Flow<List<ReservationEntity>>

    @Query("SELECT * FROM reservations ORDER BY dateKey ASC, startMinutesOfDay ASC")
    suspend fun getReservationsOnce(): List<ReservationEntity>

    @Query("SELECT * FROM reservations WHERE deviceId = :deviceId AND dateKey = :dateKey AND status != 'CANCELLED'")
    suspend fun getReservationsForDeviceDate(deviceId: Long, dateKey: String): List<ReservationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReservation(reservation: ReservationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReservations(reservations: List<ReservationEntity>)

    @Update
    suspend fun updateReservation(reservation: ReservationEntity)

    @Query("DELETE FROM reservations WHERE id = :id")
    suspend fun deleteReservationById(id: Long)

    // Tournaments
    @Query("SELECT * FROM tournaments ORDER BY id DESC")
    fun observeTournaments(): Flow<List<TournamentEntity>>

    @Query("SELECT * FROM tournaments ORDER BY id DESC")
    suspend fun getTournamentsOnce(): List<TournamentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournament(tournament: TournamentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournaments(tournaments: List<TournamentEntity>)

    @Update
    suspend fun updateTournament(tournament: TournamentEntity)

    @Query("DELETE FROM tournaments WHERE id = :id")
    suspend fun deleteTournamentById(id: Long)

    // Tournament Matches
    @Query("SELECT * FROM tournament_matches ORDER BY tournamentId DESC, round ASC, matchIndex ASC")
    fun observeAllTournamentMatches(): Flow<List<TournamentMatchEntity>>

    @Query("SELECT * FROM tournament_matches WHERE tournamentId = :tournamentId ORDER BY round ASC, matchIndex ASC")
    suspend fun getMatchesForTournament(tournamentId: Long): List<TournamentMatchEntity>

    @Query("SELECT * FROM tournament_matches ORDER BY tournamentId ASC, round ASC, matchIndex ASC")
    suspend fun getAllTournamentMatchesOnce(): List<TournamentMatchEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournamentMatch(match: TournamentMatchEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournamentMatches(matches: List<TournamentMatchEntity>)

    @Update
    suspend fun updateTournamentMatch(match: TournamentMatchEntity)

    @Query("DELETE FROM tournament_matches WHERE tournamentId = :tournamentId")
    suspend fun deleteMatchesForTournament(tournamentId: Long)

    // Expenses
    @Query("SELECT * FROM expenses ORDER BY dateKey DESC, createdAtMs DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY dateKey DESC, createdAtMs DESC")
    suspend fun getExpensesOnce(): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: Long)

    // Settings
    @Query("SELECT * FROM settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<SettingsEntity?>

    @Query("SELECT * FROM settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsOnce(): SettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: SettingsEntity)

    // Clear all for restore
    @Query("DELETE FROM devices") suspend fun clearDevices()
    @Query("DELETE FROM sessions") suspend fun clearSessions()
    @Query("DELETE FROM session_orders") suspend fun clearSessionOrders()
    @Query("DELETE FROM buffet_items") suspend fun clearBuffetItems()
    @Query("DELETE FROM debts") suspend fun clearDebts()
    @Query("DELETE FROM debt_payments") suspend fun clearDebtPayments()
    @Query("DELETE FROM reservations") suspend fun clearReservations()
    @Query("DELETE FROM tournaments") suspend fun clearTournaments()
    @Query("DELETE FROM tournament_matches") suspend fun clearTournamentMatches()
    @Query("DELETE FROM expenses") suspend fun clearExpenses()
    @Query("DELETE FROM settings") suspend fun clearSettings()
}
