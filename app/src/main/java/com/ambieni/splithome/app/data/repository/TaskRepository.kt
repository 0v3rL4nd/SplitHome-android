package com.ambieni.splithome.app.data.repository

import com.ambieni.splithome.app.data.local.dao.TaskDao
import com.ambieni.splithome.app.data.local.entity.TaskEntity
import com.ambieni.splithome.app.data.local.entity.detail.TaskDetail
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    fun getActiveTasksWithUsers(tenantId: Long): Flow<List<TaskDetail>> {
        return taskDao.getActiveTasksWithUsers(tenantId)
    }

    fun getHistoryTasksWithUsers(tenantId: Long): Flow<List<TaskDetail>> {
        return taskDao.getHistoryTasksWithUsers(tenantId)
    }

    fun getPendingTasksForUser(userId: Long): Flow<List<TaskDetail>> {
        return taskDao.getPendingTasksForUser(userId)
    }

    fun getAllGlobalTasks(): Flow<List<TaskDetail>> {
        return taskDao.getAllGlobalTasksWithDetails()
    }

    suspend fun addTask(task: TaskEntity): Long {
        return taskDao.insertTask(task)
    }

    suspend fun updateTask(task: TaskEntity) {
        taskDao.updateTask(task)
    }

    suspend fun deleteTask(task: TaskEntity) {
        taskDao.deleteTask(task)
    }
}
