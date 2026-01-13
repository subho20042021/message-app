package com.example.message_app.view.new_user_search

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.message_app.R
import com.example.message_app.adapter.search_adapter.SearchAdapter
import com.example.message_app.databinding.ActivityNewUserSearchBinding
import com.example.message_app.firebase_utils.FirebaseUtils
import kotlinx.coroutines.launch

class NewUserSearchActivity : AppCompatActivity() {

    lateinit var newUserSearchBinding: ActivityNewUserSearchBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        newUserSearchBinding = ActivityNewUserSearchBinding.inflate(layoutInflater)
        setContentView(newUserSearchBinding.root)


        //on search btn clicked function to search new users
        newUserSearchBinding.search.setOnClickListener {
            val user_email = newUserSearchBinding.searchField.text.toString()
            lifecycleScope.launch {
                val user = FirebaseUtils.getUserByEmail(user_email)
                newUserSearchBinding.searchRecycler.layoutManager = LinearLayoutManager(applicationContext)
                newUserSearchBinding.searchRecycler.adapter = SearchAdapter(user,this@NewUserSearchActivity)


            }

        }
    }
}