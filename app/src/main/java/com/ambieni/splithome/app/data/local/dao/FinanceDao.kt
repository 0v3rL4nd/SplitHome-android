package com.ambieni.splithome.app.data.local.dao

import androidx.room.*
import com.ambieni.splithome.app.data.local.entity.DebtEntity
import com.ambieni.splithome.app.data.local.entity.ItemEntity
import com.ambieni.splithome.app.data.local.entity.detail.DebtDetail
import com.ambieni.splithome.app.data.local.entity.detail.ExpenseDetail
import com.ambieni.splithome.app.data.local.entity.detail.PendingExpenseDetail
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {

    // -----------------------------------------------------------------------
    // SPESE (ITEMS)
    // -----------------------------------------------------------------------

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ItemEntity): Long

    @Update
    suspend fun updateItem(item: ItemEntity): Int

    @Delete
    suspend fun deleteItem(item: ItemEntity): Int

    // Lista spese COMPLETATE (con prezzo) — schermata Spese
    @Query("""
        SELECT 
            i.id AS itemId,
            i.name AS itemName,
            i.price AS totalPrice,
            i.dateTimestamp AS dateTimestamp,
            u.username AS buyerUsername,
            u.firstName AS buyerFirstName,
            u.lastName AS buyerLastName,
            i.receiptImagePath AS receiptImagePath,
            i.receiptNote AS receiptNote
        FROM shopping_items i
        INNER JOIN users u ON i.boughtByUserId = u.id
        WHERE i.householdId = :tenantId AND i.isCompleted = 1
        ORDER BY i.dateTimestamp DESC
    """)
    fun getCompletedExpenses(tenantId: Long): Flow<List<ExpenseDetail>>

    // Lista spese PENDENTI (senza prezzo ancora) — schermata Bilancio
    @Query("""
        SELECT 
            i.id AS itemId,
            i.name AS itemName,
            i.dateTimestamp AS dateTimestamp,
            u.username AS creatorUsername,
            u.firstName AS creatorFirstName,
            u.lastName AS creatorLastName,
            (SELECT GROUP_CONCAT(u2.firstName || ' ' || u2.lastName, ', ')
             FROM debts d2
             INNER JOIN users u2 ON d2.debtorUserId = u2.id
             WHERE d2.itemId = i.id) AS participantNames
        FROM shopping_items i
        INNER JOIN users u ON i.boughtByUserId = u.id
        WHERE i.householdId = :tenantId AND i.isCompleted = 0
        ORDER BY i.dateTimestamp DESC
    """)
    fun getPendingExpenses(tenantId: Long): Flow<List<PendingExpenseDetail>>

    // -----------------------------------------------------------------------
    // DEBITI
    // -----------------------------------------------------------------------

    @Query("""
        SELECT 
            d.id AS debtId, 
            d.amountOwed AS amountOwed, 
            i.name AS itemName,                 
            u.username AS creditorUsername
        FROM debts d
        INNER JOIN shopping_items i ON d.itemId = i.id
        INNER JOIN users u ON i.boughtByUserId = u.id
        WHERE d.debtorUserId = :userId 
          AND d.householdId = :tenantId 
          AND d.isPaid = 0
          AND i.isCompleted = 1
    """)
    fun getDebtsForUser(userId: Long, tenantId: Long): Flow<List<DebtDetail>>

    @Query("""
        SELECT 
            d.id AS debtId, 
            d.amountOwed AS amountOwed, 
            i.name AS itemName,                 
            u.username AS creditorUsername
        FROM debts d
        INNER JOIN shopping_items i ON d.itemId = i.id
        INNER JOIN users u ON d.debtorUserId = u.id
        WHERE i.boughtByUserId = :userId 
          AND d.householdId = :tenantId 
          AND d.isPaid = 0
          AND i.isCompleted = 1
    """)
    fun getCreditsForUser(userId: Long, tenantId: Long): Flow<List<DebtDetail>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebts(debts: List<DebtEntity>): List<Long>

    @Update
    suspend fun updateDebt(debt: DebtEntity): Int

    @Delete
    suspend fun deleteDebt(debt: DebtEntity): Int

    @Query("DELETE FROM debts WHERE id = :debtId")
    suspend fun deleteDebtById(debtId: Long)

    @Query("DELETE FROM shopping_items WHERE id = :itemId")
    suspend fun deleteItemById(itemId: Long)

    // Aggiorna amountOwed per tutti i debiti di un item (quando viene completato)
    @Query("UPDATE debts SET amountOwed = :amount WHERE itemId = :itemId")
    suspend fun updateDebtAmountsForItem(itemId: Long, amount: Double)

    // Completa una voce pendente: imposta prezzo, buyer, receiptNote e isCompleted=true
    @Query("""
        UPDATE shopping_items 
        SET price = :price, boughtByUserId = :buyerId, isCompleted = 1, isPurchased = 1, receiptNote = :receiptNote, receiptImagePath = :imagePath
        WHERE id = :itemId
    """)
    suspend fun markItemCompleted(itemId: Long, price: Double, receiptNote: String, buyerId: Long, imagePath: String?)

    // Conta i debitori di un item (per calcolare la quota pro-capite)
    @Query("SELECT COUNT(*) FROM debts WHERE itemId = :itemId")
    suspend fun countDebtorsForItem(itemId: Long): Int

    @Query("""
        SELECT 
            i.id AS itemId,
            i.name AS itemName,
            i.price AS totalPrice,
            i.dateTimestamp AS dateTimestamp,
            u.username AS buyerUsername,
            u.firstName AS buyerFirstName,
            u.lastName AS buyerLastName,
            i.receiptImagePath AS receiptImagePath,
            i.receiptNote AS receiptNote,
            h.name AS householdName
        FROM shopping_items i
        INNER JOIN users u ON i.boughtByUserId = u.id
        INNER JOIN households h ON i.householdId = h.id
        ORDER BY i.dateTimestamp DESC
    """)
    fun getAllGlobalExpenses(): Flow<List<ExpenseDetail>>

    @Query("SELECT debtorUserId FROM debts WHERE itemId = :itemId")
    suspend fun getDebtorIdsForItem(itemId: Long): List<Long>

    @Query("DELETE FROM debts WHERE itemId = :itemId AND debtorUserId = :userId")
    suspend fun removeSelfDebt(itemId: Long, userId: Long)
}
