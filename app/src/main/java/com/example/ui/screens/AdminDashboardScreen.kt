package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminAuditLog
import com.example.data.model.BrandSettings
import com.example.data.model.Category
import com.example.data.model.ContentReport
import com.example.data.model.Course
import com.example.data.model.Institution
import com.example.data.model.JobPost
import com.example.data.model.TeacherApplication
import com.example.data.model.UserProfile
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.LuxuryCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.statusColorFor
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import java.io.ByteArrayOutputStream

private val HALAL_CHECKLIST_ITEMS = listOf(
    "1. Respectful educational language",
    "2. Appropriate visuals",
    "3. Appropriate audio",
    "4. Educational accuracy",
    "5. No vulgar or inappropriate material",
    "6. No misleading claims",
    "7. No external spam",
    "8. No harmful or prohibited content",
)

@Composable
fun AdminDashboardScreen(
    brand: BrandSettings,
    users: List<UserProfile>,
    allCourses: List<Course>,
    teacherApps: List<TeacherApplication>,
    institutions: List<Institution>,
    jobs: List<JobPost>,
    categories: List<Category>,
    reports: List<ContentReport>,
    auditLogs: List<AdminAuditLog>,
    onSeedStarterCatalog: () -> Unit,
    onSubmitHalalReview: (Course, List<Boolean>, Boolean, String) -> Unit,
    onUpdateTeacherApp: (TeacherApplication, String, String, String) -> Unit,
    onUpdateInstitutionStatus: (Institution, String) -> Unit,
    onUpdateJobStatus: (String, String) -> Unit,
    onToggleCategory: (String, Boolean, Boolean, Boolean) -> Unit,
    onSaveBrandSettings: (BrandSettings) -> Unit,
    onPostAnnouncement: (String, String, String) -> Unit,
    onResolveReport: (String, String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Halal Queue", "Teachers", "Institutions", "Categories", "Brand Logo", "Logs & Alerts")

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
            Column {
                Text("Founder Control Center", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Ragib Rehan • Server-Verified Admin Access", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
            }
        }

        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(selected = tab == idx, onClick = { tab = idx }, text = { Text(label) })
            }
        }

        when (tab) {
            0 -> AdminOverviewTab(users, allCourses, teacherApps, institutions, jobs, reports, onSeedStarterCatalog)
            1 -> AdminHalalQueueTab(allCourses, onSubmitHalalReview)
            2 -> AdminTeachersTab(teacherApps, onUpdateTeacherApp)
            3 -> AdminInstitutionsJobsTab(institutions, jobs, onUpdateInstitutionStatus, onUpdateJobStatus)
            4 -> AdminCategoriesTab(categories, onToggleCategory)
            5 -> AdminBrandSettingsTab(brand, onSaveBrandSettings)
            else -> AdminLogsAndAnnouncementsTab(reports, auditLogs, onPostAnnouncement, onResolveReport)
        }
    }
}

