package com.ambieni.splithome.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "user_household_join",
    primaryKeys = ["userId", "householdId"],
    foreignKeys = [
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["userId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = HouseholdEntity::class, parentColumns = ["id"], childColumns = ["householdId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("householdId")]
)
data class UserHouseholdCrossRef(
    val userId: Long,
    val householdId: Long,
    val roleInHouse: String = "MEMBER" // Permette di avere un Amministratore per ogni casa
)