package com.example.fixhostel

import com.google.firebase.Timestamp

data class Complaint(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val roomNumber: String = "",
    val status: String = "Pending",
    val createdAt: Timestamp? = null
)