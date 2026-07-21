package com.ambieni.splithome.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "debts",
    foreignKeys = [
        ForeignKey(entity = HouseholdEntity::class, parentColumns = ["id"], childColumns = ["householdId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = ItemEntity::class, parentColumns = ["id"], childColumns = ["itemId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["debtorUserId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("householdId"), Index("itemId"), Index("debtorUserId")]
)
data class DebtEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val householdId: Long,  // IL FILTRO MULTI-TENANT
    val itemId: Long,       // Riferimento allo scontrino (ItemEntity)
    val debtorUserId: Long, // Chi deve restituire i soldi
    val amountOwed: Double, // La quota esatta (es. prezzo totale diviso 3)
    val isPaid: Boolean = false // Appena diventa true, il debito scompare dalla dashboard
)