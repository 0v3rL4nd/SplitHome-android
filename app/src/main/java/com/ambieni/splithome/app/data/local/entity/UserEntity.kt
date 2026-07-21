package com.ambieni.splithome.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,
    val firstName: String,
    val lastName: String,
    val password: String,
    @ColumnInfo(name = "role")
    val role: String = "USER" // ROLE_USER, ROLE_GRADMIN, ROLE_ADMIN
)