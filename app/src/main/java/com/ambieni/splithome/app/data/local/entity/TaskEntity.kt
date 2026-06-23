package com.ambieni.splithome.app.data.local.entity

import androidx.room.*
@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["assignedUserId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["addedByUserId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["assignedUserId"]), Index(value = ["addedByUserId"])]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val completionDateTimestamp: Long? = null, // Salviamo le date come Long (millisecondi) in SQLite
    val assignedUserId: Long,
    val addedByUserId: Long,
    val householdId: Long
)