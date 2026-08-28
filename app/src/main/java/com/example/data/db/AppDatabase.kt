package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.data.model.AuditLog
import com.example.data.model.NotificationItem
import com.example.data.model.ScanRecord
import com.example.data.model.ScanStatus
import com.example.data.model.UserRole
import com.example.data.model.ViolationSeverity

class Converters {
    @TypeConverter
    fun fromScanStatus(status: ScanStatus?): String? = status?.name

    @TypeConverter
    fun toScanStatus(value: String?): ScanStatus? = value?.let { enumValueOf<ScanStatus>(it) }

    @TypeConverter
    fun fromUserRole(role: UserRole?): String? = role?.name

    @TypeConverter
    fun toUserRole(value: String?): UserRole? = value?.let { enumValueOf<UserRole>(it) }

    @TypeConverter
    fun fromViolationSeverity(severity: ViolationSeverity?): String? = severity?.name

    @TypeConverter
    fun toViolationSeverity(value: String?): ViolationSeverity? = value?.let { enumValueOf<ViolationSeverity>(it) }
}

@Database(
    entities = [ScanRecord::class, AuditLog::class, NotificationItem::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun scanDao(): ScanDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "packcheck_db"
                ).fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
