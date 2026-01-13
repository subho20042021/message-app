package com.example.message_app.utils.user

import com.example.message_app.model.ChatRequestModel
import com.example.message_app.model.UserModel

//creating user object so i don't need to retrieve user every time when i need current user ..... kind of caching
object User {
    var USER = UserModel()
    var chatRequest = emptyList<ChatRequestModel>()
}