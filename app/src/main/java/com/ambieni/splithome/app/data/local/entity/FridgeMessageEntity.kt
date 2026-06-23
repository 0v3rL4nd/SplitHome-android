package com.ambieni.splithome.app.data.local.entity


import androidx.room.*

@Entity(
    tableName = "fridge_messages",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["authorId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["authorId"])]
)
data class FridgeMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val content: String,
    val authorId: Long,
    val timestamp: Long = System.currentTimeMillis(), // Ordine cronologico dei post-it
    val householdId: Long
)