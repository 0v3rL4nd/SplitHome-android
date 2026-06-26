package com.ambieni.splithome.app.data.local.dao

import androidx.room.*
import com.ambieni.splithome.app.data.local.entity.TaskEntity
import com.ambieni.splithome.app.data.local.entity.detail.TaskDetail
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("""
        SELECT t.*, u1.username AS assignedUserName, u2.username AS addedByUserName, u3.username AS completedByUserName
        FROM tasks t 
        INNER JOIN users u1 ON t.assignedUserId = u1.id 
        INNER JOIN users u2 ON t.addedByUserId = u2.id 
        LEFT JOIN users u3 ON t.completedByUserId = u3.id
        WHERE t.householdId = :tenantId AND t.isCompleted = 0 
        ORDER BY t.id DESC
    """)
    fun getActiveTasksWithUsers(tenantId: Long): Flow<List<TaskDetail>>

    @Query("""
        SELECT t.*, u1.username AS assignedUserName, u2.username AS addedByUserName, u3.username AS completedByUserName
        FROM tasks t 
        INNER JOIN users u1 ON t.assignedUserId = u1.id 
        INNER JOIN users u2 ON t.addedByUserId = u2.id 
        LEFT JOIN users u3 ON t.completedByUserId = u3.id
        WHERE t.householdId = :tenantId AND t.isCompleted = 1 
        ORDER BY t.completionDateTimestamp DESC
    """)
    fun getHistoryTasksWithUsers(tenantId: Long): Flow<List<TaskDetail>>

    // Restituisce i task assegnati a un utente specifico, usati per le notifiche
    @Query("""
        SELECT t.*, u1.username AS assignedUserName, u2.username AS addedByUserName, u3.username AS completedByUserName
        FROM tasks t 
        INNER JOIN users u1 ON t.assignedUserId = u1.id 
        INNER JOIN users u2 ON t.addedByUserId = u2.id 
        LEFT JOIN users u3 ON t.completedByUserId = u3.id
        WHERE t.assignedUserId = :userId AND t.isCompleted = 0
    """)
    fun getPendingTasksForUser(userId: Long): Flow<List<TaskDetail>>

    @Query("""
        SELECT t.*, u1.username AS assignedUserName, u2.username AS addedByUserName, u3.username AS completedByUserName, h.name AS householdName
        FROM tasks t 
        INNER JOIN users u1 ON t.assignedUserId = u1.id 
        INNER JOIN users u2 ON t.addedByUserId = u2.id 
        LEFT JOIN users u3 ON t.completedByUserId = u3.id
        INNER JOIN households h ON t.householdId = h.id
        ORDER BY t.id DESC
    """)
    fun getAllGlobalTasksWithDetails(): Flow<List<TaskDetail>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity): Int

    @Delete
    suspend fun deleteTask(task: TaskEntity): Int
}
