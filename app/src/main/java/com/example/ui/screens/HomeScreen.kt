package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.material.icons.rounded.Add
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Announcement
import com.example.data.model.BrandSettings
import com.example.data.model.Category
import com.example.data.model.Course
import com.example.data.model.Enrollment
import com.example.i18n.AppStrings
import com.example.ui.components.HalalVerifiedBadge
import com.example.ui.components.LuxuryBannerImage
import com.example.ui.components.LuxuryCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.categoryIconFor
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.WarningAmber

@Composable
fun HomeScreen(
    brand: BrandSettings,
    strings: AppStrings,
    userName: String,
    categories: List<Category>,
    courses: List<Course>,
    enrollments: List<Enrollment>,
    announcements: List<Announcement>,
    languageCode: String,
    onOpenAiMasterclass: () -> Unit,
    onOpenCourses: (categoryId: String?) -> Unit,
    onOpenCourse: (Course) -> Unit,
    onOpenHiringHub: () -> Unit,
    onOpenJobs: () -> Unit,
    founderPhotoBase64: String = "",
    onFounderPhotoUpdated: ((String) -> Unit)? = null,
    onOpenFounderAbout: (() -> Unit)? = null,
) {
    val visibleCategories = categories.filter { it.enabled }
    val context = LocalContext.current
    val homeFounderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && onFounderPhotoUpdated != null) {
            encodePickedImageToBase64(context, uri)?.let(onFounderPhotoUpdated)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Welcome Header
        item {
            Column {
                Text(
                    text = "${strings.welcomeBack}, ${userName.ifBlank { "Learner" }}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = brand.tagline,
                    style = MaterialTheme.typography.labelLarge,
                    color = ChampagneGold,
                )
                Text(
                    text = strings.foundedBy,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Flagship AI Masterclass Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9.2f)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenAiMasterclass)
                    .testTag("home_ai_hero_card"),
            ) {
                LuxuryBannerImage(
                    drawableRes = R.drawable.img_hero_ai_masterclass,
                    contentDescription = "AI Mastering Class flagship banner",
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MidnightNavy.copy(alpha = 0.94f),
                                    DeepEmerald.copy(alpha = 0.72f),
                                    Color.Transparent,
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusBadge(text = strings.flagshipBadge, color = ChampagneGold)
                        HalalVerifiedBadge(label = strings.halalVerified)
                    }
                    Column {
                        Text(
                            text = "AI Mastering Class",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "8 Tracks • Prompt Engineering, Automation & Ethical AI",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFDCE8EB),
                            maxLines = 2,
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onOpenAiMasterclass,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = MidnightNavy,
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.exploreAiClass, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Founder / Rehan Foundation Spotlight Card (with direct "+" photo upload!)
        item {
            LuxuryCard(
                borderColor = ChampagneGold.copy(alpha = 0.65f),
                onClick = onOpenFounderAbout,
                modifier = Modifier.testTag("home_founder_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surface,
                                    DeepEmerald.copy(alpha = 0.25f),
                                )
                            )
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        FounderAvatarMark(photoBase64 = founderPhotoBase64, size = 82.dp)
                        if (onFounderPhotoUpdated != null) {
                            androidx.compose.material3.IconButton(
                                onClick = {
                                    homeFounderPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.testTag("home_founder_plus_button"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(ChampagneGold)
                                        .border(1.5.dp, MidnightNavy, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Upload Founder Photo",
                                        tint = MidnightNavy,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        StatusBadge(text = "REHAN FOUNDATION", color = ChampagneGold)
                        Text(
                            text = brand.founderName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Founder & Visionary • Tap + to change photo",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                        )
                        if (onOpenFounderAbout != null) {
                            Text(
                                text = "Open Founder / About →",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        // Continue Learning Section
        if (enrollments.isNotEmpty()) {
            item {
                SectionHeader(
                    title = strings.continueLearning,
                    subtitle = "${enrollments.size} active course(s)",
                    actionLabel = "View all",
                    onAction = { onOpenCourses(null) },
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(enrollments, key = { it.courseId }) { enr ->
                        val matched = courses.firstOrNull { it.id == enr.courseId }
                        LuxuryCard(
                            modifier = Modifier.width(260.dp),
                            onClick = { matched?.let(onOpenCourse) },
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
                                    Text(
                                        text = enr.courseTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { (enr.progressPercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
                                    color = ChampagneGold,
                                    trackColor = MaterialTheme.colorScheme.outline,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${enr.progressPercent}% completed",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Course Categories (2-column grid built inside LazyColumn item for smooth unified scroll)
        item {
            SectionHeader(
                title = strings.categoriesTitle,
                subtitle = "Halal-moderated learning tracks",
                actionLabel = "Browse",
                onAction = { onOpenCourses(null) },
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                visibleCategories.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowItems.forEach { cat ->
                            val localizedTitle = when (languageCode) {
                                "ur" -> cat.nameUrdu.ifBlank { cat.name }
                                "ar" -> cat.nameArabic.ifBlank { cat.name }
                                "hi" -> cat.nameHindi.ifBlank { cat.name }
                                else -> cat.name
                            }
                            LuxuryCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("category_card_${cat.slug}"),
                                borderColor = when {
                                    cat.featured -> ChampagneGold.copy(alpha = 0.7f)
                                    cat.comingSoon -> WarningAmber.copy(alpha = 0.55f)
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                                },
                                onClick = {
                                    when {
                                        cat.id == "ai_masterclass" -> onOpenAiMasterclass()
                                        cat.comingSoon -> onOpenHiringHub()
                                        else -> onOpenCourses(cat.id)
                                    }
                                },
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (cat.featured) ChampagneGold.copy(alpha = 0.2f)
                                                    else RoyalEmerald.copy(alpha = 0.16f)
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = categoryIconFor(cat.iconKey),
                                                contentDescription = cat.name,
                                                tint = if (cat.featured) ChampagneGold else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                        if (cat.comingSoon) {
                                            StatusBadge(text = strings.comingSoonBadge, color = WarningAmber)
                                        } else if (cat.featured) {
                                            StatusBadge(text = strings.flagshipBadge, color = ChampagneGold)
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = localizedTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = if (cat.comingSoon) strings.hindiComingSoonNote else cat.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (cat.comingSoon) WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // Featured Courses
        item {
            SectionHeader(
                title = "Featured Courses",
                subtitle = "Verified by Apni Himmat RR Halal Review",
                actionLabel = "All courses",
                onAction = { onOpenCourses(null) },
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(courses.take(5), key = { it.id }) { course ->
                    LuxuryCard(
                        modifier = Modifier.width(275.dp),
                        onClick = { onOpenCourse(course) },
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusBadge(text = course.categoryName, color = RoyalEmerald)
                                HalalVerifiedBadge(label = "Verified")
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = course.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = course.teacherName,
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGold,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${course.level} • ${course.durationLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Teacher & Institution Recruitment Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenHiringHub)
                    .testTag("home_hiring_banner"),
            ) {
                LuxuryBannerImage(
                    drawableRes = R.drawable.img_hiring_banner,
                    contentDescription = "Teach with Apni Himmat RR recruitment banner",
                    modifier = Modifier.fillMaxWidth().height(175.dp),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(DeepEmerald.copy(alpha = 0.94f), RoyalEmerald.copy(alpha = 0.55f), Color.Transparent)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    StatusBadge(text = "HIRING OPEN", color = ChampagneGold)
                    Column {
                        Text(
                            text = strings.teachWithUs,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Educators, Hindi Founding Faculty & Verified Colleges",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE0F2F1),
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ChampagneGold,
                                modifier = Modifier.clickable(onClick = onOpenHiringHub),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Rounded.School, contentDescription = null, tint = MidnightNavy, modifier = Modifier.size(16.dp))
                                    Text("Apply to Teach", style = MaterialTheme.typography.labelLarge, color = MidnightNavy)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                                modifier = Modifier.clickable(onClick = onOpenJobs),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Rounded.WorkOutline, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Text("Job Board", style = MaterialTheme.typography.labelLarge, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Announcements
        if (announcements.isNotEmpty()) {
            item {
                SectionHeader(title = "Announcements", subtitle = "Official platform updates")
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    announcements.take(3).forEach { ann ->
                        LuxuryCard {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    Icons.Rounded.Campaign,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(22.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ann.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(ann.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(4.dp))
                                    Text("${ann.authorName} • ${ann.audience}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
