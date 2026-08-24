package com.zerlina.pawhealth.ui.screens.pets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zerlina.pawhealth.models.Pet
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.AuthViewModel
import com.zerlina.pawhealth.viewmodels.PetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetsScreen(
    onAddPetClick: () -> Unit = {},
    onPetClick: (String) -> Unit = {},
    viewModel: PetViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {

    val currentUser by authViewModel.currentUser.collectAsState()

    var searchText by remember {
        mutableStateOf("")
    }

    val pets by viewModel.pets.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    /*
     * OWNER:
     * Only show pets belonging to the logged-in owner.
     *
     * VET / ADMIN:
     * Show all registered pets.
     */
    LaunchedEffect(currentUser) {

        if (currentUser?.role?.lowercase() == "owner") {

            viewModel.fetchPets(currentUser?.uid)

        } else {

            viewModel.fetchPets()
        }
    }

    /*
     * SEARCH
     */
    val filteredPets = pets.filter { pet ->

        pet.name.contains(
            searchText,
            ignoreCase = true
        ) ||

                pet.breed.contains(
                    searchText,
                    ignoreCase = true
                ) ||

                pet.species.contains(
                    searchText,
                    ignoreCase = true
                )
    }

    Scaffold(

        containerColor = MaterialTheme.colorScheme.background,

        topBar = {

            TopAppBar(

                title = {

                    Column {

                        Text(
                            text = "Pets",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Text(
                            text = "Manage your pet patients",
                            fontSize = 12.sp,
                            color = PawMuted
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },

        floatingActionButton = {

            FloatingActionButton(

                onClick = onAddPetClick,

                containerColor = PawGreen,

                contentColor = Color.White,

                shape = CircleShape

            ) {

                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add pet"
                )
            }
        }

    ) { paddingValues ->

        Box(

            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)

        ) {

            if (isLoading && pets.isEmpty()) {

                CircularProgressIndicator(

                    modifier = Modifier.align(
                        Alignment.Center
                    ),

                    color = PawGreen
                )

            } else {

                LazyColumn(

                    modifier = Modifier.fillMaxSize(),

                    contentPadding = PaddingValues(
                        horizontal = 20.dp,
                        vertical = 12.dp
                    ),

                    verticalArrangement = Arrangement.spacedBy(14.dp)

                ) {

                    /*
                     * SEARCH BAR
                     */

                    item {

                        OutlinedTextField(

                            value = searchText,

                            onValueChange = {
                                searchText = it
                            },

                            modifier = Modifier.fillMaxWidth(),

                            placeholder = {

                                Text(
                                    text = "Search by name, breed or species..."
                                )
                            },

                            leadingIcon = {

                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search pets",
                                    tint = PawGreen
                                )
                            },

                            singleLine = true,

                            shape = RoundedCornerShape(26.dp),

                            colors = OutlinedTextFieldDefaults.colors(

                                focusedBorderColor = PawGreen,

                                unfocusedBorderColor =
                                    MaterialTheme.colorScheme.surfaceVariant,

                                focusedContainerColor =
                                    MaterialTheme.colorScheme.surface,

                                unfocusedContainerColor =
                                    MaterialTheme.colorScheme.surface
                            )
                        )
                    }

                    /*
                     * PATIENT COUNT
                     */

                    item {

                        Row(

                            modifier = Modifier.fillMaxWidth(),

                            verticalAlignment =
                                Alignment.CenterVertically

                        ) {

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(

                                    text =
                                        "${filteredPets.size} ${if (filteredPets.size == 1) "patient" else "patients"}",

                                    fontSize = 18.sp,

                                    fontWeight =
                                        FontWeight.Bold,

                                    color =
                                        MaterialTheme.colorScheme.onBackground
                                )

                                Text(

                                    text =
                                        if (searchText.isBlank())
                                            "Registered pets"
                                        else
                                            "Matching your search",

                                    fontSize = 11.sp,

                                    color = PawMuted
                                )
                            }

                            Box(

                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(14.dp)
                                    )
                                    .background(
                                        PawLightGreen
                                    )
                                    .padding(
                                        horizontal = 12.dp,
                                        vertical = 7.dp
                                    )

                            ) {

                                Text(

                                    text = "Paw Health",

                                    fontSize = 10.sp,

                                    fontWeight =
                                        FontWeight.Bold,

                                    color = PawGreen
                                )
                            }
                        }
                    }

                    /*
                     * EMPTY STATE
                     */

                    if (filteredPets.isEmpty()) {

                        item {

                            EmptyStatePets(
                                searching =
                                    searchText.isNotBlank()
                            )
                        }

                    } else {

                        /*
                         * PET CARDS
                         */

                        items(

                            items = filteredPets,

                            key = {
                                it.id
                            }

                        ) { pet ->

                            PremiumPetCard(

                                pet = pet,

                                onClick = {
                                    onPetClick(pet.id)
                                }
                            )
                        }
                    }

                    /*
                     * BOTTOM SPACE FOR FAB
                     */

                    item {

                        Spacer(
                            modifier = Modifier.height(70.dp)
                        )
                    }
                }
            }
        }
    }
}


/* =========================================================
   EMPTY STATE
   ========================================================= */

@Composable
fun EmptyStatePets(
    searching: Boolean = false
) {

    Column(

        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 60.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally

    ) {

        Box(

            modifier = Modifier
                .size(82.dp)
                .clip(CircleShape)
                .background(PawLightGreen),

            contentAlignment =
                Alignment.Center

        ) {

            Icon(

                imageVector = Icons.Default.Pets,

                contentDescription = null,

                tint = PawGreen,

                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(

            text =
                if (searching)
                    "No pets found"
                else
                    "No pets registered",

            fontWeight =
                FontWeight.Bold,

            fontSize = 17.sp,

            color =
                MaterialTheme.colorScheme.onBackground
        )

        Spacer(
            modifier = Modifier.height(5.dp)
        )

        Text(

            text =
                if (searching)
                    "Try searching with another name, breed or species."
                else
                    "Tap + to register a new pet.",

            fontSize = 13.sp,

            color = PawMuted
        )
    }
}


/* =========================================================
   PREMIUM PET CARD
   ========================================================= */

@Composable
fun PremiumPetCard(
    pet: Pet,
    onClick: () -> Unit
) {

    /*
     * This determines the colour and coded icon
     * according to the species.
     */
    val speciesStyle =
        petSpeciesStyle(
            pet.species
        )

    /*
     * Health is no longer simply:
     *
     * Healthy = green
     * Everything else = red
     *
     * We now have several possible states.
     */
    val healthStyle =
        petHealthStyle(
            pet.healthStatus
        )

    Card(

        onClick = onClick,

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(26.dp),

        colors = CardDefaults.cardColors(

            containerColor =
                speciesStyle.background.copy(
                    alpha = 0.94f
                )
        ),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )

    ) {

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            verticalAlignment =
                Alignment.CenterVertically

        ) {

            /*
             * SPECIES ACCENT BAR
             */

            Box(

                modifier = Modifier
                    .width(5.dp)
                    .height(78.dp)
                    .clip(
                        RoundedCornerShape(8.dp)
                    )
                    .background(
                        speciesStyle.accent
                    )
            )

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            /*
             * SPECIES ICON
             *
             * This uses PetAnimation.
             * No emojis are used.
             */

            Box(

                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(
                        Color.White.copy(
                            alpha = 0.90f
                        )
                    ),

                contentAlignment =
                    Alignment.Center

            ) {

                com.zerlina.pawhealth.ui.components.PetAnimation(

                    species = pet.species,

                    breed = pet.breed,

                    tint =
                        speciesStyle.accent,

                    size = 36.dp
                )
            }

            Spacer(
                modifier = Modifier.width(14.dp)
            )

            /*
             * PET INFORMATION
             */

            Column(
                modifier = Modifier.weight(1f)
            ) {

                /*
                 * NAME + SPECIES
                 */

                Row(

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    Text(

                        text = pet.name,

                        fontWeight =
                            FontWeight.ExtraBold,

                        fontSize = 18.sp,

                        color =
                            MaterialTheme.colorScheme.onSurface,

                        maxLines = 1,

                        modifier =
                            Modifier.weight(1f)
                    )

                    Spacer(
                        modifier = Modifier.width(6.dp)
                    )

                    Box(

                        modifier = Modifier
                            .clip(
                                RoundedCornerShape(8.dp)
                            )
                            .background(
                                speciesStyle.accent.copy(
                                    alpha = 0.14f
                                )
                            )
                            .padding(
                                horizontal = 7.dp,
                                vertical = 3.dp
                            )

                    ) {

                        Text(

                            text =
                                speciesStyle.label,

                            fontSize = 8.sp,

                            fontWeight =
                                FontWeight.ExtraBold,

                            letterSpacing =
                                0.7.sp,

                            color =
                                speciesStyle.accent
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(3.dp)
                )

                /*
                 * BREED
                 */

                Text(

                    text =
                        pet.breed.ifBlank {
                            "Breed not specified"
                        },

                    fontSize = 12.sp,

                    color = PawMuted,

                    maxLines = 1
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                /*
                 * HEALTH STATUS
                 */

                Row(

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    Box(

                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                healthStyle.color
                            )
                    )

                    Spacer(
                        modifier = Modifier.width(6.dp)
                    )

                    Text(

                        text =
                            healthStyle.label,

                        fontSize = 11.sp,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            healthStyle.color,

                        maxLines = 1
                    )
                }
            }

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            /*
             * OPEN PROFILE
             */

            Icon(

                imageVector =
                    Icons.Default.ChevronRight,

                contentDescription =
                    "Open ${pet.name}",

                tint =
                    speciesStyle.accent.copy(
                        alpha = 0.70f
                    )
            )
        }
    }
}


/* =========================================================
   HEALTH STYLE
   ========================================================= */

private data class PetHealthStyle(
    val label: String,
    val color: Color
)


private fun petHealthStyle(
    status: String
): PetHealthStyle {

    return when {

        status.equals(
            "Healthy",
            ignoreCase = true
        ) -> {

            PetHealthStyle(
                label = "Healthy",
                color = PawGreen
            )
        }

        status.equals(
            "Recovering",
            ignoreCase = true
        ) -> {

            PetHealthStyle(
                label = "Recovering",
                color = Color(0xFFFF9800)
            )
        }

        status.equals(
            "Needs attention",
            ignoreCase = true
        ) -> {

            PetHealthStyle(
                label = "Needs attention",
                color = PawRed
            )
        }

        status.equals(
            "Critical",
            ignoreCase = true
        ) -> {

            PetHealthStyle(
                label = "Critical",
                color = PawRed
            )
        }

        status.isBlank() -> {

            PetHealthStyle(
                label = "Status pending",
                color = PawMuted
            )
        }

        else -> {

            PetHealthStyle(
                label = status,
                color = PawMuted
            )
        }
    }
}