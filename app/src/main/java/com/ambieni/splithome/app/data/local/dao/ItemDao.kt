package com.ambieni.splithome.app.data.local.dao


import androidx.room.*
import com.ambieni.splithome.app.data.local.entity.ItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    // La classica "Lista della Spesa" (cose da comprare)
    @Query("SELECT * FROM shopping_items WHERE isPurchased = 0 ORDER BY id DESC")
    fun getShoppingList(): Flow<List<ItemEntity>>

    // Lo storico delle spese fatte (es. per calcolare quanti soldi si sono spesi in un mese)
    @Query("SELECT * FROM shopping_items WHERE isPurchased = 1 ORDER BY id DESC")
    fun getPurchasedItems(): Flow<List<ItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ItemEntity): Long

    @Update
    suspend fun updateItem(item: ItemEntity): Int

    @Delete
    suspend fun deleteItem(item: ItemEntity): Int
}