package com.example.message_app.view.login

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.doctorapp.Authentication.LoginAuth
import com.example.message_app.R
import com.example.message_app.databinding.ActivityLoginBinding
import com.example.message_app.view.user_details.UserInfoActivity
import com.google.android.gms.auth.api.identity.Identity
import com.example.message_app.authentication.google_btn_login.GoogleAuthLoginClass
import com.example.message_app.firebase_utils.FirebaseUtils
import com.example.message_app.model.UserModel
import com.example.message_app.utils.user.User
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.database
import kotlinx.coroutines.launch
import kotlin.system.exitProcess
import kotlin.toString

class LoginActivity : AppCompatActivity() {

    //setting google auth client object
    val googleAuthClient by lazy{
        GoogleAuthLoginClass(this,oneTapClient = Identity.getSignInClient(applicationContext))
    }
    lateinit var loginBinding: ActivityLoginBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        loginBinding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(loginBinding.root)
        val auth = FirebaseAuth.getInstance()


        //sign up set up
        loginBinding.signUp.setOnClickListener {
            // creating bottom sheet for sign up page
            val bottomSheet = BottomSheetDialog(this)
            bottomSheet.setContentView(R.layout.sign_up)
            bottomSheet.setCancelable(false)
            bottomSheet.setCanceledOnTouchOutside(false)

            bottomSheet.findViewById<View>(R.id.back)?.setOnClickListener {
                bottomSheet.dismiss()
            }
            bottomSheet.findViewById<View>(R.id.signUp)?.setOnClickListener {

                bottomSheet.findViewById<View>(R.id.signUp)!!.visibility = View.GONE
                bottomSheet.findViewById<View>(R.id.progress)!!.visibility = View.VISIBLE

                val email = bottomSheet.findViewById<TextView>(R.id.email)!!.text.toString()
                val password = bottomSheet.findViewById<TextView>(R.id.password)!!.text.toString()
                val reConfirmPassword = bottomSheet.findViewById<TextView>(R.id.reConfirmPassword)!!.text.toString()

                Log.d("@login", "here")
                val check = checkEmailPassword(email,password,reConfirmPassword) // to check input fields

                if (check){
                    lifecycleScope.launch {
                        val result = LoginAuth.loginAuth.createUserAccount(email,password,this@LoginActivity)
                        if (result?.user != null){
                            bottomSheet.dismiss()
                            val alert = MaterialAlertDialogBuilder(this@LoginActivity)
                            alert.setTitle("Sign Up Successful")
                            alert.setMessage("Verification mail is successfully sent to your $email")
                            alert.show()
                        }else{
                            bottomSheet.dismiss()
                            Snackbar.make(loginBinding.root,"sign up failed",Snackbar.LENGTH_LONG).show()
                        }
                    }
                }else{
                    bottomSheet.findViewById<View>(R.id.signUp)!!.visibility = View.VISIBLE
                    bottomSheet.findViewById<View>(R.id.progress)!!.visibility = View.GONE
                    Toast.makeText(applicationContext,"sign up failed",Toast.LENGTH_LONG).show()
                }
            }
            bottomSheet.show()
        }

        loginBinding.back.setOnClickListener {
            finish()
        }


        // user try to login
        loginBinding.login.setOnClickListener {
            loginBinding.progress.visibility = View.VISIBLE
            loginBinding.login.visibility = View.GONE
            val email = loginBinding.email.text.toString()
            val password = loginBinding.password.text.toString()
            lifecycleScope.launch {
                val userModel = LoginAuth.loginAuth.loginUser(email, password, this@LoginActivity)
                if (userModel.user != null) {
                    loginBinding.progress.visibility = View.GONE
                    loginBinding.login.visibility = View.VISIBLE
                    login(userModel.user)
                } else {
                    loginBinding.progress.visibility = View.GONE
                    loginBinding.login.visibility = View.VISIBLE
                    Snackbar.make(
                        loginBinding.root,
                        userModel.errorMsg.toString(),
                        Snackbar.LENGTH_SHORT
                    ).show()
                }
            }
        }


