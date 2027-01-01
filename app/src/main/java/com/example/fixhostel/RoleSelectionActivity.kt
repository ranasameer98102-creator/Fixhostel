package com.example.fixhostel

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RoleSelectionActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_role_selection)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.role_scroll)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnStudent = findViewById<Button>(R.id.btn_student)
        val btnCaretaker = findViewById<Button>(R.id.btn_caretaker)

        btnStudent.setOnClickListener {
            startActivity(Intent(this, StudentProfileActivity::class.java))
        }

        btnCaretaker.setOnClickListener {
            saveCaretakerRoleAndContinue(btnStudent, btnCaretaker)
        }
    }

    private fun saveCaretakerRoleAndContinue(btnStudent: Button, btnCaretaker: Button) {
        val currentUser = auth.currentUser ?: return
        btnStudent.isEnabled = false
        btnCaretaker.isEnabled = false

        val userMap = hashMapOf(
            "email" to (currentUser.email ?: ""),
            "role" to "caretaker",
        )

        db.collection("users").document(currentUser.uid).set(userMap)
            .addOnSuccessListener {
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                btnStudent.isEnabled = true
                btnCaretaker.isEnabled = true
                Toast.makeText(this, "Failed to save role: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
    }
}