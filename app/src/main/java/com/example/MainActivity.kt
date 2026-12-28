package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Notifications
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.auth.performSignOut
import com.example.data.model.Course
import com.example.data.prefs.PreferencesManager
import com.example.data.repository.ApniHimmatRepository
import com.example.data.seed.StarterCatalog
import com.example.i18n.stringsFor
import com.example.ui.components.BrandLogoMark
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiMasterclassScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CourseDetailPlayerScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.FounderAboutScreen
import com.example.ui.screens.FounderAvatarMark
import com.example.ui.screens.GuestPreviewAppShell
import com.example.ui.screens.HiringHubScreen
import java.util.UUID
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JobMarketplaceScreen
import com.example.ui.screens.MyLearningScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TeacherDashboardScreen
import com.example.ui.theme.ApniHimmatRRTheme
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class PrimaryTab(val route: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    HOME("home", Icons.Filled.Home, Icons.Outlined.Home),
    LEARN("learn", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    HIRING("hiring", Icons.Filled.Work, Icons.Outlined.WorkOutline),
    MY_LEARNING("my_learning", Icons.Filled.School, Icons.Outlined.School),
    PROFILE("profile", Icons.Filled.Person, Icons.Outlined.Person),
}

sealed interface AppScreen {
    data class Tab(val tab: PrimaryTab) : AppScreen
    data object AiMasterclass : AppScreen
    data class CourseDetail(val course: Course) : AppScreen
    data object JobsMarketplace : AppScreen
    data object Notifications : AppScreen
    data object TeacherDashboard : AppScreen
    data object AdminDashboard : AppScreen
    data object FounderAbout : AppScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ApniHimmatRoot()
        }
    }
}

