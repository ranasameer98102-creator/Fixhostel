package com.example.fixhostel

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: ComplaintAdapter
    private var complaintsListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val tvWelcome = findViewById<TextView>(R.id.tv_welcome)
        val btnLogout = findViewById<Button>(R.id.btn_logout)

        val etTitle = findViewById<EditText>(R.id.et_complaint_title)
        val etRoom = findViewById<EditText>(R.id.et_complaint_room)
        val etDescription = findViewById<EditText>(R.id.et_complaint_description)
        val btnSubmit = findViewById<Button>(R.id.btn_submit_complaint)

        val tvNoComplaints = findViewById<TextView>(R.id.tv_no_complaints)
        val rvComplaints = findViewById<RecyclerView>(R.id.rv_complaints)

        adapter = ComplaintAdapter()
        rvComplaints.layoutManager = LinearLayoutManager(this)
        rvComplaints.adapter = adapter

        // Load user name
        val userId = currentUser.uid
        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                val name = document.getString("name")
                if (!name.isNullOrEmpty()) {
                    tvWelcome.text = getString(R.string.welcome_user, name)
                } else if (currentUser.email != null) {
                    tvWelcome.text = getString(R.string.welcome_user, currentUser.email)
                }
            }
            .addOnFailureListener {
                if (currentUser.email != null) {
                    tvWelcome.text = getString(R.string.welcome_user, currentUser.email)
                }
            }

        // Submit complaint
        btnSubmit.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val room = etRoom.text.toString().trim()
            val description = etDescription.text.toString().trim()

            if (title.isEmpty()) {
                etTitle.error = getString(R.string.error_empty_title)
                etTitle.requestFocus()
                return@setOnClickListener
            }

            if (room.isEmpty()) {
                etRoom.error = getString(R.string.error_empty_room)
                etRoom.requestFocus()
                return@setOnClickListener
            }

            if (description.isEmpty()) {
                etDescription.error = getString(R.string.error_empty_description)
                etDescription.requestFocus()
                return@setOnClickListener
            }

            btnSubmit.isEnabled = false

            val complaintMap = hashMapOf(
                "userId" to userId,
                "title" to title,
                "roomNumber" to room,
                "description" to description,
                "status" to "Pending",
                "createdAt" to Timestamp.now(),
            )

            db.collection("complaints")
                .add(complaintMap)
                .addOnSuccessListener {
                    btnSubmit.isEnabled = true
                    Toast.makeText(this, "Complaint submitted successfully!", Toast.LENGTH_SHORT).show()
                    etTitle.text.clear()
                    etRoom.text.clear()
                    etDescription.text.clear()
                }
                .addOnFailureListener { e ->
                    btnSubmit.isEnabled = true
                    Toast.makeText(this, "Failed to submit: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
        }

        // Log out
        btnLogout.setOnClickListener {
            auth.signOut()
            UserSession.logout(this)
            val intent = Intent(this, OnboardingActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        // Listen for user's complaints in real time
        complaintsListener = db.collection("complaints")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(this, "Error loading complaints: ${error.localizedMessage}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                val list = mutableListOf<Complaint>()
                if (snapshot != null) {
                    for (doc in snapshot.documents) {
                        val c = Complaint(
                            id = doc.id,
                            userId = doc.getString("userId") ?: "",
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            roomNumber = doc.getString("roomNumber") ?: "",
                            status = doc.getString("status") ?: "Pending",
                            createdAt = doc.getTimestamp("createdAt")
                        )
                        list.add(c)
                    }
                }

                list.sortByDescending { it.createdAt?.seconds ?: 0L }
                adapter.submitList(list)

                if (list.isEmpty()) {
                    tvNoComplaints.visibility = View.VISIBLE
                    rvComplaints.visibility = View.GONE
                } else {
                    tvNoComplaints.visibility = View.GONE
                    rvComplaints.visibility = View.VISIBLE
                }
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        complaintsListener?.remove()
    }
}