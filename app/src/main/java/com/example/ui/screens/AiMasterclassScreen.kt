package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Course
import com.example.data.seed.StarterCatalog
import com.example.ui.components.HalalVerifiedBadge
import com.example.ui.components.LuxuryBannerImage
import com.example.ui.components.LuxuryCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalEmerald

@Composable
fun AiMasterclassScreen(
    flagshipCourse: Course?,
    onStartCourse: (Course) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("ai_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("AI Mastering Class", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Flagship Program • Apni Himmat RR", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(22.dp)),
            ) {
                LuxuryBannerImage(
                    drawableRes = R.drawable.img_hero_ai_masterclass,
                    contentDescription = "AI Mastering Class banner",
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, MidnightNavy.copy(alpha = 0.92f))
                            )
                        )
                )
                Column(
                    modifier = Modifier.fillMaxSize().padding(18.dp),
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge("FLAGSHIP • 8 TRACKS", ChampagneGold)
                        HalalVerifiedBadge("Ethical AI")
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Master Modern AI With Purpose & Integrity",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(10.dp))
                    if (flagshipCourse != null) {
                        Button(
                            onClick = { onStartCourse(flagshipCourse) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = MidnightNavy),
                            modifier = Modifier.testTag("ai_start_learning_button"),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Start Flagship Lessons", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = DeepEmerald.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(26.dp))
                    Column {
                        Text("Amanah & Ethical AI Charter", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(
                            "Every track emphasizes truthfulness, privacy protection, academic honesty, and human stewardship.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD5E3E6),
                        )
                    }
                }
            }
        }

        items(StarterCatalog.aiMasterclassTracks, key = { it.index }) { track ->
            LuxuryCard(
                onClick = { flagshipCourse?.let(onStartCourse) },
                borderColor = if (track.index == 8) ChampagneGold.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(RoyalEmerald.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "0${track.index}",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(track.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(2.dp))
                        Text(track.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            StatusBadge("${track.lessonsCount} Lessons", RoyalEmerald)
                            Text(track.duration, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Outcome: ${track.keyOutcome}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    }
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ChampagneGold.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
