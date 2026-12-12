package com.pratyush.infoapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [VaultCardEntity::class, VaultFieldEntity::class, RecentActivityEntity::class],
    version = 4,
    exportSchema = false
)
abstract class VaultDatabase : RoomDatabase() {
    abstract fun vaultDao(): VaultDao

    companion object {
        @Volatile
        private var INSTANCE: VaultDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE vault_cards ADD COLUMN category TEXT DEFAULT NULL")
                db.execSQL(
                    """
                    UPDATE vault_cards SET category = CASE type
                        WHEN 'DOCUMENT' THEN 'documents'
                        WHEN 'PROFILE' THEN 'ids'
                        WHEN 'CONTACT' THEN 'contact'
                        WHEN 'ADDRESS' THEN 'address'
                        WHEN 'CERTIFICATE' THEN 'certificates'
                        WHEN 'VEHICLE' THEN 'others'
                        WHEN 'CUSTOM' THEN 'others'
                        ELSE 'others'
                    END
                    WHERE category IS NULL
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS recent_activities (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        activityType TEXT NOT NULL,
                        resourceKey TEXT NOT NULL,
                        sourceCardId INTEGER NOT NULL,
                        sourceCardTitle TEXT NOT NULL,
                        sourceCategory TEXT NOT NULL,
                        fieldLabel TEXT,
                        copiedText TEXT,
                        attachmentUri TEXT,
                        attachmentName TEXT,
                        timestamp INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_recent_activities_resourceKey ON recent_activities(resourceKey)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_recent_activities_timestamp ON recent_activities(timestamp)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE vault_cards ADD COLUMN attachmentNames TEXT DEFAULT NULL")
            }
        }

        fun getInstance(context: Context): VaultDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VaultDatabase::class.java,
                    "personal_info_vault.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
