package com.zerlina.pawhealth.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zerlina.pawhealth.models.Pet
import com.zerlina.pawhealth.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetSelectorBottomSheet(
    title: String,
    subtitle: String,
    pets: List<Pet>,
    onPetSelected: (Pet) -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState()
) {
    var searchText by remember { mutableStateOf("") }
    
    val filteredPets = pets.filter { 
        it.name.contains(searchText, ignoreCase = true) || 
        it.breed.contains(searchText, ignoreCase = true) ||
        it.ownerName.contains(searchText, ignoreCase = true)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PawGreen
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = PawMuted,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )

            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                placeholder = { Text("Search patient or owner...") },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = PawGreen) },
                shape = RoundedCornerShape(20.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PawGreen,
                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )

            if (filteredPets.isEmpty()) {
                Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                    Text("No patients found.", color = PawMuted)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.heightIn(max = 400.dp)
                ) {
                    items(filteredPets, key = { it.id }) { pet ->
                        Card(
                            onClick = { onPetSelected(pet) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(PawLightGreen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    SpeciesIcon(species = pet.species, size = 22.dp)
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = pet.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Spacer(Modifier.width(8.dp))
                                        val healthStyle = petHealthStyle(pet.healthStatus)
                                        Box(Modifier.size(6.dp).clip(CircleShape).background(healthStyle.color))
                                    }
                                    Text(text = "${pet.breed} • ${pet.ownerName}", fontSize = 11.sp, color = PawMuted)
                                }
                                Icon(Icons.Default.ChevronRight, null, tint = PawGreen, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
