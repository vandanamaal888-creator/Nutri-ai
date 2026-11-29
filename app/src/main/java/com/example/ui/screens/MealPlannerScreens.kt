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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AsyncUiState
import com.example.data.DataStreamState
import com.example.data.IndianFoodCatalog
import com.example.data.SavedMealPlan
import com.example.data.SavedRecipe
import com.example.data.UserProfile
import com.example.data.WeeklyDayMeal
import com.example.data.WeeklyDietChart
import com.example.ui.components.AllergyGuardBanner
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.NutriCard
import com.example.ui.components.NutritionSafetyBanner
import com.example.ui.components.SectionHeader
import com.example.ui.localization.LocalNutriStrings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MealPlannerScreen(
    profile: UserProfile,
    savedPlansState: DataStreamState<List<SavedMealPlan>>,
    savedRecipesState: DataStreamState<List<SavedRecipe>>,
    generationState: AsyncUiState<SavedMealPlan>,
    onGeneratePlan: (focus: String, note: String) -> Unit,
    onDeletePlan: (String) -> Unit,
    onOpenWeeklyChart: () -> Unit,
    onOpenAllergyManager: () -> Unit
) {
    val strings = LocalNutriStrings.current
    val isHindi = strings.languageCode == "hi"
    val focusOptions = if (isHindi) {
        listOf("संतुलित ऊर्जा", "उच्च प्रोटीन शाकाहारी", "हल्का घर का भोजन", "पारंपरिक भारतीय थाली", "टिफ़िन अनुकूल")
    } else {
        listOf("Balanced Energy", "High-Protein Veg", "Light & Wholesome", "Traditional Thali", "Workday Tiffin")
    }
    var selectedFocus by remember(isHindi) { mutableStateOf(focusOptions.first()) }
    var customNote by remember { mutableStateOf("") }
    var showFilteredPlans by remember { mutableStateOf(false) }

    val savedAiRecipes = (savedRecipesState as? DataStreamState.Success)?.data.orEmpty()
    val safeCuratedRecipes = remember(profile.foodAllergies) {
        IndianFoodCatalog.curatedRecipes.filter {
            IndianFoodCatalog.recipeAllergenMatches(it, profile.foodAllergies).isEmpty()
        }
    }
    val safeSavedRecipes = remember(savedAiRecipes, profile.foodAllergies) {
        savedAiRecipes.filter {
            IndianFoodCatalog.savedRecipeAllergenMatches(it, profile.foodAllergies).isEmpty()
        }
    }
    val filteredOutRecipeCount = (IndianFoodCatalog.curatedRecipes.size - safeCuratedRecipes.size) +
        (savedAiRecipes.size - safeSavedRecipes.size)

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) "AI मील प्लानर" else "AI Meal Planner",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = strings.mealPlannerSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onOpenWeeklyChart,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("open_weekly_chart_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isHindi) "7-दिन" else "7-Day")
                }
            }

            AllergyGuardBanner(
                allergies = profile.foodAllergies,
                onManageClick = onOpenAllergyManager
            )

            // Generator Card
            NutriCard {
                Text(
                    text = strings.mealFocusLabel,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    focusOptions.forEach { option ->
                        FilterChip(
                            selected = selectedFocus == option,
                            onClick = { selectedFocus = option },
                            label = { Text(option) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = customNote,
                    onValueChange = { if (it.length <= 200) customNote = it },
                    placeholder = { Text(strings.optionalNotePlaceholder) },
                    minLines = 2,
                    maxLines = 3,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("meal_planner_note_input")
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { onGeneratePlan(selectedFocus, customNote) },
                    enabled = generationState !is AsyncUiState.Loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("generate_meal_plan_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (generationState is AsyncUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(strings.generatingPlan)
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.generateMealPlan)
                    }
                }
            }

            if (generationState is AsyncUiState.Error) {
                ErrorRetryCard(
                    message = generationState.message,
                    onRetry = { onGeneratePlan(selectedFocus, customNote) }
                )
            }

            // Auto-Filtered Safe Meal Recipes Section
            SectionHeader(
                title = strings.safeMealRecipesTitle,
                actionLabel = strings.configureAllergensButton,
                onActionClick = onOpenAllergyManager
            )
            if (filteredOutRecipeCount > 0) {
                Text(
                    text = if (isHindi) {
                        "आपकी एलर्जी सेटिंग्स के अनुसार $filteredOutRecipeCount रेसिपी स्वचालित रूप से फ़िल्टर की गईं।"
                    } else {
                        "Automatically filtered out $filteredOutRecipeCount recipe(s) matching your selected allergens."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            if (safeCuratedRecipes.isEmpty() && safeSavedRecipes.isEmpty()) {
                NutriCard {
                    Text(
                        text = if (isHindi) {
                            "सभी मौजूदा रेसिपी आपकी एलर्जी सूची में हैं। ऊपर 'संतुलित मील प्लान बनाएं' दबाकर सुरक्षित AI सुझाव प्राप्त करें।"
                        } else {
                            "All built-in recipes match your excluded allergens. Tap Generate above for an AI meal plan tailored without them."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    itemsIndexed(safeCuratedRecipes) { _, recipe ->
                        Surface(
                            modifier = Modifier
                                .width(235.dp)
                                .testTag("planner_safe_recipe_${recipe.id}"),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = recipe.mealType(isHindi),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = recipe.title(isHindi),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = recipe.highlight(isHindi),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                    itemsIndexed(safeSavedRecipes) { _, recipe ->
                        Surface(
                            modifier = Modifier.width(235.dp),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = recipe.mealType,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = recipe.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = recipe.nutritionHighlight,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }

            // Saved Plans Stream (Automatically Filtering Out Plans Containing Selected Allergens)
            when (savedPlansState) {
                is DataStreamState.Loading -> {
                    SectionHeader(title = strings.savedPlansTitle)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is DataStreamState.Error -> {
                    SectionHeader(title = strings.savedPlansTitle)
                    ErrorRetryCard(message = savedPlansState.message)
                }
                is DataStreamState.Success -> {
                    val allPlans = savedPlansState.data
                    val (unsafePlans, safePlans) = remember(allPlans, profile.foodAllergies) {
                        allPlans.partition {
                            IndianFoodCatalog.mealPlanAllergenMatches(it, profile.foodAllergies).isNotEmpty()
                        }
                    }
                    SectionHeader(
                        title = strings.savedPlansTitle,
                        actionLabel = if (unsafePlans.isNotEmpty()) {
                            if (showFilteredPlans) strings.hideFilteredPlans else "${strings.showFilteredPlans} (${unsafePlans.size})"
                        } else null,
                        onActionClick = if (unsafePlans.isNotEmpty()) {
                            { showFilteredPlans = !showFilteredPlans }
                        } else null
                    )
                    val visiblePlans = if (showFilteredPlans) allPlans else safePlans
                    if (visiblePlans.isEmpty()) {
                        NutriCard {
                            Text(
                                text = if (unsafePlans.isNotEmpty()) {
                                    if (isHindi) {
                                        "${unsafePlans.size} सहेजे गए प्लान में आपकी चुनी हुई एलर्जी सामग्री है इसलिए वे छुपा दिए गए हैं।"
                                    } else {
                                        "${unsafePlans.size} saved plan(s) were automatically hidden because they contain your selected allergens."
                                    }
                                } else {
                                    strings.noSavedPlansYet
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        visiblePlans.forEach { plan ->
                            MealPlanCard(
                                plan = plan,
                                onDelete = { if (plan.id.isNotBlank()) onDeletePlan(plan.id) }
                            )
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
private fun MealPlanCard(
    plan: SavedMealPlan,
    onDelete: () -> Unit
) {
    val strings = LocalNutriStrings.current
    NutriCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plan.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = plan.goalFocus,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = strings.delete,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        MealRowItem(Icons.Filled.WbSunny, strings.breakfast, plan.breakfast)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
        MealRowItem(Icons.Filled.LunchDining, strings.lunch, plan.lunch)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
        MealRowItem(Icons.Filled.LocalCafe, strings.snacks, plan.snacks)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
        MealRowItem(Icons.Filled.DinnerDining, strings.dinner, plan.dinner)

        if (plan.nutritionNote.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Eco,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = strings.nutritionNote,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = plan.nutritionNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MealRowItem(icon: ImageVector, label: String, details: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = details,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun WeeklyChartScreen(
    profile: UserProfile,
    weeklyChartsState: DataStreamState<List<WeeklyDietChart>>,
    generationState: AsyncUiState<Unit>,
    onGenerateWeeklyChart: (focusNote: String) -> Unit,
    onBack: () -> Unit,
    onOpenAllergyManager: () -> Unit
) {
    BackHandler(onBack = onBack)

    val strings = LocalNutriStrings.current
    var focusNote by remember { mutableStateOf("") }
    var selectedDayIndex by remember { mutableIntStateOf(0) }
    var showAllDays by remember { mutableStateOf(false) }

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("weekly_chart_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.backToWelcome
                    )
                }
                Column {
                    Text(
                        text = strings.weeklyChartTitle,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = strings.weeklyChartSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AllergyGuardBanner(
                allergies = profile.foodAllergies,
                onManageClick = onOpenAllergyManager
            )

            NutriCard {
                OutlinedTextField(
                    value = focusNote,
                    onValueChange = { if (it.length <= 160) focusNote = it },
                    placeholder = { Text(strings.optionalNotePlaceholder) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onGenerateWeeklyChart(focusNote) },
                    enabled = generationState !is AsyncUiState.Loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("generate_weekly_chart_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (generationState is AsyncUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(strings.generatingWeeklyChart)
                    } else {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.generateWeeklyChart)
                    }
                }
            }

            if (generationState is AsyncUiState.Error) {
                ErrorRetryCard(
                    message = generationState.message,
                    onRetry = { onGenerateWeeklyChart(focusNote) }
                )
            }

            when (weeklyChartsState) {
                is DataStreamState.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is DataStreamState.Error -> {
                    ErrorRetryCard(message = weeklyChartsState.message)
                }
                is DataStreamState.Success -> {
                    val activeChart = weeklyChartsState.data.firstOrNull()
                    if (activeChart == null) {
                        NutriCard {
                            Text(
                                text = strings.noWeeklyChartYet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        val days = activeChart.parsedDays()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeChart.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = showAllDays,
                                onClick = { showAllDays = !showAllDays },
                                label = { Text(strings.viewAllDays) }
                            )
                        }

                        if (!showAllDays && days.isNotEmpty()) {
                            val safeIndex = selectedDayIndex.coerceIn(0, days.lastIndex)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(days) { index, dayItem ->
                                    FilterChip(
                                        selected = safeIndex == index,
                                        onClick = { selectedDayIndex = index },
                                        label = { Text(dayItem.day) }
                                    )
                                }
                            }
                            WeeklyDayCard(dayMeal = days[safeIndex])
                        } else {
                            days.forEach { dayMeal ->
                                WeeklyDayCard(dayMeal = dayMeal)
                            }
                        }

                        if (activeChart.wellnessNote.isNotBlank()) {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                            ) {
                                Text(
                                    text = activeChart.wellnessNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(14.dp)
                                )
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
private fun WeeklyDayCard(dayMeal: WeeklyDayMeal) {
    val strings = LocalNutriStrings.current
    NutriCard {
        Text(
            text = dayMeal.day,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(10.dp))
        MealRowItem(Icons.Filled.WbSunny, strings.breakfast, dayMeal.breakfast)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
        MealRowItem(Icons.Filled.LunchDining, strings.lunch, dayMeal.lunch)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
        MealRowItem(Icons.Filled.LocalCafe, strings.snacks, dayMeal.snacks)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
        MealRowItem(Icons.Filled.DinnerDining, strings.dinner, dayMeal.dinner)
        if (dayMeal.tip.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = "${strings.dailyHabitTip}: ${dayMeal.tip}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}
