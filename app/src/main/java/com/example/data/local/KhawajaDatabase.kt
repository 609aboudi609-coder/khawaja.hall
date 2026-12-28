package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        DeviceEntity::class,
        SessionEntity::class,
        SessionOrderEntity::class,
        BuffetItemEntity::class,
        DebtEntity::class,
        DebtPaymentEntity::class,
        ReservationEntity::class,
        TournamentEntity::class,
        TournamentMatchEntity::class,
        ExpenseEntity::class,
        SettingsEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class KhawajaDatabase : RoomDatabase() {
    abstract fun dao(): KhawajaDao

    companion object {
        @Volatile
        private var instance: KhawajaDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE devices ADD COLUMN imagePath TEXT")
                db.execSQL("ALTER TABLE buffet_items ADD COLUMN imagePath TEXT")
            }
        }

        fun getInstance(context: Context): KhawajaDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    KhawajaDatabase::class.java,
                    "khawaja_lounge.db",
                ).addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
