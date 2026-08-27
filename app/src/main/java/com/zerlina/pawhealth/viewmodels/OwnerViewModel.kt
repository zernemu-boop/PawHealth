package com.zerlina.pawhealth.viewmodels

import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.zerlina.pawhealth.models.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class OwnerViewModel : ViewModel() {

    private val database = FirebaseDatabase.getInstance().getReference("users")

    private val _owners = MutableStateFlow<List<User>>(emptyList())
    val owners: StateFlow<List<User>> = _owners

    private val _vets = MutableStateFlow<List<User>>(emptyList())
    val vets: StateFlow<List<User>> = _vets

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun fetchOwners() {
        _isLoading.value = true
        database.orderByChild("role").equalTo("owner")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    _isLoading.value = false
                    val ownerList = mutableListOf<User>()
                    for (ownerSnapshot in snapshot.children) {
                        val owner = ownerSnapshot.getValue(User::class.java)
                        if (owner != null) {
                            ownerList.add(owner)
                        }
                    }
                    _owners.value = ownerList
                }

                override fun onCancelled(error: DatabaseError) {
                    _isLoading.value = false
                }
            })
    }

    fun fetchVets() {
        _isLoading.value = true
        database.orderByChild("role").equalTo("vet")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    _isLoading.value = false
                    val list = mutableListOf<User>()
                    for (s in snapshot.children) {
                        s.getValue(User::class.java)?.let { list.add(it) }
                    }
                    _vets.value = list
                }
                override fun onCancelled(error: DatabaseError) {
                    _isLoading.value = false
                }
            })
    }
}
