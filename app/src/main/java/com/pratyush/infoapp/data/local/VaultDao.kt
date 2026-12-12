package com.pratyush.infoapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultDao {
    @Transaction
    @Query("SELECT * FROM vault_cards ORDER BY position ASC, id ASC")
    fun observeCards(): Flow<List<CardWithFields>>

    @Transaction
    @Query("SELECT * FROM vault_cards WHERE id = :cardId")
    suspend fun getCardById(cardId: Long): CardWithFields?

    @Query("SELECT COUNT(*) FROM vault_cards")
    suspend fun cardCount(): Int

    @Insert
    suspend fun insertCard(card: VaultCardEntity): Long

    @Update
    suspend fun updateCard(card: VaultCardEntity)

    @Insert
    suspend fun insertFields(fields: List<VaultFieldEntity>)

    @Query("DELETE FROM vault_fields WHERE cardId = :cardId")
    suspend fun deleteFieldsForCard(cardId: Long)

    @Query("DELETE FROM vault_cards WHERE id = :cardId")
    suspend fun deleteCard(cardId: Long)

    @Query("SELECT COALESCE(MAX(position), -1) FROM vault_cards")
    suspend fun lastCardPosition(): Int

    @Transaction
    suspend fun updateCardPositions(cardIdsInOrder: List<Long>) {
        cardIdsInOrder.forEachIndexed { index, id ->
            getCardById(id)?.let { relation ->
                updateCard(relation.card.copy(position = index))
            }
        }
    }

    @Query("SELECT * FROM recent_activities ORDER BY timestamp DESC, id DESC LIMIT :limit")
    fun observeRecentActivities(limit: Int = 5): Flow<List<RecentActivityEntity>>

    @Query("SELECT * FROM recent_activities WHERE resourceKey = :resourceKey LIMIT 1")
    suspend fun getRecentActivityByKey(resourceKey: String): RecentActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentActivity(activity: RecentActivityEntity)

    @Query(
        """
        DELETE FROM recent_activities
        WHERE id NOT IN (
            SELECT id FROM recent_activities ORDER BY timestamp DESC, id DESC LIMIT :limit
        )
        """
    )
    suspend fun trimRecentActivitiesToLimit(limit: Int = 5)

    @Query("DELETE FROM recent_activities WHERE sourceCardId = :cardId")
    suspend fun deleteRecentActivitiesForCard(cardId: Long)

    @Query("DELETE FROM recent_activities WHERE sourceCardId = :cardId AND activityType IN ('PDF_OPENED', 'IMAGE_OPENED')")
    suspend fun deleteAttachmentRecentActivities(cardId: Long)

    @Query("DELETE FROM recent_activities WHERE id = :activityId")
    suspend fun deleteRecentActivity(activityId: Long)

    @Query("DELETE FROM recent_activities")
    suspend fun clearRecentActivities()
}
