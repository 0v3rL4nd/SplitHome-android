package com.ambieni.splithome.app.data.local.entity

import androidx.room.*

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,
    val firstName: String,
    val lastName: String,
    val role: String, // Es: "ROLE_USER", "ROLE_GRADMIN"
    val password: String,
    val householdId: Long? = null
)

