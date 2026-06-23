package com.ambieni.splithome.app.data.local.entity.detail

import androidx.room.Embedded
import com.ambieni.splithome.app.data.local.entity.FridgeMessageEntity

data class MessageWithAuthor(
    @Embedded val message: FridgeMessageEntity,
    val authorName: String
)