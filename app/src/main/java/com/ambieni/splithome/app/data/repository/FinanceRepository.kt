package com.ambieni.splithome.app.data.repository

import com.ambieni.splithome.app.data.local.dao.DebtDao
import com.ambieni.splithome.app.data.local.dao.ItemDao
import com.ambieni.splithome.app.data.local.entity.DebtEntity
import com.ambieni.splithome.app.data.local.entity.ItemEntity
import com.ambieni.splithome.app.data.local.entity.detail.DebtDetail
import kotlinx.coroutines.flow.Flow

class FinanceRepository(
    private val debtDao: DebtDao,
    private val itemDao: ItemDao
) {

    // Ottiene i debiti di un utente per una casa specifica
    fun getDebtsForUser(userId: Long, tenantId: Long): Flow<List<DebtDetail>> {
        return debtDao.getDebtsForUser(userId, tenantId)
    }

    // Ottiene i crediti di un utente per una casa specifica
    fun getCreditsForUser(userId: Long, tenantId: Long): Flow<List<DebtDetail>> {
        return debtDao.getCreditsForUser(userId, tenantId)
    }

    suspend fun saveExpense(item: ItemEntity): Long {
        return itemDao.insertItem(item)
    }

    suspend fun insertMultipleDebts(debts: List<DebtEntity>) {
        debtDao.insertDebts(debts)
    }

    suspend fun updateDebt(debt: DebtEntity) {
        debtDao.updateDebt(debt)
    }

    suspend fun deleteDebt(debt: DebtEntity) {
        debtDao.deleteDebt(debt)
    }
}
