package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SavedMealPlan
import com.example.data.UserProfile
import com.example.data.WaterLog
import com.example.ui.components.AllergyGuardBanner
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.NutriCard
import com.example.ui.components.NutritionSafetyBanner
import com.example.ui.components.SectionHeader
import com.example.ui.localization.LocalNutriStrings
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SaffronTertiary
import com.example.ui.theme.WaterBlue
import com.example.ui.theme.WaterBlueContainer
import java.util.Calendar

@Composable
fun DashboardScreen(
    profile: UserProfile,
    todayWater: WaterLog?,
    latestMealPlan: SavedMealPlan?,
    onSelectLanguage: (String) -> Unit,
    onAddWaterGlass: () -> Unit,
    onOpenMealPlanner: () -> Unit,
    onOpenWeeklyChart: () -> Unit,
    onOpenFoodScanner: () -> Unit,
    onOpenRecipes: () -> Unit,
    onOpenWaterTracker: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenAllergyConfig: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val strings = LocalNutriStrings.current
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 12 -> strings.greetingMorning
        hour < 17 -> strings.greetingAfternoon
        else -> strings.greetingEvening
    }
    val displayName = profile.name.ifBlank { "Friend" }.substringBefore(" ")

    val currentMl = todayWater?.totalMl ?: 0L
    val goalMl = (todayWater?.goalMl ?: profile.dailyWaterGoalMl).coerceAtLeast(500L)
    val waterProgress by animateFloatAsState(
        targetValue = (currentMl.toFloat() / goalMl.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(500),
        label = "dashboardWaterProgress"
    )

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
            // Top Greeting & Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$greeting, $displayName",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = strings.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LanguageTogglePill(
                        currentLanguage = profile.language,
                        onSelectLanguage = onSelectLanguage
                    )
                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier.testTag("dashboard_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = strings.profileTitle,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("dashboard_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = strings.settingsTitle,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Editorial Hero Banner Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp),
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 2.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_nutrition_banner),
                        contentDescription = "Fresh Indian nutrition banner",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xE6064A2C),
                                        Color(0x990A6C42),
                                        Color(0x330A6C42)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (strings.languageCode == "hi") "आज का संतुलित पोषण" else "Today's Balanced Plate",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (strings.languageCode == "hi") {
                                    "रोटी, दाल, हरी सब्ज़ी और एलर्जी-सुरक्षित सुझाव"
                                } else {
                                    "Wholesome Indian meals tailored to your preferences"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onOpenMealPlanner,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = EmeraldPrimary
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("hero_meal_planner_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (strings.languageCode == "hi") "मील प्लान" else "Plan Meal",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            FilledTonalButton(
                                onClick = onOpenFoodScanner,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = Color.White.copy(alpha = 0.2f),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("hero_food_scanner_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CameraAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.navScanner,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            // Allergy Guard Banner
            AllergyGuardBanner(
                allergies = profile.foodAllergies,
                onManageClick = onOpenAllergyConfig
            )

            // Today's Hydration Interactive Card
            NutriCard(
                modifier = Modifier.clickable(onClick = onOpenWaterTracker),
                borderColor = WaterBlue.copy(alpha = 0.25f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(WaterBlueContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WaterDrop,
                                contentDescription = strings.waterTrackerTitle,
                                tint = WaterBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.todayHydration,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "$currentMl / $goalMl ml (${currentMl / 250} ${strings.glassesLabel})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Button(
                        onClick = onAddWaterGlass,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WaterBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("dashboard_add_water_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.addGlass, style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { waterProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = WaterBlue,
                    trackColor = WaterBlueContainer,
                    strokeCap = StrokeCap.Round
                )
            }

            // Latest AI Meal Plan Preview Card
            NutriCard(
                modifier = Modifier.clickable(onClick = onOpenMealPlanner)
            ) {
                SectionHeader(
                    title = strings.activePlanCardTitle,
                    icon = Icons.Filled.RestaurantMenu,
                    actionLabel = strings.navPlanner,
                    onActionClick = onOpenMealPlanner
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (latestMealPlan != null) {
                    Text(
                        text = latestMealPlan.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    MealSnippetRow(strings.breakfast, latestMealPlan.breakfast)
                    Spacer(modifier = Modifier.height(4.dp))
                    MealSnippetRow(strings.lunch, latestMealPlan.lunch)
                    Spacer(modifier = Modifier.height(4.dp))
                    MealSnippetRow(strings.dinner, latestMealPlan.dinner)
                } else {
                    Text(
                        text = strings.generateFirstPlan,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Quick Feature Hub (2x3 Grid)
            SectionHeader(title = strings.quickActions)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardFeatureTile(
                        title = strings.weeklyChartTitle,
                        icon = Icons.Filled.CalendarMonth,
                        accentColor = EmeraldPrimary,
                        onClick = onOpenWeeklyChart,
                        testTag = "tile_weekly_chart",
                        modifier = Modifier.weight(1f)
                    )
                    DashboardFeatureTile(
                        title = strings.navScanner,
                        icon = Icons.Filled.CameraAlt,
                        accentColor = SaffronTertiary,
                        onClick = onOpenFoodScanner,
                        testTag = "tile_food_scanner",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardFeatureTile(
                        title = strings.tabIndianFoods,
                        icon = Icons.Filled.MenuBook,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        onClick = onOpenRecipes,
                        testTag = "tile_indian_foods",
                        modifier = Modifier.weight(1f)
                    )
                    DashboardFeatureTile(
                        title = strings.waterTrackerTitle,
                        icon = Icons.Filled.WaterDrop,
                        accentColor = WaterBlue,
                        onClick = onOpenWaterTracker,
                        testTag = "tile_water_tracker",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardFeatureTile(
                        title = strings.allergyManagerTitle,
                        icon = Icons.Filled.Shield,
                        accentColor = SaffronTertiary,
                        onClick = onOpenAllergyConfig,
                        testTag = "tile_allergy_manager",
                        modifier = Modifier.weight(1f)
                    )
                    DashboardFeatureTile(
                        title = strings.navChat,
                        icon = Icons.Filled.ChatBubble,
                        accentColor = EmeraldPrimary,
                        onClick = onOpenChat,
                        testTag = "tile_ai_chat",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            NutritionSafetyBanner()
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MealSnippetRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun DashboardFeatureTile(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .testTag(testTag)
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
