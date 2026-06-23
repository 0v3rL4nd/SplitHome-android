package com.ambieni.splithome.app.data.local.entity


import androidx.room.*

@Entity(
    tableName = "debts",
    foreignKeys = [
        ForeignKey(
            entity = ItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["itemId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["debtorUserId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["itemId"]), Index(value = ["debtorUserId"])]
)
data class DebtEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val itemId: Long,         // Riferimento alla spesa
    val debtorUserId: Long,   // Chi deve restituire la quota
    val amountOwed: Double,   // La quota matematica esatta (es. 15.50 / 4)
    val isPaid: Boolean = false, // Se true, questo debito finisce nello storico
    val householdId: Long
)