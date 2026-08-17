package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey
    val messageId: String,
    val sessionId: String,
    val sender: String, // "USER" or "ASSISTANT"
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val mediaUri: String? = null,
    val mediaType: String? = null, // "IMAGE", "VIDEO", "AUDIO"
    val modelUsed: String? = null,
    val isThinking: Boolean = false,
    val thoughtSummary: String? = null,
    val groundingSources: String? = null
)
