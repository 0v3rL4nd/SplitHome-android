package com.ambieni.splithome.app.data.local.dao

import androidx.room.*
import com.ambieni.splithome.app.data.local.entity.FridgeMessageEntity
import com.ambieni.splithome.app.data.local.entity.detail.MessageWithAuthor
import kotlinx.coroutines.flow.Flow

@Dao
interface FridgeMessageDao {

    @Query("""
        SELECT m.*, u.username AS authorName 
        FROM fridge_messages m
        INNER JOIN users u ON m.authorId = u.id
        WHERE m.householdId = :tenantId
        ORDER BY m.timestamp DESC
    """)
    fun getMessagesByHousehold(tenantId: Long): Flow<List<MessageWithAuthor>>

    // Usato da FridgeMessageRepository.allMessagesWithAuthor
    @Query("""
        SELECT m.*, u.username AS authorName, h.name AS householdName
        FROM fridge_messages m
        INNER JOIN users u ON m.authorId = u.id
        INNER JOIN households h ON m.householdId = h.id
        ORDER BY m.timestamp DESC
    """)
    fun getAllMessagesWithAuthor(): Flow<List<MessageWithAuthor>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: FridgeMessageEntity): Long

    @Update
    suspend fun updateMessage(message: FridgeMessageEntity): Int

    @Delete
    suspend fun deleteMessage(message: FridgeMessageEntity): Int
}
