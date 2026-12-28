package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.AppScreen
import com.example.PrimaryTab
import com.example.data.model.AdminAuditLog
import com.example.data.model.Announcement
import com.example.data.model.Bookmark
import com.example.data.model.ContentReport
import com.example.data.model.Course
import com.example.data.model.Enrollment
import com.example.data.model.Institution
import com.example.data.model.JobApplication
import com.example.data.model.JobPost
import com.example.data.model.Lesson
import com.example.data.model.ModeratedQA
import com.example.data.model.NotificationItem
import com.example.data.model.TeacherApplication
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.seed.StarterCatalog
import com.example.i18n.stringsFor
import com.example.ui.components.BrandLogoMark
import com.example.ui.theme.ApniHimmatRRTheme
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalEmerald
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay
import java.util.UUID

/**
 * Fully local, zero-Firestore interactive preview shell for exploring every screen,
 * dashboard, theme, RTL language, and workflow before signing in with Google.
 */
@Composable
fun GuestPreviewAppShell(
    languageCode: String,
    darkMode: Boolean,
    onLanguageSelected: (String) -> Unit,
    onDarkModeToggle: (Boolean) -> Unit,
    onExitGuestToSignIn: () -> Unit,
    founderPhotoBase64: String = "",
    customLogoBase64: String = "",
    userId: String = "AHRR-PREVIEW",
    displayName: String = "Guest Explorer",
    userBio: String = "",
    onFounderPhotoUpdated: (String) -> Unit = {},
    onAppLogoUpdated: (String) -> Unit = {},
    onEditProfile: (String, String) -> Unit = { _, _ -> },
) {
    var brand by remember { mutableStateOf(StarterCatalog.defaultBrand.copy(logoBase64 = customLogoBase64)) }
    androidx.compose.runtime.LaunchedEffect(customLogoBase64) {
        if (customLogoBase64.isNotBlank()) brand = brand.copy(logoBase64 = customLogoBase64)
        else brand = brand.copy(logoBase64 = "")
    }
    var categories by remember { mutableStateOf(StarterCatalog.categories) }
    var allCourses by remember {
        mutableStateOf(StarterCatalog.courses + StarterCatalog.previewPendingHalalCourses)
    }
    var customLessons by remember { mutableStateOf<Map<String, List<Lesson>>>(emptyMap()) }
    var qaByCourse by remember { mutableStateOf<Map<String, List<ModeratedQA>>>(emptyMap()) }
    var enrollments by remember { mutableStateOf(StarterCatalog.previewEnrollments) }
    var bookmarks by remember { mutableStateOf(StarterCatalog.previewBookmarks) }
    var notifications by remember { mutableStateOf(StarterCatalog.previewNotifications) }
    var announcements by remember { mutableStateOf(StarterCatalog.announcements) }
    var teacherApps by remember { mutableStateOf(StarterCatalog.previewTeacherApplications) }
    var institutions by remember {
        mutableStateOf(StarterCatalog.institutions + StarterCatalog.previewPendingInstitutions)
    }
    var jobs by remember { mutableStateOf(StarterCatalog.jobPosts) }
    var jobApps by remember { mutableStateOf<List<JobApplication>>(emptyList()) }
    var reports by remember { mutableStateOf<List<ContentReport>>(emptyList()) }
    var auditLogs by remember {
        mutableStateOf(
            listOf(
                AdminAuditLog(
                    id = "log_preview_1",
                    actorId = "preview",
                    actorEmail = "guest-preview@local",
                    action = "PREVIEW_MODE_READY",
                    targetType = "SYSTEM",
                    targetId = "catalog",
                    details = "Starter catalog pre-loaded locally for exploration.",
                )
            )
        )
    }

    val previewUsers = remember(languageCode, darkMode) {
        listOf(
            UserProfile(
                id = "guest_preview",
                userId = "guest_preview",
                displayName = "Guest Explorer",
                email = "Preview Mode (Not Signed In)",
                role = "ADMIN",
                preferredLanguage = languageCode,
                darkMode = darkMode,
            ),
            UserProfile(
                id = "faculty_urdu",
                userId = "faculty_urdu",
                displayName = "Ustad Ahmad Siddiqui",
                email = "urdu.faculty@apnihimmatrr.edu",
                role = "TEACHER",
                preferredLanguage = "ur",
            ),
            UserProfile(
                id = "faculty_english",
                userId = "faculty_english",
                displayName = "Prof. Mariam Hasan",
                email = "english.faculty@apnihimmatrr.edu",
                role = "TEACHER",
                preferredLanguage = "en",
            ),
        )
    }

    val publishedCourses = remember(allCourses) {
        allCourses.filter { it.status == "PUBLISHED" && it.halalApproved }
    }
    val publishedJobs = remember(jobs) { jobs.filter { it.status == "PUBLISHED" } }
    val unreadCount = remember(notifications) { notifications.count { !it.read } }
    val strings = remember(languageCode) { stringsFor(languageCode) }

    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Tab(PrimaryTab.HOME)) }
    var courseCategoryFilter by remember { mutableStateOf<String?>(null) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    fun showPreviewToast(msg: String) {
        statusMsg = msg
    }

    fun appendAudit(action: String, targetType: String, targetId: String, details: String) {
        val entry = AdminAuditLog(
            id = "log_${UUID.randomUUID().toString().take(8)}",
            actorId = "guest_preview",
            actorEmail = "preview@local",
            action = action,
            targetType = targetType,
            targetId = targetId,
            details = details,
        )
        auditLogs = listOf(entry) + auditLogs
    }

    LaunchedEffect(statusMsg) {
        if (statusMsg != null) {
            delay(3600L)
            statusMsg = null
        }
    }

    ApniHimmatRRTheme(
        darkTheme = darkMode,
        languageCode = languageCode,
        brandPrimaryHex = brand.primaryHex,
        brandAccentHex = brand.accentHex,
        brandNavyHex = brand.navyHex,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 840.dp
            val activeTab = (currentScreen as? AppScreen.Tab)?.tab

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    Column {
                        // Top preview banner letting the user sign in anytime
                        Surface(
                            color = RoyalEmerald,
                            contentColor = Color.White,
                            border = BorderStroke(0.5.dp, ChampagneGold.copy(alpha = 0.45f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = "PREVIEW MODE • Sample data loaded locally",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                    )
                                }
                                TextButton(
                                    onClick = onExitGuestToSignIn,
                                    modifier = Modifier.testTag("preview_banner_sign_in"),
                                ) {
                                    Icon(Icons.Rounded.Login, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Sign In", color = ChampagneGold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    BrandLogoMark(brand = brand, size = 36.dp)
                                    Column {
                                        Text(
                                            text = brand.appName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = strings.foundedBy,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChampagneGold,
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { currentScreen = AppScreen.FounderAbout },
                                        modifier = Modifier.testTag("topbar_founder_button"),
                                    ) {
                                        FounderAvatarMark(photoBase64 = founderPhotoBase64, size = 30.dp)
                                    }
                                    IconButton(
                                        onClick = { currentScreen = AppScreen.AiMasterclass },
                                        modifier = Modifier.testTag("topbar_ai_button"),
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = "AI Mastering Class", tint = ChampagneGold)
                                    }
                                    IconButton(
                                        onClick = { currentScreen = AppScreen.Notifications },
                                        modifier = Modifier.testTag("topbar_notifications_button"),
                                    ) {
                                        BadgedBox(
                                            badge = {
                                                if (unreadCount > 0) {
                                                    Badge { Text("$unreadCount") }
                                                }
                                            },
                                        ) {
                                            Icon(Icons.Rounded.Notifications, contentDescription = "Notifications")
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                bottomBar = {
                    if (!isExpanded) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            PrimaryTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                val label = when (tab) {
                                    PrimaryTab.HOME -> strings.navHome
                                    PrimaryTab.LEARN -> strings.navLearn
                                    PrimaryTab.HIRING -> strings.navHiring
                                    PrimaryTab.MY_LEARNING -> strings.navMyLearning
                                    PrimaryTab.PROFILE -> strings.navProfile
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (tab == PrimaryTab.LEARN) courseCategoryFilter = null
                                        currentScreen = AppScreen.Tab(tab)
                                    },
                                    icon = { Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = label) },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_${tab.route}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (isExpanded) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            PrimaryTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                val label = when (tab) {
                                    PrimaryTab.HOME -> strings.navHome
                                    PrimaryTab.LEARN -> strings.navLearn
                                    PrimaryTab.HIRING -> strings.navHiring
                                    PrimaryTab.MY_LEARNING -> strings.navMyLearning
                                    PrimaryTab.PROFILE -> strings.navProfile
                                }
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentScreen = AppScreen.Tab(tab) },
                                    icon = { Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = label) },
                                    label = { Text(label) },
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 780.dp)
                                .align(Alignment.TopCenter),
                        ) {
                            when (val screen = currentScreen) {
                                is AppScreen.Tab -> when (screen.tab) {
                                    PrimaryTab.HOME -> HomeScreen(
                                        brand = brand,
                                        strings = strings,
                                        userName = "Guest Explorer",
                                        categories = categories,
                                        courses = publishedCourses,
                                        enrollments = enrollments,
                                        announcements = announcements,
                                        languageCode = languageCode,
                                        onOpenAiMasterclass = { currentScreen = AppScreen.AiMasterclass },
                                        onOpenCourses = { catId ->
                                            courseCategoryFilter = catId
                                            currentScreen = AppScreen.Tab(PrimaryTab.LEARN)
                                        },
                                        onOpenCourse = { c -> currentScreen = AppScreen.CourseDetail(c) },
                                        onOpenHiringHub = { currentScreen = AppScreen.Tab(PrimaryTab.HIRING) },
                                        onOpenJobs = { currentScreen = AppScreen.JobsMarketplace },
                                        founderPhotoBase64 = founderPhotoBase64,
                                        onFounderPhotoUpdated = { b64 ->
                                            onFounderPhotoUpdated(b64)
                                            showPreviewToast("Founder photo updated & saved!")
                                        },
                                        onOpenFounderAbout = { currentScreen = AppScreen.FounderAbout },
                                    )
                                    PrimaryTab.LEARN -> CoursesScreen(
                                        categories = categories,
                                        courses = publishedCourses,
                                        bookmarks = bookmarks,
                                        initialCategoryFilter = courseCategoryFilter,
                                        onToggleBookmark = { course, saved ->
                                            bookmarks = if (saved) {
                                                bookmarks.filterNot { it.courseId == course.id }
                                            } else {
                                                bookmarks + Bookmark(
                                                    id = course.id,
                                                    courseId = course.id,
                                                    courseTitle = course.title,
                                                    categoryName = course.categoryName,
                                                )
                                            }
                                            showPreviewToast(if (saved) "Bookmark removed (preview)" else "Course saved locally (preview)")
                                        },
                                        onOpenCourse = { c -> currentScreen = AppScreen.CourseDetail(c) },
                                        onOpenHiringHub = { currentScreen = AppScreen.Tab(PrimaryTab.HIRING) },
                                    )
                                    PrimaryTab.HIRING -> HiringHubScreen(
                                        defaultName = "Guest Explorer",
                                        defaultEmail = "preview@apnihimmatrr.local",
                                        myTeacherApps = teacherApps,
                                        myInstitutions = institutions,
                                        myJobs = jobs,
                                        receivedJobApps = jobApps,
                                        onSubmitTeacherApp = { app ->
                                            val newApp = app.copy(
                                                id = "ta_${UUID.randomUUID().toString().take(6)}",
                                                applicantId = "guest_preview",
                                                status = "SUBMITTED",
                                            )
                                            teacherApps = listOf(newApp) + teacherApps
                                            showPreviewToast("Teacher application added (local preview)")
                                        },
                                        onRegisterInstitution = { inst ->
                                            val newInst = inst.copy(
                                                id = "inst_${UUID.randomUUID().toString().take(6)}",
                                                ownerId = "guest_preview",
                                                status = "PENDING_VERIFICATION",
                                            )
                                            institutions = listOf(newInst) + institutions
                                            showPreviewToast("Institution registered for review (local preview)")
                                        },
                                        onCreateJobPost = { inst, job ->
                                            val newJob = job.copy(
                                                id = "job_${UUID.randomUUID().toString().take(6)}",
                                                institutionId = inst.id,
                                                institutionOwnerId = inst.ownerId,
                                                institutionName = inst.name,
                                                status = if (inst.status == "VERIFIED") "PUBLISHED" else "PENDING",
                                            )
                                            jobs = listOf(newJob) + jobs
                                            showPreviewToast("Job vacancy saved (local preview)")
                                        },
                                        onUpdateJobAppStatus = { app, status ->
                                            jobApps = jobApps.map { if (it.id == app.id) it.copy(status = status) else it }
                                            showPreviewToast("Candidate marked $status (preview)")
                                        },
                                        onOpenJobsMarketplace = { currentScreen = AppScreen.JobsMarketplace },
                                    )
                                    PrimaryTab.MY_LEARNING -> MyLearningScreen(
                                        courses = publishedCourses,
                                        enrollments = enrollments,
                                        bookmarks = bookmarks,
                                        onOpenCourse = { c -> currentScreen = AppScreen.CourseDetail(c) },
                                        onBrowseCourses = { currentScreen = AppScreen.Tab(PrimaryTab.LEARN) },
                                    )
                                    PrimaryTab.PROFILE -> ProfileScreen(
                                        brand = brand,
                                        strings = strings,
                                        profile = previewUsers.first().copy(displayName = displayName),
                                        userEmail = "Preview Mode — Sign in to sync to cloud",
                                        userName = displayName,
                                        role = UserRole.ADMIN,
                                        languageCode = languageCode,
                                        darkMode = darkMode,
                                        unreadNotifications = unreadCount,
                                        onLanguageSelected = onLanguageSelected,
                                        onDarkModeToggle = onDarkModeToggle,
                                        onOpenTeacherDashboard = { currentScreen = AppScreen.TeacherDashboard },
                                        onOpenAdminDashboard = { currentScreen = AppScreen.AdminDashboard },
                                        onOpenNotifications = { currentScreen = AppScreen.Notifications },
                                        onOpenJobs = { currentScreen = AppScreen.JobsMarketplace },
                                        onRequestAccountDeletion = {
                                            showPreviewToast("Sign in with Google to manage real account settings.")
                                        },
                                        onSignOut = onExitGuestToSignIn,
                                        isGuestPreview = true,
                                        userId = userId,
                                        userBio = userBio,
                                        founderPhotoBase64 = founderPhotoBase64,
                                        onEditProfile = { name, bio ->
                                            onEditProfile(name, bio)
                                            showPreviewToast("Profile updated & saved locally!")
                                        },
                                        onOpenFounderAbout = { currentScreen = AppScreen.FounderAbout },
                                    )
                                }
                                AppScreen.FounderAbout -> FounderAboutScreen(
                                    brand = brand,
                                    founderPhotoBase64 = founderPhotoBase64,
                                    onFounderPhotoUpdated = { b64 ->
                                        onFounderPhotoUpdated(b64)
                                        showPreviewToast(if (b64.isBlank()) "Restored default Founder photo" else "Founder photo saved!")
                                    },
                                    onAppLogoUpdated = { b64 ->
                                        onAppLogoUpdated(b64)
                                        showPreviewToast(if (b64.isBlank()) "Restored default Double RR logo" else "App logo updated everywhere!")
                                    },
                                    onBack = { currentScreen = AppScreen.Tab(PrimaryTab.HOME) },
                                )
                                AppScreen.AiMasterclass -> AiMasterclassScreen(
                                    flagshipCourse = publishedCourses.firstOrNull { it.categoryId == "ai_masterclass" } ?: publishedCourses.firstOrNull(),
                                    onStartCourse = { c -> currentScreen = AppScreen.CourseDetail(c) },
                                    onBack = { currentScreen = AppScreen.Tab(PrimaryTab.HOME) },
                                )
                                is AppScreen.CourseDetail -> {
                                    val c = screen.course
                                    val lessonsForCourse = customLessons[c.id] ?: emptyList()
                                    val qaList = qaByCourse[c.id] ?: emptyList()
                                    val enr = enrollments.firstOrNull { it.courseId == c.id }
                                    val isBm = bookmarks.any { it.courseId == c.id }
                                    CourseDetailPlayerScreen(
                                        course = c,
                                        cloudLessons = lessonsForCourse,
                                        qaList = qaList,
                                        enrollment = enr,
                                        isBookmarked = isBm,
                                        studentName = "Guest Explorer",
                                        onBack = { currentScreen = AppScreen.Tab(PrimaryTab.LEARN) },
                                        onEnroll = { course, total ->
                                            if (enrollments.none { it.courseId == course.id }) {
                                                enrollments = listOf(
                                                    Enrollment(
                                                        id = course.id,
                                                        courseId = course.id,
                                                        courseTitle = course.title,
                                                        categoryId = course.categoryId,
                                                        totalLessons = total.toLong().coerceAtLeast(1L),
                                                    )
                                                ) + enrollments
                                            }
                                            showPreviewToast("Enrolled locally (preview)")
                                        },
                                        onToggleBookmark = {
                                            bookmarks = if (isBm) {
                                                bookmarks.filterNot { it.courseId == c.id }
                                            } else {
                                                bookmarks + Bookmark(
                                                    id = c.id,
                                                    courseId = c.id,
                                                    courseTitle = c.title,
                                                    categoryName = c.categoryName,
                                                )
                                            }
                                            showPreviewToast(if (isBm) "Bookmark removed" else "Bookmarked course (preview)")
                                        },
                                        onMarkLessonComplete = { course, lessonId, total, quizScore ->
                                            val existing = enrollments.firstOrNull { it.courseId == course.id }
                                            val doneSet = (existing?.completedLessonIds ?: emptyList()).toMutableSet()
                                            doneSet.add(lessonId)
                                            val safeTotal = total.coerceAtLeast(1)
                                            val pct = ((doneSet.size.toFloat() / safeTotal) * 100f).toLong().coerceAtMost(100L)
                                            val updated = Enrollment(
                                                id = course.id,
                                                courseId = course.id,
                                                courseTitle = course.title,
                                                categoryId = course.categoryId,
                                                completedLessonIds = doneSet.toList(),
                                                totalLessons = safeTotal.toLong(),
                                                progressPercent = pct,
                                                lastLessonId = lessonId,
                                                quizScore = maxOf(existing?.quizScore ?: 0L, quizScore ?: 0L),
                                                certificateIssued = pct >= 100L,
                                            )
                                            enrollments = listOf(updated) + enrollments.filterNot { it.courseId == course.id }
                                            showPreviewToast(if (pct >= 100L) "Certificate unlocked! (preview)" else "Lesson marked complete (preview)")
                                        },
                                        onSubmitQuestion = { q ->
                                            val newQa = ModeratedQA(
                                                id = "qa_${UUID.randomUUID().toString().take(6)}",
                                                courseId = c.id,
                                                teacherId = c.teacherId,
                                                authorId = "guest_preview",
                                                authorName = "Guest Explorer",
                                                question = q,
                                                status = "PENDING",
                                            )
                                            qaByCourse = qaByCourse + (c.id to (listOf(newQa) + qaList))
                                            showPreviewToast("Question submitted for moderation (preview)")
                                        },
                                        onSubmitReport = { reason ->
                                            reports = listOf(
                                                ContentReport(
                                                    id = "rep_${UUID.randomUUID().toString().take(6)}",
                                                    reporterId = "guest_preview",
                                                    targetType = "COURSE",
                                                    targetId = c.id,
                                                    targetTitle = c.title,
                                                    reason = reason,
                                                    status = "OPEN",
                                                )
                                            ) + reports
                                            showPreviewToast("Report added to Admin queue (preview)")
                                        },
                                    )
                                }
                                AppScreen.JobsMarketplace -> JobMarketplaceScreen(
                                    jobs = publishedJobs,
                                    myJobApps = jobApps,
                                    userName = "Guest Explorer",
                                    userEmail = "preview@apnihimmatrr.local",
                                    onApplyJob = { job, name, email, exp, cv, note ->
                                        jobApps = listOf(
                                            JobApplication(
                                                id = "japp_${UUID.randomUUID().toString().take(6)}",
                                                jobId = job.id,
                                                jobTitle = job.title,
                                                institutionId = job.institutionId,
                                                institutionOwnerId = job.institutionOwnerId,
                                                institutionName = job.institutionName,
                                                applicantId = "guest_preview",
                                                applicantName = name,
                                                applicantEmail = email,
                                                subject = job.subject,
                                                experienceSummary = exp,
                                                resumeFileName = cv,
                                                coverNote = note,
                                                status = "SUBMITTED",
                                            )
                                        ) + jobApps
                                        showPreviewToast("Job application recorded locally (preview)")
                                    },
                                    onBack = { currentScreen = AppScreen.Tab(PrimaryTab.HIRING) },
                                )
                                AppScreen.Notifications -> NotificationsScreen(
                                    notifications = notifications,
                                    announcements = announcements,
                                    onMarkRead = { id ->
                                        notifications = notifications.map { if (it.id == id) it.copy(read = true) else it }
                                    },
                                    onDelete = { id ->
                                        notifications = notifications.filterNot { it.id == id }
                                        showPreviewToast("Notification removed")
                                    },
                                    onBack = { currentScreen = AppScreen.Tab(PrimaryTab.HOME) },
                                )
                                AppScreen.TeacherDashboard -> TeacherDashboardScreen(
                                    teacherName = "Guest Explorer (Preview Faculty)",
                                    categories = categories,
                                    myCourses = allCourses,
                                    onCreateCourse = { title, sub, desc, catId, catName, level, lang, dur ->
                                        val newCourse = Course(
                                            id = "course_${UUID.randomUUID().toString().take(6)}",
                                            title = title,
                                            subtitle = sub,
                                            description = desc,
                                            categoryId = catId,
                                            categoryName = catName,
                                            teacherId = "guest_preview",
                                            teacherName = "Guest Explorer",
                                            level = level,
                                            language = lang,
                                            durationLabel = dur,
                                            status = "PENDING_HALAL_REVIEW",
                                            halalApproved = false,
                                        )
                                        allCourses = listOf(newCourse) + allCourses
                                        appendAudit("COURSE_DRAFT_SUBMITTED", "COURSE", newCourse.id, title)
                                        showPreviewToast("Draft sent to Halal Queue (preview)")
                                    },
                                    onAddLesson = { course, t, d, v, n, p, m, q, o, idx ->
                                        val current = customLessons[course.id] ?: StarterCatalog.lessonsForCourse(course.id, course.teacherId)
                                        val added = Lesson(
                                            id = "lesson_${UUID.randomUUID().toString().take(6)}",
                                            courseId = course.id,
                                            courseStatus = course.status,
                                            teacherId = course.teacherId,
                                            title = t,
                                            description = d,
                                            videoUrl = v,
                                            notesSummary = n,
                                            resourceLabel = p,
                                            durationMinutes = m,
                                            sortOrder = (current.size + 1).toLong(),
                                            quizQuestion = q,
                                            quizOptions = o,
                                            quizCorrectIndex = idx,
                                        )
                                        customLessons = customLessons + (course.id to (current + added))
                                        allCourses = allCourses.map {
                                            if (it.id == course.id) it.copy(lessonCount = (current.size + 1).toLong()) else it
                                        }
                                        showPreviewToast("Lesson added (preview)")
                                    },
                                    onBack = { currentScreen = AppScreen.Tab(PrimaryTab.PROFILE) },
                                )
                                AppScreen.AdminDashboard -> AdminDashboardScreen(
                                    brand = brand,
                                    users = previewUsers,
                                    allCourses = allCourses,
                                    teacherApps = teacherApps,
                                    institutions = institutions,
                                    jobs = jobs,
                                    categories = categories,
                                    reports = reports,
                                    auditLogs = auditLogs,
                                    onSeedStarterCatalog = {
                                        showPreviewToast("Sample data is already loaded in Preview! Sign in with Google to seed Firestore.")
                                    },
                                    onSubmitHalalReview = { c, _, approve, notes ->
                                        allCourses = allCourses.map {
                                            if (it.id == c.id) it.copy(
                                                status = if (approve) "PUBLISHED" else "REJECTED",
                                                halalApproved = approve,
                                                rejectionReason = if (approve) "" else notes,
                                            ) else it
                                        }
                                        appendAudit(
                                            if (approve) "HALAL_APPROVED" else "HALAL_REJECTED",
                                            "COURSE",
                                            c.id,
                                            notes.ifBlank { c.title },
                                        )
                                        showPreviewToast(if (approve) "Course approved & live in preview!" else "Course rejected (preview)")
                                    },
                                    onUpdateTeacherApp = { app, status, notes, interview ->
                                        teacherApps = teacherApps.map {
                                            if (it.id == app.id) it.copy(status = status, adminNotes = notes, interviewDate = interview) else it
                                        }
                                        appendAudit("TEACHER_APP_$status", "TEACHER_APPLICATION", app.id, app.fullName)
                                        showPreviewToast("Teacher application marked $status (preview)")
                                    },
                                    onUpdateInstitutionStatus = { inst, status ->
                                        institutions = institutions.map {
                                            if (it.id == inst.id) it.copy(status = status) else it
                                        }
                                        appendAudit("INSTITUTION_$status", "INSTITUTION", inst.id, inst.name)
                                        showPreviewToast("${inst.name} marked $status (preview)")
                                    },
                                    onUpdateJobStatus = { jobId, status ->
                                        jobs = jobs.map { if (it.id == jobId) it.copy(status = status) else it }
                                        appendAudit("JOB_$status", "JOB_POST", jobId, "Status updated in preview")
                                        showPreviewToast("Job marked $status (preview)")
                                    },
                                    onToggleCategory = { id, en, soon, hiring ->
                                        categories = categories.map {
                                            if (it.id == id) it.copy(enabled = en, comingSoon = soon, hiringOpen = hiring) else it
                                        }
                                        appendAudit("CATEGORY_UPDATED", "CATEGORY", id, "enabled=$en soon=$soon hiring=$hiring")
                                        showPreviewToast("Category updated (preview)")
                                    },
                                    onSaveBrandSettings = { newBrand ->
                                        brand = newBrand
                                        appendAudit("BRAND_UPDATED", "BRAND_SETTINGS", "main", newBrand.appName)
                                        showPreviewToast("Brand logo & theme updated live in preview!")
                                    },
                                    onPostAnnouncement = { t, b, aud ->
                                        val ann = Announcement(
                                            id = "ann_${UUID.randomUUID().toString().take(6)}",
                                            title = t,
                                            body = b,
                                            audience = aud,
                                            authorName = brand.founderName,
                                        )
                                        announcements = listOf(ann) + announcements
                                        notifications = listOf(
                                            NotificationItem(
                                                id = "notif_${ann.id}",
                                                title = t,
                                                body = b,
                                                type = "ANNOUNCEMENT",
                                                read = false,
                                            )
                                        ) + notifications
                                        appendAudit("ANNOUNCEMENT_POSTED", "ANNOUNCEMENT", ann.id, t)
                                        showPreviewToast("Announcement broadcast in preview!")
                                    },
                                    onResolveReport = { id, status ->
                                        reports = reports.map { if (it.id == id) it.copy(status = status) else it }
                                        appendAudit("REPORT_$status", "CONTENT_REPORT", id, "Resolved in preview")
                                        showPreviewToast("Report marked $status")
                                    },
                                    onBack = { currentScreen = AppScreen.Tab(PrimaryTab.PROFILE) },
                                )
                            }
                        }

                        androidx.compose.animation.AnimatedVisibility(
                            visible = statusMsg != null,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SuccessGreen,
                                shadowElevation = 6.dp,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = statusMsg ?: "",
                                        color = MidnightNavy,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    IconButton(onClick = { statusMsg = null }) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "Dismiss",
                                            tint = MidnightNavy,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
