package com.example.aura.ui.moments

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.aura.theme.AuraGlassBorderDefault
import com.example.aura.theme.AuraPrimary
import com.example.aura.theme.AuraTextSecondary
import com.example.aura.theme.AuraTextTertiary
import com.example.aura.ui.components.AuraGlassButton
import com.example.aura.ui.components.AuraGlassPill
import com.example.aura.ui.components.AuraGlassSurface

@Composable
fun WeeklyRewindStage(
    rewind: WeeklyRewind?,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onGoToThisWeek: () -> Unit,
    onSaveToCapsule: (WeeklyRewind) -> Unit,
    onShare: (WeeklyRewind) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Week Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AuraGlassButton(
                onClick = onPreviousWeek,
                size = 38.dp
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Previous Week",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.clickable { onGoToThisWeek() }
            ) {
                Text(
                    text = rewind?.weekLabel ?: "Weekly Rewind",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "This Week",
                    tint = AuraPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }

            AuraGlassButton(
                onClick = onNextWeek,
                size = 38.dp
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Next Week",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (rewind == null || rewind.totalTracksPlayed == 0) {
            // Empty State
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = AuraPrimary.copy(alpha = 0.7f),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Weekly Activity",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No listening history recorded for this seven-day span. Continue listening to generate your weekly recap.",
                        color = AuraTextSecondary,
                        fontSize = 14.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    AuraGlassPill(
                        modifier = Modifier.clickable { onGoToThisWeek() },
                        backgroundColor = AuraPrimary.copy(alpha = 0.15f),
                        borderColor = AuraPrimary.copy(alpha = 0.35f)
                    ) {
                        Text(
                            text = "Jump to Current Week",
                            color = AuraPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Card
                item {
                    AuraGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        backgroundColor = Color(0xFF13151F).copy(alpha = 0.85f),
                        borderColor = AuraGlassBorderDefault
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(AuraPrimary)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "WEEKLY REWIND",
                                        color = AuraPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AuraGlassButton(
                                        onClick = { onSaveToCapsule(rewind) },
                                        size = 34.dp,
                                        isActive = rewind.isSavedToCapsule
                                    ) {
                                        Icon(
                                            imageVector = if (rewind.isSavedToCapsule) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                            contentDescription = "Save to Capsule",
                                            tint = if (rewind.isSavedToCapsule) AuraPrimary else Color.White,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }

                                    AuraGlassButton(
                                        onClick = { onShare(rewind) },
                                        size = 34.dp
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = "Share",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Top Track & Top Artist
                            rewind.mostPlayedTrack?.let { song ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = song.mediaUri,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.DarkGray)
                                    )

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "MOST PLAYED THIS WEEK",
                                            color = AuraTextTertiary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp
                                        )
                                        Text(
                                            text = song.title,
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = song.artist,
                                            color = AuraTextSecondary,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    AuraGlassPill(
                                        backgroundColor = AuraPrimary.copy(alpha = 0.12f),
                                        borderColor = AuraPrimary.copy(alpha = 0.25f)
                                    ) {
                                        Text(
                                            text = "${rewind.mostPlayedTrackCount} plays",
                                            color = AuraPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Stat Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                WeeklyMetricCard(
                                    label = "Tracks",
                                    value = "${rewind.totalTracksPlayed}",
                                    modifier = Modifier.weight(1f)
                                )
                                WeeklyMetricCard(
                                    label = "Time",
                                    value = formatDuration(rewind.totalDurationMs),
                                    modifier = Modifier.weight(1f)
                                )
                                WeeklyMetricCard(
                                    label = "Peak Day",
                                    value = rewind.mostActiveDayLabel,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // 7-Day Activity Chart
                item {
                    AuraGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        backgroundColor = Color(0xFF10121A).copy(alpha = 0.75f),
                        borderColor = AuraGlassBorderDefault
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "7-DAY LISTENING PATTERN",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            val maxMinutes = (rewind.dailyActivityMinutes.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                rewind.dailyActivityMinutes.forEach { (day, minutes) ->
                                    val heightFraction = (minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0.08f, 1.0f)
                                    val isPeak = day == rewind.mostActiveDayLabel && minutes > 0

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = if (minutes > 0) "${minutes}m" else "-",
                                            color = if (isPeak) AuraPrimary else AuraTextTertiary,
                                            fontSize = 9.sp,
                                            fontWeight = if (isPeak) FontWeight.Bold else FontWeight.Normal
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(16.dp)
                                                .height((80 * heightFraction).dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (isPeak) AuraPrimary else Color.White.copy(alpha = 0.15f)
                                                )
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = day,
                                            color = if (isPeak) Color.White else AuraTextSecondary,
                                            fontSize = 11.sp,
                                            fontWeight = if (isPeak) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Most Replayed Song
                rewind.mostReplayedSong?.let { replayedSong ->
                    item {
                        AuraGlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            backgroundColor = Color(0xFF10121A).copy(alpha = 0.75f),
                            borderColor = AuraGlassBorderDefault
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF4081).copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Repeat,
                                        contentDescription = null,
                                        tint = Color(0xFFFF4081),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "MOST REPLAYED TRACK",
                                        color = AuraTextTertiary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = replayedSong.title,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = replayedSong.artist,
                                        color = AuraTextSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                AuraGlassPill {
                                    Text(
                                        text = "${rewind.replayCount}x repeat",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Newly Explored Tracks
                if (rewind.newlyExploredTracks.isNotEmpty()) {
                    item {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Explore,
                                    contentDescription = null,
                                    tint = AuraPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "NEWLY EXPLORED TRACKS",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(rewind.newlyExploredTracks) { song ->
                                    AuraGlassSurface(
                                        modifier = Modifier.width(150.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        backgroundColor = Color(0xFF10121A).copy(alpha = 0.75f),
                                        borderColor = AuraGlassBorderDefault
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            AsyncImage(
                                                model = song.mediaUri,
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(130.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color.DarkGray)
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = song.title,
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = song.artist,
                                                color = AuraTextSecondary,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
        }
    }
}

@Composable
private fun WeeklyMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    AuraGlassSurface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        backgroundColor = Color.White.copy(alpha = 0.05f),
        borderColor = Color.White.copy(alpha = 0.08f)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label.uppercase(),
                color = AuraTextTertiary,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSec = ms / 1000
    val mins = (totalSec % 3600) / 60
    val hours = totalSec / 3600
    return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
}

