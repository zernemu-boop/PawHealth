package com.zerlina.pawhealth.navigation

const val ROUT_SPLASH = "splash"
const val ROUT_REGISTER = "register"
const val ROUT_LOGIN = "login"
const val ROUT_ONBOARDING1 = "onboarding1"
const val ROUT_ONBOARDING2 = "onboarding2"

// Dashboards
const val ROUT_VET_DASHBOARD = "vet_dashboard"
const val ROUT_OWNER_DASHBOARD = "owner_dashboard"
// Backward compatibility for existing code that might use ROUT_DASHBOARD
const val ROUT_DASHBOARD = "vet_dashboard"

// Pets
const val ROUT_PETS = "pets"
const val ROUT_ADD_PET = "add_pet"
const val ROUT_ADD_PET_WITH_OWNER = "add_pet/{ownerId}"
const val ROUT_PET_PROFILE = "pet_profile/{petId}"
const val ROUT_EDIT_PET = "edit_pet/{petId}"

// Owners (Vet side)
const val ROUT_OWNERS = "owners"
const val ROUT_ADD_OWNER = "add_owner"
const val ROUT_OWNER_PROFILE = "owner_profile/{ownerId}"

// Health Records
const val ROUT_VACCINATIONS = "vaccinations/{petId}"
const val ROUT_MEDICAL_RECORDS = "medical_records/{petId}"

// Appointments
const val ROUT_APPOINTMENTS = "appointments"
const val ROUT_SCHEDULE_APPOINTMENT = "schedule_appointment"
const val ROUT_SETTINGS = "settings"
const val ROUT_ABOUT = "about"
const val ROUT_NOTIFICATIONS = "notifications"
