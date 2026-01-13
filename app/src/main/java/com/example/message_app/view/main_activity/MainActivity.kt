package com.example.message_app.view.main_activity

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.PorterDuff
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.example.message_app.R
import com.example.message_app.databinding.ActivityMainBinding
import com.example.message_app.firebase_utils.FirebaseUtils
import com.example.message_app.model.UserModel
import com.example.message_app.utils.user.User
import com.example.message_app.view.chat_home.ChatHomeFragment
import com.example.message_app.view.notification.NotificationActivity
import com.example.message_app.view.profile_edit_screen.SettingFragment
import com.google.firebase.Firebase
import com.google.firebase.database.database
import kotlinx.coroutines.launch
import kotlin.system.exitProcess

class MainActivity : AppCompatActivity() {

    lateinit var mainActivityBinding: ActivityMainBinding
    var tabSelected = 1 // 1 for chat , 2 for setting
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        mainActivityBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(mainActivityBinding.root)
        WindowInsetsControllerCompat(window, window.decorView).hide(WindowInsetsCompat.Type.navigationBars())

//        mainActivityBinding.textView3.text = R.drawable.avatar_1.toString()
        swapFrame(ChatHomeFragment())
        setUserOnline() //setting user online

        //checking if there is any request or not
        if (User.chatRequest.isNotEmpty()){
            mainActivityBinding.notiDot.visibility = View.VISIBLE
        }

        //open notification
        mainActivityBinding.notification.setOnClickListener {
            startActivity(Intent(this@MainActivity, NotificationActivity::class.java))
        }

        //on chat tab selected
        mainActivityBinding.chat.setOnClickListener {
            if (tabSelected != 1){ //means setting opened
                tabSelected = 1
                mainActivityBinding.chatIcon.setColorFilter(ContextCompat.getColor(this, R.color.primary), PorterDuff.Mode.SRC_IN)
                mainActivityBinding.settingIcon.setColorFilter(ContextCompat.getColor(this, R.color.primary_grey), PorterDuff.Mode.SRC_IN)
                mainActivityBinding.chatText.setTextColor(ContextCompat.getColor(this,R.color.primary))
                mainActivityBinding.settingText.setTextColor(ContextCompat.getColor(this,R.color.primary_grey))
                swapFrame(ChatHomeFragment())
            }
        }
        mainActivityBinding.setting.setOnClickListener {
            if (tabSelected != 2){ //means chat opened
                tabSelected = 2
                mainActivityBinding.settingIcon.setColorFilter(ContextCompat.getColor(this, R.color.primary), PorterDuff.Mode.SRC_IN)
                mainActivityBinding.chatIcon.setColorFilter(ContextCompat.getColor(this, R.color.primary_grey), PorterDuff.Mode.SRC_IN)
                mainActivityBinding.settingText.setTextColor(ContextCompat.getColor(this,R.color.primary))
                mainActivityBinding.chatText.setTextColor(ContextCompat.getColor(this,R.color.primary_grey))
                swapFrame(SettingFragment())
            }
        }

    }

    //this fun set a user online
    fun setUserOnline() {
        User.USER.online = true
        lifecycleScope.launch {
            val updates = mapOf<String, Any>(
                "user_name" to User.USER.user_name,
                "avatar" to User.USER.avatar,
                "online" to User.USER.online
            )
            FirebaseUtils.updateUserFromFirebaseRealtimeDatabase(User.USER, updates)
        }
    }

    //tab changing feature
    fun swapFrame(frame: androidx.fragment.app.Fragment){
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.frame,frame)
        fragmentTransaction.commit()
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
            exitProcess(0)
        }
    }

    ////update online status when user close app
    @SuppressLint("MissingSuperCall")
    override fun onDestroy() {
        lifecycleScope.launch {
            val updates = mapOf<String, Any>(
                "user_name" to User.USER.user_name,
                "avatar" to User.USER.avatar,
                "online" to false
            )
            FirebaseUtils.updateUserFromFirebaseRealtimeDatabase(User.USER, updates)
            finishAffinity()
            exitProcess(0)
        }

    }
}