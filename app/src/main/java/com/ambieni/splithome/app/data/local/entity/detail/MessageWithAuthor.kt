package com.ambieni.splithome.app.data.local.entity.detail

import androidx.room.Embedded
import com.ambieni.splithome.app.data.local.entity.FridgeMessageEntity

/**
 * Data class di proiezione: unisce FridgeMessageEntity con il nome dell'autore.
 * Restituita dalle query JOIN del FridgeMessageDao.
 */
data class MessageWithAuthor(
    @Embedded val message: FridgeMessageEntity,
    val authorName: String,
    val householdName: String? = null
)
