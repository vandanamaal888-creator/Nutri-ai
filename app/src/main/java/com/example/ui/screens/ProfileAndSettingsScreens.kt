package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.CuisinePreference
import com.example.data.FoodPreference
import com.example.data.IndianFoodCatalog
import com.example.data.UserProfile
import com.example.data.signOutUser
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.NutriCard
import com.example.ui.components.SectionHeader
import com.example.ui.localization.LocalNutriStrings
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    initialProfile: UserProfile,
    isOnboarding: Boolean,
    onBack: (() -> Unit)?,
    onSaveProfile: (UserProfile) -> Unit,
    onLanguageQuickSwitch: (String) -> Unit
) {
    if (onBack != null && !isOnboarding) {
        BackHandler(onBack = onBack)
    }

    val strings = LocalNutriStrings.current
    val isHindi = strings.languageCode == "hi"

    var name by remember(initialProfile.userId) { mutableStateOf(initialProfile.name) }
    var language by remember(initialProfile.language) { mutableStateOf(initialProfile.language) }
    var foodPref by remember(initialProfile.foodPreference) {
        mutableStateOf(FoodPreference.fromRaw(initialProfile.foodPreference))
    }
    var cuisinePref by remember(initialProfile.cuisinePreference) {
        mutableStateOf(CuisinePreference.fromRaw(initialProfile.cuisinePreference))
    }
    var selectedAllergies by remember(initialProfile.foodAllergies) {
        mutableStateOf(initialProfile.foodAllergies)
    }
    var customAllergy by remember { mutableStateOf("") }
    var selectedRestrictions by remember(initialProfile.dietaryRestrictions) {
        mutableStateOf(initialProfile.dietaryRestrictions)
    }
    var waterGoalMl by remember(initialProfile.dailyWaterGoalMl) {
        mutableFloatStateOf(initialProfile.dailyWaterGoalMl.toFloat().coerceIn(1000f, 4500f))
    }
    var savedBannerVisible by remember { mutableStateOf(false) }

    LaunchedEffect(initialProfile.name) {
        if (name.isBlank() && initialProfile.name.isNotBlank()) {
            name = initialProfile.name
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onBack != null && !isOnboarding) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("profile_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.backToWelcome
                            )
                        }
                    }
                    Column {
                        Text(
                            text = if (isOnboarding) strings.completeSetupTitle else strings.profileTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (isOnboarding) {
                            Text(
                                text = strings.completeSetupSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                LanguageTogglePill(
                    currentLanguage = language,
                    onSelectLanguage = { lang ->
                        language = lang
                        onLanguageQuickSwitch(lang)
                    }
                )
            }

            // Basic Info Card
            NutriCard {
                SectionHeader(title = strings.accountSection, icon = Icons.Filled.Person)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 80) name = it },
                    label = { Text(strings.yourName) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input")
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.foodPreference,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FoodPreference.entries.forEach { pref ->
                        val isSelected = foodPref == pref
                        FilterChip(
                            selected = isSelected,
                            onClick = { foodPref = pref },
                            label = { Text(pref.label(isHindi)) },
                            leadingIcon = if (isSelected) {
                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier.testTag("food_pref_${pref.name.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.cuisinePreference,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CuisinePreference.entries.forEach { cuisine ->
                        val isSelected = cuisinePref == cuisine
                        FilterChip(
                            selected = isSelected,
                            onClick = { cuisinePref = cuisine },
                            label = { Text(cuisine.label(isHindi)) },
                            leadingIcon = if (isSelected) {
                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                }
            }

            // Allergy Manager Card
            NutriCard(
                borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)
            ) {
                SectionHeader(title = strings.foodAllergiesLabel, icon = Icons.Filled.Shield)
                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IndianFoodCatalog.commonAllergens.forEach { allergen ->
                        val active = selectedAllergies.any { it.equals(allergen, ignoreCase = true) }
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedAllergies = if (active) {
                                    selectedAllergies.filterNot { it.equals(allergen, ignoreCase = true) }
                                } else {
                                    (selectedAllergies + allergen).take(25)
                                }
                            },
                            label = { Text(allergen) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                            ),
                            modifier = Modifier.testTag("allergy_chip_${allergen.lowercase().replace(" ", "_")}")
                        )
                    }
                }

                // Custom added allergies not in standard list
                val customOnly = selectedAllergies.filter { a ->
                    IndianFoodCatalog.commonAllergens.none { it.equals(a, ignoreCase = true) }
                }
                if (customOnly.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        customOnly.forEach { custom ->
                            InputChip(
                                selected = true,
                                onClick = { selectedAllergies = selectedAllergies - custom },
                                label = { Text(custom) },
                                trailingIcon = {
                                    Icon(Icons.Filled.Close, contentDescription = strings.delete, modifier = Modifier.size(16.dp))
                                },
                                colors = InputChipDefaults.inputChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customAllergy,
                        onValueChange = { if (it.length <= 40) customAllergy = it },
                        placeholder = { Text(strings.addCustomAllergy) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_allergy_input")
                    )
                    Button(
                        onClick = {
                            val trimmed = customAllergy.trim()
                            if (trimmed.isNotEmpty() && selectedAllergies.none { it.equals(trimmed, ignoreCase = true) }) {
                                selectedAllergies = (selectedAllergies + trimmed).take(25)
                                customAllergy = ""
                            }
                        },
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("add_custom_allergy_button"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = strings.add)
                    }
                }
            }

            // Dietary Preferences & Hydration Goal
            NutriCard {
                SectionHeader(title = strings.dietaryRestrictionsLabel, icon = Icons.Filled.Restaurant)
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IndianFoodCatalog.commonDietaryRestrictions.forEach { item ->
                        val active = selectedRestrictions.any { it.equals(item, ignoreCase = true) }
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedRestrictions = if (active) {
                                    selectedRestrictions.filterNot { it.equals(item, ignoreCase = true) }
                                } else {
                                    (selectedRestrictions + item).take(20)
                                }
                            },
                            label = { Text(item) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.WaterDrop,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.dailyWaterGoalLabel,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Text(
                        text = "${waterGoalMl.roundToLong()} ml",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = waterGoalMl,
                    onValueChange = { waterGoalMl = (it / 250f).roundToLong() * 250f },
                    valueRange = 1000f..4500f,
                    steps = 13
                )
            }

            if (savedBannerVisible) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.profileSaved,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val updated = initialProfile.copy(
                        name = name.trim().ifBlank { "NutriAI Member" },
                        language = language,
                        foodPreference = foodPref.name,
                        cuisinePreference = cuisinePref.name,
                        foodAllergies = selectedAllergies,
                        dietaryRestrictions = selectedRestrictions,
                        dailyWaterGoalMl = waterGoalMl.roundToLong().coerceIn(500L, 6000L),
                        onboardingCompleted = true
                    )
                    onSaveProfile(updated)
                    savedBannerVisible = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("save_profile_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = strings.saveProfile,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SettingsScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAllergyConfig: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onUpdateWaterGoal: (Long) -> Unit,
    onSignedOut: () -> Unit
) {
    BackHandler(onBack = onBack)

    val strings = LocalNutriStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val email = Firebase.auth.currentUser?.email.orEmpty()

    var waterGoalSlider by remember(profile.dailyWaterGoalMl) {
        mutableFloatStateOf(profile.dailyWaterGoalMl.toFloat().coerceIn(1000f, 4500f))
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.backToWelcome
                    )
                }
                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Account Summary
            NutriCard {
                SectionHeader(title = strings.accountSection, icon = Icons.Filled.Person)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = profile.name.ifBlank { "NutriAI Member" },
                    style = MaterialTheme.typography.titleLarge
                )
                if (email.isNotBlank()) {
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onOpenProfile,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_edit_profile_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(strings.profileTitle)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenAllergyConfig,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_allergen_config_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.allergenConfigTitle)
                }
            }

            // Language & Water Goal
            NutriCard {
                SectionHeader(title = strings.preferencesSection, icon = Icons.Filled.Translate)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.preferredLanguage,
                        style = MaterialTheme.typography.titleMedium
                    )
                    LanguageTogglePill(
                        currentLanguage = profile.language,
                        onSelectLanguage = onSelectLanguage
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.dailyWaterGoalLabel,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${waterGoalSlider.roundToLong()} ml",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = waterGoalSlider,
                    onValueChange = { waterGoalSlider = (it / 250f).roundToLong() * 250f },
                    onValueChangeFinished = {
                        onUpdateWaterGoal(waterGoalSlider.roundToLong())
                    },
                    valueRange = 1000f..4500f,
                    steps = 13
                )
            }

            // Safety Commitment
            NutriCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
            ) {
                SectionHeader(title = strings.safetySection, icon = Icons.Filled.HealthAndSafety)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.safetyDisclaimerFull,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Sign Out
            OutlinedButton(
                onClick = {
                    signOutUser(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = onSignedOut
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sign_out_button"),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.signOut,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