        //activity result alternative
        val activityResultLauncher : ActivityResultLauncher<IntentSenderRequest> =
            registerForActivityResult(
                ActivityResultContracts.StartIntentSenderForResult()
            ) { result ->
                if (result.resultCode == RESULT_OK) {
                    lifecycleScope.launch {
                        val signInResult = googleAuthClient.getSignInResultFromIntent(
                            intent = result.data ?: return@launch
                        )
                        if (signInResult == null) {
                            Snackbar.make(
                                loginBinding.root,
                                signInResult.errorMsg.toString(),
                                Snackbar.LENGTH_LONG
                            ).show()
                        } else {
                            Snackbar.make(
                                loginBinding.root,
                                "Login Successful",
                                Snackbar.LENGTH_LONG
                            ).show()
                            val user = auth.currentUser
                            assert(user != null)
                            login(user)
                        }
                    }
                }
            }


        // Initialize Google Login button
        loginBinding.gBtn.setOnClickListener {
            Toast.makeText(this,"gbtn clickedxc", Toast.LENGTH_LONG).show()
            lifecycleScope.launch {
                val signInIntent = googleAuthClient.signIn()
                activityResultLauncher.launch(
                    IntentSenderRequest.Builder(
                        signInIntent?:return@launch
                    ).build()
                )
            }
        }


    }

    //function for login in a user
    private fun login(user: FirebaseUser?) {
        //getting real time database instance
        val db_ref = Firebase.database.getReference("users")
        val userModel = UserModel(
            user_id = user!!.uid,
            user_email = user.email!!,
            user_name = if (user.displayName != null) user.displayName!! else "cool_guy",
            avatar = "R.drawable.avatar_1",
            avatar_type = "drawable",
            online = true
        )
        FirebaseUtils.createUserOntoFirebaseRealtimeDatabase(userModel)
            .addOnSuccessListener{
                User.USER = userModel
                startActivity(Intent(this@LoginActivity, UserInfoActivity::class.java)) //user created successfully
                finish()
            }.addOnFailureListener {
                Toast.makeText(this,"Error Occurred during log in", Toast.LENGTH_LONG).show()
            }
    }

    //checking input fields . if everything correct then return true else false
    fun checkEmailPassword(email:String, password:String, reConfirmPassword:String):Boolean{

        val emailRegex = Regex("^[a-z0-9A-Z._%+-]+\\@[a-z0-9A-Z]+\\.[a-zA-Z]{3,6}$")
        val result= if (email.isNotBlank() && emailRegex.matches(email)){
            if (password.length >=6 && password == reConfirmPassword) {
                if (password.any{it.isUpperCase()}){
                    if (password.any{it.isLowerCase()}){
                        if (password.any{it.isDigit()}){
                            if(password.any{!it.isLetterOrDigit()}){
                                true
                            }else{
                                Toast.makeText(this,"Password must contain special character", Toast.LENGTH_LONG).show()
                                false
                            }
                        }else{
                            Toast.makeText(this,"Password must contain numbers", Toast.LENGTH_LONG).show()
                            false
                        }
                    }else{
                        Toast.makeText(this,"Password must contain small letter", Toast.LENGTH_LONG).show()
                        false
                    }
                }else{
                    Toast.makeText(this,"Password must contain capital letter", Toast.LENGTH_LONG).show()
                    false
                }
            }else{
                Toast.makeText(this,"password is not 6 character long or mismatched with re-confirmed password ", Toast.LENGTH_LONG).show()
                false
            }
        }else{
            Toast.makeText(this,"Enter a valid email", Toast.LENGTH_LONG).show()
            false
        }
        return result
    }
    @SuppressLint("MissingSuperCall", "GestureBackNavigation")
    override fun onBackPressed() {
        lifecycleScope.launch {
            val updates = mapOf<String, Any>(
                "user_name" to User.USER.user_name,
                "avatar" to User.USER.avatar,
                "online" to false
            )
            FirebaseUtils.updateUserFromFirebaseRealtimeDatabase(User.USER, updates)
            finishAffinity()
            exitProcess(0)
        }
    }
}