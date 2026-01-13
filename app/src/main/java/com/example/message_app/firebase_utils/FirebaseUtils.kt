package com.example.message_app.firebase_utils

import android.util.Log
import android.widget.Toast
import com.example.message_app.model.ChatModel
import com.example.message_app.model.ChatRequestModel
import com.example.message_app.model.ChatRoomModel
import com.example.message_app.model.UserModel
import com.example.message_app.utils.user.User
import com.google.android.gms.tasks.Task
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine


object FirebaseUtils {


    //user database reference
    fun getUserReference(): DatabaseReference {
        return Firebase.database.getReference("users")
    }

    //chatroom database reference
    fun getChatRoomReference(): CollectionReference {
        return Firebase.firestore.collection("chat_room")
    }

    //requesting chat to a particular user
    suspend fun chatRequest(toUserId: String, fromUserId: String){
        val db_ref = getUserReference()
        val requestId = db_ref.child(toUserId).child("chat_request").push().key ?: return

        val requestData = mapOf(
            "id" to requestId,
            "from" to fromUserId,
            "timestamp" to System.currentTimeMillis()
        )

        db_ref.child(toUserId).child("chat_request").child(requestId).setValue(requestData)
            .addOnSuccessListener {
                Log.d("ChatRequest", "Request sent successfully")
            }
            .addOnFailureListener {
                Log.e("ChatRequest", "Failed: ${it.message}")
            }.await()
    }

    //creating user onto user database
    fun createUserOntoFirebaseRealtimeDatabase(userModel: UserModel): Task<Void?> {
        val db_ref = getUserReference()
        return db_ref.child(userModel.user_id).setValue(userModel)
    }

    //retrieve a user by user id
    suspend fun getUserFromFirebaseRealtimeDatabase(user_id:String,context: android.content.Context){
        val db_ref = getUserReference()
        db_ref.child(user_id).get().addOnSuccessListener {
            User.USER = it.getValue(UserModel::class.java)!!
            User.chatRequest = User.USER.chat_request.values.toList()
            Log.d("@user", "From Firebase Utils "+User.USER.toString())
            Log.d("@user", "From Firebase Utils "+User.chatRequest.toString())
        }.await()
    }

    //retrieve a user by user id with function overloading
    suspend fun getUserFromFirebaseRealtimeDatabase(user_id:String): UserModel? {
        val db_ref = getUserReference()
        val snapshot = db_ref.child(user_id).get().await()

        if (snapshot.exists()) {
            val user = snapshot.getValue(UserModel::class.java)
            Log.d("@user", "Fetched user: $user")
            return user
        } else {
            Log.d("@user", "No user found for id: $user_id")
            return null
        }
    }


    //removing request when user deny
    suspend fun removeRequest(request_id: String){
        val db_ref = getUserReference()
        db_ref.child(User.USER.user_id).child("chat_request").child(request_id).removeValue().await()
    }


    //updating a user details
    suspend fun updateUserFromFirebaseRealtimeDatabase(user: UserModel, updates: Map<String, Any>,){
        val db_ref = getUserReference()
        db_ref.child(User.USER.user_id).updateChildren(updates).addOnSuccessListener {
        }.await()
    }

    //retrieve a user by email
    suspend fun getUserByEmail(email: String): ArrayList<UserModel> = suspendCoroutine { continuation ->
        val query = getUserReference().orderByChild("user_email").equalTo(email)
        query.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val result = ArrayList<UserModel>()
                if (snapshot.exists()) {
                    for (userSnapshot in snapshot.children) {
                        val user = userSnapshot.getValue(UserModel::class.java)
                        user?.let { result.add(it) }
                    }
                }
                continuation.resume(result)
            }

            override fun onCancelled(error: DatabaseError) {
                continuation.resumeWithException(error.toException())
            }
        })
    }

    //creating chat room when user accepts a request
    suspend fun createChatRoom(chatRoom: ChatRoomModel){
        val ref = getChatRoomReference()
        ref.document(chatRoom.chat_room_id).set(chatRoom).await()
    }


    //checking is there any chat room exists for a user or not
    suspend fun checkChatroom(UserId:String): Boolean{
        val chatRoomID = createChatRoomId(user2_id = UserId)
        val db_ref = getChatRoomReference()
        val chatroom = db_ref.document(chatRoomID).get().await()
        Log.d("@chat", "onCreate: here in ${chatroom.exists()}, ${UserId}")
        return chatroom.exists()
    }

    //write chats onto database
    suspend fun doChat(msg:String,user2_id: String){
        val chatRoomID = createChatRoomId(user2_id = user2_id)
        val time = System.currentTimeMillis()
        val db_ref = getChatRoomReference()
        val chatId = db_ref.document(chatRoomID).collection("chats").document().id
        db_ref.document(chatRoomID).collection("chats").document(chatId).set(
            ChatModel(
                from_user = User.USER.user_id,
                to_user = user2_id,
                message = msg,
                time = time,
                messageId = chatId
            )
        ).await()
        db_ref.document(chatRoomID).update(
            mapOf<String,Any>(
                "last_msg_sender_id" to User.USER.user_id,
                "last_send_time" to time,
                "last_msg" to msg
            )
        )
    }

    //chat flow for real time chatting
    fun getChatFlow(user2_id: String): Flow<List<ChatModel>> = callbackFlow {
        val chatRoomID = createChatRoomId(user2_id = user2_id)
        val db_ref = getChatRoomReference()

        val listener = db_ref
            .document(chatRoomID)
            .collection("chats")
            .orderBy("time", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    close(e)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    Log.d("@chatFlow", "Snapshot size: ${snapshot.size()}")
                    trySend(snapshot.toObjects(ChatModel::class.java))
                }
            }
        awaitClose { listener.remove() }
    }

    //retrieve all users for a whom  already chatted
    fun getChatContacts(onResult: (ArrayList<ChatRoomModel>)->Unit){
        val db_ref = getChatRoomReference()

        db_ref.whereArrayContains("chat_room_user", User.USER.user_id)
            .addSnapshotListener { snap,e->
                if (e!=null) return@addSnapshotListener
                if (snap != null){
                    val rooms = snap.toObjects(ChatRoomModel::class.java) as ArrayList<ChatRoomModel>
                    onResult(rooms)
                }
            }
    }

    //creating chat room id
    fun createChatRoomId(user2_id: String): String{
        return if(User.USER.user_id.hashCode() > user2_id.hashCode()){
            return "${User.USER.user_id}@${user2_id}"
        }else{
            "$user2_id@${User.USER.user_id}"
        }
    }




}