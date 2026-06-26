package com.ambieni.splithome.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "households")
data class HouseholdEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,         // Es. "Casa Studenti Via Roma"
    val inviteCode: String    // Codice univoco per far unire altri coinquilini
)