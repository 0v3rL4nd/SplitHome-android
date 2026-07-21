package com.ambieni.splithome.app.data.repository

import com.ambieni.splithome.app.data.local.dao.UserDao
import com.ambieni.splithome.app.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {

    val allUsers: Flow<List<UserEntity>> = userDao.getAllUsers()

    suspend fun login(username: String, pass: String): UserEntity? {
        return userDao.login(username, pass)
    }

    suspend fun getUserById(id: Long): UserEntity? {
        return userDao.getUserById(id)
    }

    // Estrae solo i membri della casa selezionata
    fun getUsersByHousehold(tenantId: Long): Flow<List<UserEntity>> {
        return userDao.getUsersByHousehold(tenantId)
    }

    suspend fun addUser(user: UserEntity): Long {
        return userDao.insertUser(user)
    }

    suspend fun updateUser(user: UserEntity) {
        userDao.updateUser(user)
    }

    suspend fun deleteUser(user: UserEntity) {
        userDao.deleteUser(user)
    }
}
