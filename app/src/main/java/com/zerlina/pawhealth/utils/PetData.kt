package com.zerlina.pawhealth.utils

/**
 * Paw Health's species and breed catalogue.
 * These are UI/record templates; vaccination schedules should always be confirmed by a veterinarian.
 */
object PetData {
    val speciesList = listOf(
        "Dog", "Cat", "Rabbit", "Bird", "Fish", "Reptile",
        "Horse", "Guinea Pig", "Hamster", "Ferret", "Turtle",
        "Tortoise", "Chinchilla", "Exotic Pet", "Other"
    )

    val breedsMap = mapOf(
        "Dog" to listOf("Golden Retriever", "Labrador Retriever", "German Shepherd", "Beagle", "Bulldog", "Poodle", "Rottweiler", "Dachshund", "Other"),
        "Cat" to listOf("Persian", "Siamese", "Maine Coon", "Bengal", "Ragdoll", "British Shorthair", "Sphynx", "Other"),
        "Rabbit" to listOf("Holland Lop", "Netherland Dwarf", "Lionhead", "Rex", "Flemish Giant", "Mini Rex", "Other"),
        "Bird" to listOf("Parrot", "African Grey", "Cockatiel", "Lovebird", "Budgie", "Canary", "Finch", "Other"),
        "Fish" to listOf("Goldfish", "Betta", "Guppy", "Molly", "Neon Tetra", "Koi", "Angelfish", "Other"),
        "Reptile" to listOf("Bearded Dragon", "Leopard Gecko", "Ball Python", "Corn Snake", "Chameleon", "Iguana", "Other"),
        "Horse" to listOf("Arabian", "Thoroughbred", "Quarter Horse", "Friesian", "Appaloosa", "Other"),
        "Guinea Pig" to listOf("American", "Abyssinian", "Peruvian", "Teddy", "Silkie", "Other"),
        "Hamster" to listOf("Syrian", "Dwarf Campbell", "Winter White", "Roborovski", "Chinese", "Other"),
        "Ferret" to listOf("Standard", "Angora", "Black-footed", "Other"),
        "Turtle" to listOf("Red-Eared Slider", "Box Turtle", "Painted Turtle", "Map Turtle", "Other"),
        "Tortoise" to listOf("Sulcata", "Leopard Tortoise", "Greek Tortoise", "Russian Tortoise", "Other"),
        "Chinchilla" to listOf("Standard Grey", "Beige", "Black Velvet", "White Mosaic", "Other"),
        "Exotic Pet" to listOf("Hedgehog", "Sugar Glider", "Fennec Fox", "Capybara", "Other"),
        "Other" to listOf("Other")
    )

    val genders = listOf("Male", "Female")

    /**
     * Age-aware vaccination templates. Age is represented in years.
     * These are planning templates only and should be confirmed by a vet.
     */
    fun recommendedVaccines(species: String, ageYears: Double): List<String> {
        return when (species.trim().lowercase()) {
            "dog" -> if (ageYears < 1.0) {
                listOf("DHPP / Distemper", "Parvovirus", "Adenovirus", "Rabies", "Leptospirosis", "Bordetella")
            } else {
                listOf("Rabies", "DHPP / Distemper", "Parvovirus", "Leptospirosis", "Bordetella")
            }
            "cat" -> if (ageYears < 1.0) {
                listOf("FVRCP", "Panleukopenia", "Calicivirus", "Herpesvirus", "Rabies", "Feline Leukemia (FeLV)")
            } else {
                listOf("Rabies", "FVRCP", "Feline Leukemia (FeLV)")
            }
            "rabbit" -> listOf("RHDV1", "RHDV2", "Myxomatosis")
            "bird" -> listOf("Polyomavirus", "Pacheco's Disease")
            "horse" -> listOf("Tetanus", "Equine Influenza", "West Nile Virus", "Rabies", "Equine Herpesvirus")
            "reptile", "turtle", "tortoise" -> listOf("Parasite Screening", "Routine Health Screening")
            "fish" -> listOf("Routine Health Screening", "Parasite Screening")
            "guinea pig", "hamster", "ferret", "chinchilla" -> listOf("Routine Health Screening", "Parasite Screening")
            "exotic pet" -> listOf("Species-specific Health Screening", "Parasite Screening")
            else -> listOf("Routine Health Screening")
        }
    }
}
