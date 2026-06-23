package com.ambieni.splithome.app.data.local.dao

import androidx.room.*
import com.ambieni.splithome.app.data.local.entity.TaskEntity
import com.ambieni.splithome.app.data.local.entity.detail.TaskDetail
import kotlinx.coroutines.flow.Flow

// DTO in stile Proiezione Spring Boot

@Dao
interface TaskDao {

    // Lista Da Fare isolata per Tenant
    @Query("""
        SELECT t.*, u1.username AS assignedUserName, u2.username AS addedByUserName 
        FROM tasks t 
        INNER JOIN users u1 ON t.assignedUserId = u1.id 
        INNER JOIN users u2 ON t.addedByUserId = u2.id 
        WHERE t.isCompleted = 0 AND t.householdId = :tenantId 
        ORDER BY t.id DESC
    """)
    fun getActiveTasksWithUsers(tenantId: Long): Flow<List<TaskDetail>>

    // Storico isolato per Tenant
    @Query("""
        SELECT t.*, u1.username AS assignedUserName, u2.username AS addedByUserName 
        FROM tasks t 
        INNER JOIN users u1 ON t.assignedUserId = u1.id 
        INNER JOIN users u2 ON t.addedByUserId = u2.id 
        WHERE t.isCompleted = 1 AND t.householdId = :tenantId 
        ORDER BY t.id DESC
    """)
    fun getHistoryTasksWithUsers(tenantId: Long): Flow<List<TaskDetail>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity): Int

    @Delete
    suspend fun deleteTask(task: TaskEntity): Int
}