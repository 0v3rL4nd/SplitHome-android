package com.ambieni.splithome.app.data.local.dao

import androidx.room.*
import com.ambieni.splithome.app.data.local.entity.HouseholdEntity
import com.ambieni.splithome.app.data.local.entity.UserEntity
import com.ambieni.splithome.app.data.local.entity.UserHouseholdCrossRef
import kotlinx.coroutines.flow.Flow

/** Proiezione: utente + il suo ruolo nella casa */
data class MemberWithRole(
    @Embedded val user: UserEntity,
    val roleInHouse: String
) {
    val isHead: Boolean get() = roleInHouse == "HEAD"
    val roleLabel: String get() = if (isHead) "Capo casa" else "Membro"
}

@Dao
interface HouseholdDao {

    @Query("SELECT * FROM households ORDER BY name ASC")
    fun getAllHouseholds(): Flow<List<HouseholdEntity>>

    @Query("""
        SELECT h.* FROM households h
        INNER JOIN user_household_join uh ON h.id = uh.householdId
        WHERE uh.userId = :userId
        ORDER BY h.name ASC
    """)
    fun getHouseholdsForUser(userId: Long): Flow<List<HouseholdEntity>>

    @Query("SELECT * FROM households WHERE inviteCode = :inviteCode LIMIT 1")
    suspend fun findHouseholdByCode(inviteCode: String): HouseholdEntity?

    @Query("SELECT roleInHouse FROM user_household_join WHERE userId = :userId AND householdId = :householdId LIMIT 1")
    suspend fun getRoleInHouse(userId: Long, householdId: Long): String?

    // Lista utenti con il loro ruolo nella casa (per il pannello admin)
    @Query("""
        SELECT u.*, uh.roleInHouse AS roleInHouse
        FROM users u
        INNER JOIN user_household_join uh ON u.id = uh.userId
        WHERE uh.householdId = :householdId
        ORDER BY uh.roleInHouse DESC, u.firstName ASC
    """)
    fun getMembersWithRole(householdId: Long): Flow<List<MemberWithRole>>

    @Query("SELECT COUNT(*) FROM user_household_join WHERE householdId = :householdId")
    suspend fun getMemberCount(householdId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHousehold(household: HouseholdEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserHouseholdCrossRef(crossRef: UserHouseholdCrossRef): Long

    @Query("UPDATE user_household_join SET roleInHouse = :newRole WHERE userId = :userId AND householdId = :householdId")
    suspend fun updateMemberRole(userId: Long, householdId: Long, newRole: String)

    @Query("DELETE FROM user_household_join WHERE userId = :userId AND householdId = :householdId")
    suspend fun deleteUserHouseholdCrossRef(userId: Long, householdId: Long)

    @Delete
    suspend fun deleteHousehold(household: HouseholdEntity): Int

    @Query("DELETE FROM households WHERE id = :householdId")
    suspend fun deleteHouseholdById(householdId: Long)
}
