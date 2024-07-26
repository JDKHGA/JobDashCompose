package com.example.composejob.firebase

import android.content.Context
import android.widget.Toast

fun validateFields(
    context: Context,
    firstname: String,
    lastname: String,
    email: String,
    password: String,
    confirmpassword: String
): Boolean {
    if (firstname.isEmpty()) {
        Toast.makeText(context, "First name is required", Toast.LENGTH_SHORT).show()
        return false
    }
    if (lastname.isEmpty()) {
        Toast.makeText(context, "Last name is required", Toast.LENGTH_SHORT).show()
        return false
    }
    if (email.isEmpty()) {
        Toast.makeText(context, "Email is required", Toast.LENGTH_SHORT).show()
        return false
    }
    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
        Toast.makeText(context, "Invalid email address", Toast.LENGTH_SHORT).show()
        return false
    }
    if (password.isEmpty()) {
        Toast.makeText(context, "Password is required", Toast.LENGTH_SHORT).show()
        return false
    }
    if (password.length < 6) {
        Toast.makeText(context, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
        return false
    }
    if (password != confirmpassword) {
        Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
        return false
    }
    return true
}


