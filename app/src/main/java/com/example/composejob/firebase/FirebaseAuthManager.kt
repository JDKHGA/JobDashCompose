package com.example.composejob.firebase

import android.content.Context
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

class FirebaseAuthManager(private val context: Context) {
    private val auth: FirebaseAuth by lazy {
        FirebaseAuth.getInstance()
    }

    fun registerUser(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit,
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Get the unique user ID
                    val userId = auth.currentUser?.uid
                    // Save user data in Firestore if needed
                    onSuccess()
                } else {
                    onFailure(task.exception?.message ?: "Registration failed")
                }
            }
    }

    fun updateUserProfile(firstname: String, email: String, onComplete: (Boolean, String) -> Unit) {
        val user = auth.currentUser
        user?.let {
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(firstname)
                .build()

            user.updateProfile(profileUpdates).addOnCompleteListener { profileTask ->
                if (profileTask.isSuccessful) {
                    user.updateEmail(email).addOnCompleteListener { emailTask ->
                        if (emailTask.isSuccessful) {
                            onComplete(true, "Update successful!")
                        } else {
                            onComplete(
                                false,
                                emailTask.exception?.message ?: "Failed to update email"
                            )
                        }
                    }
                } else {
                    onComplete(false, profileTask.exception?.message ?: "Failed to update profile")
                }
            }
        }
    }

    fun updatePassword(
        currentPassword: String,
        newPassword: String,
        onComplete: (Boolean, String) -> Unit,
    ) {
        val user = auth.currentUser
        val credential = EmailAuthProvider.getCredential(user?.email ?: "", currentPassword)

        user?.reauthenticate(credential)?.addOnCompleteListener { reauthTask ->
            if (reauthTask.isSuccessful) {
                user.updatePassword(newPassword).addOnCompleteListener { updateTask ->
                    if (updateTask.isSuccessful) {
                        onComplete(true, "Password updated successfully!")
                    } else {
                        onComplete(
                            false,
                            updateTask.exception?.message ?: "Failed to update password"
                        )
                    }
                }
            } else {
                onComplete(false, reauthTask.exception?.message ?: "Re-authentication failed")
            }
        }
    }
}








