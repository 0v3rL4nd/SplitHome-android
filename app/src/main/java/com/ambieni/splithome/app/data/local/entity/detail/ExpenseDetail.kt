package com.ambieni.splithome.app.data.local.entity.detail

/**
 * Proiezione di una spesa con il nome del compratore.
 * Restituita dalla query JOIN di FinanceDao.getExpensesForHousehold().
 */
data class ExpenseDetail(
    val itemId: Long,
    val itemName: String,
    val totalPrice: Double,
    val dateTimestamp: Long,
    val buyerUsername: String,
    val buyerFirstName: String,
    val buyerLastName: String,
    val receiptImagePath: String? = null,
    val receiptNote: String? = null,
    val householdName: String? = null
) {
    val buyerFullName: String get() = "$buyerFirstName $buyerLastName"
}
