package com.example.message_app.model

import java.io.Serializable

data class ChatRoomModel(
    val chat_room_id: String = "",
    var last_msg_sender_id: String = "",
    var last_send_time: Long = 0,
    val chat_room_user: List<String> = emptyList(),
    val last_msg: String = ""
): Serializable
