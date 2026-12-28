package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Bookmark
import com.example.data.model.Course
import com.example.data.model.Enrollment
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LuxuryCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.SuccessGreen

@Composable
fun MyLearningScreen(
    courses: List<Course>,
    enrollments: List<Enrollment>,
    bookmarks: List<Bookmark>,
    onOpenCourse: (Course) -> Unit,
    onBrowseCourses: () -> Unit,
) {
    var tab by remember { mutableIntStateOf(0) }
    val certificates = remember(enrollments) { enrollments.filter { it.certificateIssued || it.progressPercent >= 100L } }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("My Learning", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text("Track progress, bookmarks, quizzes & certificates", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
        }

        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Enrolled (${enrollments.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Saved (${bookmarks.size})") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Awards (${certificates.size})") })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (tab) {
                0 -> {
                    if (enrollments.isEmpty()) {
                        item {
                            EmptyStateView(
                                icon = Icons.Rounded.School,
                                title = "Begin your learning journey",
                                message = "Enroll in any halal-approved course to track lessons, quiz results, and certificates.",
                                action = {
                                    Button(
                                        onClick = onBrowseCourses,
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalEmerald, contentColor = Color.White),
                                    ) { Text("Explore Courses") }
                                },
                            )
                        }
                    } else {
                        items(enrollments, key = { it.courseId }) { enr ->
                            val course = courses.firstOrNull { it.id == enr.courseId }
                            LuxuryCard(onClick = { course?.let(onOpenCourse) }) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(enr.courseTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        StatusBadge("${enr.progressPercent}%", if (enr.progressPercent >= 100) SuccessGreen else ChampagneGold)
                                    }
                                    LinearProgressIndicator(
                                        progress = { (enr.progressPercent / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                                        color = if (enr.progressPercent >= 100) SuccessGreen else ChampagneGold,
                                    )
                                    Text(
                                        text = "${enr.completedLessonIds.size}/${enr.totalLessons} lessons • Best quiz: ${enr.quizScore}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (bookmarks.isEmpty()) {
                        item {
                            EmptyStateView(
                                icon = Icons.Rounded.Bookmark,
                                title = "No saved courses yet",
                                message = "Tap the bookmark icon on any course to save it for quick access.",
                            )
                        }
                    } else {
                        items(bookmarks, key = { it.courseId }) { bm ->
                            val course = courses.firstOrNull { it.id == bm.courseId }
                            LuxuryCard(onClick = { course?.let(onOpenCourse) }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = ChampagneGold)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(bm.courseTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(bm.categoryName.ifBlank { "Saved Course" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (certificates.isEmpty()) {
                        item {
                            EmptyStateView(
                                icon = Icons.Rounded.WorkspacePremium,
                                title = "No certificates earned yet",
                                message = "Complete 100% of a course's lessons to unlock your verified Apni Himmat RR certificate.",
                            )
                        }
                    } else {
                        items(certificates, key = { it.courseId }) { enr ->
                            val course = courses.firstOrNull { it.id == enr.courseId }
                            LuxuryCard(
                                onClick = { course?.let(onOpenCourse) },
                                borderColor = ChampagneGold.copy(alpha = 0.7f),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(36.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(enr.courseTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Certificate Issued • Quiz Score ${enr.quizScore}%", style = MaterialTheme.typography.labelMedium, color = SuccessGreen)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
