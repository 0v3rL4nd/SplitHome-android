package com.ambieni.splithome.app.data.local.entity


import androidx.room.Entity

@Entity(
    tableName = "user_household_join",
    primaryKeys = ["userId", "householdId"]
)
data class UserHouseholdCrossRef(
    val userId: Long,
    val householdId: Long,
    val roleInHouse: String // Es. "ADMIN" o "MEMBER" specifico per questa casa
)