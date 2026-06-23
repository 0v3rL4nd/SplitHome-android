package com.ambieni.splithome.app.data.repository


import com.ambieni.splithome.app.data.local.dao.HouseholdDao
import com.ambieni.splithome.app.data.local.entity.HouseholdEntity
import com.ambieni.splithome.app.data.local.entity.UserHouseholdCrossRef
import kotlinx.coroutines.flow.Flow

class HouseholdRepository(private val householdDao: HouseholdDao) {

    fun getHouseholdsForUser(userId: Long): Flow<List<HouseholdEntity>> {
        return householdDao.getHouseholdsForUser(userId)
    }

    suspend fun createHousehold(household: HouseholdEntity): Long {
        return householdDao.insertHousehold(household)
    }

    suspend fun joinHousehold(userId: Long, householdId: Long, role: String = "MEMBER"): Long {
        val crossRef = UserHouseholdCrossRef(userId, householdId, role)
        return householdDao.insertUserHouseholdCrossRef(crossRef)
    }

    suspend fun deleteHousehold(household: HouseholdEntity) {
        householdDao.deleteHousehold(household)
    }
}