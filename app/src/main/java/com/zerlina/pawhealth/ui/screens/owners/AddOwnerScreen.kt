package com.zerlina.pawhealth.ui.screens.owners

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.database.FirebaseDatabase
import com.zerlina.pawhealth.models.User
import com.zerlina.pawhealth.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOwnerScreen(
    navController: NavController
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = "Add New Owner", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Box(
                modifier = Modifier.size(110.dp).background(PawLightBlue, RoundedCornerShape(30.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, tint = PawBlue, modifier = Modifier.size(55.dp))
            }
            
            Text(text = "Contact Information", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)

            PremiumFormSection(title = "Primary Details") {
                PremiumTextField(value = name, onValueChange = { name = it }, label = "Full Name", placeholder = "e.g. Brian Mwangi")
                PremiumTextField(value = phone, onValueChange = { phone = it }, label = "Phone Number", placeholder = "+254 7xx xxx xxx", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
            }

            PremiumFormSection(title = "Account Details") {
                PremiumTextField(value = email, onValueChange = { email = it }, label = "Email Address", placeholder = "owner@example.com", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                PremiumTextField(value = address, onValueChange = { address = it }, label = "Home Address", placeholder = "Nairobi, Kenya")
            }

            Button(
                onClick = {
                    if (name.isBlank() || email.isBlank()) {
                        Toast.makeText(context, "Name and Email are required", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isSaving = true
                    val database = FirebaseDatabase.getInstance().getReference("users")
                    val ownerId = database.push().key ?: ""
                    val newOwner = User(uid = ownerId, fullName = name, email = email, phoneNumber = phone, address = address, role = "owner")
                    database.child(ownerId).setValue(newOwner).addOnCompleteListener {
                        isSaving = false
                        if (it.isSuccessful) navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PawDarkGreen),
                enabled = !isSaving
            ) {
                if (isSaving) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(26.dp))
                } else {
                    Text(text = "REGISTER OWNER", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun PremiumFormSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PawGreen, modifier = Modifier.padding(start = 12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                content()
            }
        }
    }
}

@Composable
fun PremiumTextField(value: String, onValueChange: (String) -> Unit, label: String, placeholder: String, modifier: Modifier = Modifier, keyboardOptions: KeyboardOptions = KeyboardOptions.Default) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, label = { Text(label) }, placeholder = { Text(placeholder) },
        modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), singleLine = true,
        keyboardOptions = keyboardOptions,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PawGreen,
            unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedLabelColor = PawGreen
        )
    )
}
