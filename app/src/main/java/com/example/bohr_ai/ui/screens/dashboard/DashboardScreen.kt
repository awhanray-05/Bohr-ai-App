package com.example.bohr_ai.ui.screens.dashboard

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fireplace
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.bohr_ai.data.model.CareerReadiness
import com.example.bohr_ai.data.model.Profile
import com.example.bohr_ai.data.model.XpEvent
import com.example.bohr_ai.ui.components.AnimatedCounter
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.ExperimentalMaterialApi

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun DashboardScreen(viewModel: DashboardViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val refreshing = uiState is DashboardUiState.Loading
    val pullRefreshState = rememberPullRefreshState(
        refreshing = refreshing,
        onRefresh = { viewModel.refreshDashboard() }
    )

    Box(modifier = Modifier.fillMaxSize().pullRefresh(pullRefreshState)) {
        when (uiState) {
            DashboardUiState.Loading -> DashboardLoading()
            is DashboardUiState.Error -> DashboardError(
                message = (uiState as DashboardUiState.Error).message,
                onRetry = { viewModel.refreshDashboard() }
            )
            is DashboardUiState.Success -> {
                val data = uiState as DashboardUiState.Success
                DashboardContent(
                    profile = data.profile,
                    recentXp = data.recentXp,
                    readiness = data.readiness,
                    listStateKey = "dashboard",
                    onOpenWebApp = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://bohr-ai.com"))
                        context.startActivity(intent)
                    }
                )
            }
        }

        PullRefreshIndicator(
            refreshing = refreshing,
            state = pullRefreshState,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun DashboardLoading() {
    val alpha by rememberInfiniteTransition(label = "shimmer-alpha").animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer"
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ShimmerSection(height = 96.dp, alpha = alpha)
        ShimmerSection(height = 120.dp, alpha = alpha)
        ShimmerSection(height = 180.dp, alpha = alpha)
        ShimmerSection(height = 120.dp, alpha = alpha)
    }
}

@Composable
private fun ShimmerSection(height: androidx.compose.ui.unit.Dp, alpha: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .alpha(alpha)
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(20.dp)
            )
    )
}

@Composable
private fun DashboardError(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = onRetry) {
            Text("Retry")
        }
    }
}

@Composable
private fun DashboardContent(
    profile: Profile,
    recentXp: List<XpEvent>,
    readiness: CareerReadiness,
    listStateKey: String,
    onOpenWebApp: () -> Unit
) {
    var visible by rememberSaveable(listStateKey) { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedSection(visible = visible, index = 0) {
                ProfileHeaderSection(profile = profile)
            }
            AnimatedSection(visible = visible, index = 1) {
                StreakCard(
                    streak = profile.currentStreak,
                    longestStreak = profile.longestStreak,
                    recentXp = recentXp
                )
            }
            AnimatedSection(visible = visible, index = 2) {
                CareerReadinessGauge(score = readiness.score)
            }
            AnimatedSection(visible = visible, index = 3) {
                QuickStatsRow(profile = profile)
            }
            Spacer(modifier = Modifier.height(96.dp))
        }

        ExtendedFloatingActionButton(
            onClick = onOpenWebApp,
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            icon = { Icon(Icons.Filled.OpenInNew, contentDescription = null) },
            text = { Text("Open web app") }
        )
    }
}

@Composable
private fun AnimatedSection(
    visible: Boolean,
    index: Int,
    content: @Composable () -> Unit
) {
    val delay = index * 80
    val offset by animateDpAsState(
        targetValue = if (visible) 0.dp else 24.dp,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 220f),
        label = "section-offset"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 360, delayMillis = delay, easing = FastOutSlowInEasing),
        label = "section-alpha"
    )

    val safeOffset = if (offset.value < 0f) 0.dp else offset

    Box(
        modifier = Modifier
            .padding(top = safeOffset)
            .alpha(alpha)
    ) {
        content()
    }
}

