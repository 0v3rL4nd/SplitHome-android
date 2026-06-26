package com.ambieni.splithome.app.data.repository

import com.ambieni.splithome.app.data.local.dao.FinanceDao
import com.ambieni.splithome.app.data.local.entity.DebtEntity
import com.ambieni.splithome.app.data.local.entity.ItemEntity
import com.ambieni.splithome.app.data.local.entity.detail.ExpenseDetail
import com.ambieni.splithome.app.data.local.entity.detail.PendingExpenseDetail
import com.ambieni.splithome.app.data.local.entity.detail.DebtDetail

import kotlinx.coroutines.flow.Flow
class FinanceRepository(private val financeDao: FinanceDao) {

    /** Spese completate (con prezzo) — schermata Spese storico */
    fun getCompletedExpenses(tenantId: Long): Flow<List<ExpenseDetail>> =
        financeDao.getCompletedExpenses(tenantId)

    /** Voci pendenti senza prezzo — schermata Bilancio sezione "da completare" */
    fun getPendingExpenses(tenantId: Long): Flow<List<PendingExpenseDetail>> =
        financeDao.getPendingExpenses(tenantId)

    fun getAllGlobalExpenses(): Flow<List<ExpenseDetail>> =
        financeDao.getAllGlobalExpenses()

    fun getDebtsForUser(userId: Long, tenantId: Long): Flow<List<DebtDetail>> =
        financeDao.getDebtsForUser(userId, tenantId)

    fun getCreditsForUser(userId: Long, tenantId: Long): Flow<List<DebtDetail>> =
        financeDao.getCreditsForUser(userId, tenantId)

    suspend fun saveExpense(item: ItemEntity): Long =
        financeDao.insertItem(item)

    suspend fun completeExpense(
        itemId: Long,
        totalPrice: Double,
        receiptNote: String,
        pricePerDebtor: Double,
        buyerId: Long,
        imagePath: String?
    ) {
        financeDao.markItemCompleted(itemId, totalPrice, receiptNote, buyerId, imagePath)
        financeDao.updateDebtAmountsForItem(itemId, pricePerDebtor)
    }

    suspend fun countDebtorsForItem(itemId: Long): Int =
        financeDao.countDebtorsForItem(itemId)

    suspend fun getDebtorIdsForItem(itemId: Long): List<Long> =
        financeDao.getDebtorIdsForItem(itemId)

    suspend fun removeSelfDebt(itemId: Long, userId: Long) {
        financeDao.removeSelfDebt(itemId, userId)
    }

    suspend fun insertMultipleDebts(debts: List<DebtEntity>) {
        financeDao.insertDebts(debts)
    }

    suspend fun updateDebt(debt: DebtEntity) {
        financeDao.updateDebt(debt)
    }

    suspend fun deleteDebt(debt: DebtEntity) {
        financeDao.deleteDebt(debt)
    }

    suspend fun deleteDebtById(debtId: Long) {
        financeDao.deleteDebtById(debtId)
    }

    suspend fun deleteExpenseById(itemId: Long) {
        financeDao.deleteItemById(itemId)
    }
}
