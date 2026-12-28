package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

object DeviceCategory {
    const val PLAYSTATION = "PLAYSTATION"
    const val WHEEL = "WHEEL"
    const val FOOSBALL = "FOOSBALL"
    const val BILLIARDS = "BILLIARDS"

    fun labelAr(category: String): String = when (category) {
        PLAYSTATION -> "بلايستيشن"
        WHEEL -> "عجلة قيادة"
        FOOSBALL -> "فيشة / فرفيرة"
        BILLIARDS -> "بلياردو"
        else -> category
    }

    fun zoneFor(category: String): String = when (category) {
        PLAYSTATION -> "PS_ZONE"
        WHEEL -> "SIM_ZONE"
        FOOSBALL, BILLIARDS -> "TABLES_ZONE"
        else -> "PS_ZONE"
    }

    val all = listOf(PLAYSTATION, WHEEL, FOOSBALL, BILLIARDS)
}

object SessionStatus {
    const val ACTIVE = "ACTIVE"
    const val CLOSED_CASH = "CLOSED_CASH"
    const val CLOSED_DEBT = "CLOSED_DEBT"
}

object BuffetCategory {
    const val COLD_DRINKS = "DRINKS"
    const val HOT_DRINKS = "COFFEE"
    const val SNACKS = "SNACKS"
    const val OTHER = "OTHER"

    // Legacy aliases preserved for compatibility
    const val COFFEE = HOT_DRINKS
    const val DRINKS = COLD_DRINKS

    fun labelAr(category: String): String = when (category) {
        COLD_DRINKS -> "مشروبات باردة"
        HOT_DRINKS -> "مشروبات ساخنة"
        SNACKS -> "سناكس"
        OTHER -> "أخرى"
        else -> category
    }

    val all = listOf(COLD_DRINKS, HOT_DRINKS, SNACKS, OTHER)
}

object ExpenseCategory {
    const val ELECTRICITY = "ELECTRICITY"
    const val MAINTENANCE = "MAINTENANCE"
    const val SUPPLIES = "SUPPLIES"
    const val OTHER = "OTHER"

    fun labelAr(category: String): String = when (category) {
        ELECTRICITY -> "كهرباء ومولد"
        MAINTENANCE -> "صيانة"
        SUPPLIES -> "مشتريات مقصف"
        OTHER -> "مصاريف أخرى"
        else -> category
    }

    val all = listOf(ELECTRICITY, MAINTENANCE, SUPPLIES, OTHER)
}

object ReservationStatus {
    const val UPCOMING = "UPCOMING"
    const val SEATED = "SEATED"
    const val CANCELLED = "CANCELLED"
}

object TournamentStatus {
    const val ACTIVE = "ACTIVE"
    const val COMPLETED = "COMPLETED"
}

@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val category: String,
    val zone: String,
    val sortOrder: Int = 0,
    val isActive: Boolean = true,
    val imagePath: String? = null,
)

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val deviceId: Long,
    val customerName: String,
    val startTimeMs: Long,
    val endTimeMs: Long? = null,
    val plannedDurationMinutes: Int? = null,
    val hourlyRateSnapshot: Long,
    val timeChargeSyp: Long = 0L,
    val ordersTotalSyp: Long = 0L,
    val totalSyp: Long = 0L,
    val status: String = SessionStatus.ACTIVE,
    val dateKey: String,
    val warned5Min: Boolean = false,
    val warnedExpired: Boolean = false,
)

@Entity(tableName = "session_orders")
data class SessionOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sessionId: Long,
    val itemId: Long,
    val itemName: String,
    val unitPriceSyp: Long,
    val quantity: Int = 1,
    val addedAtMs: Long,
)

@Entity(tableName = "buffet_items")
data class BuffetItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val category: String,
    val priceSyp: Long,
    val isAvailable: Boolean = true,
    val imagePath: String? = null,
)

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val customerName: String,
    val phone: String = "",
    val dateKey: String,
    val createdAtMs: Long,
    val description: String,
    val timePortionSyp: Long = 0L,
    val buffetPortionSyp: Long = 0L,
    val originalAmountSyp: Long,
    val paidAmountSyp: Long = 0L,
    val isSettled: Boolean = false,
) {
    val remainingSyp: Long get() = (originalAmountSyp - paidAmountSyp).coerceAtLeast(0L)
}

@Entity(tableName = "debt_payments")
data class DebtPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val debtId: Long,
    val amountSyp: Long,
    val dateKey: String,
    val paidAtMs: Long,
)

@Entity(tableName = "reservations")
data class ReservationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val deviceId: Long,
    val deviceName: String,
    val customerName: String,
    val phone: String = "",
    val dateKey: String,
    val startMinutesOfDay: Int,
    val durationMinutes: Int,
    val depositSyp: Long = 0L,
    val status: String = ReservationStatus.UPCOMING,
    val notes: String = "",
)

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val gameType: String,
    val dateKey: String,
    val status: String = TournamentStatus.ACTIVE,
    val winnerName: String? = null,
    val bracketSize: Int,
)

@Entity(tableName = "tournament_matches")
data class TournamentMatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val tournamentId: Long,
    val round: Int,
    val matchIndex: Int,
    val player1: String? = null,
    val player2: String? = null,
    val score1: Int? = null,
    val score2: Int? = null,
    val winner: String? = null,
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateKey: String,
    val category: String,
    val title: String,
    val amountSyp: Long,
    val createdAtMs: Long,
)

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val playstationRateSyp: Long = 10000L,
    val wheelRateSyp: Long = 15000L,
    val foosballRateSyp: Long = 8000L,
    val billiardsRateSyp: Long = 12000L,
    val minBillingMinutes: Int = 15,
    val roundingStepSyp: Long = 500L,
    val soundEnabled: Boolean = true,
) {
    fun rateForCategory(category: String): Long = when (category) {
        DeviceCategory.PLAYSTATION -> playstationRateSyp
        DeviceCategory.WHEEL -> wheelRateSyp
        DeviceCategory.FOOSBALL -> foosballRateSyp
        DeviceCategory.BILLIARDS -> billiardsRateSyp
        else -> playstationRateSyp
    }
}
