package com.ambieni.splithome.app.data.local.entity.detail

/**
 * Data class di proiezione: unisce DebtEntity con item name e username del creditore.
 * Restituita dalle query JOIN del FinanceDao.
 */
data class DebtDetail(
    val debtId: Long,
    val amountOwed: Double,
    val itemName: String,
    val creditorUsername: String
)
