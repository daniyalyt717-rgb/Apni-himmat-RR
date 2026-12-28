package com.example.ui.screens

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.Institution
import com.example.data.model.JobApplication
import com.example.data.model.JobPost
import com.example.data.model.TeacherApplication
import com.example.ui.components.LuxuryCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.statusColorFor
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.WarningAmber

private val HIRING_SUBJECTS = listOf(
    "Urdu", "English", "Arabic", "Mathematics", "Hindi", "AI", "Computer Science", "Video Editing", "Content Creation"
)

@Composable
fun HiringHubScreen(
    defaultName: String,
    defaultEmail: String,
    myTeacherApps: List<TeacherApplication>,
    myInstitutions: List<Institution>,
    myJobs: List<JobPost>,
    receivedJobApps: List<JobApplication>,
    onSubmitTeacherApp: (TeacherApplication) -> Unit,
    onRegisterInstitution: (Institution) -> Unit,
    onCreateJobPost: (Institution, JobPost) -> Unit,
    onUpdateJobAppStatus: (JobApplication, String) -> Unit,
    onOpenJobsMarketplace: () -> Unit,
) {
    var tab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hiring Hub", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Text("Teach With Apni Himmat RR & Institutional Recruitment", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                }
                OutlinedButton(
                    onClick = onOpenJobsMarketplace,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("open_jobs_marketplace_btn"),
                ) {
                    Icon(Icons.Rounded.WorkOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Jobs")
                }
            }
        }

        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Teach With Us") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Institutions") })
        }

        if (tab == 0) {
            TeacherHiringTab(
                defaultName = defaultName,
                defaultEmail = defaultEmail,
                myApps = myTeacherApps,
                onSubmit = onSubmitTeacherApp,
            )
        } else {
            InstitutionHiringTab(
                defaultRepName = defaultName,
                defaultEmail = defaultEmail,
                myInstitutions = myInstitutions,
                myJobs = myJobs,
                receivedApps = receivedJobApps,
                onRegisterInstitution = onRegisterInstitution,
                onCreateJobPost = onCreateJobPost,
                onUpdateJobAppStatus = onUpdateJobAppStatus,
            )
        }
    }
}

