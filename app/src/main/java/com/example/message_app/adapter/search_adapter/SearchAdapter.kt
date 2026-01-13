package com.example.message_app.adapter.search_adapter

import android.app.Activity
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
import com.example.message_app.model.UserModel
import com.example.message_app.utils.user.User
import com.example.message_app.view.chat_screen.ChatScreenActivity

class SearchAdapter(val users: ArrayList<UserModel>, private val activity: Activity,):
    RecyclerView.Adapter<SearchAdapter.ViewHolder>() {

    inner class ViewHolder(view: View): RecyclerView.ViewHolder(view)
    lateinit var user_name: TextView
    lateinit var user_avatar: ImageView
    lateinit var context: Context

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        context = parent.context
        return ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.user_search_view,parent,false))
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        user_name = holder.itemView.findViewById(R.id.userName)
        user_avatar = holder.itemView.findViewById(R.id.userImage)
        if (users[position].user_id == User.USER.user_id){
            user_name.text =" ${users[position].user_name} [Me]"
        }else{
            user_name.text = users[position].user_name
        }
        if(User.USER.avatar_type.equals("drawable")){
            val avatarFull = users[position].avatar ?: "R.drawable.avatar_1"
            val parts = avatarFull.split(".")
            val drawableName = if (parts.size >= 3) parts.last() else "avatar_1"
            val resId = context.resources.getIdentifier(drawableName, "drawable", context.packageName)
            user_avatar.setImageResource(resId)
        }else{
            val bitmap = BitmapFactory.decodeFile(User.USER.avatar)
            user_avatar.setImageBitmap(bitmap)
        }
        holder.itemView.setOnClickListener {
            if (users[position].user_id != User.USER.user_id){
                context.startActivity(Intent(context, ChatScreenActivity::class.java).putExtra("key",false).putExtra("user",users[position]))
                activity.finish()
            }

        }
    }

    override fun getItemCount() = users.size


}