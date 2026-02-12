package com.onetouchreminder.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val scheduledDateTime: Long, // milliseconds
    val language: String, // "hi", "mr", "en", "ta", etc.
    val isRecurring: Boolean,
    val recurringPattern: String? = null, // "daily", "weekly", "monthly"
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val category: String = "general", // "work", "personal", "health", etc.
    val ringtoneUri: String? = null,
    val isActive: Boolean = true
)

@Dao
interface ReminderDao {
    @Insert
    suspend fun insert(reminder: Reminder): Long

    @Update
    suspend fun update(reminder: Reminder)

    @Delete
    suspend fun delete(reminder: Reminder)

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getReminderById(id: Int): Reminder?

    @Query("SELECT * FROM reminders WHERE isActive = 1 ORDER BY scheduledDateTime ASC")
    fun getAllReminders(): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE isCompleted = 0 AND isActive = 1 ORDER BY scheduledDateTime ASC")
    fun getActiveReminders(): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE scheduledDateTime <= :currentTime AND isCompleted = 0 AND isActive = 1")
    suspend fun getTriggeredReminders(currentTime: Long): List<Reminder>

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminder(id: Int)

    @Query("UPDATE reminders SET isCompleted = 1 WHERE id = :id")
    suspend fun markAsCompleted(id: Int)
}

// Subscription Status
@Entity(tableName = "subscription_status")
data class SubscriptionStatus(
    @PrimaryKey
    val id: Int = 1,
    val isPremium: Boolean = false,
    val subscriptionExpiry: Long = 0, // milliseconds
    val trialEndsAt: Long = 0,
    val purchaseToken: String = "",
    val productId: String = ""
)

@Dao
interface SubscriptionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateSubscription(subscription: SubscriptionStatus)

    @Query("SELECT * FROM subscription_status WHERE id = 1")
    fun getSubscriptionStatus(): Flow<SubscriptionStatus>

    @Query("SELECT * FROM subscription_status WHERE id = 1")
    suspend fun getSubscriptionStatusOnce(): SubscriptionStatus?
}

// Referral Code
@Entity(tableName = "referral_codes")
data class ReferralCode(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val code: String,
    val freeDays: Int, // 7, 30, 90
    val usedCount: Int = 0,
    val maxUses: Int = 0, // 0 = unlimited
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface ReferralCodeDao {
    @Insert
    suspend fun insertCode(code: ReferralCode): Long

    @Query("SELECT * FROM referral_codes WHERE code = :code")
    suspend fun getCodeByValue(code: String): ReferralCode?

    @Query("UPDATE referral_codes SET usedCount = usedCount + 1 WHERE id = :id")
    suspend fun incrementUsage(id: Int)
}