@Composable
fun ApniHimmatRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) { PreferencesManager(context.applicationContext) }

    val darkMode by prefs.darkModeFlow.collectAsStateWithLifecycle(initialValue = true)
    val languageCode by prefs.languageFlow.collectAsStateWithLifecycle(initialValue = "en")
    val onboardingDone by prefs.onboardingDoneFlow.collectAsStateWithLifecycle(initialValue = false)
    val founderPhotoBase64 by prefs.founderPhotoBase64Flow.collectAsStateWithLifecycle(initialValue = "")
    val customLogoBase64 by prefs.customLogoBase64Flow.collectAsStateWithLifecycle(initialValue = "")
    val customDisplayName by prefs.customDisplayNameFlow.collectAsStateWithLifecycle(initialValue = "")
    val customBio by prefs.customBioFlow.collectAsStateWithLifecycle(initialValue = "")
    val localUserId by prefs.localUserIdFlow.collectAsStateWithLifecycle(initialValue = "")

    LaunchedEffect(Unit) {
        prefs.ensureLocalUserId("AHRR-" + UUID.randomUUID().toString().take(8).uppercase())
    }

    var showSplash by remember { mutableStateOf(true) }
    var forceOnboarding by remember { mutableStateOf(false) }
    var showAuthScreen by remember { mutableStateOf(false) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) showAuthScreen = false
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    ApniHimmatRRTheme(darkTheme = darkMode, languageCode = languageCode) {
        when {
            showSplash -> {
                SplashScreen(
                    brand = StarterCatalog.defaultBrand.copy(logoBase64 = customLogoBase64),
                    onFinished = { showSplash = false },
                )
            }
            currentUser == null && forceOnboarding -> {
                OnboardingScreen(
                    brand = StarterCatalog.defaultBrand.copy(logoBase64 = customLogoBase64),
                    languageCode = languageCode,
                    darkMode = darkMode,
                    onLanguageSelected = { code -> scope.launch { prefs.setLanguage(code) } },
                    onThemeSelected = { dark -> scope.launch { prefs.setDarkMode(dark) } },
                    onComplete = {
                        forceOnboarding = false
                        showAuthScreen = true
                        scope.launch { prefs.setOnboardingDone(true) }
                    },
                )
            }
            currentUser == null && showAuthScreen -> {
                AuthScreen(
                    brand = StarterCatalog.defaultBrand.copy(logoBase64 = customLogoBase64),
                    languageCode = languageCode,
                    onLanguageSelected = { code -> scope.launch { prefs.setLanguage(code) } },
                    onViewOnboarding = { forceOnboarding = true },
                    onExploreAsGuest = { showAuthScreen = false },
                    onAuthSuccess = {
                        showAuthScreen = false
                        currentUser = Firebase.auth.currentUser
                    },
                )
            }
            currentUser == null -> {
                GuestPreviewAppShell(
                    languageCode = languageCode,
                    darkMode = darkMode,
                    founderPhotoBase64 = founderPhotoBase64,
                    customLogoBase64 = customLogoBase64,
                    userId = localUserId.ifBlank { "AHRR-PREVIEW" },
                    displayName = customDisplayName.ifBlank { "Guest Explorer" },
                    userBio = customBio,
                    onFounderPhotoUpdated = { b64 -> scope.launch { prefs.setFounderPhotoBase64(b64) } },
                    onAppLogoUpdated = { b64 -> scope.launch { prefs.setCustomLogoBase64(b64) } },
                    onEditProfile = { name, bio -> scope.launch { prefs.setProfileDetails(name, bio) } },
                    onLanguageSelected = { code -> scope.launch { prefs.setLanguage(code) } },
                    onDarkModeToggle = { dark -> scope.launch { prefs.setDarkMode(dark) } },
                    onExitGuestToSignIn = { showAuthScreen = true },
                )
            }
            else -> {
                val user = currentUser!!
                key(user.uid) {
                    AuthenticatedAppShell(
                        currentUserId = user.uid,
                        userDisplayName = customDisplayName.ifBlank { user.displayName ?: "Learner" },
                        userEmail = user.email ?: "",
                        userBio = customBio,
                        founderPhotoBase64 = founderPhotoBase64,
                        customLogoBase64 = customLogoBase64,
                        onFounderPhotoUpdated = { b64 -> scope.launch { prefs.setFounderPhotoBase64(b64) } },
                        onAppLogoUpdated = { b64 -> scope.launch { prefs.setCustomLogoBase64(b64) } },
                        onEditProfile = { name, bio -> scope.launch { prefs.setProfileDetails(name, bio) } },
                        languageCode = languageCode,
                        darkMode = darkMode,
                        onLanguageSelected = { code -> scope.launch { prefs.setLanguage(code) } },
                        onDarkModeToggle = { dark -> scope.launch { prefs.setDarkMode(dark) } },
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String,
    userBio: String,
    founderPhotoBase64: String,
    customLogoBase64: String,
    onFounderPhotoUpdated: (String) -> Unit,
    onAppLogoUpdated: (String) -> Unit,
    onEditProfile: (String, String) -> Unit,
    languageCode: String,
    darkMode: Boolean,
    onLanguageSelected: (String) -> Unit,
    onDarkModeToggle: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                MainViewModel(ApniHimmatRepository(db), currentUserId, languageCode, darkMode)
            }
        },
    )

    val rawBrand by viewModel.brandSettings.collectAsStateWithLifecycle()
    val brand = remember(rawBrand, customLogoBase64) {
        if (customLogoBase64.isNotBlank()) rawBrand.copy(logoBase64 = customLogoBase64) else rawBrand
    }
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val cloudCategories by viewModel.cloudCategories.collectAsStateWithLifecycle()
    val cloudCourses by viewModel.cloudCourses.collectAsStateWithLifecycle()
    val myTeacherCourses by viewModel.myTeacherCourses.collectAsStateWithLifecycle()
    val enrollments by viewModel.enrollments.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val myTeacherApps by viewModel.myTeacherApplications.collectAsStateWithLifecycle()
    val myInstitutions by viewModel.myInstitutions.collectAsStateWithLifecycle()
    val myInstitutionJobs by viewModel.myInstitutionJobs.collectAsStateWithLifecycle()
    val cloudJobs by viewModel.cloudJobs.collectAsStateWithLifecycle()
    val myJobApps by viewModel.myJobApplications.collectAsStateWithLifecycle()
    val receivedJobApps by viewModel.receivedJobApplications.collectAsStateWithLifecycle()

    val adminUsers by viewModel.adminUsers.collectAsStateWithLifecycle()
    val adminAllCourses by viewModel.adminAllCourses.collectAsStateWithLifecycle()
    val adminTeacherApps by viewModel.adminTeacherApps.collectAsStateWithLifecycle()
    val adminInstitutions by viewModel.adminInstitutions.collectAsStateWithLifecycle()
    val adminJobs by viewModel.adminJobs.collectAsStateWithLifecycle()
    val adminReports by viewModel.adminReports.collectAsStateWithLifecycle()
    val adminAuditLogs by viewModel.adminAuditLogs.collectAsStateWithLifecycle()

    val isFounderAdmin by viewModel.isFounderAdminState.collectAsStateWithLifecycle()
    val statusMsg by viewModel.statusMessage.collectAsStateWithLifecycle()
    val errorMsg by viewModel.errorMessage.collectAsStateWithLifecycle()

    val categories = remember(cloudCategories) { if (cloudCategories.isNotEmpty()) cloudCategories else StarterCatalog.categories }
    val courses = remember(cloudCourses) { if (cloudCourses.isNotEmpty()) cloudCourses else StarterCatalog.courses }
    val jobs = remember(cloudJobs) { if (cloudJobs.isNotEmpty()) cloudJobs else StarterCatalog.jobPosts }
    val displayAnnouncements = remember(announcements) { if (announcements.isNotEmpty()) announcements else StarterCatalog.announcements }
    val unreadCount = remember(notifications) { notifications.count { !it.read } }
    val strings = remember(languageCode) { stringsFor(languageCode) }
    val effectiveRole = remember(isFounderAdmin, profile?.role) { viewModel.effectiveRole() }

    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Tab(PrimaryTab.HOME)) }
    var courseCategoryFilter by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(statusMsg, errorMsg) {
        if (statusMsg != null || errorMsg != null) {
            delay(3800L)
            viewModel.clearBanner()
        }
    }

    // Apply live Brand Settings colors from Firestore dynamically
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
                                        userName = profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName,
                                        categories = categories,
                                        courses = courses,
                                        enrollments = enrollments,
                                        announcements = displayAnnouncements,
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
                                        onFounderPhotoUpdated = onFounderPhotoUpdated,
                                        onOpenFounderAbout = { currentScreen = AppScreen.FounderAbout },
                                    )
                                    PrimaryTab.LEARN -> CoursesScreen(
                                        categories = categories,
                                        courses = courses,
                                        bookmarks = bookmarks,
                                        initialCategoryFilter = courseCategoryFilter,
                                        onToggleBookmark = { course, saved ->
                                            viewModel.launchAction(if (saved) "Bookmark removed" else "Course saved to bookmarks") {
                                                viewModel.repository.toggleBookmark(course, saved)
                                            }
                                        },
                                        onOpenCourse = { c -> currentScreen = AppScreen.CourseDetail(c) },
                                        onOpenHiringHub = { currentScreen = AppScreen.Tab(PrimaryTab.HIRING) },
                                    )
                                    PrimaryTab.HIRING -> HiringHubScreen(
                                        defaultName = profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName,
                                        defaultEmail = userEmail,
                                        myTeacherApps = myTeacherApps,
                                        myInstitutions = myInstitutions,
                                        myJobs = myInstitutionJobs,
                                        receivedJobApps = receivedJobApps,
                                        onSubmitTeacherApp = { app ->
                                            viewModel.launchAction("Teacher application submitted!") {
                                                viewModel.repository.submitTeacherApplication(app)
                                            }
                                        },
                                        onRegisterInstitution = { inst ->
                                            viewModel.launchAction("Institution submitted for verification!") {
                                                viewModel.repository.registerInstitution(inst)
                                            }
                                        },
                                        onCreateJobPost = { inst, job ->
                                            viewModel.launchAction("Vacancy saved!") {
                                                viewModel.repository.createJobPost(inst, job)
                                            }
                                        },
                                        onUpdateJobAppStatus = { app, status ->
                                            viewModel.launchAction("Candidate marked $status") {
                                                viewModel.repository.updateJobApplicationStatus(app, status)
                                            }
                                        },
                                        onOpenJobsMarketplace = { currentScreen = AppScreen.JobsMarketplace },
                                    )
                                    PrimaryTab.MY_LEARNING -> MyLearningScreen(
                                        courses = courses,
                                        enrollments = enrollments,
                                        bookmarks = bookmarks,
                                        onOpenCourse = { c -> currentScreen = AppScreen.CourseDetail(c) },
                                        onBrowseCourses = { currentScreen = AppScreen.Tab(PrimaryTab.LEARN) },
                                    )
                                    PrimaryTab.PROFILE -> ProfileScreen(
                                        brand = brand,
                                        strings = strings,
                                        profile = profile,
                                        userEmail = userEmail,
                                        userName = userDisplayName,
                                        role = effectiveRole,
                                        languageCode = languageCode,
                                        darkMode = darkMode,
                                        unreadNotifications = unreadCount,
                                        onLanguageSelected = { code ->
                                            onLanguageSelected(code)
                                            viewModel.launchAction {
                                                viewModel.repository.updateUserPreferences(currentUserId, preferredLanguage = code)
                                            }
                                        },
                                        onDarkModeToggle = { dark ->
                                            onDarkModeToggle(dark)
                                            viewModel.launchAction {
                                                viewModel.repository.updateUserPreferences(currentUserId, darkMode = dark)
                                            }
                                        },
                                        onOpenTeacherDashboard = { currentScreen = AppScreen.TeacherDashboard },
                                        onOpenAdminDashboard = { currentScreen = AppScreen.AdminDashboard },
                                        onOpenNotifications = { currentScreen = AppScreen.Notifications },
                                        onOpenJobs = { currentScreen = AppScreen.JobsMarketplace },
                                        onRequestAccountDeletion = {
                                            viewModel.launchAction("Account deletion request recorded.") {
                                                viewModel.repository.updateUserPreferences(currentUserId, accountDeletionRequested = true)
                                            }
                                        },
                                        onSignOut = {
                                            performSignOut(credentialManager, scope)
                                        },
                                        userId = currentUserId,
                                        userBio = userBio,
                                        founderPhotoBase64 = founderPhotoBase64,
                                        onEditProfile = onEditProfile,
                                        onOpenFounderAbout = { currentScreen = AppScreen.FounderAbout },
                                    )
                                }
                                AppScreen.FounderAbout -> FounderAboutScreen(
                                    brand = brand,
                                    founderPhotoBase64 = founderPhotoBase64,
                                    onFounderPhotoUpdated = onFounderPhotoUpdated,
                                    onAppLogoUpdated = onAppLogoUpdated,
                                    onBack = { currentScreen = AppScreen.Tab(PrimaryTab.HOME) },
                                )
                                AppScreen.AiMasterclass -> AiMasterclassScreen(
                                    flagshipCourse = courses.firstOrNull { it.categoryId == "ai_masterclass" } ?: courses.firstOrNull(),
                                    onStartCourse = { c -> currentScreen = AppScreen.CourseDetail(c) },
                                    onBack = { currentScreen = AppScreen.Tab(PrimaryTab.HOME) },
                                )
                                is AppScreen.CourseDetail -> {
                                    val c = screen.course
                                    val cloudLessons by viewModel.observeLessonsFor(c).collectAsStateWithLifecycle(initialValue = emptyList())
                                    val qaList by viewModel.observeQaFor(c).collectAsStateWithLifecycle(initialValue = emptyList())
                                    val enr = enrollments.firstOrNull { it.courseId == c.id }
                                    val isBm = bookmarks.any { it.courseId == c.id }
                                    CourseDetailPlayerScreen(
                                        course = c,
                                        cloudLessons = cloudLessons,
                                        qaList = qaList,
                                        enrollment = enr,
                                        isBookmarked = isBm,
                                        studentName = profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName,
                                        onBack = { currentScreen = AppScreen.Tab(PrimaryTab.LEARN) },
                                        onEnroll = { course, total ->
                                            viewModel.launchAction("Enrolled! Progress tracking enabled.") {
                                                viewModel.repository.enrollInCourse(course, total)
                                            }
                                        },
                                        onToggleBookmark = {
                                            viewModel.launchAction(if (isBm) "Removed bookmark" else "Bookmarked course") {
                                                viewModel.repository.toggleBookmark(c, isBm)
                                            }
                                        },
                                        onMarkLessonComplete = { course, lessonId, total, quizScore ->
                                            viewModel.launchAction("Lesson progress saved!") {
                                                viewModel.repository.markLessonComplete(course, lessonId, total, quizScore)
                                            }
                                        },
                                        onSubmitQuestion = { q ->
                                            viewModel.launchAction("Question submitted for moderation.") {
                                                viewModel.repository.submitQuestion(c, q)
                                            }
                                        },
                                        onSubmitReport = { reason ->
                                            viewModel.launchAction("Report submitted for Halal review.") {
                                                viewModel.repository.submitContentReport("COURSE", c.id, c.title, reason)
                                            }
                                        },
                                    )
                                }
                                AppScreen.JobsMarketplace -> JobMarketplaceScreen(
                                    jobs = jobs,
                                    myJobApps = myJobApps,
                                    userName = profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName,
                                    userEmail = userEmail,
                                    onApplyJob = { job, name, email, exp, cv, note ->
                                        viewModel.launchAction("Job application submitted!") {
                                            viewModel.repository.applyForJob(job, name, email, exp, cv, note)
                                        }
                                    },
                                    onBack = { currentScreen = AppScreen.Tab(PrimaryTab.HIRING) },
                                )
                                AppScreen.Notifications -> NotificationsScreen(
                                    notifications = notifications,
                                    announcements = displayAnnouncements,
                                    onMarkRead = { id ->
                                        viewModel.launchAction { viewModel.repository.markNotificationRead(currentUserId, id) }
                                    },
                                    onDelete = { id ->
                                        viewModel.launchAction("Notification removed") { viewModel.repository.deleteNotification(currentUserId, id) }
                                    },
                                    onBack = { currentScreen = AppScreen.Tab(PrimaryTab.HOME) },
                                )
                                AppScreen.TeacherDashboard -> TeacherDashboardScreen(
                                    teacherName = profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName,
                                    categories = categories,
                                    myCourses = myTeacherCourses,
                                    onCreateCourse = { title, sub, desc, catId, catName, level, lang, dur ->
                                        viewModel.launchAction("Submitted for mandatory Halal Content Review!") {
                                            viewModel.repository.createCourseForHalalReview(title, sub, desc, catId, catName, userDisplayName, level, lang, dur)
                                        }
                                    },
                                    onAddLesson = { course, t, d, v, n, p, m, q, o, idx ->
                                        viewModel.launchAction("Lesson added to course!") {
                                            viewModel.repository.addLessonToCourse(course, t, d, v, n, p, m, q, o, idx)
                                        }
                                    },
                                    onBack = { currentScreen = AppScreen.Tab(PrimaryTab.PROFILE) },
                                )
                                AppScreen.AdminDashboard -> AdminDashboardScreen(
                                    brand = brand,
                                    users = adminUsers,
                                    allCourses = adminAllCourses,
                                    teacherApps = adminTeacherApps,
                                    institutions = adminInstitutions,
                                    jobs = adminJobs,
                                    categories = categories,
                                    reports = adminReports,
                                    auditLogs = adminAuditLogs,
                                    onSeedStarterCatalog = {
                                        viewModel.launchAction("Starter catalog synced to Firestore!") {
                                            viewModel.repository.seedStarterCatalogToCloud()
                                        }
                                    },
                                    onSubmitHalalReview = { c, checks, approve, notes ->
                                        viewModel.launchAction(if (approve) "Course approved & published!" else "Course rejected.") {
                                            viewModel.repository.submitHalalReview(c, checks, approve, notes)
                                        }
                                    },
                                    onUpdateTeacherApp = { app, status, notes, interview ->
                                        viewModel.launchAction("Teacher application updated to $status") {
                                            viewModel.repository.adminUpdateTeacherApplication(app, status, notes, interview)
                                        }
                                    },
                                    onUpdateInstitutionStatus = { inst, status ->
                                        viewModel.launchAction("${inst.name} marked $status") {
                                            viewModel.repository.adminUpdateInstitutionStatus(inst, status)
                                        }
                                    },
                                    onUpdateJobStatus = { jobId, status ->
                                        viewModel.launchAction("Job status updated to $status") {
                                            viewModel.repository.adminUpdateJobStatus(jobId, status)
                                        }
                                    },
                                    onToggleCategory = { id, en, soon, hiring ->
                                        viewModel.launchAction("Category settings saved!") {
                                            viewModel.repository.updateCategoryFlags(id, en, soon, hiring)
                                        }
                                    },
                                    onSaveBrandSettings = { newBrand ->
                                        viewModel.launchAction("Official brand logo & settings saved!") {
                                            viewModel.repository.saveBrandSettings(newBrand)
                                        }
                                    },
                                    onPostAnnouncement = { t, b, aud ->
                                        viewModel.launchAction("Announcement published!") {
                                            viewModel.repository.createAnnouncement(t, b, aud)
                                        }
                                    },
                                    onResolveReport = { id, status ->
                                        viewModel.launchAction("Report resolved") {
                                            viewModel.repository.resolveReport(id, status)
                                        }
                                    },
                                    onBack = { currentScreen = AppScreen.Tab(PrimaryTab.PROFILE) },
                                )
                            }
                        }

                        // Floating feedback toast banner
                        androidx.compose.animation.AnimatedVisibility(
                            visible = statusMsg != null || errorMsg != null,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp),
                        ) {
                            val isError = errorMsg != null
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isError) Color(0xFF991B1B) else SuccessGreen,
                                shadowElevation = 6.dp,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = errorMsg ?: statusMsg ?: "",
                                        color = if (isError) Color.White else MidnightNavy,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    IconButton(onClick = { viewModel.clearBanner() }) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "Dismiss",
                                            tint = if (isError) Color.White else MidnightNavy,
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
