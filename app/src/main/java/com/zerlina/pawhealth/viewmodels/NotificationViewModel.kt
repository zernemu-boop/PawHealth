package com.zerlina.pawhealth.viewmodels

import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.zerlina.pawhealth.models.Notification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class NotificationViewModel : ViewModel() {

    private val database = FirebaseDatabase.getInstance().getReference("notifications")

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun fetchNotifications(userId: String) {
        if (userId.isBlank()) return
        
        _isLoading.value = true
        database.orderByChild("userId").equalTo(userId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _isLoading.value = false
                val list = mutableListOf<Notification>()
                for (s in snapshot.children) {
                    s.getValue(Notification::class.java)?.let { list.add(it) }
                }
                _notifications.value = list.sortedByDescending { it.timestamp }
            }

            override fun onCancelled(error: DatabaseError) {
                _isLoading.value = false
            }
        })
    }

    fun markAsRead(notificationId: String) {
        database.child(notificationId).child("isRead").setValue(true)
    }

    fun deleteNotification(notificationId: String) {
        database.child(notificationId).removeValue()
    }

    fun clearAll(userId: String) {
        database.orderByChild("userId").equalTo(userId).get().addOnSuccessListener { snapshot ->
            snapshot.children.forEach { it.ref.removeValue() }
        }
    }
}
