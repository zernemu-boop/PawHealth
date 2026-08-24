package com.zerlina.pawhealth.viewmodels

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.zerlina.pawhealth.models.Pet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PetViewModel : ViewModel() {

    private val database = FirebaseDatabase.getInstance().getReference("pets")

    private val _pets = MutableStateFlow<List<Pet>>(emptyList())
    val pets: StateFlow<List<Pet>> = _pets

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _selectedPet = MutableStateFlow<Pet?>(null)
    val selectedPet: StateFlow<Pet?> = _selectedPet

    fun fetchPetById(petId: String) {
        if (petId.isBlank()) {
            _selectedPet.value = null
            return
        }
        _isLoading.value = true
        database.child(petId).get()
            .addOnSuccessListener { snapshot ->
                _selectedPet.value = snapshot.getValue(Pet::class.java)
                _isLoading.value = false
            }
            .addOnFailureListener {
                _selectedPet.value = null
                _isLoading.value = false
            }
    }

    fun addPet(pet: Pet, context: Context, onSuccess: () -> Unit) {
        _isLoading.value = true
        val petId = database.push().key ?: ""
        val newPet = pet.copy(id = petId)

        database.child(petId).setValue(newPet)
            .addOnCompleteListener { task ->
                _isLoading.value = false
                if (task.isSuccessful) {
                    Toast.makeText(context, "Pet added successfully", Toast.LENGTH_SHORT).show()
                    onSuccess()
                } else {
                    Toast.makeText(context, "Failed to add pet: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    fun fetchPets(ownerId: String? = null) {
        _isLoading.value = true
        val query = if (ownerId != null && ownerId.isNotBlank()) {
            database.orderByChild("ownerId").equalTo(ownerId)
        } else {
            database
        }

        query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _isLoading.value = false
                val petList = mutableListOf<Pet>()
                for (petSnapshot in snapshot.children) {
                    val pet = petSnapshot.getValue(Pet::class.java)
                    if (pet != null) {
                        petList.add(pet)
                    }
                }
                _pets.value = petList
            }

            override fun onCancelled(error: DatabaseError) {
                _isLoading.value = false
            }
        })
    }

    fun updatePet(pet: Pet, context: Context, onSuccess: () -> Unit) {
        _isLoading.value = true
        database.child(pet.id).setValue(pet)
            .addOnCompleteListener { task ->
                _isLoading.value = false
                if (task.isSuccessful) {
                    _selectedPet.value = pet
                    Toast.makeText(context, "Pet updated successfully", Toast.LENGTH_SHORT).show()
                    onSuccess()
                } else {
                    Toast.makeText(context, "Update failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    fun deletePet(petId: String, context: Context) {
        database.child(petId).removeValue().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                if (_selectedPet.value?.id == petId) _selectedPet.value = null
                Toast.makeText(context, "Pet removed", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