@Composable
private fun ProfileHeaderSection(profile: Profile) {
    val (tierLabel, tierColor, progress) = remember(profile.xp) {
        xpTier(profile.xp)
    }
    val displayName = profile.displayName?.takeIf { it.isNotBlank() } ?: "New User"
    val careerPath = profile.careerPath ?: "Career"
    val persona = profile.persona ?: "Persona"

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.tertiary
                                    )
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!profile.avatarUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = profile.avatarUrl,
                                contentDescription = "Avatar",
                                modifier = Modifier.size(60.dp)
                            )
                        } else {
                            Text(
                                text = displayName.take(2).uppercase(),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = displayName, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "$careerPath · $persona",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AnimatedCounter(value = profile.xp, style = MaterialTheme.typography.titleMedium)
                            Text(text = " XP", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .background(color = tierColor, shape = RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(text = "Lvl ${profile.level} · $tierLabel", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            val animatedProgress by animateFloatAsState(
                targetValue = progress,
                animationSpec = tween(800, easing = FastOutSlowInEasing),
                label = "xp-progress"
            )
            LinearProgressIndicator(
                progress = animatedProgress,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StreakCard(streak: Int, longestStreak: Int, recentXp: List<XpEvent>) {
    val activeDates = remember(recentXp) { recentXp.mapNotNull { it.toLocalDateOrNull() }.toSet() }
    val lastSevenDays = remember(activeDates) {
        (0..6).map { LocalDate.now().minusDays(it.toLong()) }.reversed()
    }
    val cardColor = if (streak > 0) Color(0xFFFFF3E0) else MaterialTheme.colorScheme.surfaceVariant

    Card(
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Fireplace, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = "$streak day streak", style = MaterialTheme.typography.titleMedium)
                    Text(text = "Longest: $longestStreak days", style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                lastSevenDays.forEach { day ->
                    val isActive = activeDates.contains(day)
                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.tertiary,
                                    shape = CircleShape
                                )
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CareerReadinessGauge(score: Int) {
    val animatedScore by animateFloatAsState(
        targetValue = score.coerceIn(0, 100).toFloat(),
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "readiness-score"
    )
    val color = when {
        score < 30 -> Color(0xFFE57373)
        score < 70 -> Color(0xFFFFB74D)
        else -> Color(0xFF81C784)
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Card(shape = RoundedCornerShape(20.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(160.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val sweep = (animatedScore / 100f) * 240f
                    drawArc(
                        color = trackColor,
                        startAngle = 150f,
                        sweepAngle = 240f,
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = color,
                        startAngle = 150f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(text = "${score.coerceIn(0, 100)}", style = MaterialTheme.typography.headlineMedium)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Career Readiness", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun QuickStatsRow(profile: Profile) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatChip(label = "Level", value = profile.level.toString())
        StatChip(label = "XP", value = profile.xp.toString())
        StatChip(label = "Streak", value = profile.currentStreak.toString())
    }
}

@Composable
private fun StatChip(label: String, value: String) {
    Card(
        modifier = Modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}

private fun XpEvent.toLocalDateOrNull(): LocalDate? {
    return try {
        OffsetDateTime.parse(createdAt).toLocalDate()
    } catch (_: DateTimeParseException) {
        null
    }
}

private data class TierInfo(val label: String, val color: Color, val progress: Float)

private fun xpTier(xp: Int): TierInfo {
    val tiers = listOf(
        "Rookie" to 0,
        "Scout" to 500,
        "Defender" to 1500,
        "Specialist" to 3500,
        "Commander" to 7000,
        "Cyber Legend" to 15000
    )
    val clampedXp = xp.coerceAtLeast(0)
    val currentIndex = tiers.indexOfLast { clampedXp >= it.second }.coerceAtLeast(0)
    val current = tiers[currentIndex]
    val next = tiers.getOrNull(currentIndex + 1)
    val currentThreshold = current.second
    val nextThreshold = next?.second ?: currentThreshold
    val progress = if (nextThreshold == currentThreshold) {
        1f
    } else {
        ((clampedXp - currentThreshold).toFloat() / (nextThreshold - currentThreshold)).coerceIn(0f, 1f)
    }
    val color = when (current.first) {
        "Rookie" -> Color(0xFF90CAF9)
        "Scout" -> Color(0xFFA5D6A7)
        "Defender" -> Color(0xFFFFF59D)
        "Specialist" -> Color(0xFFFFCC80)
        "Commander" -> Color(0xFFCE93D8)
        else -> Color(0xFFB39DDB)
    }
    return TierInfo(current.first, color, progress)
}
