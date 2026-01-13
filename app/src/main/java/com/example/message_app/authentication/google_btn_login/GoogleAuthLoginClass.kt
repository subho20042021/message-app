package com.example.message_app.authentication.google_btn_login

import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.util.Log
import com.example.message_app.R
import com.google.android.gms.auth.api.identity.BeginSignInRequest
import com.google.android.gms.auth.api.identity.SignInClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

class GoogleAuthLoginClass(
    val context: Context,
    val oneTapClient: SignInClient,
) {

    // creating instance of firebase auth
    private val auth = FirebaseAuth.getInstance()

    //creating a intent to sign in a user
    suspend fun signIn(): IntentSender?{
        Log.d("@TAG", "signIn: inside g signin interface")
        val result = try{
            oneTapClient.beginSignIn(
                buildSignInRequest()
            ).await()
        }catch (e: Exception){
            if (e is CancellationException) throw e
            Log.d("@TAG", e.message.toString())
            null
        }
        return result?.pendingIntent?.intentSender
    }

    //building sign in request
    private fun buildSignInRequest(): BeginSignInRequest {
        return BeginSignInRequest.builder()
            .setGoogleIdTokenRequestOptions(
                BeginSignInRequest.GoogleIdTokenRequestOptions.builder()
                    .setSupported(true)
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(context.getString(R.string.web_client_id))
                    .build()
            )
            .setAutoSelectEnabled(false)
            .build()
    }

    //getting request from intent which is launched
    suspend fun getSignInResultFromIntent(intent: Intent): GLoginError {
        val credentials = oneTapClient.getSignInCredentialFromIntent(intent)
        val googleIdToken = credentials.googleIdToken
        val googleCredentials = GoogleAuthProvider.getCredential(googleIdToken, null)
        return try {
            auth.signInWithCredential(googleCredentials).await()
            GLoginError(null)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.d("@TAG", "signIn: inside g signin interface")
            GLoginError(e.message.toString())
        }
    }

    //signing out user
    suspend fun signOut() {
        try {
            oneTapClient.signOut()
            auth.signOut()
        }catch (e:Exception){
            if(e is CancellationException) throw e
        }
    }
}
data class GLoginError(
    val errorMsg:String?
)