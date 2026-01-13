package com.example.message_app.model

import java.io.Serializable

data class ChatModel(
    val from_user: String = "",
    val to_user: String = "",
    val message: String = "",
    val messageId: String = "",
    val time: Long = 0,
): Serializable
