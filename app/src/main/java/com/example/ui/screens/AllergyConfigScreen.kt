package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AllergenCategory
import com.example.data.IndianFoodCatalog
import com.example.data.SavedRecipe
import com.example.data.UserProfile
import com.example.ui.components.NutriCard
import com.example.ui.components.SectionHeader
import com.example.ui.localization.LocalNutriStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AllergyConfigScreen(
    profile: UserProfile,
    savedAiRecipes: List<SavedRecipe>,
    onSaveAllergies: (List<String>) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val strings = LocalNutriStrings.current
    val isHindi = strings.languageCode == "hi"

    var selectedAllergies by remember(profile.foodAllergies) {
        mutableStateOf(profile.foodAllergies)
    }
    var customInput by remember { mutableStateOf("") }
    var showSavedConfirmation by remember { mutableStateOf(false) }

    // Live impact calculation for immediate user feedback
    val excludedCuratedRecipes = remember(selectedAllergies) {
        IndianFoodCatalog.curatedRecipes.filter {
            IndianFoodCatalog.recipeAllergenMatches(it, selectedAllergies).isNotEmpty()
        }
    }
    val excludedSavedRecipes = remember(selectedAllergies, savedAiRecipes) {
        savedAiRecipes.filter {
            IndianFoodCatalog.savedRecipeAllergenMatches(it, selectedAllergies).isNotEmpty()
        }
    }
    val excludedFoodsCount = remember(selectedAllergies) {
        IndianFoodCatalog.foods.count {
            IndianFoodCatalog.foodAllergenMatches(it, selectedAllergies).isNotEmpty()
        }
    }
    val totalFilteredRecipes = excludedCuratedRecipes.size + excludedSavedRecipes.size

    val customOnlyAllergies = remember(selectedAllergies) {
        selectedAllergies.filter { a ->
            IndianFoodCatalog.commonAllergens.none { it.equals(a, ignoreCase = true) }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 700.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("allergy_config_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backToWelcome
                        )
                    }
                    Column {
                        Text(
                            text = strings.allergenConfigTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = strings.allergenConfigSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (selectedAllergies.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            selectedAllergies = emptyList()
                            showSavedConfirmation = false
                        },
                        modifier = Modifier.testTag("clear_all_allergens_button")
                    ) {
                        Text(strings.clearAllAllergens)
                    }
                }
            }

            // Live Filter Impact Summary Card
            Surface(
                shape = MaterialTheme.shapes.large,
                color = if (selectedAllergies.isNotEmpty()) {
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                },
                border = BorderStroke(
                    1.dp,
                    if (selectedAllergies.isNotEmpty()) {
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (selectedAllergies.isNotEmpty()) {
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                                } else {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = if (selectedAllergies.isNotEmpty()) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedAllergies.isEmpty()) {
                                strings.noAllergiesSet
                            } else if (isHindi) {
                                "${selectedAllergies.size} एलर्जी सक्रिय • ऑटो-फ़िल्टर चालू"
                            } else {
                                "${selectedAllergies.size} allergen(s) excluded • Auto-filter active"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (selectedAllergies.isEmpty()) {
                                if (isHindi) {
                                    "नीचे कोई भी एलर्जी चुनें और मील प्लानर अपने आप उन सामग्रियों को हटा देगा।"
                                } else {
                                    "Select any allergen below and the meal planner will automatically filter out matching recipes."
                                }
                            } else if (isHindi) {
                                "$totalFilteredRecipes रेसिपी और $excludedFoodsCount भारतीय भोजन स्वचालित रूप से फ़िल्टर होंगे।"
                            } else {
                                "$totalFilteredRecipes recipe(s) & $excludedFoodsCount Indian food(s) automatically filtered out."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Common Allergens Checklist Cards
            SectionHeader(title = strings.commonAllergensHeader, icon = Icons.Filled.FilterAlt)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                IndianFoodCatalog.allergenCategories.forEach { category ->
                    val isSelected = selectedAllergies.any { it.equals(category.id, ignoreCase = true) }
                    AllergenOptionCard(
                        category = category,
                        isHindi = isHindi,
                        selected = isSelected,
                        onToggle = {
                            showSavedConfirmation = false
                            selectedAllergies = if (isSelected) {
                                selectedAllergies.filterNot { it.equals(category.id, ignoreCase = true) }
                            } else {
                                (selectedAllergies + category.id).take(25)
                            }
                        }
                    )
                }
            }

            // Custom Excluded Ingredients Card
            NutriCard {
                Text(
                    text = strings.customAllergensHeader,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customInput,
                        onValueChange = { if (it.length <= 40) customInput = it },
                        placeholder = { Text(strings.addCustomAllergy) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("allergy_config_custom_input")
                    )
                    Button(
                        onClick = {
                            val trimmed = customInput.trim()
                            if (trimmed.isNotEmpty() && selectedAllergies.none { it.equals(trimmed, ignoreCase = true) }) {
                                selectedAllergies = (selectedAllergies + trimmed).take(25)
                                customInput = ""
                                showSavedConfirmation = false
                            }
                        },
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("allergy_config_add_custom_button"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = strings.add)
                    }
                }

                if (customOnlyAllergies.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        customOnlyAllergies.forEach { custom ->
                            InputChip(
                                selected = true,
                                onClick = {
                                    selectedAllergies = selectedAllergies - custom
                                    showSavedConfirmation = false
                                },
                                label = { Text(custom) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = strings.delete,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = InputChipDefaults.inputChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer
                                )
                            )
                        }
                    }
                }
            }

            // Real-Time Preview of Filtered-Out Recipes
            if (totalFilteredRecipes > 0) {
                NutriCard(
                    borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.3f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Block,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.autoFilteredRecipesHeader,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    excludedCuratedRecipes.forEach { recipe ->
                        val hits = IndianFoodCatalog.recipeAllergenMatches(recipe, selectedAllergies)
                        Text(
                            text = "• ${recipe.title(isHindi)} (${hits.joinToString(", ")})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                    excludedSavedRecipes.forEach { recipe ->
                        val hits = IndianFoodCatalog.savedRecipeAllergenMatches(recipe, selectedAllergies)
                        Text(
                            text = "• ${recipe.title} (${hits.joinToString(", ")})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }

            if (showSavedConfirmation) {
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
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.allergenFilterSaved,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Save & Apply CTA
            Button(
                onClick = {
                    onSaveAllergies(selectedAllergies)
                    showSavedConfirmation = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("save_allergen_filter_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.saveAllergenFilter,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun AllergenOptionCard(
    category: AllergenCategory,
    isHindi: Boolean,
    selected: Boolean,
    onToggle: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "allergenCardBg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.tertiary
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        label = "allergenCardBorder"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("allergen_config_option_${category.id.lowercase().replace(" ", "_")}")
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onToggle),
        shape = MaterialTheme.shapes.medium,
        color = bg,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = selected,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.tertiary,
                    checkmarkColor = MaterialTheme.colorScheme.onTertiary
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.label(isHindi),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = category.examples(isHindi),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
