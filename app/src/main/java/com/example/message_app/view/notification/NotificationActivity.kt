package com.example.message_app.view.notification

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.message_app.adapter.noti_adapter.NotiAdapter
import com.example.message_app.databinding.ActivityNotificationBinding
import com.example.message_app.firebase_utils.FirebaseUtils
import com.example.message_app.model.UserModel
import com.example.message_app.utils.user.User
import kotlinx.coroutines.launch

class NotificationActivity : AppCompatActivity() {
    lateinit var notiBinding: ActivityNotificationBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        notiBinding = ActivityNotificationBinding.inflate(layoutInflater)

        setContentView(notiBinding.root)

        val notifiedUser = arrayListOf<UserModel>()


        notiBinding.back.setOnClickListener {
            finish()
        }

        //showing all requested user
        lifecycleScope.launch {
            for (user in User.chatRequest){
                FirebaseUtils.getUserFromFirebaseRealtimeDatabase(user.from)!!.let {
                    notifiedUser.add(it)
                }
            }
            Log.d("@user", notifiedUser.toString())
            Log.d("@user", User.chatRequest.toString())
            notiBinding.notiRecycler.layoutManager = LinearLayoutManager(applicationContext)
            notiBinding.notiRecycler.adapter = NotiAdapter(notifiedUser,lifecycleScope)
        }

    }

}