package com.example.fixhostel

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class StudentProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_student_profile)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.profile_scroll)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etName = findViewById<EditText>(R.id.et_name)
        val etInstituteEmail = findViewById<EditText>(R.id.et_institute_email)
        val spHostel = findViewById<Spinner>(R.id.sp_hostel)
        val spBlock = findViewById<Spinner>(R.id.sp_block)
        val etRoomNumber = findViewById<EditText>(R.id.et_room_number)
        val btnSubmit = findViewById<Button>(R.id.btn_submit_profile)

        val hostelAdapter = ArrayAdapter.createFromResource(
            this,
            R.array.hostel_array,
            R.layout.spinner_item,
        )
        hostelAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        spHostel.adapter = hostelAdapter

        val blockAdapter = ArrayAdapter.createFromResource(
            this,
            R.array.block_array,
            R.layout.spinner_item
        )
        blockAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        spBlock.adapter = blockAdapter

        btnSubmit.setOnClickListener {
            val name = etName.text.toString().trim()
            val instituteEmail = etInstituteEmail.text.toString().trim()
            val roomNumber = etRoomNumber.text.toString().trim()
            val hostel = spHostel.selectedItem?.toString() ?: ""
            val block = spBlock.selectedItem?.toString() ?: ""

            if (name.isEmpty()) {
                etName.error = getString(R.string.error_empty_name)
                etName.requestFocus()
                return@setOnClickListener
            }

            if (instituteEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(instituteEmail).matches()) {
                etInstituteEmail.error = getString(R.string.error_invalid_institute_email)
                etInstituteEmail.requestFocus()
                return@setOnClickListener
            }

            if (hostel.isEmpty() || (hostel != "Jasper" && hostel != "Amber")) {
                Toast.makeText(this, getString(R.string.error_empty_hostel), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (block.isEmpty() || (block != "A" && block != "B" && block != "C" && block != "D")) {
                Toast.makeText(this, getString(R.string.error_empty_block), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (roomNumber.isEmpty()) {
                etRoomNumber.error = getString(R.string.error_empty_room)
                etRoomNumber.requestFocus()
                return@setOnClickListener
            }

            btnSubmit.isEnabled = false

            val userMap = hashMapOf(
                "email" to (currentUser.email ?: ""),
                "instituteEmail" to instituteEmail,
                "name" to name,
                "hostel" to hostel,
                "block" to block,
                "roomNumber" to roomNumber,
                "role" to "student"
            )

            db.collection("users").document(currentUser.uid).set(userMap)
                .addOnSuccessListener {
                    Toast.makeText(this, "Profile created successfully!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .addOnFailureListener { e ->
                    btnSubmit.isEnabled = true
                    Toast.makeText(this, "Failed to save profile: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
        }
    }
}