package com.example.message_app.model

import java.io.Serializable

data class ChatRequestModel(
    val from:String = "",
    val id: String = "",
    val timestamp: Long = 0,
): Serializable
