package com.hostel.habo_minimalhabittracker.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostel.habo_minimalhabittracker.domain.StreakRank
import com.hostel.habo_minimalhabittracker.domain.streakRankProgress
import com.hostel.habo_minimalhabittracker.ui.theme.themeOnBackground
import com.hostel.habo_minimalhabittracker.ui.theme.themeOnSurfaceMuted
import com.hostel.habo_minimalhabittracker.ui.theme.themeOutline
import com.hostel.habo_minimalhabittracker.ui.theme.themeSurface

private data class RankPalette(
    val highlight: Color,
    val primary: Color,
    val deep: Color
)

private fun StreakRank.palette(): RankPalette = when (this) {
    StreakRank.ROOKIE -> RankPalette(Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFF334155))
    StreakRank.BRONZE -> RankPalette(Color(0xFFFDBA74), Color(0xFFEA580C), Color(0xFF7C2D12))
    StreakRank.SILVER -> RankPalette(Color(0xFFF8FAFC), Color(0xFFCBD5E1), Color(0xFF475569))
    StreakRank.GOLD -> RankPalette(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFF78350F))
    StreakRank.PLATINUM -> RankPalette(Color(0xFF99F6E4), Color(0xFF14B8A6), Color(0xFF134E4A))
    StreakRank.DIAMOND -> RankPalette(Color(0xFFA5F3FC), Color(0xFF3B82F6), Color(0xFF1E3A8A))
    StreakRank.MASTER -> RankPalette(Color(0xFFE9D5FF), Color(0xFF8B5CF6), Color(0xFF4C1D95))
    StreakRank.MYTHIC -> RankPalette(Color(0xFFFBCFE8), Color(0xFFEC4899), Color(0xFF831843))
    StreakRank.LEGEND -> RankPalette(Color(0xFFFFE4A3), Color(0xFFFB7185), Color(0xFF7F1D1D))
}

@Composable
fun RankBadge(
    rank: StreakRank,
    modifier: Modifier = Modifier,
    badgeSize: Dp = 64.dp,
    animated: Boolean = true
) {
    val palette = rank.palette()
    val transition = rememberInfiniteTransition(label = "${rank.name} badge aura")
    val aura by transition.animateFloat(
        initialValue = .82f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badge aura"
    )
    val auraScale = if (animated) aura else .9f

    Box(modifier = modifier.size(badgeSize), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.primary.copy(alpha = .44f * auraScale), Color.Transparent),
                    center = center,
                    radius = w * .56f
                ),
                radius = w * .5f
            )

            val shield = Path().apply {
                moveTo(w * .5f, h * .08f)
                lineTo(w * .84f, h * .22f)
                lineTo(w * .79f, h * .66f)
                quadraticBezierTo(w * .72f, h * .85f, w * .5f, h * .94f)
                quadraticBezierTo(w * .28f, h * .85f, w * .21f, h * .66f)
                lineTo(w * .16f, h * .22f)
                close()
            }
            drawPath(
                path = shield,
                brush = Brush.linearGradient(
                    colors = listOf(palette.highlight, palette.primary, palette.deep),
                    start = Offset(w * .18f, h * .1f),
                    end = Offset(w * .82f, h * .9f)
                )
            )
            drawPath(shield, Color.White.copy(alpha = .58f), style = Stroke(width = 1.6.dp.toPx()))
            drawCircle(palette.deep.copy(alpha = .72f), radius = w * .22f, center = Offset(w * .5f, h * .5f))
            drawCircle(Color.White.copy(alpha = .30f), radius = w * .22f, center = Offset(w * .5f, h * .5f), style = Stroke(width = 1.dp.toPx()))
        }
        Text(
            text = rank.monogram,
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = (badgeSize.value * .25f).sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun RankPill(
    rank: StreakRank,
    streak: Int,
    modifier: Modifier = Modifier
) {
    val palette = rank.palette()
    Surface(
        modifier = modifier,
        color = palette.primary.copy(alpha = .13f),
        contentColor = palette.primary,
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(1.dp, palette.primary.copy(alpha = .32f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            RankBadge(rank = rank, badgeSize = 18.dp, animated = false)
            Text(rank.displayName, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            Text("• ${streak}d", style = MaterialTheme.typography.labelSmall, color = themeOnSurfaceMuted())
        }
    }
}

@Composable
fun RankProgressCard(
    streak: Int,
    habitName: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val rankProgress = streakRankProgress(streak)
    val rank = rankProgress.current
    val palette = rank.palette()
    val shape = RoundedCornerShape(if (compact) 20.dp else 26.dp)
    val interactiveModifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    val dayLabel = if (rankProgress.daysToNext == 1) "day" else "days"
    val nextMessage = rankProgress.next?.let { next ->
        "${rankProgress.daysToNext} $dayLabel to ${next.displayName}"
    } ?: "Maximum rank secured"

    Column(
        modifier = interactiveModifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(palette.deep, palette.primary.copy(alpha = .36f))
                )
            )
            .border(1.dp, palette.highlight.copy(alpha = .42f), shape)
            .padding(if (compact) 16.dp else 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            RankBadge(rank = rank, badgeSize = if (compact) 58.dp else 78.dp)
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (habitName.isBlank()) "CURRENT RANK" else "${habitName.uppercase()} • CURRENT RANK",
                    color = Color.White.copy(alpha = .7f),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    maxLines = 1
                )
                Text(
                    rank.displayName,
                    color = Color.White,
                    style = if (compact) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black
                )
                if (!compact) {
                    Text(rank.tagline, color = Color.White.copy(alpha = .78f), style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(if (compact) 8.dp else 12.dp))
                LinearProgressIndicator(
                    progress = { rankProgress.progressToNext },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = .18f)
                )
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("$streak day streak", color = Color.White.copy(alpha = .84f), style = MaterialTheme.typography.labelSmall)
                    Text(nextMessage, color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun RankRoadmapCard(streak: Int, modifier: Modifier = Modifier) {
    val current = StreakRank.fromStreak(streak)
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = themeSurface()),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, themeOutline())
    ) {
        Column(Modifier.padding(vertical = 18.dp)) {
            Text(
                "Rank road",
                modifier = Modifier.padding(horizontal = 18.dp),
                color = themeOnBackground(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Swipe to explore all nine badges.",
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 3.dp),
                color = themeOnSurfaceMuted(),
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                StreakRank.entries.forEach { rank ->
                    val unlocked = streak >= rank.minimumDays
                    val isCurrent = rank == current
                    Column(
                        modifier = Modifier.width(64.dp).alpha(if (unlocked || isCurrent) 1f else .42f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            RankBadge(rank = rank, badgeSize = if (isCurrent) 58.dp else 50.dp, animated = isCurrent)
                            if (unlocked) {
                                Surface(color = Color(0xFF22C55E), shape = CircleShape) {
                                    Text("✓", modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(rank.displayName, color = themeOnBackground(), style = MaterialTheme.typography.labelSmall, fontWeight = if (isCurrent) FontWeight.Black else FontWeight.SemiBold, maxLines = 1)
                        Text("${rank.minimumDays}d", color = themeOnSurfaceMuted(), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
