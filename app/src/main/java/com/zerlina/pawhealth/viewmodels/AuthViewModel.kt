package com.zerlina.pawhealth.viewmodels

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import com.zerlina.pawhealth.models.User
import com.zerlina.pawhealth.navigation.ROUT_DASHBOARD
import com.zerlina.pawhealth.navigation.ROUT_LOGIN
import com.zerlina.pawhealth.navigation.ROUT_OWNER_DASHBOARD
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().getReference("users")

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadCurrentUser()
    }

    /** Every screen gets its own ViewModel instance, so load the Firebase user on creation. */
    fun loadCurrentUser() {
        val uid = auth.currentUser?.uid ?: run {
            _currentUser.value = null
            return
        }
        database.child(uid).get()
            .addOnSuccessListener { snapshot ->
                val user = snapshot.getValue(User::class.java)
                _currentUser.value = user
            }
            .addOnFailureListener {
                _currentUser.value = null
            }
    }

    fun register(
        fullName: String,
        username: String,
        email: String,
        phoneNumber: String,
        address: String,
        password: String,
        context: Context,
        navController: NavController
    ) {
        _isLoading.value = true
        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    _isLoading.value = false
                    Toast.makeText(context, "Registration failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    return@addOnCompleteListener
                }

                val userId = auth.currentUser?.uid.orEmpty()
                val newUser = User(
                    uid = userId,
                    fullName = fullName.trim(),
                    username = username.trim().removePrefix("@"),
                    email = email.trim(),
                    phoneNumber = phoneNumber.trim(),
                    address = address.trim(),
                    role = "owner"
                )

                database.child(userId).setValue(newUser).addOnCompleteListener { dbTask ->
                    _isLoading.value = false
                    if (dbTask.isSuccessful) {
                        _currentUser.value = newUser
                        Toast.makeText(context, "Account created successfully", Toast.LENGTH_SHORT).show()
                        navController.navigate(ROUT_OWNER_DASHBOARD) {
                            popUpTo(ROUT_LOGIN) { inclusive = true }
                        }
                    } else {
                        Toast.makeText(context, "Failed to save profile: ${dbTask.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
    }

    fun login(email: String, password: String, context: Context, navController: NavController) {
        _isLoading.value = true
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid.orEmpty()
                    checkUserRole(userId, navController, context)
                } else {
                    _isLoading.value = false
                    Toast.makeText(context, "Login failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun checkUserRole(userId: String, navController: NavController, context: Context) {
        database.child(userId).get().addOnSuccessListener { snapshot ->
            _isLoading.value = false
            val user = snapshot.getValue(User::class.java)
            if (user == null) {
                Toast.makeText(context, "Profile not found", Toast.LENGTH_SHORT).show()
                auth.signOut()
                return@addOnSuccessListener
            }
            _currentUser.value = user
            when (user.role.lowercase()) {
                "vet" -> navController.navigate(ROUT_DASHBOARD) { popUpTo(ROUT_LOGIN) { inclusive = true } }
                "owner" -> navController.navigate(ROUT_OWNER_DASHBOARD) { popUpTo(ROUT_LOGIN) { inclusive = true } }
                else -> {
                    Toast.makeText(context, "Unauthorized role", Toast.LENGTH_SHORT).show()
                    auth.signOut()
                }
            }
        }.addOnFailureListener {
            _isLoading.value = false
            Toast.makeText(context, "Failed to fetch profile: ${it.message}", Toast.LENGTH_SHORT).show()
            auth.signOut()
        }
    }

    fun updateProfile(
        fullName: String,
        username: String,
        phoneNumber: String,
        address: String,
        specialization: String = "",
        context: Context
    ) {
        val existing = _currentUser.value ?: return
        val updated = existing.copy(
            fullName = fullName.trim(),
            username = username.trim().removePrefix("@"),
            phoneNumber = phoneNumber.trim(),
            address = address.trim(),
            specialization = specialization.trim()
        )
        database.child(existing.uid).setValue(updated).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                _currentUser.value = updated
                Toast.makeText(context, "Profile updated", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Could not update profile", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun logout(navController: NavController) {
        auth.signOut()
        _currentUser.value = null
        navController.navigate(ROUT_LOGIN) {
            popUpTo(0) { inclusive = true }
        }
    }

    fun uploadProfileImage(uri: Uri, context: Context) {
        val uid = auth.currentUser?.uid ?: return
        _isLoading.value = true
        val storageRef = FirebaseStorage.getInstance().getReference("profile_images/$uid.jpg")
        
        storageRef.putFile(uri).addOnSuccessListener {
            storageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                database.child(uid).child("profileImageUrl").setValue(downloadUri.toString())
                    .addOnCompleteListener { task ->
                        _isLoading.value = false
                        if (task.isSuccessful) {
                            val user = _currentUser.value?.copy(profileImageUrl = downloadUri.toString())
                            _currentUser.value = user
                            Toast.makeText(context, "Profile image updated", Toast.LENGTH_SHORT).show()
                        }
                    }
            }
        }.addOnFailureListener {
            _isLoading.value = false
            Toast.makeText(context, "Upload failed: ${it.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
