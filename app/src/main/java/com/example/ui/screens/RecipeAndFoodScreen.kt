package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AsyncUiState
import com.example.data.CuratedRecipe
import com.example.data.DataStreamState
import com.example.data.IndianFoodCatalog
import com.example.data.IndianFoodItem
import com.example.data.SavedRecipe
import com.example.data.UserProfile
import com.example.ui.components.AllergyGuardBanner
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.NutriCard
import com.example.ui.components.NutritionSafetyBanner
import com.example.ui.components.SectionHeader
import com.example.ui.localization.LocalNutriStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipeAndFoodScreen(
    profile: UserProfile,
    savedRecipesState: DataStreamState<List<SavedRecipe>>,
    recipeGenState: AsyncUiState<SavedRecipe>,
    onGenerateRecipe: (prompt: String, mealType: String) -> Unit,
    onDeleteRecipe: (String) -> Unit,
    onOpenAllergyManager: () -> Unit
) {
    val strings = LocalNutriStrings.current
    val isHindi = strings.languageCode == "hi"
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(strings.tabIndianFoods, strings.tabRecipes, strings.tabAiChef)

    // Indian Food DB & Recipe auto-filter state (enabled by default so selected allergens are excluded automatically)
    var searchQuery by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf("All") }
    var autoFilterAllergens by remember { mutableStateOf(true) }

    // AI Recipe Studio state
    var recipePrompt by remember { mutableStateOf("") }
    val mealTypes = listOf("Breakfast", "Lunch", "Snack", "Dinner")
    var selectedMealType by remember { mutableStateOf("Breakfast") }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (isHindi) "भारतीय भोजन और रेसिपी लाइब्रेरी" else "Indian Food & Recipe Library",
                style = MaterialTheme.typography.headlineMedium
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                        modifier = Modifier.testTag("recipes_tab_$index")
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }

            AllergyGuardBanner(
                allergies = profile.foodAllergies,
                onManageClick = onOpenAllergyManager
            )

            when (selectedTab) {
                0 -> {
                    // --- TAB 0: INDIAN FOOD DATABASE ---
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.searchFoodsHint) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("indian_food_search_input")
                    )

                    val tags = listOf("All", "High Protein", "Gluten-Free", "North Indian", "South Indian", "Vegetables", "Staple")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(tags) { tag ->
                            FilterChip(
                                selected = selectedTag == tag,
                                onClick = { selectedTag = tag },
                                label = { Text(tag) }
                            )
                        }
                    }

                    if (profile.foodAllergies.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isHindi) "एलर्जी वाले भोजन स्वचालित रूप से छुपाएं" else "Auto-filter foods matching my allergens",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Switch(
                                checked = autoFilterAllergens,
                                onCheckedChange = { autoFilterAllergens = it },
                                modifier = Modifier.testTag("hide_allergen_foods_switch")
                            )
                        }
                    }

                    val filteredFoods = remember(searchQuery, selectedTag, autoFilterAllergens, profile.foodAllergies) {
                        IndianFoodCatalog.foods.filter { item ->
                            val matchesQuery = searchQuery.isBlank() ||
                                item.nameEn.contains(searchQuery, ignoreCase = true) ||
                                item.nameHi.contains(searchQuery, ignoreCase = true) ||
                                item.categoryEn.contains(searchQuery, ignoreCase = true)
                            val matchesTag = selectedTag == "All" || item.tags.any { it.equals(selectedTag, ignoreCase = true) }
                            val allergenHits = IndianFoodCatalog.foodAllergenMatches(item, profile.foodAllergies)
                            val safePass = !autoFilterAllergens || allergenHits.isEmpty()
                            matchesQuery && matchesTag && safePass
                        }
                    }

                    filteredFoods.forEach { food ->
                        IndianFoodCard(
                            food = food,
                            isHindi = isHindi,
                            userAllergies = profile.foodAllergies
                        )
                    }
                }

                1 -> {
                    // --- TAB 1: CURATED NUTRITIOUS INDIAN RECIPES (AUTO-FILTERED BY ALLERGENS) ---
                    val (excludedRecipes, safeRecipes) = remember(profile.foodAllergies) {
                        IndianFoodCatalog.curatedRecipes.partition {
                            IndianFoodCatalog.recipeAllergenMatches(it, profile.foodAllergies).isNotEmpty()
                        }
                    }
                    if (profile.foodAllergies.isNotEmpty() && excludedRecipes.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isHindi) {
                                    "${excludedRecipes.size} रेसिपी एलर्जी के कारण फ़िल्टर की गईं"
                                } else {
                                    "${excludedRecipes.size} recipe(s) auto-filtered by allergen settings"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = autoFilterAllergens,
                                onCheckedChange = { autoFilterAllergens = it },
                                modifier = Modifier.testTag("hide_allergen_recipes_switch")
                            )
                        }
                    }
                    val visibleRecipes = if (autoFilterAllergens) safeRecipes else IndianFoodCatalog.curatedRecipes
                    visibleRecipes.forEach { recipe ->
                        CuratedRecipeCard(
                            recipe = recipe,
                            isHindi = isHindi,
                            userAllergies = profile.foodAllergies
                        )
                    }
                }

                2 -> {
                    // --- TAB 2: AI RECIPE GENERATOR ---
                    NutriCard {
                        Text(
                            text = if (isHindi) "AI से पौष्टिक रेसिपी बनाएं" else "Create a Custom Nutritious Recipe",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            mealTypes.forEach { type ->
                                FilterChip(
                                    selected = selectedMealType == type,
                                    onClick = { selectedMealType = type },
                                    label = { Text(type) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = recipePrompt,
                            onValueChange = { if (it.length <= 200) recipePrompt = it },
                            placeholder = { Text(strings.aiRecipePromptHint) },
                            minLines = 2,
                            maxLines = 3,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_recipe_prompt_input")
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (recipePrompt.isNotBlank()) {
                                    onGenerateRecipe(recipePrompt, selectedMealType)
                                }
                            },
                            enabled = recipePrompt.isNotBlank() && recipeGenState !is AsyncUiState.Loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("generate_recipe_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            if (recipeGenState is AsyncUiState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(strings.generatingRecipe)
                            } else {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.generateRecipe)
                            }
                        }
                    }

                    if (recipeGenState is AsyncUiState.Error) {
                        ErrorRetryCard(
                            message = recipeGenState.message,
                            onRetry = { onGenerateRecipe(recipePrompt, selectedMealType) }
                        )
                    }

                    SectionHeader(title = strings.savedAiRecipes)
                    when (savedRecipesState) {
                        is DataStreamState.Loading -> {
                            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        is DataStreamState.Error -> {
                            ErrorRetryCard(message = savedRecipesState.message)
                        }
                        is DataStreamState.Success -> {
                            val visibleSaved = if (autoFilterAllergens) {
                                savedRecipesState.data.filter {
                                    IndianFoodCatalog.savedRecipeAllergenMatches(it, profile.foodAllergies).isEmpty()
                                }
                            } else {
                                savedRecipesState.data
                            }
                            if (visibleSaved.isEmpty()) {
                                NutriCard {
                                    Text(
                                        text = strings.aiRecipePromptHint,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                visibleSaved.forEach { saved ->
                                    SavedAiRecipeCard(
                                        recipe = saved,
                                        onDelete = { if (saved.id.isNotBlank()) onDeleteRecipe(saved.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            NutritionSafetyBanner()
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun IndianFoodCard(
    food: IndianFoodItem,
    isHindi: Boolean,
    userAllergies: List<String>
) {
    val strings = LocalNutriStrings.current
    val hits = remember(food.id, userAllergies) {
        IndianFoodCatalog.matchingAllergens(food.allergens, userAllergies)
    }
    val hasAlert = hits.isNotEmpty()

    NutriCard(
        borderColor = if (hasAlert) MaterialTheme.colorScheme.error.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = food.name(isHindi),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = food.foodGroup(isHindi),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (hasAlert) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (hasAlert) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = if (hasAlert) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (hasAlert) "${strings.containsAllergen}: ${hits.joinToString()}" else strings.safeForYou,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (hasAlert) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = food.highlight(isHindi),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = food.servingTip(isHindi),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun CuratedRecipeCard(
    recipe: CuratedRecipe,
    isHindi: Boolean,
    userAllergies: List<String>
) {
    val strings = LocalNutriStrings.current
    var expanded by remember { mutableStateOf(false) }
    val hits = IndianFoodCatalog.recipeAllergenMatches(recipe, userAllergies)
    val hasAlert = hits.isNotEmpty()

    NutriCard(
        modifier = Modifier.clickable { expanded = !expanded },
        borderColor = if (hasAlert) MaterialTheme.colorScheme.error.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = recipe.title(isHindi),
                    style = MaterialTheme.typography.titleLarge
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${recipe.cuisine(isHindi)} • ${recipe.mealType(isHindi)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "${recipe.prepMinutes} ${strings.prepTimeSuffix}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null
            )
        }

        if (hasAlert) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${strings.containsAllergen}: ${hits.joinToString(", ")}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = recipe.highlight(isHindi),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Text(strings.ingredientsLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                recipe.ingredients(isHindi).forEach { ing ->
                    Text("• $ing", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(strings.stepsLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                recipe.steps(isHindi).forEachIndexed { idx, step ->
                    Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun SavedAiRecipeCard(
    recipe: SavedRecipe,
    onDelete: () -> Unit
) {
    val strings = LocalNutriStrings.current
    var expanded by remember { mutableStateOf(true) }

    NutriCard(
        modifier = Modifier.clickable { expanded = !expanded },
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = recipe.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text(
                    text = "${recipe.cuisine} • ${recipe.mealType} • ${recipe.prepMinutes} ${strings.prepTimeSuffix}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = strings.delete)
            }
        }
        if (recipe.nutritionHighlight.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = recipe.nutritionHighlight, style = MaterialTheme.typography.bodySmall)
        }
        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                Text(strings.ingredientsLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                recipe.ingredients.forEach { ing ->
                    Text("• $ing", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(strings.stepsLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                recipe.steps.forEachIndexed { idx, step ->
                    Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 4.dp))
                }
            }
        }
    }
}
