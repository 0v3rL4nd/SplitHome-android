package com.ambieni.splithome.app.data.local.entity.detail

import androidx.room.Embedded
import com.ambieni.splithome.app.data.local.entity.TaskEntity

/**
 * Data class di proiezione: unisce TaskEntity con i nomi degli utenti coinvolti.
 * Restituita dalle query JOIN del TaskDao.
 */
data class TaskDetail(
    @Embedded val task: TaskEntity,
    val assignedUserName: String,
    val addedByUserName: String,
    val completedByUserName: String? = null,
    val householdName: String? = null
)
