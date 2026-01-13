package com.example.message_app.view.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.message_app.databinding.ActivitySplashScreenBinding
import com.example.message_app.firebase_utils.FirebaseUtils
import com.example.message_app.utils.user.User
import com.example.message_app.view.login.LoginActivity
import com.example.message_app.view.main_activity.MainActivity
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.system.exitProcess

class SplashScreen : AppCompatActivity() {

    lateinit var splashBinding: ActivitySplashScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        splashBinding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(splashBinding.root)
        val auth = FirebaseAuth.getInstance()

        //checking is user already sign in or not
        if (auth.currentUser != null){
            lifecycleScope.launch {
                FirebaseUtils.getUserFromFirebaseRealtimeDatabase(auth.currentUser!!.uid,applicationContext)
                if (User.USER.user_id.isNotBlank()){
                    lifecycleScope.launch {
                        startActivity(Intent(this@SplashScreen, MainActivity::class.java))
                        finish()
                        //user logged in
                    }
                }else{
                    Toast.makeText(applicationContext,"Error Occurred",Toast.LENGTH_LONG).show()
                    lifecycleScope.launch {
                        delay(2000)
                        finish()
                    }
                }
            }


        }else{
            //user not have an account, redirect to login screen
            lifecycleScope.launch {
                delay(2000)
                startActivity(Intent(this@SplashScreen, LoginActivity::class.java))
                finish()
            }

        }
    }

    //update online status when user close app
    @SuppressLint("MissingSuperCall", "GestureBackNavigation")
    override fun onBackPressed() {
        lifecycleScope.launch {
            val updates = mapOf<String, Any>(
                "user_name" to User.USER.user_name,
                "avatar" to User.USER.avatar,
                "online" to false
            )
            FirebaseUtils.updateUserFromFirebaseRealtimeDatabase(User.USER, updates)
            finishAffinity()
        }
    }
}