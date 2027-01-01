package com.example.fixhostel

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.splash_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val logo = findViewById<ImageView>(R.id.iv_logo)
        logo.alpha = 0f
        logo.scaleX = 0.8f
        logo.scaleY = 0.8f

        logo.animate()
            .alpha(1f)
            .scaleX(1.0f)
            .scaleY(1.0f)
            .setDuration(1000)
            .start()

        Handler(Looper.getMainLooper()).postDelayed(
            {
                val currentUser = FirebaseAuth.getInstance().currentUser
                if (currentUser != null) {
                    val db = FirebaseFirestore.getInstance()
                    db.collection("users").document(currentUser.uid).get()
                        .addOnSuccessListener { document ->
                            val role = document.getString("role")
                            val isRoleValid = !role.isNullOrEmpty() && (role == "student" || role == "caretaker")
                            val targetClass = if (isRoleValid) {
                                MainActivity::class.java
                            } else {
                                RoleSelectionActivity::class.java
                            }
                            startActivity(Intent(this, targetClass))
                            finish()
                        }
                        .addOnFailureListener {
                            startActivity(Intent(this, RoleSelectionActivity::class.java))
                            finish()
                        }
                } else {
                    startActivity(Intent(this, OnboardingActivity::class.java))
                    finish()
                }
            },
            2000L,
        )
    }
}