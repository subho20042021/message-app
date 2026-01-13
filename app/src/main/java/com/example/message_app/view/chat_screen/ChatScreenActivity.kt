package com.example.message_app.view.chat_screen

import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.message_app.R
import com.example.message_app.adapter.chat_adapter.ChatAdapter
import com.example.message_app.databinding.ActivityChatScreenBinding
import com.example.message_app.firebase_utils.FirebaseUtils
import com.example.message_app.model.ChatModel
import com.example.message_app.model.UserModel
import com.example.message_app.utils.user.User
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.log

class ChatScreenActivity : AppCompatActivity() {

    lateinit var chatScreenBinding: ActivityChatScreenBinding
    var chats: ArrayList<ChatModel> = arrayListOf()
    val adapter = ChatAdapter(chats)
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        chatScreenBinding = ActivityChatScreenBinding.inflate(layoutInflater)
        setContentView(chatScreenBinding.root)


        val user = intent.getSerializableExtra("user") as? UserModel
        val alreadyChatted = intent!!.getBooleanExtra("key", true)

        chatScreenBinding.msgScreen.layoutManager = LinearLayoutManager(this@ChatScreenActivity)
        chatScreenBinding.msgScreen.adapter = adapter



        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false


        //back btn
        chatScreenBinding.back.setOnClickListener {
            finish()
        }

        //setting uis
        chatScreenBinding.userName.text = user!!.user_name
        chatScreenBinding.online.text = if (user!!.online) "Online" else "Offline"
        if(user.avatar_type.equals("drawable")){
            val avatarFull = user.avatar ?: "R.drawable.avatar_1"
            val parts = avatarFull.split(".")
            val drawableName = if (parts.size >= 3) parts.last() else "avatar_1"
            val resId = this.resources.getIdentifier(drawableName, "drawable", this.packageName)
            chatScreenBinding.userImage.setImageResource(resId)
        }

        //loading chats
        lifecycleScope.launch {
            if (!FirebaseUtils.checkChatroom(user!!.user_id)) {
                chatScreenBinding.chatAlert.visibility = View.VISIBLE
                chatScreenBinding.msgScreen.visibility = View.GONE
                chatScreenBinding.linearLayout4.visibility = View.GONE
                Log.d("@chat", "onCreate: here in ")
            } else {
                FirebaseUtils.getChatFlow(user!!.user_id).collect {
                    chats.clear()
                    chats.addAll(it)
                    adapter.notifyDataSetChanged()
                    chatScreenBinding.msgScreen.scrollToPosition(chats.size - 1)
                    Log.d("@chats", "chat activity $chats")
                }
            }

        }
        //menu function for chat screen
        chatScreenBinding.menu.setOnClickListener {
            val popup = PopupMenu(this, it)
            popup.menuInflater.inflate(R.menu.chat_screen_menu, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {

                    R.id.send_request -> {
                        lifecycleScope.launch {
                            if (alreadyChatted) {
                                Snackbar.make(
                                    chatScreenBinding.root, "You can chat with this user",
                                    Snackbar.LENGTH_LONG
                                ).show()
                            } else {
                                FirebaseUtils.chatRequest(user!!.user_id, User.USER.user_id)
                                Snackbar.make(
                                    chatScreenBinding.root,
                                    "After accepting chat request you can message this user",
                                    Snackbar.LENGTH_LONG
                                ).show()
                            }

                        }

                        true
                    }

                    R.id.action_delete_chat -> {
                        // Handle delete chat
                        true
                    }

                    else -> false
                }
            }
            popup.show()
        }

        //sending msg
        chatScreenBinding.send.setOnClickListener {
            val msg = chatScreenBinding.msgBox.text.toString()
            if (msg != null) {
                lifecycleScope.launch {
                    FirebaseUtils.doChat(msg, user!!.user_id)
                    chatScreenBinding.msgBox.setText("")
                    chatScreenBinding.msgScreen.scrollToPosition(chats.size - 1)
                }
            } else {
                Toast.makeText(applicationContext, "Type a valid message", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }


}