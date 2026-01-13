package com.example.message_app.adapter.chat_adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.message_app.R
import com.example.message_app.model.ChatModel
import com.example.message_app.utils.user.User
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ChatAdapter(
    val chats: ArrayList<ChatModel>
): RecyclerView.Adapter<ChatAdapter.ViewHolder> (){
    inner class ViewHolder(view: View): RecyclerView.ViewHolder(view)
    lateinit var myMsgCard: CardView
    lateinit var userMsgCard: CardView
    lateinit var userMsgText: TextView
    lateinit var myMsgText: TextView
    lateinit var myMsgTime: TextView
    lateinit var userMsgTime: TextView




    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        return ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.chat_bubble,parent,false))
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        myMsgCard = holder.itemView.findViewById(R.id.myMsgCard)
        userMsgCard = holder.itemView.findViewById(R.id.userMsgCard)
        userMsgText = holder.itemView.findViewById(R.id.userMsgText)
        myMsgText = holder.itemView.findViewById(R.id.myMsgText)
        myMsgTime = holder.itemView.findViewById(R.id.myMsgTime)
        userMsgTime = holder.itemView.findViewById(R.id.userMsgTime)

        if (chats[position].from_user == User.USER.user_id){
            myMsgCard.visibility = View.VISIBLE
            userMsgCard.visibility = View.GONE

            myMsgText.text = chats[position].message
            myMsgTime.text = refactorTime(chats[position].time)
        }else{
            myMsgCard.visibility = View.GONE
            userMsgCard.visibility = View.VISIBLE

            userMsgText.text = chats[position].message
            userMsgTime.text = refactorTime(chats[position].time)
        }
    }

    override fun getItemCount() = chats.size
    fun refactorTime(timestamp: Long): String{
        val date = Date(timestamp)

        // Format as hh:mm a (for AM/PM)
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        sdf.timeZone = TimeZone.getDefault() // or set a specific timezone

        val formattedTime = sdf.format(date)
        return formattedTime
    }

}