package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class UserRole(val label: String) {
    STUDENT("Student"),
    TEACHER("Teacher"),
    INSTITUTION("Institution"),
    ADMIN("Founder / Admin");

    companion object {
        fun safe(raw: String?): UserRole =
            enumValues<UserRole>().firstOrNull { it.name == raw } ?: STUDENT
    }
}

enum class CourseStatus(val label: String) {
    DRAFT("Draft"),
    PENDING_HALAL_REVIEW("Pending Halal Review"),
    PUBLISHED("Published"),
    REJECTED("Rejected");

    companion object {
        fun safe(raw: String?): CourseStatus =
            enumValues<CourseStatus>().firstOrNull { it.name == raw } ?: DRAFT
    }
}

enum class ApplicationStatus(val label: String) {
    SUBMITTED("Submitted"),
    UNDER_REVIEW("Under Review"),
    SHORTLISTED("Shortlisted"),
    INTERVIEW("Interview"),
    APPROVED("Approved"),
    REJECTED("Rejected");

    companion object {
        fun safe(raw: String?): ApplicationStatus =
            enumValues<ApplicationStatus>().firstOrNull { it.name == raw } ?: SUBMITTED
    }
}

enum class InstitutionStatus(val label: String) {
    PENDING_VERIFICATION("Pending Verification"),
    VERIFIED("Verified"),
    REJECTED("Rejected"),
    SUSPENDED("Suspended");

    companion object {
        fun safe(raw: String?): InstitutionStatus =
            enumValues<InstitutionStatus>().firstOrNull { it.name == raw } ?: PENDING_VERIFICATION
    }
}

enum class WorkMode(val label: String) {
    ONLINE("Online"),
    OFFLINE("Offline"),
    HYBRID("Hybrid");

    companion object {
        fun safe(raw: String?): WorkMode =
            enumValues<WorkMode>().firstOrNull { it.name == raw } ?: ONLINE
    }
}

enum class EmploymentType(val label: String) {
    FULL_TIME("Full-Time"),
    PART_TIME("Part-Time"),
    CONTRACT("Contract");

    companion object {
        fun safe(raw: String?): EmploymentType =
            enumValues<EmploymentType>().firstOrNull { it.name == raw } ?: FULL_TIME
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val role: String = "STUDENT",
    val preferredLanguage: String = "en",
    val darkMode: Boolean = true,
    val suspended: Boolean = false,
    val accountDeletionRequested: Boolean = false,
    val onboardingCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BrandSettings(
    @DocumentId val id: String = "main",
    val appName: String = "Apni Himmat RR",
    val tagline: String = "LEARN WITH PURPOSE. GROW WITH CONFIDENCE.",
    val founderName: String = "Ragib Rehan",
    val logoBase64: String = "",
    val appIconBase64: String = "",
    val primaryHex: String = "#0F766E",
    val accentHex: String = "#D4AF37",
    val navyHex: String = "#0B1120",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Category(
    @DocumentId val id: String = "",
    val name: String = "",
    val nameUrdu: String = "",
    val nameArabic: String = "",
    val nameHindi: String = "",
    val slug: String = "",
    val subtitle: String = "",
    val description: String = "",
    val iconKey: String = "menu_book",
    val enabled: Boolean = true,
    val comingSoon: Boolean = false,
    val hiringOpen: Boolean = true,
    val featured: Boolean = false,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Course(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val description: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val level: String = "All Levels",
    val language: String = "English / Urdu",
    val durationLabel: String = "6 Modules",
    val status: String = "PENDING_HALAL_REVIEW",
    val halalApproved: Boolean = false,
    val featured: Boolean = false,
    val lessonCount: Long = 0L,
    val rejectionReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Lesson(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val courseStatus: String = "PUBLISHED",
    val teacherId: String = "",
    val title: String = "",
    val description: String = "",
    val videoUrl: String = "",
    val notesSummary: String = "",
    val resourceLabel: String = "",
    val durationMinutes: Long = 15L,
    val sortOrder: Long = 1L,
    val quizQuestion: String = "",
    val quizOptions: List<String> = emptyList(),
    val quizCorrectIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ModeratedQA(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val teacherId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val question: String = "",
    val answer: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Enrollment(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val categoryId: String = "",
    val completedLessonIds: List<String> = emptyList(),
    val totalLessons: Long = 1L,
    val progressPercent: Long = 0L,
    val lastLessonId: String = "",
    val quizScore: Long = 0L,
    val certificateIssued: Boolean = false,
    @ServerTimestamp val enrolledAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Bookmark(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val categoryName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "SYSTEM",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TeacherApplication(
    @DocumentId val id: String = "",
    val applicantId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val gender: String = "",
    val subject: String = "",
    val qualification: String = "",
    val experienceYears: Long = 0L,
    val classPreference: String = "",
    val languages: List<String> = emptyList(),
    val bio: String = "",
    val demoVideoUrl: String = "",
    val resumeFileName: String = "",
    val status: String = "SUBMITTED",
    val adminNotes: String = "",
    val interviewDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Institution(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val institutionType: String = "College",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val website: String = "",
    val representativeName: String = "",
    val verificationDocName: String = "",
    val description: String = "",
    val status: String = "PENDING_VERIFICATION",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class JobPost(
    @DocumentId val id: String = "",
    val institutionId: String = "",
    val institutionOwnerId: String = "",
    val institutionName: String = "",
    val title: String = "",
    val subject: String = "",
    val location: String = "",
    val workMode: String = "ONLINE",
    val employmentType: String = "FULL_TIME",
    val qualification: String = "",
    val experienceLabel: String = "",
    val salaryRange: String = "",
    val deadline: String = "",
    val description: String = "",
    val status: String = "PUBLISHED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class JobApplication(
    @DocumentId val id: String = "",
    val jobId: String = "",
    val jobTitle: String = "",
    val institutionId: String = "",
    val institutionOwnerId: String = "",
    val institutionName: String = "",
    val applicantId: String = "",
    val applicantName: String = "",
    val applicantEmail: String = "",
    val subject: String = "",
    val experienceSummary: String = "",
    val resumeFileName: String = "",
    val coverNote: String = "",
    val status: String = "SUBMITTED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class HalalReviewLog(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val reviewerId: String = "",
    val reviewerName: String = "",
    val checkRespectfulLanguage: Boolean = false,
    val checkAppropriateVisuals: Boolean = false,
    val checkAppropriateAudio: Boolean = false,
    val checkEducationalAccuracy: Boolean = false,
    val checkNoVulgarMaterial: Boolean = false,
    val checkNoMisleadingClaims: Boolean = false,
    val checkNoSpam: Boolean = false,
    val checkNoHarmfulContent: Boolean = false,
    val allChecksPassed: Boolean = false,
    val decision: String = "APPROVED",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val audience: String = "All Users",
    val authorName: String = "Ragib Rehan",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ContentReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetType: String = "COURSE",
    val targetId: String = "",
    val targetTitle: String = "",
    val reason: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdminAuditLog(
    @DocumentId val id: String = "",
    val actorId: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val targetType: String = "",
    val targetId: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
