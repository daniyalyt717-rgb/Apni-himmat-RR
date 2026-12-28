package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.model.JobApplication
import com.example.data.model.JobPost
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LuxuryCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.statusColorFor
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.SuccessGreen

@Composable
fun JobMarketplaceScreen(
    jobs: List<JobPost>,
    myJobApps: List<JobApplication>,
    userName: String,
    userEmail: String,
    onApplyJob: (JobPost, String, String, String, String, String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    var search by remember { mutableStateOf("") }
    var modeFilter by remember { mutableStateOf("ALL") }
    var selectedJobForApply by remember { mutableStateOf<JobPost?>(null) }
    var expSummary by remember { mutableStateOf("") }
    var coverNote by remember { mutableStateOf("") }
    val appliedJobIds = remember(myJobApps) { myJobApps.map { it.jobId }.toSet() }

    val filtered = remember(jobs, search, modeFilter) {
        jobs.filter { j ->
            val modeOk = modeFilter == "ALL" || j.workMode == modeFilter
            val searchOk = search.isBlank() ||
                j.title.contains(search, ignoreCase = true) ||
                j.subject.contains(search, ignoreCase = true) ||
                j.location.contains(search, ignoreCase = true) ||
                j.institutionName.contains(search, ignoreCase = true)
            modeOk && searchOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("Find Teaching Jobs", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Verified institutions & safe recruitment", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                }
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search subject, school, or location...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search jobs") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("jobs_search_input"),
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("ALL", "ONLINE", "OFFLINE", "HYBRID")) { mode ->
                    FilterChip(
                        selected = modeFilter == mode,
                        onClick = { modeFilter = mode },
                        label = { Text(if (mode == "ALL") "All Modes" else mode) },
                    )
                }
            }
        }

        if (myJobApps.isNotEmpty()) {
            item { Text("Your Job Applications (${myJobApps.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(myJobApps, key = { "my_${it.id}" }) { app ->
                LuxuryCard(borderColor = statusColorFor(app.status).copy(alpha = 0.5f)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.jobTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(app.institutionName, style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                        }
                        StatusBadge(app.status, statusColorFor(app.status))
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.WorkOutline,
                    title = "No matching vacancies",
                    message = "Check back soon or adjust your subject and work-mode filters.",
                )
            }
        } else {
            items(filtered, key = { it.id }) { job ->
                val alreadyApplied = job.id in appliedJobIds
                LuxuryCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Verified, contentDescription = "Verified institution", tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                Text(job.institutionName, style = MaterialTheme.typography.labelLarge, color = SuccessGreen)
                            }
                            StatusBadge(job.workMode, RoyalEmerald)
                        }
                        Text(job.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            StatusBadge(job.subject, ChampagneGold)
                            Text(job.employmentType.replace("_", " "), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (job.location.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(job.location, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(job.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(job.salaryRange.ifBlank { "Competitive" }, style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                                if (job.deadline.isNotBlank()) {
                                    Text("Deadline: ${job.deadline}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Button(
                                onClick = { selectedJobForApply = job },
                                enabled = !alreadyApplied,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = MidnightNavy),
                            ) {
                                Text(if (alreadyApplied) "Applied" else "Apply Now", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    selectedJobForApply?.let { job ->
        AlertDialog(
            onDismissRequest = { selectedJobForApply = null },
            title = { Text("Apply: ${job.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Apartment, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                        Text(job.institutionName, style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedTextField(
                        value = expSummary,
                        onValueChange = { expSummary = it },
                        label = { Text("Teaching Experience Summary *") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = coverNote,
                        onValueChange = { coverNote = it },
                        label = { Text("Cover Note (Moderated)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onApplyJob(job, userName, userEmail, expSummary.ifBlank { "Educator" }, "attached_profile_cv.pdf", coverNote)
                        expSummary = ""; coverNote = ""
                        selectedJobForApply = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalEmerald, contentColor = Color.White),
                ) { Text("Submit Application") }
            },
            dismissButton = {
                TextButton(onClick = { selectedJobForApply = null }) { Text("Cancel") }
            },
        )
    }
}