@Composable
private fun TeacherHiringTab(
    defaultName: String,
    defaultEmail: String,
    myApps: List<TeacherApplication>,
    onSubmit: (TeacherApplication) -> Unit,
) {
    val context = LocalContext.current
    var fullName by remember { mutableStateOf(defaultName) }
    var email by remember { mutableStateOf(defaultEmail) }
    var phone by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Prefer not to say") }
    var subject by remember { mutableStateOf("Hindi") }
    var qualification by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("2") }
    var classPref by remember { mutableStateOf("Mixed / Online") }
    var languagesText by remember { mutableStateOf("English, Urdu") }
    var bio by remember { mutableStateOf("") }
    var demoUrl by remember { mutableStateOf("") }
    var resumeName by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val name = context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val col = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && col >= 0) cursor.getString(col) else null
            } ?: uri.lastPathSegment ?: "resume.pdf"
            resumeName = name
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = DeepEmerald,
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge("TEACH WITH APNI HIMMAT RR", ChampagneGold)
                    Text("Shape the next generation with dignity", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        "Private resumes & contact details are strictly protected by security rules and never exposed publicly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD5E3E6),
                    )
                }
            }
        }

        if (myApps.isNotEmpty()) {
            item { Text("Your Application Tracker", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(myApps, key = { it.id }) { app ->
                LuxuryCard(borderColor = statusColorFor(app.status).copy(alpha = 0.55f)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${app.subject} Educator", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            StatusBadge(app.status.replace("_", " "), statusColorFor(app.status))
                        }
                        Text("${app.fullName} • ${app.qualification} (${app.experienceYears} yrs)", style = MaterialTheme.typography.bodySmall)
                        if (app.interviewDate.isNotBlank()) {
                            Text("Interview: ${app.interviewDate}", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                        }
                        if (app.adminNotes.isNotBlank()) {
                            Text("Note: ${app.adminNotes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item {
            LuxuryCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.School, contentDescription = null, tint = ChampagneGold)
                        Text("Educator Application Form", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }

                    OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name *") }, modifier = Modifier.fillMaxWidth().testTag("teacher_app_name"))
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = gender, onValueChange = { gender = it }, label = { Text("Gender (Optional, for class handling)") }, modifier = Modifier.fillMaxWidth())

                    Text("Subject Specialization", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HIRING_SUBJECTS) { s ->
                            FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) })
                        }
                    }

                    OutlinedTextField(value = qualification, onValueChange = { qualification = it }, label = { Text("Educational Qualification *") }, placeholder = { Text("e.g., MA Urdu, MS AI, B.Ed") }, modifier = Modifier.fillMaxWidth().testTag("teacher_app_qual"))
                    OutlinedTextField(value = experience, onValueChange = { experience = it.filter(Char::isDigit) }, label = { Text("Years of Teaching Experience") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = classPref, onValueChange = { classPref = it }, label = { Text("Preferred Class-Handling Arrangement") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = languagesText, onValueChange = { languagesText = it }, label = { Text("Languages (comma separated)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = demoUrl, onValueChange = { demoUrl = it }, label = { Text("Demo Teaching Video URL") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Short Teaching Biography") }, minLines = 2, modifier = Modifier.fillMaxWidth())

                    OutlinedButton(
                        onClick = { docPicker.launch(arrayOf("application/pdf", "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document")) },
                        modifier = Modifier.fillMaxWidth().testTag("upload_resume_btn"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.AttachFile, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (resumeName.isBlank()) "Select Resume / CV (PDF or DOC)" else "Attached: $resumeName")
                    }

                    if (validationError != null) {
                        Text(validationError ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }

                    Button(
                        onClick = {
                            if (fullName.trim().length < 2 || !email.contains("@") || qualification.trim().length < 2) {
                                validationError = "Please complete Full Name, valid Email, and Qualification."
                                return@Button
                            }
                            validationError = null
                            onSubmit(
                                TeacherApplication(
                                    fullName = fullName.trim(),
                                    email = email.trim(),
                                    phone = phone.trim(),
                                    gender = gender.trim(),
                                    subject = subject,
                                    qualification = qualification.trim(),
                                    experienceYears = experience.toLongOrNull() ?: 0L,
                                    classPreference = classPref.trim(),
                                    languages = languagesText.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                                    bio = bio.trim(),
                                    demoVideoUrl = demoUrl.trim(),
                                    resumeFileName = resumeName.ifBlank { "not_attached" },
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_teacher_app_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = MidnightNavy),
                    ) {
                        Text("Submit Teaching Application", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun InstitutionHiringTab(
    defaultRepName: String,
    defaultEmail: String,
    myInstitutions: List<Institution>,
    myJobs: List<JobPost>,
    receivedApps: List<JobApplication>,
    onRegisterInstitution: (Institution) -> Unit,
    onCreateJobPost: (Institution, JobPost) -> Unit,
    onUpdateJobAppStatus: (JobApplication, String) -> Unit,
) {
    var instName by remember { mutableStateOf("") }
    var instType by remember { mutableStateOf("College") }
    var email by remember { mutableStateOf(defaultEmail) }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var repName by remember { mutableStateOf(defaultRepName) }
    var description by remember { mutableStateOf("") }

    var jobTitle by remember { mutableStateOf("") }
    var jobSubject by remember { mutableStateOf("AI") }
    var jobLocation by remember { mutableStateOf("Online") }
    var workMode by remember { mutableStateOf("ONLINE") }
    var empType by remember { mutableStateOf("FULL_TIME") }
    var salary by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf("2027-03-31") }
    var jobDesc by remember { mutableStateOf("") }

    val primaryInst = myInstitutions.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = DeepEmerald,
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge("COLLEGE & INSTITUTE RECRUITMENT", ChampagneGold)
                    Text("Hire verified educators responsibly", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        "Institutions must pass Founder verification before their teaching vacancies appear publicly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD5E3E6),
                    )
                }
            }
        }

        if (myInstitutions.isNotEmpty()) {
            item {
                Text("Your Registered Institutions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(myInstitutions, key = { it.id }) { inst ->
                LuxuryCard(borderColor = statusColorFor(inst.status).copy(alpha = 0.6f)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(inst.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            StatusBadge(inst.status.replace("_", " "), statusColorFor(inst.status))
                        }
                        Text("${inst.institutionType} • Rep: ${inst.representativeName}", style = MaterialTheme.typography.bodySmall)
                        if (inst.status != "VERIFIED") {
                            Text("Pending admin verification. Vacancies saved now will stay in review until verified.", style = MaterialTheme.typography.labelSmall, color = WarningAmber)
                        }
                    }
                }
            }

            if (primaryInst != null) {
                item {
                    LuxuryCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Post Teaching Vacancy (${primaryInst.name})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            OutlinedTextField(value = jobTitle, onValueChange = { jobTitle = it }, label = { Text("Job Title *") }, modifier = Modifier.fillMaxWidth())
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(HIRING_SUBJECTS) { s -> FilterChip(selected = jobSubject == s, onClick = { jobSubject = s }, label = { Text(s) }) }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("ONLINE", "OFFLINE", "HYBRID").forEach { m ->
                                    FilterChip(selected = workMode == m, onClick = { workMode = m }, label = { Text(m) })
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("FULL_TIME", "PART_TIME", "CONTRACT").forEach { t ->
                                    FilterChip(selected = empType == t, onClick = { empType = t }, label = { Text(t.replace("_", " ")) })
                                }
                            }
                            OutlinedTextField(value = jobLocation, onValueChange = { jobLocation = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = salary, onValueChange = { salary = it }, label = { Text("Compensation Range (Optional)") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = deadline, onValueChange = { deadline = it }, label = { Text("Application Deadline") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = jobDesc, onValueChange = { jobDesc = it }, label = { Text("Role Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    if (jobTitle.trim().length >= 2) {
                                        onCreateJobPost(
                                            primaryInst,
                                            JobPost(
                                                title = jobTitle.trim(),
                                                subject = jobSubject,
                                                location = jobLocation.trim(),
                                                workMode = workMode,
                                                employmentType = empType,
                                                salaryRange = salary.trim(),
                                                deadline = deadline.trim(),
                                                description = jobDesc.trim(),
                                            ),
                                        )
                                        jobTitle = ""; jobDesc = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalEmerald, contentColor = Color.White),
                            ) {
                                Text(if (primaryInst.status == "VERIFIED") "Publish Vacancy" else "Submit Vacancy for Review")
                            }
                        }
                    }
                }
            }
        }

        if (myJobs.isNotEmpty()) {
            item { Text("Your Posted Vacancies (${myJobs.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(myJobs, key = { it.id }) { j ->
                LuxuryCard {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(j.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${j.subject} • ${j.workMode} • ${j.salaryRange.ifBlank { "Negotiable" }}", style = MaterialTheme.typography.bodySmall)
                        }
                        StatusBadge(j.status, statusColorFor(j.status))
                    }
                }
            }
        }

        if (receivedApps.isNotEmpty()) {
            item { Text("Candidate Applications (${receivedApps.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(receivedApps, key = { it.id }) { app ->
                LuxuryCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(app.applicantName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            StatusBadge(app.status, statusColorFor(app.status))
                        }
                        Text("${app.jobTitle} • ${app.experienceSummary}", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onUpdateJobAppStatus(app, "SHORTLISTED") }) { Text("Shortlist") }
                            OutlinedButton(onClick = { onUpdateJobAppStatus(app, "INTERVIEW") }) { Text("Interview") }
                        }
                    }
                }
            }
        }

        item {
            LuxuryCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Apartment, contentDescription = null, tint = ChampagneGold)
                        Text("Register Institution", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    OutlinedTextField(value = instName, onValueChange = { instName = it }, label = { Text("Institution Name *") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("College", "School", "Academy", "Online Institute").forEach { t ->
                            FilterChip(selected = instType == t, onClick = { instType = t }, label = { Text(t) })
                        }
                    }
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Official Email *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Official Phone") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address / Campus") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = website, onValueChange = { website = it }, label = { Text("Website") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = repName, onValueChange = { repName = it }, label = { Text("Authorized Representative *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Institution Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (instName.trim().length >= 2 && email.contains("@") && repName.trim().length >= 2) {
                                onRegisterInstitution(
                                    Institution(
                                        name = instName.trim(),
                                        institutionType = instType,
                                        email = email.trim(),
                                        phone = phone.trim(),
                                        address = address.trim(),
                                        website = website.trim(),
                                        representativeName = repName.trim(),
                                        description = description.trim(),
                                    )
                                )
                                instName = ""; description = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("register_institution_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = MidnightNavy),
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Submit Institution for Verification", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
