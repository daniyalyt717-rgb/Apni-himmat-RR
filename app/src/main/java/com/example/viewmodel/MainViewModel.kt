package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AdminAuditLog
import com.example.data.model.Announcement
import com.example.data.model.Bookmark
import com.example.data.model.BrandSettings
import com.example.data.model.Category
import com.example.data.model.ContentReport
import com.example.data.model.Course
import com.example.data.model.Enrollment
import com.example.data.model.HalalReviewLog
import com.example.data.model.Institution
import com.example.data.model.JobApplication
import com.example.data.model.JobPost
import com.example.data.model.Lesson
import com.example.data.model.ModeratedQA
import com.example.data.model.NotificationItem
import com.example.data.model.TeacherApplication
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.repository.ApniHimmatRepository
import com.example.data.seed.StarterCatalog
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    val repository: ApniHimmatRepository,
    val currentUserId: String,
    initialLanguage: String,
    initialDarkMode: Boolean,
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _isFounderAdmin = MutableStateFlow(repository.isCurrentUserFounderAdmin())
    val isFounderAdminState: StateFlow<Boolean> = _isFounderAdmin.asStateFlow()
    val isFounderAdmin: Boolean get() = _isFounderAdmin.value

    private fun <T> Flow<T>.safeState(initial: T): StateFlow<T> =
        this.catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(initial)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = initial,
        )

    private fun <T> adminStream(provider: () -> Flow<List<T>>): StateFlow<List<T>> =
        _isFounderAdmin
            .flatMapLatest { isAdmin -> if (isAdmin) provider() else flowOf(emptyList()) }
            .safeState(emptyList())

    val profile: StateFlow<UserProfile?> = repository.observeProfile(currentUserId).safeState(null)
    val brandSettings: StateFlow<BrandSettings> = repository.observeBrandSettings(currentUserId).safeState(StarterCatalog.defaultBrand)
    val cloudCategories: StateFlow<List<Category>> = repository.observeCategories(currentUserId).safeState(emptyList())
    val cloudCourses: StateFlow<List<Course>> = repository.observePublishedCourses(currentUserId).safeState(emptyList())
    val myTeacherCourses: StateFlow<List<Course>> = repository.observeTeacherCourses(currentUserId).safeState(emptyList())
    val enrollments: StateFlow<List<Enrollment>> = repository.observeEnrollments(currentUserId).safeState(emptyList())
    val bookmarks: StateFlow<List<Bookmark>> = repository.observeBookmarks(currentUserId).safeState(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = repository.observeNotifications(currentUserId).safeState(emptyList())
    val announcements: StateFlow<List<Announcement>> = repository.observeAnnouncements(currentUserId).safeState(emptyList())
    val myTeacherApplications: StateFlow<List<TeacherApplication>> = repository.observeMyTeacherApplications(currentUserId).safeState(emptyList())
    val myInstitutions: StateFlow<List<Institution>> = repository.observeMyInstitutions(currentUserId).safeState(emptyList())
    val verifiedInstitutions: StateFlow<List<Institution>> = repository.observeVerifiedInstitutions(currentUserId).safeState(emptyList())
    val cloudJobs: StateFlow<List<JobPost>> = repository.observePublishedJobs(currentUserId).safeState(emptyList())
    val myInstitutionJobs: StateFlow<List<JobPost>> = repository.observeMyInstitutionJobs(currentUserId).safeState(emptyList())
    val myJobApplications: StateFlow<List<JobApplication>> = repository.observeMyJobApplications(currentUserId).safeState(emptyList())
    val receivedJobApplications: StateFlow<List<JobApplication>> = repository.observeReceivedJobApplications(currentUserId).safeState(emptyList())

    // Admin-only live streams (reactively activated once Founder/Admin status is verified)
    val adminUsers: StateFlow<List<UserProfile>> = adminStream { repository.observeAllUsers(currentUserId) }
    val adminAllCourses: StateFlow<List<Course>> = adminStream { repository.observeAllCoursesAdmin(currentUserId) }
    val adminTeacherApps: StateFlow<List<TeacherApplication>> = adminStream { repository.observeAllTeacherApplicationsAdmin(currentUserId) }
    val adminInstitutions: StateFlow<List<Institution>> = adminStream { repository.observeAllInstitutionsAdmin(currentUserId) }
    val adminJobs: StateFlow<List<JobPost>> = adminStream { repository.observeAllJobsAdmin(currentUserId) }
    val adminHalalLogs: StateFlow<List<HalalReviewLog>> = adminStream { repository.observeHalalLogs(currentUserId) }
    val adminReports: StateFlow<List<ContentReport>> = adminStream { repository.observeReportsAdmin(currentUserId) }
    val adminAuditLogs: StateFlow<List<AdminAuditLog>> = adminStream { repository.observeAuditLogsAdmin(currentUserId) }

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(initialLanguage, initialDarkMode)
            _isFounderAdmin.value = repository.isCurrentUserFounderAdmin()
        }
    }

    fun effectiveRole(): UserRole {
        if (isFounderAdmin) return UserRole.ADMIN
        return UserRole.safe(profile.value?.role)
    }

    fun clearBanner() {
        _statusMessage.value = null
        _errorMessage.value = null
    }

    fun launchAction(successMsg: String? = null, block: suspend () -> Result<*>) {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            val res = block()
            _isBusy.value = false
            res.onSuccess {
                if (!successMsg.isNullOrBlank()) _statusMessage.value = successMsg
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "Operation failed. Please check your connection."
            }
        }
    }

    fun observeLessonsFor(course: Course): Flow<List<Lesson>> {
        val isOwnerOrAdmin = isFounderAdmin || course.teacherId == currentUserId
        return repository.observeLessons(course.id, currentUserId, isOwnerOrAdmin)
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                emit(emptyList())
            }
    }

    fun observeQaFor(course: Course): Flow<List<ModeratedQA>> {
        val isOwnerOrAdmin = isFounderAdmin || course.teacherId == currentUserId
        return repository.observeCourseQa(course.id, currentUserId, isOwnerOrAdmin)
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                emit(emptyList())
            }
    }
}