@Composable
private fun AdminOverviewTab(
    users: List<UserProfile>,
    courses: List<Course>,
    apps: List<TeacherApplication>,
    institutions: List<Institution>,
    jobs: List<JobPost>,
    reports: List<ContentReport>,
    onSeedStarterCatalog: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = DeepEmerald,
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cloud Database Sync", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        "Populate all 9 categories (including Hindi Coming Soon), flagship AI courses, lessons, verified institutions, and announcements into Firestore.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD5E3E6),
                    )
                    Button(
                        onClick = onSeedStarterCatalog,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = MidnightNavy),
                        modifier = Modifier.testTag("admin_seed_catalog_btn"),
                    ) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Seed Starter Catalog to Cloud", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("Users", users.size.toString(), ChampagneGold, Modifier.weight(1f))
                    KpiCard("Courses", courses.size.toString(), SuccessGreen, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("Pending Halal", courses.count { it.status == "PENDING_HALAL_REVIEW" }.toString(), WarningAmber, Modifier.weight(1f))
                    KpiCard("Teacher Apps", apps.size.toString(), ChampagneGold, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("Institutions", institutions.size.toString(), RoyalEmerald, Modifier.weight(1f))
                    KpiCard("Open Reports", reports.count { it.status == "OPEN" }.toString(), Color(0xFFEF4444), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("Active Jobs", jobs.count { it.status == "PUBLISHED" }.toString(), SuccessGreen, Modifier.weight(1f))
                    KpiCard("Pending Inst.", institutions.count { it.status == "PENDING_VERIFICATION" }.toString(), WarningAmber, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    LuxuryCard(modifier = modifier, borderColor = color.copy(alpha = 0.45f)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(value, style = MaterialTheme.typography.displayMedium, color = color, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AdminHalalQueueTab(
    courses: List<Course>,
    onSubmitHalalReview: (Course, List<Boolean>, Boolean, String) -> Unit,
) {
    val pending = remember(courses) { courses.filter { it.status == "PENDING_HALAL_REVIEW" } }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (pending.isEmpty()) {
            item {
                LuxuryCard {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Halal Review Queue is Clear", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("All submitted courses have been reviewed.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(pending, key = { it.id }) { course ->
                val checks = remember(course.id) { mutableStateListOf(false, false, false, false, false, false, false, false) }
                var notes by remember(course.id) { mutableStateOf("") }
                val allPassed = checks.all { it }
                LuxuryCard(borderColor = WarningAmber.copy(alpha = 0.6f)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(course.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("${course.teacherName} • ${course.categoryName}", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                        Text("Mandatory 8-Point Halal Review Checklist:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        HALAL_CHECKLIST_ITEMS.forEachIndexed { idx, label ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Checkbox(checked = checks[idx], onCheckedChange = { checks[idx] = it })
                                Text(label, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Reviewer Notes") }, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onSubmitHalalReview(course, checks.toList(), true, notes) },
                                enabled = allPassed,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = MidnightNavy),
                            ) { Text("Approve & Publish", fontWeight = FontWeight.Bold) }
                            OutlinedButton(
                                onClick = { onSubmitHalalReview(course, checks.toList(), false, notes) },
                                modifier = Modifier.weight(1f),
                            ) { Text("Reject") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTeachersTab(
    apps: List<TeacherApplication>,
    onUpdateTeacherApp: (TeacherApplication, String, String, String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (apps.isEmpty()) {
            item { Text("No teacher applications submitted yet.", style = MaterialTheme.typography.bodyMedium) }
        }
        items(apps, key = { it.id }) { app ->
            var notes by remember(app.id) { mutableStateOf(app.adminNotes) }
            var interview by remember(app.id) { mutableStateOf(app.interviewDate) }
            LuxuryCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${app.subject} • ${app.qualification} (${app.experienceYears} yrs)", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                            Text("CV: ${app.resumeFileName}", style = MaterialTheme.typography.labelSmall)
                        }
                        StatusBadge(app.status, statusColorFor(app.status))
                    }
                    OutlinedTextField(value = interview, onValueChange = { interview = it }, label = { Text("Interview Date/Time") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Admin Notes") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onUpdateTeacherApp(app, "SHORTLISTED", notes, interview) }, modifier = Modifier.weight(1f)) { Text("Shortlist") }
                        Button(onClick = { onUpdateTeacherApp(app, "APPROVED", notes, interview) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = MidnightNavy)) { Text("Approve") }
                        OutlinedButton(onClick = { onUpdateTeacherApp(app, "REJECTED", notes, interview) }, modifier = Modifier.weight(1f)) { Text("Reject") }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminInstitutionsJobsTab(
    institutions: List<Institution>,
    jobs: List<JobPost>,
    onUpdateInstitutionStatus: (Institution, String) -> Unit,
    onUpdateJobStatus: (String, String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Text("Institutions (${institutions.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(institutions, key = { it.id }) { inst ->
            LuxuryCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(inst.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        StatusBadge(inst.status, statusColorFor(inst.status))
                    }
                    Text("${inst.institutionType} • ${inst.email}", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onUpdateInstitutionStatus(inst, "VERIFIED") }, colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = MidnightNavy)) { Text("Verify") }
                        OutlinedButton(onClick = { onUpdateInstitutionStatus(inst, "SUSPENDED") }) { Text("Suspend") }
                    }
                }
            }
        }
        item { Text("Job Vacancies (${jobs.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(jobs, key = { "job_${it.id}" }) { j ->
            LuxuryCard {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(j.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${j.institutionName} • ${j.status}", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { onUpdateJobStatus(j.id, if (j.status == "SUSPENDED") "PUBLISHED" else "SUSPENDED") }) {
                            Text(if (j.status == "SUSPENDED") "Restore" else "Suspend")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCategoriesTab(
    categories: List<Category>,
    onToggleCategory: (String, Boolean, Boolean, Boolean) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                "Control category visibility, Coming Soon badges, and Hindi availability independently without editing source code.",
                style = MaterialTheme.typography.bodySmall,
                color = ChampagneGold,
            )
        }
        items(categories, key = { it.id }) { cat ->
            LuxuryCard(borderColor = if (cat.id == "hindi") WarningAmber.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(cat.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (cat.comingSoon) StatusBadge("COMING SOON", WarningAmber)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Enabled", style = MaterialTheme.typography.labelLarge)
                        Switch(checked = cat.enabled, onCheckedChange = { onToggleCategory(cat.id, it, cat.comingSoon, cat.hiringOpen) })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Coming Soon Badge", style = MaterialTheme.typography.labelLarge)
                        Switch(checked = cat.comingSoon, onCheckedChange = { onToggleCategory(cat.id, cat.enabled, it, cat.hiringOpen) })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Teacher Hiring Open", style = MaterialTheme.typography.labelLarge)
                        Switch(checked = cat.hiringOpen, onCheckedChange = { onToggleCategory(cat.id, cat.enabled, cat.comingSoon, it) })
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBrandSettingsTab(
    brand: BrandSettings,
    onSaveBrandSettings: (BrandSettings) -> Unit,
) {
    val context = LocalContext.current
    var appName by remember(brand.appName) { mutableStateOf(brand.appName) }
    var tagline by remember(brand.tagline) { mutableStateOf(brand.tagline) }
    var founderName by remember(brand.founderName) { mutableStateOf(brand.founderName) }
    var logoBase64 by remember(brand.logoBase64) { mutableStateOf(brand.logoBase64) }
    var primaryHex by remember(brand.primaryHex) { mutableStateOf(brand.primaryHex) }
    var accentHex by remember(brand.accentHex) { mutableStateOf(brand.accentHex) }
    var navyHex by remember(brand.navyHex) { mutableStateOf(brand.navyHex) }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val decoded = BitmapFactory.decodeStream(stream)
                    if (decoded != null) {
                        val scaled = Bitmap.createScaledBitmap(decoded, 256, 256, true)
                        val out = ByteArrayOutputStream()
                        scaled.compress(Bitmap.CompressFormat.PNG, 90, out)
                        logoBase64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            LuxuryCard(borderColor = ChampagneGold.copy(alpha = 0.6f)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    BrandLogoMark(brand = brand.copy(logoBase64 = logoBase64, appName = appName), size = 96.dp)
                    Text("Live RR Logo Preview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Uploaded logo automatically updates Splash, Login, Header, Sidebar & Profile across devices.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = MidnightNavy),
                            modifier = Modifier.testTag("upload_official_logo_btn"),
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Upload Official RR Logo")
                        }
                        if (logoBase64.isNotBlank()) {
                            OutlinedButton(onClick = { logoBase64 = "" }) { Text("Reset") }
                        }
                    }
                }
            }
        }
        item {
            LuxuryCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = appName, onValueChange = { appName = it }, label = { Text("Application Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Brand Tagline") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = founderName, onValueChange = { founderName = it }, label = { Text("Founder Name") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = primaryHex, onValueChange = { primaryHex = it }, label = { Text("Emerald Hex") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = accentHex, onValueChange = { accentHex = it }, label = { Text("Gold Hex") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = navyHex, onValueChange = { navyHex = it }, label = { Text("Midnight Navy Hex") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onSaveBrandSettings(
                                BrandSettings(
                                    appName = appName,
                                    tagline = tagline,
                                    founderName = founderName,
                                    logoBase64 = logoBase64,
                                    primaryHex = primaryHex,
                                    accentHex = accentHex,
                                    navyHex = navyHex,
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_brand_settings_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalEmerald, contentColor = Color.White),
                    ) {
                        Text("Save Brand Settings to Cloud", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminLogsAndAnnouncementsTab(
    reports: List<ContentReport>,
    auditLogs: List<AdminAuditLog>,
    onPostAnnouncement: (String, String, String) -> Unit,
    onResolveReport: (String, String) -> Unit,
) {
    var annTitle by remember { mutableStateOf("") }
    var annBody by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            LuxuryCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Broadcast Announcement", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = annTitle, onValueChange = { annTitle = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = annBody, onValueChange = { annBody = it }, label = { Text("Message") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (annTitle.trim().length >= 2 && annBody.trim().length >= 2) {
                                onPostAnnouncement(annTitle.trim(), annBody.trim(), "All Users")
                                annTitle = ""; annBody = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = MidnightNavy),
                    ) { Text("Send Announcement", fontWeight = FontWeight.Bold) }
                }
            }
        }
        item { Text("Content Reports (${reports.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(reports, key = { it.id }) { rep ->
            LuxuryCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(rep.targetTitle.ifBlank { rep.targetType }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        StatusBadge(rep.status, statusColorFor(rep.status))
                    }
                    Text(rep.reason, style = MaterialTheme.typography.bodySmall)
                    if (rep.status != "RESOLVED") {
                        OutlinedButton(onClick = { onResolveReport(rep.id, "RESOLVED") }) { Text("Mark Resolved") }
                    }
                }
            }
        }
        item { Text("Admin Audit Logs (${auditLogs.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(auditLogs.take(20), key = { it.id }) { log ->
            LuxuryCard {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(log.action, style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                    Text("${log.targetType}: ${log.targetId} • ${log.details}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
