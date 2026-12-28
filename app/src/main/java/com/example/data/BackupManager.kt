package com.example.data

import android.content.Context
import androidx.room.withTransaction
import com.example.data.local.BuffetItemEntity
import com.example.data.local.DebtEntity
import com.example.data.local.DebtPaymentEntity
import com.example.data.local.DeviceEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.KhawajaDatabase
import com.example.data.local.ReservationEntity
import com.example.data.local.SessionEntity
import com.example.data.local.SessionOrderEntity
import com.example.data.local.SettingsEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentMatchEntity
import com.example.util.LocalImageStore
import org.json.JSONArray
import org.json.JSONObject

/** Pure org.json backup & restore engine with embedded Base64 custom images */
object BackupManager {
    private const val BACKUP_VERSION = 2

    suspend fun exportToJson(db: KhawajaDatabase): String {
        val dao = db.dao()
        val root = JSONObject()
        root.put("app", "AlKhawajaLounge")
        root.put("version", BACKUP_VERSION)
        root.put("exportedAtMs", System.currentTimeMillis())

        val settings = dao.getSettingsOnce() ?: SettingsEntity()
        root.put("settings", JSONObject().apply {
            put("playstationRateSyp", settings.playstationRateSyp)
            put("wheelRateSyp", settings.wheelRateSyp)
            put("foosballRateSyp", settings.foosballRateSyp)
            put("billiardsRateSyp", settings.billiardsRateSyp)
            put("minBillingMinutes", settings.minBillingMinutes)
            put("roundingStepSyp", settings.roundingStepSyp)
            put("soundEnabled", settings.soundEnabled)
        })

        root.put("devices", JSONArray().apply {
            dao.getDevicesOnce().forEach { d ->
                put(JSONObject().apply {
                    put("id", d.id); put("name", d.name); put("category", d.category)
                    put("zone", d.zone); put("sortOrder", d.sortOrder); put("isActive", d.isActive)
                    LocalImageStore.encodeFileToBase64(d.imagePath)?.let { put("imageBase64", it) }
                })
            }
        })

        root.put("buffetItems", JSONArray().apply {
            dao.getBuffetItemsOnce().forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id); put("name", b.name); put("category", b.category)
                    put("priceSyp", b.priceSyp); put("isAvailable", b.isAvailable)
                    LocalImageStore.encodeFileToBase64(b.imagePath)?.let { put("imageBase64", it) }
                })
            }
        })

        root.put("sessions", JSONArray().apply {
            dao.getSessionsOnce().forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id); put("deviceId", s.deviceId); put("customerName", s.customerName)
                    put("startTimeMs", s.startTimeMs)
                    if (s.endTimeMs != null) put("endTimeMs", s.endTimeMs)
                    if (s.plannedDurationMinutes != null) put("plannedDurationMinutes", s.plannedDurationMinutes)
                    put("hourlyRateSnapshot", s.hourlyRateSnapshot)
                    put("timeChargeSyp", s.timeChargeSyp); put("ordersTotalSyp", s.ordersTotalSyp)
                    put("totalSyp", s.totalSyp); put("status", s.status); put("dateKey", s.dateKey)
                    put("warned5Min", s.warned5Min); put("warnedExpired", s.warnedExpired)
                })
            }
        })

        root.put("sessionOrders", JSONArray().apply {
            dao.getAllSessionOrdersOnce().forEach { o ->
                put(JSONObject().apply {
                    put("id", o.id); put("sessionId", o.sessionId); put("itemId", o.itemId)
                    put("itemName", o.itemName); put("unitPriceSyp", o.unitPriceSyp)
                    put("quantity", o.quantity); put("addedAtMs", o.addedAtMs)
                })
            }
        })

        root.put("debts", JSONArray().apply {
            dao.getDebtsOnce().forEach { d ->
                put(JSONObject().apply {
                    put("id", d.id); put("customerName", d.customerName); put("phone", d.phone)
                    put("dateKey", d.dateKey); put("createdAtMs", d.createdAtMs)
                    put("description", d.description); put("timePortionSyp", d.timePortionSyp)
                    put("buffetPortionSyp", d.buffetPortionSyp)
                    put("originalAmountSyp", d.originalAmountSyp)
                    put("paidAmountSyp", d.paidAmountSyp); put("isSettled", d.isSettled)
                })
            }
        })

        root.put("debtPayments", JSONArray().apply {
            dao.getDebtPaymentsOnce().forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id); put("debtId", p.debtId); put("amountSyp", p.amountSyp)
                    put("dateKey", p.dateKey); put("paidAtMs", p.paidAtMs)
                })
            }
        })

        root.put("reservations", JSONArray().apply {
            dao.getReservationsOnce().forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id); put("deviceId", r.deviceId); put("deviceName", r.deviceName)
                    put("customerName", r.customerName); put("phone", r.phone); put("dateKey", r.dateKey)
                    put("startMinutesOfDay", r.startMinutesOfDay); put("durationMinutes", r.durationMinutes)
                    put("depositSyp", r.depositSyp); put("status", r.status); put("notes", r.notes)
                })
            }
        })

        root.put("tournaments", JSONArray().apply {
            dao.getTournamentsOnce().forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id); put("name", t.name); put("gameType", t.gameType)
                    put("dateKey", t.dateKey); put("status", t.status)
                    if (t.winnerName != null) put("winnerName", t.winnerName)
                    put("bracketSize", t.bracketSize)
                })
            }
        })

        root.put("tournamentMatches", JSONArray().apply {
            dao.getAllTournamentMatchesOnce().forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id); put("tournamentId", m.tournamentId)
                    put("round", m.round); put("matchIndex", m.matchIndex)
                    if (m.player1 != null) put("player1", m.player1)
                    if (m.player2 != null) put("player2", m.player2)
                    if (m.score1 != null) put("score1", m.score1)
                    if (m.score2 != null) put("score2", m.score2)
                    if (m.winner != null) put("winner", m.winner)
                })
            }
        })

        root.put("expenses", JSONArray().apply {
            dao.getExpensesOnce().forEach { e ->
                put(JSONObject().apply {
                    put("id", e.id); put("dateKey", e.dateKey); put("category", e.category)
                    put("title", e.title); put("amountSyp", e.amountSyp); put("createdAtMs", e.createdAtMs)
                })
            }
        })

        return root.toString(2)
    }

    suspend fun importFromJson(context: Context, db: KhawajaDatabase, jsonString: String): Result<Unit> {
        return runCatching {
            val root = JSONObject(jsonString)
            require(root.optString("app") == "AlKhawajaLounge") {
                "ملف النسخة الاحتياطية غير صالح أو لا يخص صالة الخواجة"
            }
            val dao = db.dao()
            db.withTransaction {
                dao.clearSessionOrders()
                dao.clearSessions()
                dao.clearDebtPayments()
                dao.clearDebts()
                dao.clearReservations()
                dao.clearTournamentMatches()
                dao.clearTournaments()
                dao.clearExpenses()
                dao.clearBuffetItems()
                dao.clearDevices()
                dao.clearSettings()

                root.optJSONObject("settings")?.let { s ->
                    dao.upsertSettings(
                        SettingsEntity(
                            id = 1,
                            playstationRateSyp = s.optLong("playstationRateSyp", 10000L),
                            wheelRateSyp = s.optLong("wheelRateSyp", 15000L),
                            foosballRateSyp = s.optLong("foosballRateSyp", 8000L),
                            billiardsRateSyp = s.optLong("billiardsRateSyp", 12000L),
                            minBillingMinutes = s.optInt("minBillingMinutes", 15),
                            roundingStepSyp = s.optLong("roundingStepSyp", 500L),
                            soundEnabled = s.optBoolean("soundEnabled", true),
                        )
                    )
                } ?: dao.upsertSettings(SettingsEntity())

                root.optJSONArray("devices")?.let { arr ->
                    val list = (0 until arr.length()).map { i ->
                        val o = arr.getJSONObject(i)
                        val restoredPath = if (o.has("imageBase64")) {
                            LocalImageStore.saveFromBase64(context, o.optString("imageBase64"), "device")
                        } else null
                        DeviceEntity(
                            id = o.getLong("id"), name = o.getString("name"),
                            category = o.getString("category"), zone = o.getString("zone"),
                            sortOrder = o.optInt("sortOrder", i + 1),
                            isActive = o.optBoolean("isActive", true),
                            imagePath = restoredPath,
                        )
                    }
                    dao.insertDevices(list)
                }

                root.optJSONArray("buffetItems")?.let { arr ->
                    val list = (0 until arr.length()).map { i ->
                        val o = arr.getJSONObject(i)
                        val restoredPath = if (o.has("imageBase64")) {
                            LocalImageStore.saveFromBase64(context, o.optString("imageBase64"), "buffet")
                        } else null
                        BuffetItemEntity(
                            id = o.getLong("id"), name = o.getString("name"),
                            category = o.getString("category"), priceSyp = o.getLong("priceSyp"),
                            isAvailable = o.optBoolean("isAvailable", true),
                            imagePath = restoredPath,
                        )
                    }
                    dao.insertBuffetItems(list)
                }

                root.optJSONArray("sessions")?.let { arr ->
                    val list = (0 until arr.length()).map { i ->
                        val o = arr.getJSONObject(i)
                        SessionEntity(
                            id = o.getLong("id"), deviceId = o.getLong("deviceId"),
                            customerName = o.getString("customerName"),
                            startTimeMs = o.getLong("startTimeMs"),
                            endTimeMs = if (o.has("endTimeMs")) o.getLong("endTimeMs") else null,
                            plannedDurationMinutes = if (o.has("plannedDurationMinutes")) o.getInt("plannedDurationMinutes") else null,
                            hourlyRateSnapshot = o.getLong("hourlyRateSnapshot"),
                            timeChargeSyp = o.optLong("timeChargeSyp", 0L),
                            ordersTotalSyp = o.optLong("ordersTotalSyp", 0L),
                            totalSyp = o.optLong("totalSyp", 0L),
                            status = o.getString("status"), dateKey = o.getString("dateKey"),
                            warned5Min = o.optBoolean("warned5Min", false),
                            warnedExpired = o.optBoolean("warnedExpired", false),
                        )
                    }
                    dao.insertSessions(list)
                }

                root.optJSONArray("sessionOrders")?.let { arr ->
                    val list = (0 until arr.length()).map { i ->
                        val o = arr.getJSONObject(i)
                        SessionOrderEntity(
                            id = o.getLong("id"), sessionId = o.getLong("sessionId"),
                            itemId = o.getLong("itemId"), itemName = o.getString("itemName"),
                            unitPriceSyp = o.getLong("unitPriceSyp"), quantity = o.getInt("quantity"),
                            addedAtMs = o.getLong("addedAtMs"),
                        )
                    }
                    dao.insertSessionOrders(list)
                }

                root.optJSONArray("debts")?.let { arr ->
                    val list = (0 until arr.length()).map { i ->
                        val o = arr.getJSONObject(i)
                        DebtEntity(
                            id = o.getLong("id"), customerName = o.getString("customerName"),
                            phone = o.optString("phone", ""), dateKey = o.getString("dateKey"),
                            createdAtMs = o.getLong("createdAtMs"), description = o.getString("description"),
                            timePortionSyp = o.optLong("timePortionSyp", 0L),
                            buffetPortionSyp = o.optLong("buffetPortionSyp", 0L),
                            originalAmountSyp = o.getLong("originalAmountSyp"),
                            paidAmountSyp = o.optLong("paidAmountSyp", 0L),
                            isSettled = o.optBoolean("isSettled", false),
                        )
                    }
                    dao.insertDebts(list)
                }

                root.optJSONArray("debtPayments")?.let { arr ->
                    val list = (0 until arr.length()).map { i ->
                        val o = arr.getJSONObject(i)
                        DebtPaymentEntity(
                            id = o.getLong("id"), debtId = o.getLong("debtId"),
                            amountSyp = o.getLong("amountSyp"), dateKey = o.getString("dateKey"),
                            paidAtMs = o.getLong("paidAtMs"),
                        )
                    }
                    dao.insertDebtPayments(list)
                }

                root.optJSONArray("reservations")?.let { arr ->
                    val list = (0 until arr.length()).map { i ->
                        val o = arr.getJSONObject(i)
                        ReservationEntity(
                            id = o.getLong("id"), deviceId = o.getLong("deviceId"),
                            deviceName = o.getString("deviceName"),
                            customerName = o.getString("customerName"),
                            phone = o.optString("phone", ""), dateKey = o.getString("dateKey"),
                            startMinutesOfDay = o.getInt("startMinutesOfDay"),
                            durationMinutes = o.getInt("durationMinutes"),
                            depositSyp = o.optLong("depositSyp", 0L),
                            status = o.getString("status"), notes = o.optString("notes", ""),
                        )
                    }
                    dao.insertReservations(list)
                }

                root.optJSONArray("tournaments")?.let { arr ->
                    val list = (0 until arr.length()).map { i ->
                        val o = arr.getJSONObject(i)
                        TournamentEntity(
                            id = o.getLong("id"), name = o.getString("name"),
                            gameType = o.getString("gameType"), dateKey = o.getString("dateKey"),
                            status = o.getString("status"),
                            winnerName = if (o.has("winnerName")) o.getString("winnerName") else null,
                            bracketSize = o.getInt("bracketSize"),
                        )
                    }
                    dao.insertTournaments(list)
                }

                root.optJSONArray("tournamentMatches")?.let { arr ->
                    val list = (0 until arr.length()).map { i ->
                        val o = arr.getJSONObject(i)
                        TournamentMatchEntity(
                            id = o.getLong("id"), tournamentId = o.getLong("tournamentId"),
                            round = o.getInt("round"), matchIndex = o.getInt("matchIndex"),
                            player1 = if (o.has("player1")) o.getString("player1") else null,
                            player2 = if (o.has("player2")) o.getString("player2") else null,
                            score1 = if (o.has("score1")) o.getInt("score1") else null,
                            score2 = if (o.has("score2")) o.getInt("score2") else null,
                            winner = if (o.has("winner")) o.getString("winner") else null,
                        )
                    }
                    dao.insertTournamentMatches(list)
                }

                root.optJSONArray("expenses")?.let { arr ->
                    val list = (0 until arr.length()).map { i ->
                        val o = arr.getJSONObject(i)
                        ExpenseEntity(
                            id = o.getLong("id"), dateKey = o.getString("dateKey"),
                            category = o.getString("category"), title = o.getString("title"),
                            amountSyp = o.getLong("amountSyp"), createdAtMs = o.getLong("createdAtMs"),
                        )
                    }
                    dao.insertExpenses(list)
                }
            }
        }
    }
}
