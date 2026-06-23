package com.ambieni.splithome.app.data.local.dao


import androidx.room.*
import com.ambieni.splithome.app.data.local.entity.HouseholdEntity
import com.ambieni.splithome.app.data.local.entity.UserHouseholdCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface HouseholdDao {

    // Trova tutte le case a cui appartiene un determinato utente (per popolare il menu a tendina)
    @Query("""
        SELECT h.* FROM households h
        INNER JOIN user_household_join uh ON h.id = uh.householdId
        WHERE uh.userId = :userId
    """)
    fun getHouseholdsForUser(userId: Long): Flow<List<HouseholdEntity>>

    // Creazione di una nuova casa
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHousehold(household: HouseholdEntity): Long

    // Inserimento della relazione Molti-a-Molti (L'utente X entra nella casa Y)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserHouseholdCrossRef(crossRef: UserHouseholdCrossRef): Long

    @Delete
    suspend fun deleteHousehold(household: HouseholdEntity): Int
}