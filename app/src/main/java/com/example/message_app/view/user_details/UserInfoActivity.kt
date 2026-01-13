package com.example.message_app.view.user_details

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.lifecycleScope
import com.example.message_app.R
import com.example.message_app.databinding.ActivityUserInfoBinding
import com.example.message_app.firebase_utils.FirebaseUtils
import com.example.message_app.utils.user.User
import com.example.message_app.view.main_activity.MainActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import kotlin.system.exitProcess

class UserInfoActivity : AppCompatActivity() {

    lateinit var userInfoActivityBinding: ActivityUserInfoBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        userInfoActivityBinding = ActivityUserInfoBinding.inflate(layoutInflater)
        setContentView(userInfoActivityBinding.root)


        //by default user name
        userInfoActivityBinding.userNameField.setText(User.USER.user_name)
        userInfoActivityBinding.mail.text = User.USER.user_email

        //loading avatar
        setImage()


        //update user nmae and avatar
        userInfoActivityBinding.chatContinue.setOnClickListener {
            User.USER.user_name = userInfoActivityBinding.userNameField.text.toString()
            val updates = mapOf<String, Any>(
                "user_name" to User.USER.user_name,
                "avatar" to User.USER.avatar,
                "online" to "online"
            )
            lifecycleScope.launch {
                FirebaseUtils.updateUserFromFirebaseRealtimeDatabase(User.USER,updates)
                startActivity(Intent(this@UserInfoActivity, MainActivity::class.java))
                finish()
            }
        }

        //changing avatar
        userInfoActivityBinding.picBtn.setOnClickListener {
            val alert = MaterialAlertDialogBuilder(this)
            val view = LayoutInflater.from(this).inflate(R.layout.avatar_selection_view,null)
            alert.also {
                it.setTitle("Chose Your Avatar")
                it.setView(view)
            }
            val cAlert = alert.create()

            view.findViewById<CardView>(R.id.avatar_1).setOnClickListener {
                User.USER.avatar = "R.drawable.avatar_1"
                setImage()
                cAlert.dismiss()
            }
            view.findViewById<CardView>(R.id.avatar_2).setOnClickListener {
                User.USER.avatar = "R.drawable.avatar_2"
                setImage()
                cAlert.dismiss()
            }
            view.findViewById<CardView>(R.id.avatar_3).setOnClickListener {
                User.USER.avatar = "R.drawable.avatar_3"
                setImage()
                cAlert.dismiss()
            }
            view.findViewById<CardView>(R.id.avatar_4).setOnClickListener {
                User.USER.avatar = "R.drawable.avatar_4"
                setImage()
                cAlert.dismiss()
            }
            view.findViewById<CardView>(R.id.avatar_5).setOnClickListener {
                User.USER.avatar = "R.drawable.avatar_5"
                setImage()
                cAlert.dismiss()
            }
            view.findViewById<CardView>(R.id.avatar_male_1).setOnClickListener {
                User.USER.avatar = "R.drawable.avatar_male_1"
                setImage()
                cAlert.dismiss()
            }
            view.findViewById<CardView>(R.id.avatar_male_2).setOnClickListener {
                User.USER.avatar = "R.drawable.avatar_male_2"
                setImage()
                cAlert.dismiss()
            }
            view.findViewById<CardView>(R.id.avatar_female_1).setOnClickListener {
                User.USER.avatar = "R.drawable.avatar_female_1"
                setImage()
                cAlert.dismiss()
            }
            view.findViewById<CardView>(R.id.avatar_female_2).setOnClickListener {
                User.USER.avatar = "R.drawable.avatar_female_2"
                setImage()
                cAlert.dismiss()
            }
            view.findViewById<LinearLayout>(R.id.continueAvatar).setOnClickListener {
                cAlert.dismiss()
            }


            cAlert.show()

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
            exitProcess(0)
        }
    }
}

//setting current user image
private fun UserInfoActivity.setImage() {
    if(User.USER.avatar_type.equals("drawable")){
        val parts = User.USER.avatar.split(".")
        val drawableName = if (parts.size >= 3) parts.last() else "avatar_1"
        val resId = applicationContext.resources.getIdentifier(drawableName, "drawable", applicationContext.packageName)
        userInfoActivityBinding.profilePic.setImageResource(resId)
    }else{
        val bitmap = BitmapFactory.decodeFile(User.USER.avatar)
        userInfoActivityBinding.profilePic.setImageBitmap(bitmap)
    }
}

