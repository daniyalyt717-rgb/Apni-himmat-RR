package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Category
import com.example.data.model.Course
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LuxuryCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.statusColorFor
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.WarningAmber

@Composable
fun TeacherDashboardScreen(
    teacherName: String,
    categories: List<Category>,
    myCourses: List<Course>,
    onCreateCourse: (title: String, subtitle: String, desc: String, catId: String, catName: String, level: String, lang: String, duration: String) -> Unit,
    onAddLesson: (Course, String, String, String, String, String, Long, String, List<String>, Long) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCat by remember(categories) { mutableStateOf(categories.firstOrNull { !it.comingSoon } ?: categories.firstOrNull()) }
    var level by remember { mutableStateOf("Beginner") }
    var language by remember { mutableStateOf("English / Urdu") }
    var duration by remember { mutableStateOf("6 Lessons • 3 hrs") }

    var lessonTarget by remember { mutableStateOf<Course?>(null) }
    var lTitle by remember { mutableStateOf("") }
    var lDesc by remember { mutableStateOf("") }
    var lVideoUrl by remember { mutableStateOf("") }
    var lNotes by remember { mutableStateOf("") }
    var lPdf by remember { mutableStateOf("") }
    var lMinutes by remember { mutableStateOf("18") }
    var lQuizQ by remember { mutableStateOf("") }
    var lQuizOpts by remember { mutableStateOf("Option A, Option B, Option C") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("Teacher Studio", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Welcome, $teacherName", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = DeepEmerald,
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = ChampagneGold)
                    Column {
                        Text("Mandatory Halal Content Review", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(
                            "Every new course defaults to PENDING_HALAL_REVIEW. Only authorized admins can approve and publish.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD5E3E6),
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LuxuryCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${myCourses.size}", style = MaterialTheme.typography.headlineMedium, color = ChampagneGold, fontWeight = FontWeight.Bold)
                        Text("My Courses", style = MaterialTheme.typography.labelSmall)
                    }
                }
                LuxuryCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${myCourses.count { it.status == "PENDING_HALAL_REVIEW" }}", style = MaterialTheme.typography.headlineMedium, color = WarningAmber, fontWeight = FontWeight.Bold)
                        Text("In Review", style = MaterialTheme.typography.labelSmall)
                    }
                }
                LuxuryCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${myCourses.count { it.status == "PUBLISHED" }}", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                        Text("Published", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        item {
            LuxuryCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Create Course Draft", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Course Title *") }, modifier = Modifier.fillMaxWidth().testTag("teacher_course_title"))
                    OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Subtitle") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Course Overview & Outcomes") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories.filter { !it.comingSoon }, key = { it.id }) { cat ->
                            FilterChip(selected = selectedCat?.id == cat.id, onClick = { selectedCat = cat }, label = { Text(cat.name) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = level, onValueChange = { level = it }, label = { Text("Level") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = language, onValueChange = { language = it }, label = { Text("Language") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration Label") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            val cat = selectedCat
                            if (title.trim().length >= 2 && cat != null) {
                                onCreateCourse(title.trim(), subtitle.trim(), description.trim(), cat.id, cat.name, level.trim(), language.trim(), duration.trim())
                                title = ""; subtitle = ""; description = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_course_review_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = MidnightNavy),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Text("Submit for Halal Review", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (myCourses.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.Add,
                    title = "No courses submitted yet",
                    message = "Draft your first halal-compliant course above to send it to the Founder Review Queue.",
                )
            }
        } else {
            item { Text("Your Courses", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
            items(myCourses, key = { it.id }) { c ->
                LuxuryCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(c.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            StatusBadge(c.status.replace("_", " "), statusColorFor(c.status))
                        }
                        Text("${c.categoryName} • ${c.lessonCount} lessons", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (c.rejectionReason.isNotBlank()) {
                            Text("Reviewer Note: ${c.rejectionReason}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFEF4444))
                        }
                        OutlinedButton(onClick = { lessonTarget = c }, shape = RoundedCornerShape(10.dp)) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Text("Add Lesson / Quiz")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    lessonTarget?.let { course ->
        AlertDialog(
            onDismissRequest = { lessonTarget = null },
            title = { Text("Add Lesson to ${course.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = lTitle, onValueChange = { lTitle = it }, label = { Text("Lesson Title *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = lDesc, onValueChange = { lDesc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = lVideoUrl, onValueChange = { lVideoUrl = it }, label = { Text("Video Stream URL") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = lNotes, onValueChange = { lNotes = it }, label = { Text("Notes Summary") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = lPdf, onValueChange = { lPdf = it }, label = { Text("PDF Resource Filename") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = lMinutes, onValueChange = { lMinutes = it.filter(Char::isDigit) }, label = { Text("Duration (minutes)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = lQuizQ, onValueChange = { lQuizQ = it }, label = { Text("Optional Quiz Question") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = lQuizOpts, onValueChange = { lQuizOpts = it }, label = { Text("Quiz Options (comma separated)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (lTitle.trim().length >= 2) {
                            onAddLesson(
                                course,
                                lTitle.trim(),
                                lDesc.trim(),
                                lVideoUrl.trim(),
                                lNotes.trim(),
                                lPdf.trim(),
                                lMinutes.toLongOrNull() ?: 15L,
                                lQuizQ.trim(),
                                lQuizOpts.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                                0L,
                            )
                            lTitle = ""; lDesc = ""; lNotes = ""; lPdf = ""; lQuizQ = ""
                            lessonTarget = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalEmerald, contentColor = Color.White),
                ) { Text("Save Lesson") }
            },
            dismissButton = { TextButton(onClick = { lessonTarget = null }) { Text("Cancel") } },
        )
    }
}
