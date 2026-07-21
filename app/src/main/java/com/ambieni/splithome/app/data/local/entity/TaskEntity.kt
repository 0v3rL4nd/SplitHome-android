package com.ambieni.splithome.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(entity = HouseholdEntity::class, parentColumns = ["id"], childColumns = ["householdId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["assignedUserId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["addedByUserId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["completedByUserId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("householdId"), Index("assignedUserId"), Index("addedByUserId"), Index("completedByUserId")]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val householdId: Long, // IL FILTRO MULTI-TENANT
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val completionDateTimestamp: Long? = null,
    val assignedUserId: Long,
    val addedByUserId: Long,
    val completedByUserId: Long? = null
)