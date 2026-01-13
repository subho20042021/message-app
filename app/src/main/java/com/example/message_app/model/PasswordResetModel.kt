package com.example.message_app.model

import java.io.Serializable

data class PasswordResetModel(
    var successful: Boolean = false,
    var errorMsg: String? = null
): Serializable