package com.example.fixhostel

import com.google.firebase.firestore.DocumentSnapshot

object AuthNavigationHelper {
    fun getTargetActivityClass(document: DocumentSnapshot?): Class<*> {
        if ((document == null) || !document.exists()) {
            return RoleSelectionActivity::class.java
        }
        val role = document.getString("role")
        return when (role) {
            "caretaker" -> MainActivity::class.java
            "student" -> {
                val name = document.getString("name")
                val instituteEmail = document.getString("instituteEmail")
                val hostel = document.getString("hostel")
                val block = document.getString("block")
                val roomNumber = document.getString("roomNumber")

                val isComplete = !name.isNullOrEmpty() &&
                        !instituteEmail.isNullOrEmpty() &&
                        !hostel.isNullOrEmpty() &&
                        !block.isNullOrEmpty() &&
                        !roomNumber.isNullOrEmpty()

                if (isComplete) {
                    MainActivity::class.java
                } else {
                    StudentProfileActivity::class.java
                }
            }
            else -> RoleSelectionActivity::class.java
        }
    }
}