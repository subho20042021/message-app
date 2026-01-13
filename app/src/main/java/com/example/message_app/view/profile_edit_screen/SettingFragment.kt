package com.example.message_app.view.profile_edit_screen

import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.doctorapp.Authentication.LoginAuth
import com.example.message_app.R
import com.example.message_app.databinding.FragmentSettingBinding
import com.example.message_app.firebase_utils.FirebaseUtils
import com.example.message_app.utils.user.User
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.system.exitProcess

class SettingFragment : Fragment() {

    lateinit var settingBinding: FragmentSettingBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        settingBinding = FragmentSettingBinding.inflate(layoutInflater)

        setImage()

        settingBinding.mail.text = User.USER.user_email
        settingBinding.userNameField.setText(User.USER.user_name)

        //changing avatar
        settingBinding.picBtn.setOnClickListener {
            val alert = MaterialAlertDialogBuilder(requireContext())
            val view = LayoutInflater.from(requireContext()).inflate(R.layout.avatar_selection_view,null)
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

        //update user details
        settingBinding.save.setOnClickListener {
            User.USER.user_name = settingBinding.userNameField.text.toString()
            val updates = mapOf<String, Any>(
                "user_name" to User.USER.user_name,
                "avatar" to User.USER.avatar,
                "online" to true
            )
            lifecycleScope.launch {
                FirebaseUtils.updateUserFromFirebaseRealtimeDatabase(User.USER,updates)
            }

        }

        //sign out user
        settingBinding.logOut.setOnClickListener {
            lifecycleScope.launch {
                LoginAuth.loginAuth.signOut()
                delay(2000)
                exitProcess(0)
            }
        }



        return settingBinding.root
    }

    //function to set a image
    private fun setImage() {
        if(User.USER.avatar_type.equals("drawable")){
            val parts = User.USER.avatar.split(".")
            val drawableName = if (parts.size >= 3) parts.last() else "avatar_1"
            val resId = requireContext().resources.getIdentifier(drawableName, "drawable", requireContext().packageName)
            settingBinding.profilePic.setImageResource(resId)
        }else{
            val bitmap = BitmapFactory.decodeFile(User.USER.avatar)
            settingBinding.profilePic.setImageBitmap(bitmap)
        }
    }
}