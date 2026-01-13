package com.example.message_app.adapter.noti_adapter

import android.content.Context
import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.recyclerview.widget.RecyclerView
import com.example.message_app.R
import com.example.message_app.firebase_utils.FirebaseUtils
import com.example.message_app.model.ChatRoomModel
import com.example.message_app.model.UserModel
import com.example.message_app.utils.user.User
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class NotiAdapter(val notiUser: ArrayList<UserModel>, val lifecycleScope: LifecycleCoroutineScope) : RecyclerView.Adapter<NotiAdapter.ViewHolder>() {

    inner class ViewHolder(view: View): RecyclerView.ViewHolder(view)
    lateinit var name: TextView
    lateinit var email: TextView
    lateinit var avatar: ImageView
    lateinit var accepts: ImageView
    lateinit var reject: ImageView
    lateinit var context: Context

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ):ViewHolder {
        context = parent.context
        return ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.notification_view,parent,false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        name = holder.itemView.findViewById(R.id.userName)
        email = holder.itemView.findViewById(R.id.userEmail)
        avatar = holder.itemView.findViewById(R.id.userImage)
        accepts = holder.itemView.findViewById(R.id.accepts)
        reject = holder.itemView.findViewById(R.id.reject)


        name.text = notiUser[position].user_name
        email.text = notiUser[position].user_email
        if(User.USER.avatar_type.equals("drawable")){
            val avatarFull = notiUser[position].avatar ?: "R.drawable.avatar_1"
            val parts = avatarFull.split(".")
            val drawableName = if (parts.size >= 3) parts.last() else "avatar_1"
            val resId = context.resources.getIdentifier(drawableName, "drawable", context.packageName)
            avatar.setImageResource(resId)
        }else{
            val bitmap = BitmapFactory.decodeFile(User.USER.avatar)
            avatar.setImageBitmap(bitmap)
        }

        accepts.setOnClickListener {
            val chatRoomId = createChatRoomId(notiUser[position].user_id)
            lifecycleScope.launch {
                val chatRoom = ChatRoomModel(
                    chat_room_id = chatRoomId,
                    last_msg_sender_id = "",
                    last_send_time = System.currentTimeMillis(),
                    listOf(User.USER.user_id,notiUser[position].user_id)
                )
                FirebaseUtils.createChatRoom(chatRoom)
                Snackbar.make(holder.itemView,"Now both of you can message each other", Snackbar.LENGTH_LONG).show()
                removeRequest(
                    User.chatRequest[position].id,
                    position
                )
            }
        }
        reject.setOnClickListener {
            lifecycleScope.launch {
                removeRequest(
                    User.chatRequest[position].id,
                    position
                )
            }
        }
    }

    override fun getItemCount() = notiUser.size

    suspend fun removeRequest(user_id:String,position: Int){
        FirebaseUtils.removeRequest(user_id)
        notiUser.removeAt(position)
        notifyDataSetChanged()
    }
    fun createChatRoomId(user2_id: String): String{
        return if(User.USER.user_id.hashCode() > user2_id.hashCode()){
            return "${User.USER.user_id}@${user2_id}"
        }else{
            "$user2_id@${User.USER.user_id}"
        }
    }
}