package com.jayra.app.data.db

import android.content.Context
import android.util.Base64
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import java.security.SecureRandom

@Database(
    entities = [
        DailyActivityEntity::class,
        ActivitySessionEntity::class,
        SleepLogEntity::class,
        HabitTaskEntity::class,
        PlaceVisitedEntity::class,
        WeightBmiEntity::class,
        FocusSessionEntity::class,
        AppUsageHistoryEntity::class,
        ChargingSessionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class JayraDatabase : RoomDatabase() {
    abstract fun jayraDao(): JayraDao

    companion object {
        @Volatile
        private var INSTANCE: JayraDatabase? = null

        fun getInstance(context: Context): JayraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildEncryptedDatabase(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }

        private fun buildEncryptedDatabase(context: Context): JayraDatabase {
            System.loadLibrary("sqlcipher")
            val passphrase = getOrCreatePassphrase(context)
            val factory = SupportOpenHelperFactory(passphrase)
            return Room.databaseBuilder(
                context,
                JayraDatabase::class.java,
                "jayra_encrypted.db"
            )
                .openHelperFactory(factory)
                .fallbackToDestructiveMigration()
                .build()
        }

        private fun getOrCreatePassphrase(context: Context): ByteArray {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            val prefs = EncryptedSharedPreferences.create(
                context,
                "jayra_vault_keys",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
            val existing = prefs.getString("db_passphrase_b64", null)
            if (existing != null) {
                return Base64.decode(existing, Base64.NO_WRAP)
            }
            val bytes = ByteArray(32)
            SecureRandom().nextBytes(bytes)
            prefs.edit().putString("db_passphrase_b64", Base64.encodeToString(bytes, Base64.NO_WRAP)).apply()
            return bytes
        }
    }
}
