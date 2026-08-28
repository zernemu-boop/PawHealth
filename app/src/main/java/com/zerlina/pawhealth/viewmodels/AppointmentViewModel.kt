package com.zerlina.pawhealth.viewmodels

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.zerlina.pawhealth.models.Appointment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AppointmentViewModel : ViewModel() {

    private val database = FirebaseDatabase.getInstance().getReference("appointments")

    private val _appointments = MutableStateFlow<List<Appointment>>(emptyList())
    val appointments: StateFlow<List<Appointment>> = _appointments

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun scheduleAppointment(appointment: Appointment, context: Context) {
        val id = database.push().key ?: ""
        database.child(id).setValue(appointment.copy(id = id)).addOnCompleteListener {
            if (it.isSuccessful) Toast.makeText(context, "Appointment scheduled", Toast.LENGTH_SHORT).show()
        }
    }

    fun fetchAppointments(userId: String? = null, role: String? = "owner") {
        _isLoading.value = true
        val query = if (userId != null && userId.isNotBlank()) {
            if (role?.lowercase() == "vet") {
                database.orderByChild("vetId").equalTo(userId)
            } else {
                database.orderByChild("ownerId").equalTo(userId)
            }
        } else {
            database
        }

        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _isLoading.value = false
                val list = mutableListOf<Appointment>()
                for (s in snapshot.children) s.getValue(Appointment::class.java)?.let { list.add(it) }
                _appointments.value = list
            }
            override fun onCancelled(error: DatabaseError) {
                _isLoading.value = false
            }
        })
    }

    fun updateStatus(id: String, status: String) {
        database.child(id).child("status").setValue(status)
    }

    fun updateAppointment(appointment: Appointment, context: Context) {
        database.child(appointment.id).setValue(appointment).addOnCompleteListener {
            if (it.isSuccessful) Toast.makeText(context, "Appointment updated", Toast.LENGTH_SHORT).show()
        }
    }

    fun deleteAppointment(id: String) {
        database.child(id).removeValue()
    }
}
