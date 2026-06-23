package com.ambieni.splithome.app.data.local.dao

import androidx.room.*
import com.ambieni.splithome.app.data.local.entity.DebtEntity
import com.ambieni.splithome.app.data.local.entity.detail.DebtDetail
import kotlinx.coroutines.flow.Flow

// Il DTO specifico per la schermata delle spese

@Dao
interface DebtDao {

    @Query("""
        SELECT 
            d.id AS debtId, 
            d.amountOwed AS amountOwed, 
            i.name AS itemName,                 /* CORRETTO: Ora usa i.name dal tuo ItemEntity */
            u.username AS creditorUsername
        FROM debts d
        INNER JOIN shopping_items i ON d.itemId = i.id  /* CORRETTO: La tabella si chiama shopping_items */
        INNER JOIN users u ON i.boughtByUserId = u.id   /* CORRETTO: Ora usa boughtByUserId */
        WHERE d.debtorUserId = :userId 
          AND d.householdId = :tenantId 
          AND d.isPaid = 0
    """)
    fun getDebtsForUser(userId: Long, tenantId: Long): Flow<List<DebtDetail>>

    @Query("""
        SELECT 
            d.id AS debtId, 
            d.amountOwed AS amountOwed, 
            i.name AS itemName,
            u.username AS creditorUsername /* Qui creditorUsername conterrà in realtà il nome del DEBITORE */
        FROM debts d
        INNER JOIN shopping_items i ON d.itemId = i.id
        INNER JOIN users u ON d.debtorUserId = u.id
        WHERE i.boughtByUserId = :userId 
          AND d.householdId = :tenantId 
          AND d.isPaid = 0
    """)
    fun getCreditsForUser(userId: Long, tenantId: Long): Flow<List<DebtDetail>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebts(debts: List<DebtEntity>): List<Long>

    @Update
    suspend fun updateDebt(debt: DebtEntity): Int

    @Delete
    suspend fun deleteDebt(debt: DebtEntity): Int
}