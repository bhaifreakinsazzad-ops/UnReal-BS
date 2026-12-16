package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        WalletLedgerEntity::class,
        DepositRequestEntity::class,
        VirtualCardEntity::class,
        VirtualCardOrderEntity::class,
        AdCampaignEntity::class,
        AiUsageEntity::class,
        ContactEntity::class,
        ConversationEntity::class,
        MessageEntity::class,
        UpgradeRequestEntity::class,
        ApplicationEntity::class,
        ErrorLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class UnRealDatabase : RoomDatabase() {
    abstract fun dao(): UnRealDao

    companion object {
        @Volatile
        private var INSTANCE: UnRealDatabase? = null

        fun getInstance(context: Context): UnRealDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    UnRealDatabase::class.java,
                    "unreal_systems.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
