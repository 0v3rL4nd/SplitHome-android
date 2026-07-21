package com.ambieni.splithome.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "shopping_items",
    foreignKeys = [
        ForeignKey(entity = HouseholdEntity::class, parentColumns = ["id"], childColumns = ["householdId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["boughtByUserId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("householdId"), Index("boughtByUserId")]
)
data class ItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val householdId: Long,
    val name: String,
    val description: String,
    val price: Double = 0.0,          // 0.0 finché non viene completata nel Bilancio
    val isPurchased: Boolean = true,
    val isCompleted: Boolean = false,  // false = voce di lista; true = spesa saldabile
    val receiptNote: String = "",      // nota/descrizione scontrino (facoltativa)
    val receiptImagePath: String? = null, // Percorso del file immagine dello scontrino
    val boughtByUserId: Long,
    val dateTimestamp: Long = System.currentTimeMillis()
)