package com.ambieni.splithome.app.data.local.dao


import androidx.room.*
import com.ambieni.splithome.app.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    // Sistema di Login: Controllo credenziali esatto
    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    suspend fun login(username: String, password: String): UserEntity?

    // Estrae solo gli utenti che abitano nel Tenant (Casa) selezionato
    @Query("""
        SELECT u.* FROM users u
        INNER JOIN user_household_join uh ON u.id = uh.userId
        WHERE uh.householdId = :tenantId
    """)
    fun getUsersByHousehold(tenantId: Long): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity): Int

    @Delete
    suspend fun deleteUser(user: UserEntity): Int

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Long): UserEntity?

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>
}