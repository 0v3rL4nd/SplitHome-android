package com.ambieni.splithome.app.data.local.entity.detail

data class DebtDetail(
    val debtId: Long,
    val amountOwed: Double,
    val itemName: String,
    val creditorUsername: String
)
