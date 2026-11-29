package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DataStreamState
import com.example.data.UserProfile
import com.example.data.WaterLog
import com.example.ui.components.ErrorRetryCard
import com.example.ui.components.NutriCard
import com.example.ui.components.SectionHeader
import com.example.ui.localization.LocalNutriStrings
import com.example.ui.theme.WaterBlue
import com.example.ui.theme.WaterBlueContainer
import kotlin.math.min

@Composable
fun WaterTrackerScreen(
    profile: UserProfile,
    todayDateKey: String,
    waterLogsState: DataStreamState<List<WaterLog>>,
    onAdjustWater: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val strings = LocalNutriStrings.current
    val logs = (waterLogsState as? DataStreamState.Success)?.data.orEmpty()
    val todayLog = logs.firstOrNull { it.dateKey == todayDateKey }
    val currentMl = todayLog?.totalMl ?: 0L
    val goalMl = (todayLog?.goalMl ?: profile.dailyWaterGoalMl).coerceAtLeast(500L)
    val glasses = currentMl / 250L
    val targetProgress = (currentMl.toFloat() / goalMl.toFloat()).coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = targetProgress * 360f,
        animationSpec = tween(durationMillis = 650),
        label = "waterRingSweep"
    )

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
                    modifier = Modifier.testTag("water_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.backToWelcome
                    )
                }
                Text(
                    text = strings.waterTrackerTitle,
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            // Animated Hydration Ring Card
            NutriCard(borderColor = WaterBlue.copy(alpha = 0.3f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(196.dp)) {
                        val strokePx = 18.dp.toPx()
                        val diameter = min(size.width, size.height) - strokePx
                        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                        val arcSize = Size(diameter, diameter)

                        drawArc(
                            color = WaterBlueContainer,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = WaterBlue,
                            startAngle = -90f,
                            sweepAngle = animatedSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.WaterDrop,
                            contentDescription = null,
                            tint = WaterBlue,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "$currentMl ml",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${strings.waterGoalLabel}: $goalMl ml",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$glasses ${strings.glassesLabel}",
                            style = MaterialTheme.typography.labelLarge,
                            color = WaterBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (currentMl >= goalMl) strings.hydrationGoalReached else strings.hydrationKeepGoing,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (currentMl >= goalMl) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.quickAddWater,
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { onAdjustWater(150L) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("water_add_150_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("+150 ml")
                    }
                    Button(
                        onClick = { onAdjustWater(250L) },
                        colors = ButtonDefaults.buttonColors(containerColor = WaterBlue, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("water_add_250_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("250 ml")
                    }
                    FilledTonalButton(
                        onClick = { onAdjustWater(500L) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("water_add_500_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("+500 ml")
                    }
                }

                if (currentMl > 0L) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onAdjustWater(-250L) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("water_undo_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.undoGlass)
                    }
                }
            }

            if (waterLogsState is DataStreamState.Error) {
                ErrorRetryCard(message = waterLogsState.message)
            }

            // Recent History
            SectionHeader(title = strings.weeklyHydrationHistory, icon = Icons.Filled.WaterDrop)
            NutriCard {
                if (logs.isEmpty()) {
                    Text(
                        text = strings.hydrationKeepGoing,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        logs.take(7).forEach { log ->
                            val pct = (log.totalMl.toFloat() / log.goalMl.coerceAtLeast(500L).toFloat()).coerceIn(0f, 1f)
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (log.dateKey == todayDateKey) "${log.dateKey} (${strings.todayHydration})" else log.dateKey,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(
                                        text = "${log.totalMl} / ${log.goalMl} ml",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WaterBlue
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { pct },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = WaterBlue,
                                    trackColor = WaterBlueContainer,
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
