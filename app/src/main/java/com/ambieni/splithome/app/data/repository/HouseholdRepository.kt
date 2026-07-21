package com.ambieni.splithome.app.data.repository

import com.ambieni.splithome.app.data.local.dao.HouseholdDao
import com.ambieni.splithome.app.data.local.dao.MemberWithRole
import com.ambieni.splithome.app.data.local.entity.HouseRole
import com.ambieni.splithome.app.data.local.entity.HouseholdEntity
import com.ambieni.splithome.app.data.local.entity.UserHouseholdCrossRef
import kotlinx.coroutines.flow.Flow

class HouseholdRepository(private val householdDao: HouseholdDao) {

    /**
     * Restituisce tutte le case del sistema (solo per admin globale).
     */
    fun getAllHouseholds(): Flow<List<HouseholdEntity>> {
        return householdDao.getAllHouseholds()
    }

    /**
     * Restituisce un flusso continuo di tutte le case a cui l'utente è iscritto.
     */
    fun getHouseholdsForUser(userId: Long): Flow<List<HouseholdEntity>> {
        return householdDao.getHouseholdsForUser(userId)
    }

    /**
     * Crea una nuova casa nel database e restituisce il suo ID generato.
     */
    suspend fun createHousehold(household: HouseholdEntity): Long {
        return householdDao.insertHousehold(household)
    }

    /**
     * Cerca una casa tramite il codice invito.
     * Restituisce null se il codice non esiste.
     */
    suspend fun findHouseholdByCode(inviteCode: String): HouseholdEntity? {
        return householdDao.findHouseholdByCode(inviteCode)
    }

    /**
     * Associa un utente a una casa.
     * Di default il ruolo è MEMBER; passiamo ADMIN quando l'utente crea la casa.
     */
    suspend fun joinHousehold(userId: Long, householdId: Long, role: HouseRole = HouseRole.MEMBER): Long {
        val crossRef = UserHouseholdCrossRef(
            userId = userId,
            householdId = householdId,
            roleInHouse = role.name
        )
        return householdDao.insertUserHouseholdCrossRef(crossRef)
    }

    /**
     * Cambia il ruolo di un membro nella casa a Capo (HEAD).
     */
    suspend fun promoteToHead(userId: Long, householdId: Long) {
        householdDao.updateMemberRole(userId, householdId, HouseRole.HEAD.name)
    }

    /**
     * Declassa un Capo a Membro semplice (MEMBER).
     */
    suspend fun demoteToMember(userId: Long, householdId: Long) {
        householdDao.updateMemberRole(userId, householdId, HouseRole.MEMBER.name)
    }

    /**
     * Rimuove un membro dalla casa (solo l'ADMIN può farlo).
     */
    suspend fun removeMember(userId: Long, householdId: Long) {
        householdDao.deleteUserHouseholdCrossRef(userId, householdId)
    }

    /**
     * Conta quanti membri ha la casa. Se arriva a 0, la eliminiamo.
     */
    suspend fun getMemberCount(householdId: Long): Int {
        return householdDao.getMemberCount(householdId)
    }

    /**
     * Elimina l'intera abitazione tramite ID (CASCADE elimina faccende, spese, messaggi).
     */
    suspend fun deleteHousehold(household: HouseholdEntity) {
        householdDao.deleteHousehold(household)
    }

    suspend fun deleteHouseholdById(householdId: Long) {
        householdDao.deleteHouseholdById(householdId)
    }

    /**
     * Restituisce il ruolo dell'utente in una specifica casa.
     */
    suspend fun getRoleInHouse(userId: Long, householdId: Long): String? {
        return householdDao.getRoleInHouse(userId, householdId)
    }

    /**
     * Restituisce un Flow con tutti i membri della casa e il loro ruolo.
     */
    fun getMembersWithRole(householdId: Long): Flow<List<MemberWithRole>> {
        return householdDao.getMembersWithRole(householdId)
    }
}
