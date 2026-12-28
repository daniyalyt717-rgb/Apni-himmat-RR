package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BrandSettings
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.i18n.AppStrings
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.LuxuryCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalEmerald

@Composable
fun ProfileScreen(
    brand: BrandSettings,
    strings: AppStrings,
    profile: UserProfile?,
    userEmail: String,
    userName: String,
    role: UserRole,
    languageCode: String,
    darkMode: Boolean,
    unreadNotifications: Int,
    onLanguageSelected: (String) -> Unit,
    onDarkModeToggle: (Boolean) -> Unit,
    onOpenTeacherDashboard: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenJobs: () -> Unit,
    onRequestAccountDeletion: () -> Unit,
    onSignOut: () -> Unit,
    isGuestPreview: Boolean = false,
    userId: String = "",
    userBio: String = "",
    founderPhotoBase64: String = "",
    onEditProfile: ((String, String) -> Unit)? = null,
    onOpenFounderAbout: (() -> Unit)? = null,
) {
    var policyDialogTitle by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var editName by remember(userName) { mutableStateOf(profile?.displayName?.ifBlank { userName } ?: userName) }
    var editBio by remember(userBio) { mutableStateOf(userBio) }
    val clipboard = LocalClipboardManager.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            LuxuryCard(borderColor = ChampagneGold.copy(alpha = 0.55f)) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BrandLogoMark(brand = brand, size = 62.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = profile?.displayName?.ifBlank { userName } ?: userName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(userEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            StatusBadge(
                                if (isGuestPreview) "${role.label.uppercase()} • PREVIEW" else role.label.uppercase(),
                                ChampagneGold,
                            )
                        }
                        if (onEditProfile != null) {
                            OutlinedButton(
                                onClick = {
                                    editName = profile?.displayName?.ifBlank { userName } ?: userName
                                    editBio = userBio
                                    showEditProfile = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("edit_profile_button"),
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit Profile", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    if (userBio.isNotBlank()) {
                        Text(userBio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (userId.isNotBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("UNIQUE USER ID", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(userId, style = MaterialTheme.typography.labelLarge, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = ChampagneGold)
                                }
                                OutlinedButton(
                                    onClick = { clipboard.setText(AnnotatedString(userId)) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("copy_user_id_button"),
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy User ID", modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Copy")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dedicated Founder / About — Rehan Foundation portal
        if (onOpenFounderAbout != null) {
            item {
                LuxuryCard(
                    onClick = onOpenFounderAbout,
                    borderColor = ChampagneGold.copy(alpha = 0.6f),
                    modifier = Modifier.testTag("open_founder_about_card"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FounderAvatarMark(photoBase64 = founderPhotoBase64, size = 56.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("REHAN FOUNDATION", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
                            Text("Founder / About — ${brand.founderName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Tap + inside to upload Founder photo & Logo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Role Portals
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (role == UserRole.ADMIN) {
                    Button(
                        onClick = onOpenAdminDashboard,
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("open_admin_dashboard_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = MidnightNavy),
                    ) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Open Founder Control & Brand Settings", fontWeight = FontWeight.Bold)
                    }
                }
                if (role == UserRole.TEACHER || role == UserRole.ADMIN) {
                    Button(
                        onClick = onOpenTeacherDashboard,
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("open_teacher_dashboard_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalEmerald, contentColor = Color.White),
                    ) {
                        Icon(Icons.Rounded.School, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Teacher Studio (Create Courses & Quizzes)", fontWeight = FontWeight.Bold)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.Notifications, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Alerts ($unreadNotifications)")
                    }
                    OutlinedButton(
                        onClick = onOpenJobs,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.WorkOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Job Board")
                    }
                }
            }
        }

        // Theme & Language (true RTL switching!)
        item {
            LuxuryCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = ChampagneGold)
                            Text(strings.darkMode, style = MaterialTheme.typography.titleMedium)
                        }
                        Switch(
                            checked = darkMode,
                            onCheckedChange = onDarkModeToggle,
                            modifier = Modifier.testTag("profile_dark_mode_switch"),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = ChampagneGold)
                        Text("${strings.language} (RTL for اردو / العربية)", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("en" to "English", "ur" to "اردو", "ar" to "العربية", "hi" to "हिन्दी").forEach { (code, label) ->
                            FilterChip(
                                selected = languageCode == code,
                                onClick = { onLanguageSelected(code) },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                modifier = Modifier.weight(1f).testTag("profile_lang_$code"),
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoyalEmerald, selectedLabelColor = Color.White),
                            )
                        }
                    }
                }
            }
        }

        // Play Store Compliance & Governance
        item {
            LuxuryCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Policy, contentDescription = null, tint = ChampagneGold)
                        Text("Policies & Safety", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { policyDialogTitle = "Privacy Policy" }, modifier = Modifier.weight(1f)) { Text("Privacy") }
                        OutlinedButton(onClick = { policyDialogTitle = "Community Guidelines" }, modifier = Modifier.weight(1f)) { Text("Halal Charter") }
                    }
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f)),
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = Color(0xFFEF4444))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (profile?.accountDeletionRequested == true) "Account Deletion Requested" else "Request Account Deletion",
                            color = Color(0xFFEF4444),
                        )
                    }
                }
            }
        }

        item {
            if (isGuestPreview) {
                Button(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("guest_sign_in_cta"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = MidnightNavy),
                ) {
                    Text("Sign in with Google to Sync Cloud Data", fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("sign_out_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.signOut, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.Transparent,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp)) {
                    Text("${brand.appName} • Founded by ${brand.founderName}", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    Text(brand.tagline, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    policyDialogTitle?.let { title ->
        AlertDialog(
            onDismissRequest = { policyDialogTitle = null },
            title = { Text(title) },
            text = {
                Text(
                    if (title == "Privacy Policy")
                        "Apni Himmat RR uses Google Sign-In and Firestore security rules so private profiles, resumes, and institution documents are accessible strictly to their owners and verified administrators. Zero third-party ads are displayed."
                    else
                        "All published courses pass our mandatory 8-point Halal Content Review: respectful language, appropriate visuals & audio, educational accuracy, no vulgar content, no misleading claims, no spam, and no harmful material. Private unrestricted student-teacher messaging is disabled in favor of moderated Q&A."
                )
            },
            confirmButton = { TextButton(onClick = { policyDialogTitle = null }) { Text("Close") } },
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Request Account Deletion?") },
            text = { Text("This flags your account for permanent removal by the Apni Himmat RR administration team.") },
            confirmButton = {
                Button(
                    onClick = {
                        onRequestAccountDeletion()
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626), contentColor = Color.White),
                ) { Text("Confirm Request") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } },
        )
    }

    if (showEditProfile && onEditProfile != null) {
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text("Edit Profile Details") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = editBio,
                        onValueChange = { editBio = it },
                        label = { Text("Short Bio") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEditProfile(editName.trim().ifBlank { userName }, editBio.trim())
                        showEditProfile = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalEmerald, contentColor = Color.White),
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditProfile = false }) { Text("Cancel") } },
        )
    }
}
