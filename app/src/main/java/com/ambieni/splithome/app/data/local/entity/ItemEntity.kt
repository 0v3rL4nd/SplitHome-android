package com.ambieni.splithome.app.data.local.entity

import androidx.room.*
@Entity(
    tableName = "shopping_items",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["boughtByUserId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["boughtByUserId"])]
)
data class ItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String,
    val price: Double = 0.0,
    val isPurchased: Boolean = false,
    val boughtByUserId: Long, // L'utente che ha anticipato i soldi (o che ha aggiunto l'item alla lista)
    val householdId: Long
)