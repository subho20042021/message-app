package com.example.message_app.adapter.chat_home_adapter

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.message_app.R
import com.example.message_app.model.ChatRoomModel
import com.example.message_app.model.UserModel
import com.example.message_app.utils.user.User
import com.example.message_app.view.chat_screen.ChatScreenActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ChatHomeRecyclerAdapter(
    val allUser: ArrayList<UserModel>,
    val chatRoom: ArrayList<ChatRoomModel>
): RecyclerView.Adapter<ChatHomeRecyclerAdapter.ViewHolder>() {


    inner class ViewHolder(view: View): RecyclerView.ViewHolder(view)
    lateinit var name: TextView
    lateinit var last_msg: TextView
    lateinit var time: TextView
    lateinit var avatar: ImageView
    lateinit var context: Context

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        context = parent.context
        return ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.chat_home_child,parent,false))
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        name = holder.itemView.findViewById(R.id.userName)
        last_msg = holder.itemView.findViewById(R.id.lastMsg)
        time = holder.itemView.findViewById(R.id.time)
        avatar = holder.itemView.findViewById(R.id.userImage)




        if(User.USER.avatar_type.equals("drawable")){
            val avatarFull = allUser[position].avatar ?: "R.drawable.avatar_1"
            val parts = avatarFull.split(".")
            val drawableName = if (parts.size >= 3) parts.last() else "avatar_1"
            val resId = context.resources.getIdentifier(drawableName, "drawable", context.packageName)
            avatar.setImageResource(resId)
        }else{
            val bitmap = BitmapFactory.decodeFile(User.USER.avatar)
            avatar.setImageBitmap(bitmap)
        }
        time.text = refactorTime(chatRoom[position].last_send_time)
        name.text = allUser[position].user_name
        last_msg.text = if (chatRoom[position].last_msg_sender_id == User.USER.user_id) "${chatRoom[position].last_msg} [Me]" else chatRoom[position].last_msg
        holder.itemView.setOnClickListener {
            context.startActivity(Intent(context, ChatScreenActivity::class.java).putExtra("user",allUser[position]))
        }

    }

    override fun getItemCount() = allUser.size
    fun refactorTime(timestamp: Long): String{
        val date = Date(timestamp)

        // Format as hh:mm a (for AM/PM)
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        sdf.timeZone = TimeZone.getDefault() // or set a specific timezone

        val formattedTime = sdf.format(date)
        return formattedTime
    }

}