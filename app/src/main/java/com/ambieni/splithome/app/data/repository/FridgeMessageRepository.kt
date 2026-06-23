package com.ambieni.splithome.app.data.repository


import com.ambieni.splithome.app.data.local.dao.FridgeMessageDao
import com.ambieni.splithome.app.data.local.entity.FridgeMessageEntity
import com.ambieni.splithome.app.data.local.entity.detail.MessageWithAuthor
import kotlinx.coroutines.flow.Flow

class FridgeMessageRepository(private val fridgeMessageDao: FridgeMessageDao) {

    val allMessagesWithAuthor: Flow<List<MessageWithAuthor>> = fridgeMessageDao.getAllMessagesWithAuthor()

    fun getMessagesByHousehold(tenantId: Long): Flow<List<MessageWithAuthor>> {
        return fridgeMessageDao.getMessagesByHousehold(tenantId)
    }

    suspend fun postMessage(message: FridgeMessageEntity): Long {
        return fridgeMessageDao.insertMessage(message)
    }

    suspend fun updateMessage(message: FridgeMessageEntity) {
        fridgeMessageDao.updateMessage(message)
    }

    suspend fun deleteMessage(message: FridgeMessageEntity) {
        fridgeMessageDao.deleteMessage(message)
    }
}