package com.example.message_app.model

import java.io.Serializable

data class UserModel(

    var user_name:String = "",
    var user_id:String = "",
    var user_email:String = "",
    var avatar:String = "",
    var avatar_type:String = "",
    var online: Boolean = false,
    var chat_request:Map<String, ChatRequestModel>  = emptyMap(),
): Serializable
