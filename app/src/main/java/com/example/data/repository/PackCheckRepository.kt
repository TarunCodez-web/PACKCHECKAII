package com.example.data.repository

import com.example.data.ai.GeminiLegalMetrologyService
import com.example.data.ai.LegalRuleEvaluator
import com.example.data.db.AppDatabase
import com.example.data.model.AuditLog
import com.example.data.model.ExtractedData
import com.example.data.model.NotificationItem
import com.example.data.model.SampleCommodityLibrary
import com.example.data.model.ScanRecord
import com.example.data.model.ScanStatus
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.model.Violation
import com.example.data.model.ViolationSeverity
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class PackCheckRepository(private val database: AppDatabase) {

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val extractedAdapter = moshi.adapter(ExtractedData::class.java)
    private val violationsListType = Types.newParameterizedType(List::class.java, Violation::class.java)
    private val violationsAdapter = moshi.adapter<List<Violation>>(violationsListType)

    val geminiService = GeminiLegalMetrologyService()

    // Auth & Active User State
    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _authToken = MutableStateFlow<String?>(null)
    val authToken: StateFlow<String?> = _authToken.asStateFlow()

    private val _currentUser = MutableStateFlow(
        com.example.data.model.SeededAccounts.citizen.user
    )
    val currentUser: StateFlow<User> = _currentUser.asStateFlow()

    fun registerUser(name: String, region: String, email: String, password: String): Boolean {
        val user = User(
            id = "USR-PUB-${UUID.randomUUID().toString().take(6).uppercase()}",
            name = name.ifBlank { "Citizen User" },
            email = email.trim(),
            role = UserRole.PUBLIC,
            region = region.ifBlank { "National Capital Region" },
            badgeNumber = "CITIZEN-AUTH"
        )
        _currentUser.value = user
        _authToken.value = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.${user.id}_JWT_SESSION.packcheck_token"
        _isAuthenticated.value = true
        logAudit("USER_REGISTER", "Registered citizen account ${user.email} (${user.name})", user.id)
        return true
    }

    fun loginWithDemoAccount(demo: com.example.data.model.DemoAccount) {
        _currentUser.value = demo.user
        _authToken.value = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.${demo.user.id}_${demo.user.role.name}_TOKEN.packcheck_valid"
        _isAuthenticated.value = true
        logAudit("USER_LOGIN_DEMO", "Logged in as ${demo.user.name} (${demo.roleTitle})", demo.user.id)
    }

    fun loginWithCredentials(email: String, password: String): Boolean {
        val matched = com.example.data.model.SeededAccounts.all.find { 
            it.email.equals(email.trim(), ignoreCase = true) 
        }
        val user = if (matched != null) {
            matched.user
        } else {
            // Generate custom user based on email prefix
            val name = email.substringBefore("@").replace(".", " ").capitalize()
            val role = if (email.contains("admin", ignoreCase = true)) UserRole.ENFORCEMENT_ADMIN
                       else if (email.contains("inspect", ignoreCase = true) || email.contains("officer", ignoreCase = true)) UserRole.INSPECTOR
                       else UserRole.PUBLIC
            User(
                id = "USR-${UUID.randomUUID().toString().take(6).uppercase()}",
                name = name.ifBlank { "Verified User" },
                email = email,
                role = role,
                region = "National Capital Region",
                badgeNumber = if (role == UserRole.PUBLIC) "CITIZEN-AUTH" else "LM-FLD-${(100..999).random()}"
            )
        }

        _currentUser.value = user
        _authToken.value = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.${user.id}_JWT_SESSION.packcheck_token"
        _isAuthenticated.value = true
        logAudit("USER_LOGIN_PASSWORD", "Authenticated user ${user.email} with JWT token", user.id)
        return true
    }

    fun loginWithGoogle() {
        val googleCitizen = com.example.data.model.SeededAccounts.citizen
        _currentUser.value = googleCitizen.user
        _authToken.value = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.GOOGLE_OAUTH_TOKEN_EMERGENT.packcheck_token"
        _isAuthenticated.value = true
        logAudit("USER_LOGIN_GOOGLE", "Authenticated via Emergent Google Sign-In as ${googleCitizen.user.name}", googleCitizen.user.id)
    }

    fun logout() {
        _isAuthenticated.value = false
        _authToken.value = null
        logAudit("USER_LOGOUT", "User ${_currentUser.value.email} signed out", _currentUser.value.id)
    }

    fun switchRole(newRole: UserRole) {
        val matched = com.example.data.model.SeededAccounts.all.find { it.user.role == newRole }
        val updated = matched?.user ?: when (newRole) {
            UserRole.INSPECTOR -> com.example.data.model.SeededAccounts.inspector.user
            UserRole.ENFORCEMENT_ADMIN -> com.example.data.model.SeededAccounts.admin.user
            UserRole.PUBLIC -> com.example.data.model.SeededAccounts.citizen.user
        }
        _currentUser.value = updated
        _authToken.value = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.${updated.id}_${updated.role.name}_TOKEN.packcheck_valid"
        _isAuthenticated.value = true
        logAudit("USER_ROLE_CHANGED", "Switched active operating role to ${newRole.displayName}", updated.id)
    }

    // Scans
    val allScans: Flow<List<ScanRecord>> = database.scanDao().getAllScans()
    val allAuditLogs: Flow<List<AuditLog>> = database.auditLogDao().getAllLogs()
    val allNotifications: Flow<List<NotificationItem>> = database.notificationDao().getAllNotifications()
    val unreadNotificationCount: Flow<Int> = database.notificationDao().getUnreadCount()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialDataIfEmpty()
        }
    }

    private suspend fun seedInitialDataIfEmpty() {
        val existing = database.scanDao().getAllScans().first()
        if (existing.isEmpty()) {
            val sampleItems = SampleCommodityLibrary.samples
            
            // Seed 4 realistic inspection records
            val initialScans = listOf(
                ScanRecord(
                    id = 1,
                    inspectorId = "USR-INSP-884",
                    inspectorName = "Inspector Rajesh K. Verma",
                    timestamp = System.currentTimeMillis() - (1000 * 60 * 60 * 3), // 3 hours ago
                    productName = sampleItems[0].name,
                    brand = sampleItems[0].brand,
                    category = sampleItems[0].category,
                    status = sampleItems[0].expectedCompliance,
                    storeName = "Reliance Smart Point, Rohini Sec 14",
                    storeLocation = "Delhi - North Zone",
                    batchNumber = "B-2405-EV",
                    packageAreaSqCm = 85.0,
                    notes = "Missing Unit Sale Price on 100g pouch. Seizure notice drafted under Section 36(1).",
                    noticeGenerated = true,
                    noticeNumber = "LM/DL/2024/SEZ-1042",
                    penaltyAmount = 25000,
                    extractedJson = extractedAdapter.toJson(sampleItems[0].sampleExtracted),
                    violationsJson = violationsAdapter.toJson(sampleItems[0].sampleViolations),
                    isPublicSubmission = false
                ),
                ScanRecord(
                    id = 2,
                    inspectorId = "USR-INSP-884",
                    inspectorName = "Inspector Rajesh K. Verma",
                    timestamp = System.currentTimeMillis() - (1000 * 60 * 60 * 18), // 18 hours ago
                    productName = sampleItems[1].name,
                    brand = sampleItems[1].brand,
                    category = sampleItems[1].category,
                    status = sampleItems[1].expectedCompliance,
                    storeName = "Gadget World Electronics, Gaffar Market",
                    storeLocation = "Karol Bagh, New Delhi",
                    batchNumber = "SN-9982-TWS",
                    packageAreaSqCm = 150.0,
                    notes = "Imported batch completely lacks Country of Origin tag. 24 units detained.",
                    noticeGenerated = true,
                    noticeNumber = "LM/DL/2024/SEZ-1043",
                    penaltyAmount = 25000,
                    extractedJson = extractedAdapter.toJson(sampleItems[1].sampleExtracted),
                    violationsJson = violationsAdapter.toJson(sampleItems[1].sampleViolations),
                    isPublicSubmission = false
                ),
                ScanRecord(
                    id = 3,
                    inspectorId = "USR-INSP-412",
                    inspectorName = "Officer Sneha Deshmukh",
                    timestamp = System.currentTimeMillis() - (1000 * 60 * 60 * 28),
                    productName = sampleItems[2].name,
                    brand = sampleItems[2].brand,
                    category = sampleItems[2].category,
                    status = sampleItems[2].expectedCompliance,
                    storeName = "D-Mart Supercenter, Andheri West",
                    storeLocation = "Mumbai Central Zone",
                    batchNumber = "FT-OIL-0624",
                    packageAreaSqCm = 240.0,
                    notes = "All 7 mandatory declarations strictly compliant. Font height conforms to Schedule II.",
                    noticeGenerated = false,
                    noticeNumber = null,
                    penaltyAmount = 0,
                    extractedJson = extractedAdapter.toJson(sampleItems[2].sampleExtracted),
                    violationsJson = violationsAdapter.toJson(sampleItems[2].sampleViolations),
                    isPublicSubmission = false
                ),
                ScanRecord(
                    id = 4,
                    inspectorId = "USR-CITIZEN-902",
                    inspectorName = "Citizen Amitabh Sharma",
                    timestamp = System.currentTimeMillis() - (1000 * 60 * 60 * 42),
                    productName = sampleItems[3].name,
                    brand = sampleItems[3].brand,
                    category = sampleItems[3].category,
                    status = sampleItems[3].expectedCompliance,
                    storeName = "Railway Platform Kiosk 4, New Delhi Station",
                    storeLocation = "New Delhi Central",
                    batchNumber = "BS-0524",
                    packageAreaSqCm = 60.0,
                    notes = "Citizen reported overcharging: Shopkeeper charged ₹25 on ₹10 water bottle using marker sticker.",
                    noticeGenerated = false,
                    noticeNumber = null,
                    penaltyAmount = 0,
                    extractedJson = extractedAdapter.toJson(sampleItems[3].sampleExtracted),
                    violationsJson = violationsAdapter.toJson(sampleItems[3].sampleViolations),
                    isPublicSubmission = true
                )
            )

            initialScans.forEach { database.scanDao().insertScan(it) }

            // Seed Initial Audit Logs
            val initialLogs = listOf(
                AuditLog(
                    timestamp = System.currentTimeMillis() - (1000 * 60 * 60 * 3),
                    actorName = "Inspector Rajesh K. Verma",
                    actorRole = "Legal Metrology Inspector",
                    action = "SEIZURE_NOTICE_ISSUED",
                    details = "Issued Form IV Notice LM/DL/2024/SEZ-1042 against Reliance Smart Point for USP omission.",
                    entityId = "SCN-1"
                ),
                AuditLog(
                    timestamp = System.currentTimeMillis() - (1000 * 60 * 60 * 18),
                    actorName = "Inspector Rajesh K. Verma",
                    actorRole = "Legal Metrology Inspector",
                    action = "CONSIGNMENT_DETAINED",
                    details = "Detained 24 units of AeroPods Pro at Gaffar Market for missing Country of Origin.",
                    entityId = "SCN-2"
                ),
                AuditLog(
                    timestamp = System.currentTimeMillis() - (1000 * 60 * 60 * 48),
                    actorName = "Dr. Ananya Sundaram (IAS)",
                    actorRole = "Enforcement Admin",
                    action = "SPECIAL_DRIVE_INITIATED",
                    details = "Launched Pan-India Enforcement Drive targeting non-declaration of Unit Sale Price.",
                    entityId = "DRV-2024-Q3"
                )
            )
            initialLogs.forEach { database.auditLogDao().insertLog(it) }

            // Seed Initial Notifications
            val initialNotifications = listOf(
                NotificationItem(
                    timestamp = System.currentTimeMillis() - (1000 * 60 * 45),
                    title = "🚨 Urgent: Dual Pricing at NDLS Railway Station",
                    message = "Citizen reported repeated MRP tampering on packaged water bottles at Kiosk 4.",
                    type = "URGENT_VIOLATION",
                    isRead = false,
                    targetRole = "INSPECTOR"
                ),
                NotificationItem(
                    timestamp = System.currentTimeMillis() - (1000 * 60 * 60 * 4),
                    title = "⚖️ Show-Cause Hearing Scheduled",
                    message = "Hearing for Notice LM/DL/2024/SEZ-1042 set for tomorrow 11:00 AM at Controller Office.",
                    type = "HEARING",
                    isRead = false,
                    targetRole = "ALL"
                ),
                NotificationItem(
                    timestamp = System.currentTimeMillis() - (1000 * 60 * 60 * 24),
                    title = "📢 Ministry Advisory: Mandatory Unit Sale Price",
                    message = "Legal Metrology Directorate issued mandatory verification guidelines for FMCG pouches under 200g.",
                    type = "COMPLIANCE_ALERT",
                    isRead = true,
                    targetRole = "ALL"
                )
            )
            initialNotifications.forEach { database.notificationDao().insertNotification(it) }
        }
    }

    suspend fun saveScan(
        productName: String,
        brand: String,
        category: String,
        storeName: String,
        storeLocation: String,
        batchNumber: String,
        packageAreaSqCm: Double,
        extracted: ExtractedData,
        violations: List<Violation>,
        notes: String,
        isPublic: Boolean = false
    ): Long = withContext(Dispatchers.IO) {
        val status = when {
            violations.any { it.severity == ViolationSeverity.CRITICAL } -> ScanStatus.VIOLATION_DETECTED
            violations.any { it.severity == ViolationSeverity.WARNING } -> ScanStatus.REQUIRES_REVIEW
            else -> ScanStatus.COMPLIANT
        }

        val penalty = if (status == ScanStatus.VIOLATION_DETECTED) 25000L else 0L

        val scan = ScanRecord(
            inspectorId = _currentUser.value.id,
            inspectorName = _currentUser.value.name,
            timestamp = System.currentTimeMillis(),
            productName = productName.ifBlank { "Unidentified Commodity" },
            brand = brand.ifBlank { "Generic" },
            category = category,
            status = status,
            storeName = storeName.ifBlank { "Field Inspection Site" },
            storeLocation = storeLocation.ifBlank { _currentUser.value.region },
            batchNumber = batchNumber.ifBlank { "BATCH-${UUID.randomUUID().toString().take(6).uppercase()}" },
            packageAreaSqCm = packageAreaSqCm,
            notes = notes,
            penaltyAmount = penalty,
            extractedJson = extractedAdapter.toJson(extracted),
            violationsJson = violationsAdapter.toJson(violations),
            isPublicSubmission = isPublic
        )

        val id = database.scanDao().insertScan(scan)

        val actionTag = if (isPublic) "CITIZEN_GRIEVANCE_SUBMITTED" else "INSPECTION_RECORDED"
        logAudit(
            action = actionTag,
            details = "Logged $productName at $storeName. Verdict: ${status.label} (${violations.size} violations).",
            entityId = "SCN-$id"
        )

        if (status == ScanStatus.VIOLATION_DETECTED) {
            database.notificationDao().insertNotification(
                NotificationItem(
                    title = "🚨 Violation Tagged: $productName",
                    message = "${violations.size} breaches detected under LMPC Rules at $storeName.",
                    type = "URGENT_VIOLATION",
                    targetRole = "ALL"
                )
            )
        }

        id
    }

    suspend fun generateNoticeForScan(scanId: Long): String = withContext(Dispatchers.IO) {
        val scan = database.scanDao().getScanById(scanId) ?: return@withContext ""
        val noticeNo = "LM/DL/2024/SEZ-${1000 + scanId}"
        val updated = scan.copy(
            noticeGenerated = true,
            noticeNumber = noticeNo,
            penaltyAmount = 25000L
        )
        database.scanDao().updateScan(updated)

        logAudit(
            action = "SHOW_CAUSE_NOTICE_GENERATED",
            details = "Generated Form IV Show Cause Notice #$noticeNo for ${scan.productName} against ${scan.storeName}.",
            entityId = "SCN-$scanId"
        )

        database.notificationDao().insertNotification(
            NotificationItem(
                title = "📜 Legal Notice Issued: $noticeNo",
                message = "Statutory notice drafted under Section 36(1) for ${scan.storeName}.",
                type = "NOTICE_ISSUED",
                targetRole = "ALL"
            )
        )

        noticeNo
    }

    suspend fun deleteScan(id: Long) = withContext(Dispatchers.IO) {
        database.scanDao().deleteScanById(id)
        logAudit("SCAN_DELETED", "Deleted inspection record SCN-$id", "SCN-$id")
    }

    suspend fun markNotificationsRead() = withContext(Dispatchers.IO) {
        database.notificationDao().markAllAsRead()
    }

    fun parseExtracted(json: String): ExtractedData {
        return try {
            if (json.isBlank()) ExtractedData() else extractedAdapter.fromJson(json) ?: ExtractedData()
        } catch (e: Exception) {
            ExtractedData()
        }
    }

    fun parseViolations(json: String): List<Violation> {
        return try {
            if (json.isBlank()) emptyList() else violationsAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun logAudit(action: String, details: String, entityId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            database.auditLogDao().insertLog(
                AuditLog(
                    actorName = _currentUser.value.name,
                    actorRole = _currentUser.value.role.badgeTitle,
                    action = action,
                    details = details,
                    entityId = entityId
                )
            )
        }
    }
}
