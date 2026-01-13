package com.example.message_app.view.chat_home

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.message_app.adapter.chat_home_adapter.ChatHomeRecyclerAdapter
import com.example.message_app.R
import com.example.message_app.adapter.chat_adapter.ChatAdapter
import com.example.message_app.databinding.ChatHomeChildBinding
import com.example.message_app.databinding.FragmentChatHomeBinding
import com.example.message_app.firebase_utils.FirebaseUtils
import com.example.message_app.model.ChatRoomModel
import com.example.message_app.model.UserModel
import com.example.message_app.utils.user.User
import com.example.message_app.view.new_user_search.NewUserSearchActivity
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import kotlinx.coroutines.launch


class ChatHomeFragment : Fragment() {

    lateinit var chatHomeFragmentBinding: FragmentChatHomeBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        //creating binder for chat home
        chatHomeFragmentBinding = FragmentChatHomeBinding.inflate(layoutInflater)
        //creating all user array list
        val allUser = arrayListOf<UserModel>()
        val chatRooms = arrayListOf<ChatRoomModel>()
        allUser.clear()
        val adapter = ChatHomeRecyclerAdapter(allUser,chatRooms)
        chatHomeFragmentBinding.chatHomeRecycler.layoutManager = LinearLayoutManager(context)
        chatHomeFragmentBinding.chatHomeRecycler.adapter = adapter






        //accessing all users from real time database
        FirebaseUtils.getChatContacts {
            chatRooms.clear()
            allUser.clear()
            chatRooms.addAll(it)
            lifecycleScope.launch {
                for (chatRoom in chatRooms){
                    for (users in chatRoom.chat_room_user){
                        if (users != User.USER.user_id){
                            val user = FirebaseUtils.getUserFromFirebaseRealtimeDatabase(users)
                            allUser.add(user!!)
                        }
                    }
                }
                adapter.notifyDataSetChanged()
            }
        }





        //searching user that i want to start a neww chat
        chatHomeFragmentBinding.newUser.setOnClickListener {
            startActivity(Intent(context, NewUserSearchActivity::class.java).putExtra("userId","").putExtra("key",true))
        }



        return chatHomeFragmentBinding.root
    }

}