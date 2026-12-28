package com.example.data.repository

import com.example.data.auth.FOUNDER_ADMIN_EMAIL
import com.example.data.firestore.OperationType
import com.example.data.firestore.handleFirestoreError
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
import com.example.data.seed.StarterCatalog
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ApniHimmatRepository(
    private val db: FirebaseFirestore,
) {
    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private var cachedBootstrapAdmin: Boolean = false

    fun isCurrentUserFounderAdmin(): Boolean {
        val u = auth.currentUser ?: return false
        if (cachedBootstrapAdmin) return true
        return u.isEmailVerified && u.email.equals(FOUNDER_ADMIN_EMAIL, ignoreCase = true)
    }

    suspend fun claimOrCheckFirstFounderAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (!user.isEmailVerified) return false
        if (user.email.equals(FOUNDER_ADMIN_EMAIL, ignoreCase = true)) {
            cachedBootstrapAdmin = true
            return true
        }
        return try {
            val bootRef = db.collection("config").document("bootstrap")
            val snap = bootRef.get().await()
            if (!snap.exists()) {
                bootRef.set(
                    mapOf(
                        "founderUid" to user.uid,
                        "founderEmail" to (user.email ?: "").take(160),
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
                cachedBootstrapAdmin = true
                true
            } else {
                val isFounder = snap.getString("founderUid") == user.uid
                cachedBootstrapAdmin = isFounder
                isFounder
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, uid: String): Flow<T> =
        this.catch { error ->
            val firestoreErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreErr == null && error is CancellationException) throw error
            val toLog = firestoreErr ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // ---------- Profiles ----------
    suspend fun ensureUserProfile(preferredLanguage: String, darkMode: Boolean): Result<UserProfile> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/${user.uid}"
        return try {
            val claimedAdmin = claimOrCheckFirstFounderAdmin()
            val docRef = db.collection("users").document(user.uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val role = if (claimedAdmin) "ADMIN" else "STUDENT"
                val payload = mapOf(
                    "userId" to user.uid,
                    "displayName" to (user.displayName?.take(100)?.ifBlank { "Learner" } ?: "Learner"),
                    "email" to (user.email?.take(160) ?: ""),
                    "photoUrl" to (user.photoUrl?.toString()?.take(500) ?: ""),
                    "role" to role,
                    "preferredLanguage" to preferredLanguage,
                    "darkMode" to darkMode,
                    "suspended" to false,
                    "accountDeletionRequested" to false,
                    "onboardingCompleted" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(payload).await()
                val created = docRef.get().await()
                    .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfile(userId = user.uid, displayName = user.displayName ?: "Learner", role = role)
                Result.success(created)
            } else {
                val profile = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfile(userId = user.uid, displayName = user.displayName ?: "Learner")
                Result.success(profile)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId).snapshots()
            .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.GET, "users/$userId", userId)

    fun observeAllUsers(adminUid: String): Flow<List<UserProfile>> =
        db.collection("users").snapshots()
            .map { it.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "users", adminUid)

    suspend fun updateUserPreferences(
        userId: String,
        displayName: String? = null,
        preferredLanguage: String? = null,
        darkMode: Boolean? = null,
        accountDeletionRequested: Boolean? = null,
    ): Result<Unit> = runMutation(OperationType.UPDATE, "users/$userId") {
        val uid = requireUserId()
        check(uid == userId) { "Cannot update another user's profile." }
        val updates = mutableMapOf<String, Any>(
            "updatedAt" to FieldValue.serverTimestamp()
        )
        displayName?.take(100)?.takeIf { it.isNotBlank() }?.let { updates["displayName"] = it }
        preferredLanguage?.let { updates["preferredLanguage"] = it }
        darkMode?.let { updates["darkMode"] = it }
        accountDeletionRequested?.let { updates["accountDeletionRequested"] = it }
        db.collection("users").document(userId).update(updates).await()
    }

    suspend fun adminUpdateUser(targetUserId: String, role: String? = null, suspended: Boolean? = null): Result<Unit> =
        runMutation(OperationType.UPDATE, "users/$targetUserId") {
            val uid = requireUserId()
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            role?.let { updates["role"] = it }
            suspended?.let { updates["suspended"] = it }
            db.collection("users").document(targetUserId).update(updates).await()
            writeAuditLog(uid, "USER_UPDATE", "USER", targetUserId, "role=$role suspended=$suspended")
        }

    // ---------- Brand Settings ----------
    fun observeBrandSettings(userId: String): Flow<BrandSettings> =
        db.collection("brand_settings").document("main").snapshots()
            .map { snap ->
                snap.toObject(BrandSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: StarterCatalog.defaultBrand
            }
            .logFirestoreErrors(OperationType.GET, "brand_settings/main", userId)

    suspend fun saveBrandSettings(settings: BrandSettings): Result<Unit> =
        runMutation(OperationType.WRITE, "brand_settings/main") {
            val uid = requireUserId()
            val ref = db.collection("brand_settings").document("main")
            val exists = ref.get().await().exists()
            val payload = mapOf(
                "appName" to settings.appName.trim().take(80),
                "tagline" to settings.tagline.trim().take(160),
                "founderName" to settings.founderName.trim().take(80),
                "logoBase64" to settings.logoBase64.take(255000),
                "appIconBase64" to settings.appIconBase64.take(195000),
                "primaryHex" to settings.primaryHex.take(16),
                "accentHex" to settings.accentHex.take(16),
                "navyHex" to settings.navyHex.take(16),
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (exists) ref.update(payload).await() else ref.set(payload).await()
            writeAuditLog(uid, "BRAND_UPDATE", "BRAND_SETTINGS", "main", "Updated brand settings: ${settings.appName}")
        }

    // ---------- Categories ----------
    fun observeCategories(userId: String): Flow<List<Category>> =
        db.collection("categories").snapshots()
            .map { snap ->
                snap.toObjects(Category::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logFirestoreErrors(OperationType.LIST, "categories", userId)

    suspend fun updateCategoryFlags(
        categoryId: String,
        enabled: Boolean,
        comingSoon: Boolean,
        hiringOpen: Boolean,
    ): Result<Unit> = runMutation(OperationType.UPDATE, "categories/$categoryId") {
        val uid = requireUserId()
        val ref = db.collection("categories").document(categoryId)
        val snap = ref.get().await()
        if (snap.exists()) {
            ref.update(
                mapOf(
                    "enabled" to enabled,
                    "comingSoon" to comingSoon,
                    "hiringOpen" to hiringOpen,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } else {
            val base = StarterCatalog.categories.firstOrNull { it.id == categoryId }
                ?: error("Category not found: $categoryId")
            ref.set(
                mapOf(
                    "name" to base.name,
                    "nameUrdu" to base.nameUrdu,
                    "nameArabic" to base.nameArabic,
                    "nameHindi" to base.nameHindi,
                    "slug" to base.slug,
                    "subtitle" to base.subtitle,
                    "description" to base.description,
                    "iconKey" to base.iconKey,
                    "enabled" to enabled,
                    "comingSoon" to comingSoon,
                    "hiringOpen" to hiringOpen,
                    "featured" to base.featured,
                    "sortOrder" to base.sortOrder,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
        writeAuditLog(uid, "CATEGORY_TOGGLE", "CATEGORY", categoryId, "enabled=$enabled comingSoon=$comingSoon hiring=$hiringOpen")
    }

    // ---------- Courses ----------
    fun observePublishedCourses(userId: String): Flow<List<Course>> =
        db.collection("courses").whereEqualTo("status", "PUBLISHED").snapshots()
            .map { it.toObjects(Course::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "courses", userId)

    fun observeTeacherCourses(teacherId: String): Flow<List<Course>> =
        db.collection("courses").whereEqualTo("teacherId", teacherId).snapshots()
            .map { it.toObjects(Course::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "courses", teacherId)

    fun observeAllCoursesAdmin(adminUid: String): Flow<List<Course>> =
        db.collection("courses").snapshots()
            .map { it.toObjects(Course::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "courses", adminUid)

    suspend fun createCourseForHalalReview(
        title: String,
        subtitle: String,
        description: String,
        categoryId: String,
        categoryName: String,
        teacherName: String,
        level: String,
        language: String,
        durationLabel: String,
    ): Result<String> = runMutationValue(OperationType.CREATE, "courses") {
        val uid = requireUserId()
        require(title.trim().length >= 2) { "Course title must be at least 2 characters." }
        val docRef = db.collection("courses").document()
        val payload = mapOf(
            "title" to title.trim().take(140),
            "subtitle" to subtitle.trim().take(200),
            "description" to description.trim().take(2000),
            "categoryId" to categoryId,
            "categoryName" to categoryName.take(100),
            "teacherId" to uid,
            "teacherName" to teacherName.trim().take(100).ifBlank { "Educator" },
            "level" to level.take(50),
            "language" to language.take(40),
            "durationLabel" to durationLabel.take(60),
            "status" to "PENDING_HALAL_REVIEW",
            "halalApproved" to false,
            "featured" to false,
            "lessonCount" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(payload).await()
        sendNotification(
            uid,
            "Course Submitted for Halal Review",
            "\"${title.trim()}\" is now in the mandatory Halal Content Review queue.",
            "COURSE_REVIEW",
        )
        docRef.id
    }

    suspend fun addLessonToCourse(
        course: Course,
        title: String,
        description: String,
        videoUrl: String,
        notesSummary: String,
        resourceLabel: String,
        durationMinutes: Long,
        quizQuestion: String,
        quizOptions: List<String>,
        quizCorrectIndex: Long,
    ): Result<Unit> = runMutation(OperationType.CREATE, "courses/${course.id}/lessons") {
        val uid = requireUserId()
        require(course.id.isNotBlank()) { "Invalid course ID" }
        require(title.trim().length >= 2) { "Lesson title too short" }
        val lessonRef = db.collection("courses").document(course.id).collection("lessons").document()
        val cleanOpts = quizOptions.map { it.trim() }.filter { it.isNotEmpty() }.take(6)
        val payload = mutableMapOf<String, Any>(
            "courseId" to course.id,
            "courseStatus" to course.status,
            "teacherId" to uid,
            "title" to title.trim().take(140),
            "description" to description.trim().take(1500),
            "videoUrl" to videoUrl.trim().take(500),
            "notesSummary" to notesSummary.trim().take(2500),
            "resourceLabel" to resourceLabel.trim().take(160),
            "durationMinutes" to durationMinutes.coerceIn(1L, 600L),
            "sortOrder" to (course.lessonCount + 1L).coerceIn(1L, 500L),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        if (quizQuestion.isNotBlank() && cleanOpts.size >= 2) {
            payload["quizQuestion"] = quizQuestion.trim().take(400)
            payload["quizOptions"] = cleanOpts
            payload["quizCorrectIndex"] = quizCorrectIndex.coerceIn(0L, (cleanOpts.size - 1).toLong())
        }
        lessonRef.set(payload).await()
        db.collection("courses").document(course.id).update(
            mapOf(
                "lessonCount" to (course.lessonCount + 1L),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    fun observeLessons(courseId: String, userId: String, isAdminOrOwner: Boolean): Flow<List<Lesson>> {
        val query = if (isAdminOrOwner) {
            db.collection("courses").document(courseId).collection("lessons")
        } else {
            db.collection("courses").document(courseId).collection("lessons")
                .whereEqualTo("courseStatus", "PUBLISHED")
        }
        return query.snapshots()
            .map { snap ->
                snap.toObjects(Lesson::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logFirestoreErrors(OperationType.LIST, "courses/$courseId/lessons", userId)
    }

    // ---------- Halal Review & Moderation ----------
    suspend fun submitHalalReview(
        course: Course,
        checks: List<Boolean>,
        approve: Boolean,
        notes: String,
    ): Result<Unit> = runMutation(OperationType.WRITE, "halal_review_logs") {
        val uid = requireUserId()
        require(checks.size == 8) { "All 8 halal checklist items required." }
        val allPassed = checks.all { it }
        require(!approve || allPassed) { "Cannot approve course until all 8 halal checks pass." }

        val logRef = db.collection("halal_review_logs").document()
        logRef.set(
            mapOf(
                "courseId" to course.id,
                "courseTitle" to course.title.take(140),
                "reviewerId" to uid,
                "reviewerName" to (auth.currentUser?.displayName ?: "Ragib Rehan").take(100),
                "checkRespectfulLanguage" to checks[0],
                "checkAppropriateVisuals" to checks[1],
                "checkAppropriateAudio" to checks[2],
                "checkEducationalAccuracy" to checks[3],
                "checkNoVulgarMaterial" to checks[4],
                "checkNoMisleadingClaims" to checks[5],
                "checkNoSpam" to checks[6],
                "checkNoHarmfulContent" to checks[7],
                "allChecksPassed" to allPassed,
                "decision" to if (approve) "APPROVED" else "REJECTED",
                "notes" to notes.trim().take(1000),
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()

        val courseRef = db.collection("courses").document(course.id)
        courseRef.update(
            mapOf(
                "status" to if (approve) "PUBLISHED" else "REJECTED",
                "halalApproved" to approve,
                "rejectionReason" to if (approve) "" else notes.trim().take(500),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()

        // Propagate status onto existing lessons for safe list queries
        val lessons = courseRef.collection("lessons").get().await()
        for (doc in lessons.documents) {
            doc.reference.update(
                mapOf(
                    "courseStatus" to if (approve) "PUBLISHED" else "REJECTED",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }

        sendNotification(
            course.teacherId,
            if (approve) "Course Approved & Published" else "Course Review Returned",
            if (approve) "\"${course.title}\" passed Halal Content Review and is now live."
            else "\"${course.title}\" was not approved yet: ${notes.ifBlank { "Please review guidelines." }}",
            "HALAL_REVIEW",
        )
        writeAuditLog(
            uid,
            if (approve) "COURSE_APPROVED" else "COURSE_REJECTED",
            "COURSE",
            course.id,
            "allChecksPassed=$allPassed notes=${notes.take(120)}",
        )
    }

    fun observeHalalLogs(adminUid: String): Flow<List<HalalReviewLog>> =
        db.collection("halal_review_logs").snapshots()
            .map { it.toObjects(HalalReviewLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "halal_review_logs", adminUid)

    // ---------- Moderated Q&A ----------
    fun observeCourseQa(courseId: String, userId: String, teacherOrAdmin: Boolean): Flow<List<ModeratedQA>> {
        val query = if (teacherOrAdmin) {
            db.collection("courses").document(courseId).collection("qa")
        } else {
            db.collection("courses").document(courseId).collection("qa")
                .whereEqualTo("status", "APPROVED")
        }
        return query.snapshots()
            .map { it.toObjects(ModeratedQA::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "courses/$courseId/qa", userId)
    }

    suspend fun submitQuestion(course: Course, question: String): Result<Unit> =
        runMutation(OperationType.CREATE, "courses/${course.id}/qa") {
            val uid = requireUserId()
            require(question.trim().length >= 3) { "Please enter a valid question." }
            db.collection("courses").document(course.id).collection("qa").document().set(
                mapOf(
                    "courseId" to course.id,
                    "teacherId" to course.teacherId,
                    "authorId" to uid,
                    "authorName" to (auth.currentUser?.displayName ?: "Student").take(100),
                    "question" to question.trim().take(800),
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }

    suspend fun answerQa(courseId: String, qaId: String, answer: String, approve: Boolean): Result<Unit> =
        runMutation(OperationType.UPDATE, "courses/$courseId/qa/$qaId") {
            requireUserId()
            db.collection("courses").document(courseId).collection("qa").document(qaId).update(
                mapOf(
                    "answer" to answer.trim().take(1200),
                    "status" to if (approve) "APPROVED" else "REJECTED",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }

    // ---------- Enrollments & Bookmarks ----------
    fun observeEnrollments(userId: String): Flow<List<Enrollment>> =
        db.collection("users").document(userId).collection("enrollments").snapshots()
            .map { it.toObjects(Enrollment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "users/$userId/enrollments", userId)

    fun observeBookmarks(userId: String): Flow<List<Bookmark>> =
        db.collection("users").document(userId).collection("bookmarks").snapshots()
            .map { it.toObjects(Bookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "users/$userId/bookmarks", userId)

    suspend fun enrollInCourse(course: Course, totalLessons: Long): Result<Unit> =
        runMutation(OperationType.CREATE, "users/self/enrollments/${course.id}") {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("enrollments").document(course.id)
            if (!ref.get().await().exists()) {
                ref.set(
                    mapOf(
                        "courseId" to course.id,
                        "courseTitle" to course.title.take(160),
                        "categoryId" to course.categoryId,
                        "completedLessonIds" to emptyList<String>(),
                        "totalLessons" to totalLessons.coerceAtLeast(1L),
                        "progressPercent" to 0L,
                        "lastLessonId" to "",
                        "quizScore" to 0L,
                        "certificateIssued" to false,
                        "enrolledAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
        }

    suspend fun markLessonComplete(
        course: Course,
        lessonId: String,
        totalLessons: Long,
        quizScore: Long? = null,
    ): Result<Unit> = runMutation(OperationType.UPDATE, "users/self/enrollments/${course.id}") {
        val uid = requireUserId()
        val ref = db.collection("users").document(uid).collection("enrollments").document(course.id)
        val snap = ref.get().await()
        val safeTotal = totalLessons.coerceAtLeast(1L)
        if (!snap.exists()) {
            val progress = ((1f / safeTotal) * 100f).toLong().coerceIn(0L, 100L)
            ref.set(
                mapOf(
                    "courseId" to course.id,
                    "courseTitle" to course.title.take(160),
                    "categoryId" to course.categoryId,
                    "completedLessonIds" to listOf(lessonId),
                    "totalLessons" to safeTotal,
                    "progressPercent" to progress,
                    "lastLessonId" to lessonId,
                    "quizScore" to (quizScore ?: 0L).coerceIn(0L, 100L),
                    "certificateIssued" to (progress >= 100L),
                    "enrolledAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } else {
            @Suppress("UNCHECKED_CAST")
            val current = (snap.get("completedLessonIds") as? List<String>) ?: emptyList()
            val updated = (current + lessonId).distinct().take(200)
            val progress = ((updated.size.toFloat() / safeTotal) * 100f).toLong().coerceIn(0L, 100L)
            val oldQuiz = snap.getLong("quizScore") ?: 0L
            val newQuiz = maxOf(oldQuiz, (quizScore ?: 0L).coerceIn(0L, 100L))
            ref.update(
                mapOf(
                    "completedLessonIds" to updated,
                    "totalLessons" to safeTotal,
                    "progressPercent" to progress,
                    "lastLessonId" to lessonId,
                    "quizScore" to newQuiz,
                    "certificateIssued" to (progress >= 100L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    suspend fun toggleBookmark(course: Course, currentlyBookmarked: Boolean): Result<Unit> =
        runMutation(OperationType.WRITE, "users/self/bookmarks/${course.id}") {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("bookmarks").document(course.id)
            if (currentlyBookmarked) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "courseId" to course.id,
                        "courseTitle" to course.title.take(160),
                        "categoryName" to course.categoryName.take(100),
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
        }

    // ---------- Teacher Applications ----------
    fun observeMyTeacherApplications(userId: String): Flow<List<TeacherApplication>> =
        db.collection("teacher_applications").whereEqualTo("applicantId", userId).snapshots()
            .map { it.toObjects(TeacherApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "teacher_applications", userId)

    fun observeAllTeacherApplicationsAdmin(adminUid: String): Flow<List<TeacherApplication>> =
        db.collection("teacher_applications").snapshots()
            .map { it.toObjects(TeacherApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "teacher_applications", adminUid)

    suspend fun submitTeacherApplication(app: TeacherApplication): Result<Unit> =
        runMutation(OperationType.CREATE, "teacher_applications") {
            val uid = requireUserId()
            require(app.fullName.trim().length >= 2) { "Full name is required." }
            require(app.email.trim().contains("@")) { "Valid email is required." }
            val docRef = db.collection("teacher_applications").document()
            docRef.set(
                mapOf(
                    "applicantId" to uid,
                    "fullName" to app.fullName.trim().take(120),
                    "email" to app.email.trim().take(160),
                    "phone" to app.phone.trim().take(40),
                    "gender" to app.gender.trim().take(40),
                    "subject" to app.subject.trim().take(80),
                    "qualification" to app.qualification.trim().take(160),
                    "experienceYears" to app.experienceYears.coerceIn(0L, 60L),
                    "classPreference" to app.classPreference.trim().take(80),
                    "languages" to app.languages.take(10),
                    "bio" to app.bio.trim().take(1200),
                    "demoVideoUrl" to app.demoVideoUrl.trim().take(500),
                    "resumeFileName" to app.resumeFileName.trim().take(160),
                    "status" to "SUBMITTED",
                    "adminNotes" to "",
                    "interviewDate" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            sendNotification(
                uid,
                "Teacher Application Received",
                "Thank you, ${app.fullName.trim()}. Your ${app.subject} teaching application is under review.",
                "TEACHER_APP",
            )
        }

    suspend fun adminUpdateTeacherApplication(
        app: TeacherApplication,
        newStatus: String,
        adminNotes: String,
        interviewDate: String,
    ): Result<Unit> = runMutation(OperationType.UPDATE, "teacher_applications/${app.id}") {
        val uid = requireUserId()
        db.collection("teacher_applications").document(app.id).update(
            mapOf(
                "status" to newStatus,
                "adminNotes" to adminNotes.trim().take(1000),
                "interviewDate" to interviewDate.trim().take(100),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        if (newStatus == "APPROVED") {
            db.collection("users").document(app.applicantId).update(
                mapOf("role" to "TEACHER", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }
        sendNotification(
            app.applicantId,
            "Teacher Application: ${newStatus.replace("_", " ")}",
            if (interviewDate.isNotBlank()) "Interview scheduled: $interviewDate. $adminNotes"
            else adminNotes.ifBlank { "Your application status is now ${newStatus.replace("_", " ")}." },
            "TEACHER_APP",
        )
        writeAuditLog(uid, "TEACHER_APP_$newStatus", "TEACHER_APPLICATION", app.id, adminNotes.take(120))
    }

    // ---------- Institutions & Job Marketplace ----------
    fun observeVerifiedInstitutions(userId: String): Flow<List<Institution>> =
        db.collection("institutions").whereEqualTo("status", "VERIFIED").snapshots()
            .map { it.toObjects(Institution::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "institutions", userId)

    fun observeMyInstitutions(userId: String): Flow<List<Institution>> =
        db.collection("institutions").whereEqualTo("ownerId", userId).snapshots()
            .map { it.toObjects(Institution::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "institutions", userId)

    fun observeAllInstitutionsAdmin(adminUid: String): Flow<List<Institution>> =
        db.collection("institutions").snapshots()
            .map { it.toObjects(Institution::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "institutions", adminUid)

    suspend fun registerInstitution(inst: Institution): Result<Unit> =
        runMutation(OperationType.CREATE, "institutions") {
            val uid = requireUserId()
            require(inst.name.trim().length >= 2) { "Institution name is required." }
            db.collection("institutions").document().set(
                mapOf(
                    "ownerId" to uid,
                    "name" to inst.name.trim().take(140),
                    "institutionType" to inst.institutionType.take(80),
                    "email" to inst.email.trim().take(160),
                    "phone" to inst.phone.trim().take(40),
                    "address" to inst.address.trim().take(300),
                    "website" to inst.website.trim().take(240),
                    "representativeName" to inst.representativeName.trim().take(120),
                    "verificationDocName" to inst.verificationDocName.trim().take(160),
                    "description" to inst.description.trim().take(1200),
                    "status" to "PENDING_VERIFICATION",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            sendNotification(
                uid,
                "Institution Submitted for Verification",
                "\"${inst.name.trim()}\" is awaiting founder verification before publishing vacancies.",
                "INSTITUTION",
            )
        }

    suspend fun adminUpdateInstitutionStatus(inst: Institution, status: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "institutions/${inst.id}") {
            val uid = requireUserId()
            db.collection("institutions").document(inst.id).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            if (status == "VERIFIED") {
                db.collection("users").document(inst.ownerId).update(
                    mapOf("role" to "INSTITUTION", "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            sendNotification(
                inst.ownerId,
                "Institution Status: ${status.replace("_", " ")}",
                "\"${inst.name}\" is now ${status.replace("_", " ")}.",
                "INSTITUTION",
            )
            writeAuditLog(uid, "INSTITUTION_$status", "INSTITUTION", inst.id, inst.name)
        }

    fun observePublishedJobs(userId: String): Flow<List<JobPost>> =
        db.collection("job_posts").whereEqualTo("status", "PUBLISHED").snapshots()
            .map { it.toObjects(JobPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "job_posts", userId)

    fun observeMyInstitutionJobs(ownerUid: String): Flow<List<JobPost>> =
        db.collection("job_posts").whereEqualTo("institutionOwnerId", ownerUid).snapshots()
            .map { it.toObjects(JobPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "job_posts", ownerUid)

    fun observeAllJobsAdmin(adminUid: String): Flow<List<JobPost>> =
        db.collection("job_posts").snapshots()
            .map { it.toObjects(JobPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "job_posts", adminUid)

    suspend fun createJobPost(institution: Institution, job: JobPost): Result<Unit> =
        runMutation(OperationType.CREATE, "job_posts") {
            val uid = requireUserId()
            val status = if (institution.status == "VERIFIED") "PUBLISHED" else "PENDING"
            db.collection("job_posts").document().set(
                mapOf(
                    "institutionId" to institution.id,
                    "institutionOwnerId" to uid,
                    "institutionName" to institution.name.take(140),
                    "title" to job.title.trim().take(140),
                    "subject" to job.subject.trim().take(80),
                    "location" to job.location.trim().take(160),
                    "workMode" to job.workMode,
                    "employmentType" to job.employmentType,
                    "qualification" to job.qualification.trim().take(200),
                    "experienceLabel" to job.experienceLabel.trim().take(80),
                    "salaryRange" to job.salaryRange.trim().take(100),
                    "deadline" to job.deadline.trim().take(60),
                    "description" to job.description.trim().take(1800),
                    "status" to status,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }

    suspend fun adminUpdateJobStatus(jobId: String, status: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "job_posts/$jobId") {
            val uid = requireUserId()
            db.collection("job_posts").document(jobId).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            writeAuditLog(uid, "JOB_$status", "JOB_POST", jobId, "status=$status")
        }

    fun observeMyJobApplications(userId: String): Flow<List<JobApplication>> =
        db.collection("job_applications").whereEqualTo("applicantId", userId).snapshots()
            .map { it.toObjects(JobApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "job_applications", userId)

    fun observeReceivedJobApplications(ownerUid: String): Flow<List<JobApplication>> =
        db.collection("job_applications").whereEqualTo("institutionOwnerId", ownerUid).snapshots()
            .map { it.toObjects(JobApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "job_applications", ownerUid)

    suspend fun applyForJob(job: JobPost, applicantName: String, applicantEmail: String, exp: String, resumeName: String, coverNote: String): Result<Unit> =
        runMutation(OperationType.CREATE, "job_applications") {
            val uid = requireUserId()
            db.collection("job_applications").document().set(
                mapOf(
                    "jobId" to job.id,
                    "jobTitle" to job.title.take(140),
                    "institutionId" to job.institutionId,
                    "institutionOwnerId" to job.institutionOwnerId,
                    "institutionName" to job.institutionName.take(140),
                    "applicantId" to uid,
                    "applicantName" to applicantName.trim().take(120),
                    "applicantEmail" to applicantEmail.trim().take(160),
                    "subject" to job.subject.take(80),
                    "experienceSummary" to exp.trim().take(500),
                    "resumeFileName" to resumeName.trim().take(160),
                    "coverNote" to coverNote.trim().take(1000),
                    "status" to "SUBMITTED",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            sendNotification(uid, "Job Application Sent", "Applied for \"${job.title}\" at ${job.institutionName}.", "JOB_APP")
        }

    suspend fun updateJobApplicationStatus(app: JobApplication, status: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "job_applications/${app.id}") {
            requireUserId()
            db.collection("job_applications").document(app.id).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    // ---------- Notifications, Announcements, Reports, Audit Logs ----------
    fun observeNotifications(userId: String): Flow<List<NotificationItem>> =
        db.collection("users").document(userId).collection("notifications").snapshots()
            .map { snap ->
                snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "users/$userId/notifications", userId)

    suspend fun markNotificationRead(userId: String, notificationId: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "users/$userId/notifications/$notificationId") {
            db.collection("users").document(userId).collection("notifications").document(notificationId)
                .update(mapOf("read" to true)).await()
        }

    suspend fun deleteNotification(userId: String, notificationId: String): Result<Unit> =
        runMutation(OperationType.DELETE, "users/$userId/notifications/$notificationId") {
            db.collection("users").document(userId).collection("notifications").document(notificationId)
                .delete().await()
        }

    fun observeAnnouncements(userId: String): Flow<List<Announcement>> =
        db.collection("announcements").snapshots()
            .map { snap ->
                snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "announcements", userId)

    suspend fun createAnnouncement(title: String, body: String, audience: String): Result<Unit> =
        runMutation(OperationType.CREATE, "announcements") {
            val uid = requireUserId()
            val ref = db.collection("announcements").document()
            ref.set(
                mapOf(
                    "title" to title.trim().take(140),
                    "body" to body.trim().take(1200),
                    "audience" to audience.take(40),
                    "authorName" to (auth.currentUser?.displayName ?: "Ragib Rehan").take(100),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAuditLog(uid, "ANNOUNCEMENT_POSTED", "ANNOUNCEMENT", ref.id, title.take(100))
        }

    suspend fun submitContentReport(targetType: String, targetId: String, targetTitle: String, reason: String): Result<Unit> =
        runMutation(OperationType.CREATE, "reports") {
            val uid = requireUserId()
            db.collection("reports").document().set(
                mapOf(
                    "reporterId" to uid,
                    "targetType" to targetType.take(60),
                    "targetId" to targetId.take(128),
                    "targetTitle" to targetTitle.take(160),
                    "reason" to reason.trim().take(800),
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }

    fun observeReportsAdmin(adminUid: String): Flow<List<ContentReport>> =
        db.collection("reports").snapshots()
            .map { it.toObjects(ContentReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "reports", adminUid)

    suspend fun resolveReport(reportId: String, status: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "reports/$reportId") {
            val uid = requireUserId()
            db.collection("reports").document(reportId).update(mapOf("status" to status)).await()
            writeAuditLog(uid, "REPORT_$status", "REPORT", reportId, "")
        }

    fun observeAuditLogsAdmin(adminUid: String): Flow<List<AdminAuditLog>> =
        db.collection("admin_audit_logs").snapshots()
            .map { snap ->
                snap.toObjects(AdminAuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "admin_audit_logs", adminUid)

    // ---------- Admin One-Tap Starter Cloud Seed ----------
    suspend fun seedStarterCatalogToCloud(): Result<Unit> =
        runMutation(OperationType.WRITE, "seed_catalog") {
            val uid = requireUserId()
            val brandRef = db.collection("brand_settings").document("main")
            if (!brandRef.get().await().exists()) {
                val b = StarterCatalog.defaultBrand
                brandRef.set(
                    mapOf(
                        "appName" to b.appName,
                        "tagline" to b.tagline,
                        "founderName" to b.founderName,
                        "logoBase64" to "",
                        "appIconBase64" to "",
                        "primaryHex" to b.primaryHex,
                        "accentHex" to b.accentHex,
                        "navyHex" to b.navyHex,
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            for (cat in StarterCatalog.categories) {
                db.collection("categories").document(cat.id).set(
                    mapOf(
                        "name" to cat.name,
                        "nameUrdu" to cat.nameUrdu,
                        "nameArabic" to cat.nameArabic,
                        "nameHindi" to cat.nameHindi,
                        "slug" to cat.slug,
                        "subtitle" to cat.subtitle,
                        "description" to cat.description,
                        "iconKey" to cat.iconKey,
                        "enabled" to cat.enabled,
                        "comingSoon" to cat.comingSoon,
                        "hiringOpen" to cat.hiringOpen,
                        "featured" to cat.featured,
                        "sortOrder" to cat.sortOrder,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            for (course in StarterCatalog.courses) {
                db.collection("courses").document(course.id).set(
                    mapOf(
                        "title" to course.title,
                        "subtitle" to course.subtitle,
                        "description" to course.description,
                        "categoryId" to course.categoryId,
                        "categoryName" to course.categoryName,
                        "teacherId" to uid,
                        "teacherName" to course.teacherName,
                        "level" to course.level,
                        "language" to course.language,
                        "durationLabel" to course.durationLabel,
                        "status" to "PUBLISHED",
                        "halalApproved" to true,
                        "featured" to course.featured,
                        "lessonCount" to course.lessonCount,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
                val lessons = StarterCatalog.lessonsForCourse(course.id, uid)
                for (l in lessons) {
                    val m = mutableMapOf<String, Any>(
                        "courseId" to course.id,
                        "courseStatus" to "PUBLISHED",
                        "teacherId" to uid,
                        "title" to l.title,
                        "description" to l.description,
                        "videoUrl" to l.videoUrl,
                        "notesSummary" to l.notesSummary,
                        "resourceLabel" to l.resourceLabel,
                        "durationMinutes" to l.durationMinutes,
                        "sortOrder" to l.sortOrder,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    if (l.quizQuestion.isNotBlank() && l.quizOptions.size >= 2) {
                        m["quizQuestion"] = l.quizQuestion
                        m["quizOptions"] = l.quizOptions
                        m["quizCorrectIndex"] = l.quizCorrectIndex
                    }
                    db.collection("courses").document(course.id).collection("lessons").document(l.id).set(m).await()
                }
            }
            for (inst in StarterCatalog.institutions) {
                db.collection("institutions").document(inst.id).set(
                    mapOf(
                        "ownerId" to uid,
                        "name" to inst.name,
                        "institutionType" to inst.institutionType,
                        "email" to inst.email,
                        "phone" to inst.phone,
                        "address" to inst.address,
                        "website" to inst.website,
                        "representativeName" to inst.representativeName,
                        "verificationDocName" to inst.verificationDocName,
                        "description" to inst.description,
                        "status" to "VERIFIED",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            for (job in StarterCatalog.jobPosts) {
                db.collection("job_posts").document(job.id).set(
                    mapOf(
                        "institutionId" to job.institutionId,
                        "institutionOwnerId" to uid,
                        "institutionName" to job.institutionName,
                        "title" to job.title,
                        "subject" to job.subject,
                        "location" to job.location,
                        "workMode" to job.workMode,
                        "employmentType" to job.employmentType,
                        "qualification" to job.qualification,
                        "experienceLabel" to job.experienceLabel,
                        "salaryRange" to job.salaryRange,
                        "deadline" to job.deadline,
                        "description" to job.description,
                        "status" to "PUBLISHED",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            for (ann in StarterCatalog.announcements) {
                db.collection("announcements").document(ann.id).set(
                    mapOf(
                        "title" to ann.title,
                        "body" to ann.body,
                        "audience" to ann.audience,
                        "authorName" to ann.authorName,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            writeAuditLog(uid, "SEED_STARTER_CATALOG", "PLATFORM", "all", "Populated starter categories, courses, jobs & announcements")
        }

    // ---------- Helpers ----------
    private suspend fun sendNotification(targetUid: String, title: String, body: String, type: String) {
        if (targetUid.isBlank() || targetUid.startsWith("faculty_")) return
        try {
            db.collection("users").document(targetUid).collection("notifications").document().set(
                mapOf(
                    "title" to title.take(140),
                    "body" to body.take(800),
                    "type" to type.take(60),
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (_: Exception) {
            // Best-effort notification delivery
        }
    }

    private suspend fun writeAuditLog(actorId: String, action: String, targetType: String, targetId: String, details: String) {
        try {
            db.collection("admin_audit_logs").document().set(
                mapOf(
                    "actorId" to actorId,
                    "actorEmail" to (auth.currentUser?.email ?: "").take(160),
                    "action" to action.take(100),
                    "targetType" to targetType.take(60),
                    "targetId" to targetId.take(128),
                    "details" to details.take(800),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (_: Exception) {
            // Best-effort audit write
        }
    }

    private suspend fun runMutation(op: OperationType, path: String, block: suspend () -> Unit): Result<Unit> =
        try {
            block()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, op, path)
            Result.failure(e)
        }

    private suspend fun <T> runMutationValue(op: OperationType, path: String, block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, op, path)
            Result.failure(e)
        }
}
