package com.ambieni.splithome.app.data.local.entity.detail

import androidx.room.Embedded
import com.ambieni.splithome.app.data.local.entity.TaskEntity

data class TaskDetail(
    @Embedded val task: TaskEntity,
    val assignedUserName: String,
    val addedByUserName: String
)
