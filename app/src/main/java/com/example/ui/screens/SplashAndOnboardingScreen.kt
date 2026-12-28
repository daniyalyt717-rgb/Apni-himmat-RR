package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BrandSettings
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.LuxuryBannerImage
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalEmerald
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    brand: BrandSettings,
    onFinished: () -> Unit,
) {
    val scale = remember { Animatable(0.76f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, spring(stiffness = Spring.StiffnessVeryLow))
        delay(1300L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MidnightNavy, Color(0xFF072129), DeepEmerald)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .padding(32.dp)
                .scale(scale.value)
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BrandLogoMark(brand = brand, size = 112.dp)
            Spacer(Modifier.height(24.dp))
            Text(
                text = brand.appName.uppercase(),
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "اپنی ہمت آر آر",
                style = MaterialTheme.typography.titleLarge,
                color = ChampagneGold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = brand.tagline,
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFFD5E3E6),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(28.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f)),
            ) {
                Text(
                    text = "Rehan Foundation • Founded by ${brand.founderName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampagneGold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    brand: BrandSettings,
    languageCode: String,
    darkMode: Boolean,
    onLanguageSelected: (String) -> Unit,
    onThemeSelected: (Boolean) -> Unit,
    onComplete: () -> Unit,
) {
    var step by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        if (darkMode) Color(0xFF07232B) else Color(0xFFE7F2F0)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrandLogoMark(brand = brand, size = 36.dp)
                    Text(
                        text = brand.appName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                    )
                }
                TextButton(
                    onClick = onComplete,
                    modifier = Modifier.testTag("onboarding_skip_button"),
                ) {
                    Text("Skip", color = ChampagneGold)
                }
            }

            Spacer(Modifier.height(16.dp))

            AnimatedContent(
                targetState = step,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "onboarding_step",
            ) { current ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    when (current) {
                        0 -> {
                            LuxuryBannerImage(
                                drawableRes = R.drawable.img_onboarding_mission,
                                contentDescription = "Apni Himmat RR mission illustration",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f)
                                    .clip(RoundedCornerShape(22.dp)),
                            )
                            Spacer(Modifier.height(22.dp))
                            Text(
                                text = "Our Mission",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Empowering learners with dignified, halal-approved education in Urdu, English, Arabic, Mathematics, CS, and our flagship AI Mastering Class.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                        1 -> {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = DeepEmerald,
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    verticalArrangement = Arrangement.spacedBy(18.dp),
                                ) {
                                    OnboardingPillar(
                                        icon = Icons.Rounded.School,
                                        title = "For Students",
                                        desc = "Structured courses, lesson progress, notes, quizzes, moderated Q&A, and certificates.",
                                    )
                                    OnboardingPillar(
                                        icon = Icons.Rounded.AutoAwesome,
                                        title = "AI Mastering Class",
                                        desc = "8 practical tracks from AI Fundamentals to Ethical AI Projects.",
                                    )
                                    OnboardingPillar(
                                        icon = Icons.Rounded.Verified,
                                        title = "Halal Content Standard",
                                        desc = "Every published course passes our mandatory 8-point review checklist.",
                                    )
                                }
                            }
                            Spacer(Modifier.height(22.dp))
                            Text(
                                text = "Built for Purposeful Learners",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center,
                            )
                        }
                        else -> {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Icon(Icons.Rounded.WorkOutline, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(28.dp))
                                        Column {
                                            Text("Educators & Institutions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text("Apply to teach or hire verified faculty safely.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Text("Choose Your Language", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        listOf("en" to "English", "ur" to "اردو", "ar" to "العربية", "hi" to "हिन्दी").forEach { (code, label) ->
                                            FilterChip(
                                                selected = languageCode == code,
                                                onClick = { onLanguageSelected(code) },
                                                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                                modifier = Modifier.weight(1f).testTag("onboarding_lang_$code"),
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = RoyalEmerald,
                                                    selectedLabelColor = Color.White,
                                                ),
                                            )
                                        }
                                    }
                                    Text("Theme Preference", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        FilterChip(
                                            selected = darkMode,
                                            onClick = { onThemeSelected(true) },
                                            leadingIcon = { Icon(Icons.Rounded.DarkMode, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                            label = { Text("Luxury Dark") },
                                            modifier = Modifier.weight(1f).testTag("onboarding_theme_dark"),
                                        )
                                        FilterChip(
                                            selected = !darkMode,
                                            onClick = { onThemeSelected(false) },
                                            leadingIcon = { Icon(Icons.Rounded.LightMode, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                            label = { Text("Ivory Light") },
                                            modifier = Modifier.weight(1f).testTag("onboarding_theme_light"),
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(18.dp))
                            Text(
                                text = "Founded by ${brand.founderName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampagneGold,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // Dots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { idx ->
                    Box(
                        modifier = Modifier
                            .size(width = if (idx == step) 28.dp else 8.dp, height = 8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (idx == step) ChampagneGold else MaterialTheme.colorScheme.outline)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step -= 1 },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Back")
                    }
                }
                Button(
                    onClick = { if (step < 2) step += 1 else onComplete() },
                    modifier = Modifier
                        .weight(if (step > 0) 2f else 1f)
                        .height(52.dp)
                        .testTag("onboarding_next_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalEmerald, contentColor = Color.White),
                ) {
                    Text(if (step < 2) "Continue" else "Continue to Sign In", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.size(8.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun OnboardingPillar(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = RoundedCornerShape(12.dp),
            color = ChampagneGold.copy(alpha = 0.16f),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = title, tint = ChampagneGold, modifier = Modifier.size(24.dp))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(desc, style = MaterialTheme.typography.bodySmall, color = Color(0xFFD5E3E6))
        }
    }
}
