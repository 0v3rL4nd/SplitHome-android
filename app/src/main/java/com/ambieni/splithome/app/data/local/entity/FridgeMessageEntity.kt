package com.ambieni.splithome.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "fridge_messages",
    foreignKeys = [
        ForeignKey(entity = HouseholdEntity::class, parentColumns = ["id"], childColumns = ["householdId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["authorId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("householdId"), Index("authorId")]
)
data class FridgeMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val householdId: Long, // IL FILTRO MULTI-TENANT
    val content: String,
    val authorId: Long,
    val timestamp: Long = System.currentTimeMillis()
)