package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Bookmark
import com.example.data.model.Category
import com.example.data.model.Course
import com.example.data.model.Enrollment
import com.example.data.model.Lesson
import com.example.data.model.ModeratedQA
import com.example.data.seed.StarterCatalog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HalalVerifiedBadge
import com.example.ui.components.LuxuryCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay

@Composable
fun CoursesScreen(
    categories: List<Category>,
    courses: List<Course>,
    bookmarks: List<Bookmark>,
    initialCategoryFilter: String?,
    onToggleBookmark: (Course, Boolean) -> Unit,
    onOpenCourse: (Course) -> Unit,
    onOpenHiringHub: () -> Unit,
) {
    var search by remember { mutableStateOf("") }
    var selectedCatId by remember(initialCategoryFilter) { mutableStateOf(initialCategoryFilter) }
    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.courseId }.toSet() }
    val visibleCategories = categories.filter { it.enabled }
    val hindiCat = visibleCategories.firstOrNull { it.id == "hindi" }

    val filteredCourses = remember(courses, search, selectedCatId) {
        courses.filter { c ->
            val matchCat = selectedCatId == null || c.categoryId == selectedCatId
            val matchSearch = search.isBlank() ||
                c.title.contains(search, ignoreCase = true) ||
                c.categoryName.contains(search, ignoreCase = true) ||
                c.teacherName.contains(search, ignoreCase = true)
            matchCat && matchSearch
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("Explore Courses", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Text("100% Halal-moderated educational library", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search Urdu, AI, Arabic, Math, teachers...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("courses_search_input"),
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCatId == null,
                        onClick = { selectedCatId = null },
                        label = { Text("All") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalEmerald, selectedLabelColor = Color.White),
                    )
                }
                items(visibleCategories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCatId == cat.id,
                        onClick = { selectedCatId = cat.id },
                        label = { Text(if (cat.comingSoon) "${cat.name} (Soon)" else cat.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (cat.comingSoon) WarningAmber else RoyalEmerald,
                            selectedLabelColor = if (cat.comingSoon) MidnightNavy else Color.White,
                        ),
                    )
                }
            }
        }

        if (hindiCat != null && hindiCat.comingSoon && (selectedCatId == null || selectedCatId == "hindi")) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenHiringHub),
                    shape = RoundedCornerShape(18.dp),
                    color = WarningAmber.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.5f)),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.WorkOutline, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(30.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            StatusBadge("COMING SOON — TEACHER HIRING OPEN", WarningAmber)
                            Spacer(Modifier.height(6.dp))
                            Text("Hindi Language Track", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "This category is controlled independently by Admin. Qualified Hindi educators can apply today!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        if (filteredCourses.isEmpty() && selectedCatId != "hindi") {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.Search,
                    title = "No matching courses found",
                    message = "Try another keyword or clear your category filter.",
                )
            }
        } else {
            items(filteredCourses, key = { it.id }) { course ->
                val isBookmarked = course.id in bookmarkedIds
                LuxuryCard(
                    onClick = { onOpenCourse(course) },
                    modifier = Modifier.testTag("course_card_${course.id}"),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                StatusBadge(course.categoryName.ifBlank { "Course" }, RoyalEmerald)
                                if (course.halalApproved) HalalVerifiedBadge("Halal")
                            }
                            IconButton(
                                onClick = { onToggleBookmark(course, isBookmarked) },
                                modifier = Modifier.testTag("bookmark_course_${course.id}"),
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark course",
                                    tint = if (isBookmarked) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(course.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(course.subtitle.ifBlank { course.description }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(course.teacherName, style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                            Text("${course.level} • ${course.durationLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
fun CourseDetailPlayerScreen(
    course: Course,
    cloudLessons: List<Lesson>,
    qaList: List<ModeratedQA>,
    enrollment: Enrollment?,
    isBookmarked: Boolean,
    studentName: String,
    onBack: () -> Unit,
    onEnroll: (Course, Long) -> Unit,
    onToggleBookmark: () -> Unit,
    onMarkLessonComplete: (Course, String, Long, Long?) -> Unit,
    onSubmitQuestion: (String) -> Unit,
    onSubmitReport: (String) -> Unit,
) {
    BackHandler { onBack() }

    val lessons = remember(cloudLessons, course.id) {
        if (cloudLessons.isNotEmpty()) cloudLessons
        else StarterCatalog.lessonsForCourse(course.id, course.teacherId)
    }

    var activeLessonIndex by remember(course.id) {
        val resumeIdx = lessons.indexOfFirst { it.id == enrollment?.lastLessonId }
        mutableIntStateOf(if (resumeIdx >= 0) resumeIdx else 0)
    }
    val activeLesson = lessons.getOrNull(activeLessonIndex)

    var isPlaying by remember { mutableStateOf(false) }
    var progress by remember(activeLesson?.id) { mutableFloatStateOf(0.15f) }
    var playbackSpeed by remember { mutableStateOf(1.0f) }
    var fullscreen by remember { mutableStateOf(false) }
    var selectedQuizOption by remember(activeLesson?.id) { mutableIntStateOf(-1) }
    var quizFeedback by remember(activeLesson?.id) { mutableStateOf<String?>(null) }
    var questionText by remember { mutableStateOf("") }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }
    var showCertificate by remember { mutableStateOf(false) }

    LaunchedEffect(isPlaying, playbackSpeed, activeLesson?.id) {
        while (isPlaying && progress < 1f) {
            delay((600L / playbackSpeed).toLong().coerceAtLeast(180L))
            progress = (progress + 0.03f).coerceAtMost(1f)
            if (progress >= 1f) isPlaying = false
        }
    }

    val completedIds = enrollment?.completedLessonIds?.toSet() ?: emptySet()
    val progressPct = enrollment?.progressPercent ?: 0L

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("course_detail_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = course.categoryName,
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row {
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { showReportDialog = true }, modifier = Modifier.testTag("report_content_button")) {
                        Icon(Icons.Rounded.Flag, contentDescription = "Report content", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Video Player Surface
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(if (fullscreen) 16f / 12f else 16f / 9f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(MidnightNavy, DeepEmerald))),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HalalVerifiedBadge("Halal Approved")
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier.clickable {
                                    playbackSpeed = when (playbackSpeed) {
                                        0.75f -> 1.0f
                                        1.0f -> 1.25f
                                        1.25f -> 1.5f
                                        1.5f -> 2.0f
                                        else -> 0.75f
                                    }
                                },
                            ) {
                                Text(
                                    text = "${playbackSpeed}x",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampagneGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                            IconButton(onClick = { fullscreen = !fullscreen }) {
                                Icon(
                                    if (fullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                    contentDescription = "Toggle fullscreen",
                                    tint = Color.White,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(60.dp).clip(CircleShape).clickable { isPlaying = !isPlaying },
                            color = ChampagneGold,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = MidnightNavy,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                        }
                    }

                    Column {
                        Text(
                            text = activeLesson?.title ?: course.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Slider(
                            value = progress,
                            onValueChange = { progress = it },
                            colors = SliderDefaults.colors(
                                thumbColor = ChampagneGold,
                                activeTrackColor = ChampagneGold,
                                inactiveTrackColor = Color.White.copy(alpha = 0.25f),
                            ),
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            val totalMin = activeLesson?.durationMinutes ?: 15L
                            val currentMin = (totalMin * progress).toInt()
                            Text("$currentMin:00 / $totalMin:00", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD5E3E6))
                            Text(if (isPlaying) "Playing (${playbackSpeed}x)" else "Resume Ready", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                        }
                    }
                }
            }
        }

        // Course Title & Enrollment Progress
        item {
            LuxuryCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(course.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Instructor: ${course.teacherName} • ${course.language}", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                    Text(course.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (progressPct / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                        color = SuccessGreen,
                        trackColor = MaterialTheme.colorScheme.outline,
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("$progressPct% Completed (${completedIds.size}/${lessons.size} lessons)", style = MaterialTheme.typography.labelSmall)
                        if (enrollment?.certificateIssued == true || progressPct >= 100L) {
                            Text(
                                "View Certificate",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampagneGold,
                                modifier = Modifier.clickable { showCertificate = true },
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (enrollment == null) {
                            Button(
                                onClick = { onEnroll(course, lessons.size.toLong()) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalEmerald, contentColor = Color.White),
                                modifier = Modifier.weight(1f).testTag("enroll_course_button"),
                            ) {
                                Text("Enroll Free", fontWeight = FontWeight.Bold)
                            }
                        } else if (activeLesson != null) {
                            Button(
                                onClick = {
                                    onMarkLessonComplete(course, activeLesson.id, lessons.size.toLong(), null)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = MidnightNavy),
                                modifier = Modifier.weight(1f).testTag("mark_lesson_complete_button"),
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (activeLesson.id in completedIds) "Completed" else "Mark Lesson Complete", fontWeight = FontWeight.Bold)
                            }
                        }
                        if (progressPct >= 100L || enrollment?.certificateIssued == true) {
                            OutlinedButton(
                                onClick = { showCertificate = true },
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Certificate")
                            }
                        }
                    }
                }
            }
        }

        // Active Lesson Notes & Resources
        if (activeLesson != null) {
            item {
                LuxuryCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Description, contentDescription = null, tint = ChampagneGold)
                            Text("Lesson Notes & PDF Resource", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(activeLesson.description, style = MaterialTheme.typography.bodyMedium)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(activeLesson.notesSummary, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                        }
                        if (activeLesson.resourceLabel.isNotBlank()) {
                            StatusBadge("PDF Study Pack: ${activeLesson.resourceLabel}", RoyalEmerald)
                        }
                    }
                }
            }

            // Interactive Lesson Quiz
            if (activeLesson.quizQuestion.isNotBlank() && activeLesson.quizOptions.size >= 2) {
                item {
                    LuxuryCard(borderColor = ChampagneGold.copy(alpha = 0.5f)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Quiz, contentDescription = null, tint = ChampagneGold)
                                Text("Quick Lesson Quiz", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Text(activeLesson.quizQuestion, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            activeLesson.quizOptions.forEachIndexed { idx, opt ->
                                val selected = selectedQuizOption == idx
                                Surface(
                                    modifier = Modifier.fillMaxWidth().clickable { selectedQuizOption = idx },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) RoyalEmerald.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, if (selected) ChampagneGold else Color.Transparent),
                                ) {
                                    Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                                }
                            }
                            Button(
                                onClick = {
                                    val correct = selectedQuizOption == activeLesson.quizCorrectIndex.toInt()
                                    val score = if (correct) 100L else 50L
                                    quizFeedback = if (correct) "Excellent! 100% — Progress saved." else "Keep practicing! Review the lesson notes and try again."
                                    onMarkLessonComplete(course, activeLesson.id, lessons.size.toLong(), score)
                                },
                                enabled = selectedQuizOption >= 0,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalEmerald, contentColor = Color.White),
                            ) {
                                Text("Submit Quiz Answer")
                            }
                            AnimatedVisibility(visible = quizFeedback != null) {
                                Text(
                                    text = quizFeedback ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if ((quizFeedback ?: "").startsWith("Excellent")) SuccessGreen else WarningAmber,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Lessons Syllabus List
        item {
            Text("Course Curriculum (${lessons.size} Lessons)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        items(lessons.indices.toList(), key = { lessons[it].id }) { idx ->
            val l = lessons[idx]
            val isActive = idx == activeLessonIndex
            val isDone = l.id in completedIds
            LuxuryCard(
                onClick = {
                    activeLessonIndex = idx
                    progress = 0f
                    isPlaying = true
                },
                borderColor = if (isActive) ChampagneGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = if (isDone) SuccessGreen else if (isActive) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(l.title, style = MaterialTheme.typography.titleMedium, fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium)
                        Text("${l.durationMinutes} min • Notes & resources", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Moderated Q&A Section (No unrestricted private DMs!)
        item {
            LuxuryCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.QuestionAnswer, contentDescription = null, tint = ChampagneGold)
                        Column {
                            Text("Moderated Doubt-Solving Q&A", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("No private DMs • Questions reviewed by faculty", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it },
                        placeholder = { Text("Ask a respectful course question...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Button(
                        onClick = {
                            if (questionText.trim().length >= 3) {
                                onSubmitQuestion(questionText.trim())
                                questionText = ""
                            }
                        },
                        enabled = questionText.trim().length >= 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalEmerald, contentColor = Color.White),
                    ) {
                        Text("Submit for Moderation")
                    }
                    qaList.forEach { qa ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Q: ${qa.question}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                if (qa.answer.isNotBlank()) {
                                    Text("A: ${qa.answer}", style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                                } else {
                                    Text("Status: ${qa.status}", style = MaterialTheme.typography.labelSmall, color = WarningAmber)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report Content") },
            text = {
                OutlinedTextField(
                    value = reportReason,
                    onValueChange = { reportReason = it },
                    placeholder = { Text("Describe the concern for Halal Moderation review...") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (reportReason.trim().length >= 3) {
                            onSubmitReport(reportReason.trim())
                            reportReason = ""
                            showReportDialog = false
                        }
                    },
                ) { Text("Submit Report") }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showCertificate) {
        AlertDialog(
            onDismissRequest = { showCertificate = false },
            containerColor = MidnightNavy,
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("Certificate of Completion", color = ChampagneGold, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("APNI HIMMAT RR", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("This certifies that", color = Color(0xFFB4C2D4), style = MaterialTheme.typography.bodySmall)
                    Text(studentName.ifBlank { "Valued Learner" }, color = ChampagneGold, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("has successfully completed", color = Color(0xFFB4C2D4), style = MaterialTheme.typography.bodySmall)
                    Text(course.title, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text("Founded by Ragib Rehan • Halal Approved Curriculum", color = Color(0xFF34D399), style = MaterialTheme.typography.labelSmall)
                }
            },
            confirmButton = {
                Button(onClick = { showCertificate = false }, colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = MidnightNavy)) {
                    Text("Close")
                }
            },
        )
    }
}
