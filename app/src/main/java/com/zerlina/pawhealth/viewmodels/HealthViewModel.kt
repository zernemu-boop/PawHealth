package com.zerlina.pawhealth.viewmodels

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.zerlina.pawhealth.models.MedicalRecord
import com.zerlina.pawhealth.models.Vaccination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class HealthViewModel : ViewModel() {

    private val vaccRef = FirebaseDatabase.getInstance().getReference("vaccinations")
    private val medicalRef = FirebaseDatabase.getInstance().getReference("medical_records")

    private val _vaccinations = MutableStateFlow<List<Vaccination>>(emptyList())
    val vaccinations: StateFlow<List<Vaccination>> = _vaccinations

    private val _medicalRecords = MutableStateFlow<List<MedicalRecord>>(emptyList())
    val medicalRecords: StateFlow<List<MedicalRecord>> = _medicalRecords

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun addVaccination(vaccination: Vaccination, context: Context) {
        val id = vaccRef.push().key ?: ""
        vaccRef.child(id).setValue(vaccination.copy(id = id)).addOnCompleteListener {
            if (it.isSuccessful) Toast.makeText(context, "Vaccination added", Toast.LENGTH_SHORT).show()
        }
    }


    fun fetchAllVaccinations() {
        _isLoading.value = true
        vaccRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _isLoading.value = false
                val list = mutableListOf<Vaccination>()
                for (s in snapshot.children) {
                    s.getValue(Vaccination::class.java)?.let { list.add(it) }
                }
                _vaccinations.value = list
            }

            override fun onCancelled(error: DatabaseError) {
                _isLoading.value = false
            }
        })
    }

    fun fetchVaccinations(petId: String) {
        _isLoading.value = true
        vaccRef.orderByChild("petId").equalTo(petId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _isLoading.value = false
                val list = mutableListOf<Vaccination>()
                for (s in snapshot.children) s.getValue(Vaccination::class.java)?.let { list.add(it) }
                _vaccinations.value = list
            }
            override fun onCancelled(error: DatabaseError) {
                _isLoading.value = false
            }
        })
    }

    fun addMedicalRecord(record: MedicalRecord, context: Context, onComplete: () -> Unit = {}) {
        val id = medicalRef.push().key ?: ""
        medicalRef.child(id).setValue(record.copy(id = id)).addOnCompleteListener {
            if (it.isSuccessful) {
                Toast.makeText(context, "Medical record added", Toast.LENGTH_SHORT).show()
                onComplete()
            }
        }
    }

    fun fetchMedicalRecords(petId: String) {
        _isLoading.value = true
        medicalRef.orderByChild("petId").equalTo(petId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _isLoading.value = false
                val list = mutableListOf<MedicalRecord>()
                for (s in snapshot.children) s.getValue(MedicalRecord::class.java)?.let { list.add(it) }
                _medicalRecords.value = list
            }
            override fun onCancelled(error: DatabaseError) {
                _isLoading.value = false
            }
        })
    }
}
