package com.example.doctorapp.Authentication

import android.content.Context
import com.example.message_app.model.PasswordResetModel
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

class EmailPasswordClass {
     val auth = FirebaseAuth.getInstance()

    // create new user account
    suspend fun createUserAccount(email:String,password:String, context: Context): AuthResult? {
        val result =  try{
            auth.createUserWithEmailAndPassword(email,password)
                .addOnSuccessListener {
                    if (!it.user!!.isEmailVerified) {
                        it.user!!.sendEmailVerification()
                        auth.signOut()
                        true
                    }else{
                        false
                    }
                }.addOnFailureListener {
                    false
                }.await()
        }catch (
            e: Exception
        ){
            null
        }

        return result
    }

    // sign out a user
    suspend fun signOut(){
        auth.signOut()
    }

    //to logged in a user who already have account
    suspend fun loginUser(email:String,password:String,context: Context): LoginModel {
        return try {
            var message: String? = null
            auth.signInWithEmailAndPassword(email, password).addOnCompleteListener {
                message = if (it.isSuccessful) {
                            null
                        } else {
                            it.exception?.message.toString()
                        }
            }.await()
            if (message != null) {
                LoginModel(user = null, errorMsg = message)
            } else {
                LoginModel(user = auth.currentUser!!, errorMsg = null)
            }
        } catch (e: Exception) {
            LoginModel(user = null, errorMsg = e.message.toString())
        }
    }

}


data class LoginModel(
    val user: FirebaseUser?,
    val errorMsg: String?
)