package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
    val region: String,
    val badgeNumber: String
)

@JsonClass(generateAdapter = true)
data class ExtractedData(
    val mrp: String = "₹0.00",
    val mrpValue: Double = 0.0,
    val unitSalePrice: String = "",
    val netQuantity: String = "",
    val netQuantityUnit: String = "",
    val manufactureDate: String = "",
    val expiryDate: String = "",
    val countryOfOrigin: String = "India",
    val manufacturerDetails: String = "",
    val packerDetails: String = "",
    val importerDetails: String = "",
    val customerCarePhone: String = "",
    val customerCareEmail: String = "",
    val customerCareAddress: String = "",
    val measuredFontHeightMm: Double = 2.0,
    val minRequiredFontHeightMm: Double = 2.0,
    val isDualPricingDetected: Boolean = false,
    val isTaxInclusiveDeclared: Boolean = true,
    val rawExtractedText: String = ""
)

@JsonClass(generateAdapter = true)
data class Violation(
    val id: String,
    val scanId: Long = 0,
    val ruleCode: String,
    val severity: ViolationSeverity,
    val title: String,
    val description: String,
    val recommendation: String,
    val legalSection: String = "Section 36(1) of Legal Metrology Act, 2009",
    val statutoryPenalty: String = "Compoundable fine up to ₹25,000"
)

@Entity(tableName = "scans")
data class ScanRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val inspectorId: String,
    val inspectorName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val productName: String,
    val brand: String,
    val category: String,
    val imageUrl: String = "",
    val status: ScanStatus,
    val storeName: String,
    val storeLocation: String,
    val batchNumber: String,
    val packageAreaSqCm: Double = 120.0,
    val notes: String = "",
    val noticeGenerated: Boolean = false,
    val noticeNumber: String? = null,
    val penaltyAmount: Long = 0,
    val extractedJson: String = "",
    val violationsJson: String = "",
    val isPublicSubmission: Boolean = false
)

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val actorName: String,
    val actorRole: String,
    val action: String,
    val details: String,
    val entityId: String
)

@Entity(tableName = "notifications")
data class NotificationItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val title: String,
    val message: String,
    val type: String, // URGENT_VIOLATION, NOTICE_ISSUED, HEARING, CONSUMER_ALERT
    val isRead: Boolean = false,
    val targetRole: String = "ALL"
)

data class CommoditySample(
    val id: String,
    val name: String,
    val brand: String,
    val category: String,
    val expectedCompliance: ScanStatus,
    val issueDescription: String,
    val sampleImageUrl: String,
    val sampleExtracted: ExtractedData,
    val sampleViolations: List<Violation>
)

data class LegalRule(
    val code: String,
    val ruleTitle: String,
    val category: String,
    val summary: String,
    val fullRuleText: String,
    val penaltySection: String,
    val compoundAmount: String
)

data class DemoAccount(
    val email: String,
    val passwordHint: String,
    val user: User,
    val roleTitle: String,
    val description: String
)

object SeededAccounts {
    val inspector = DemoAccount(
        email = "inspector.sharma@legalmetrology.gov.in",
        passwordHint = "inspect123",
        user = User(
            id = "USR-INSP-884",
            name = "Insp. Rajesh K. Verma",
            email = "inspector.sharma@legalmetrology.gov.in",
            role = UserRole.INSPECTOR,
            region = "Delhi North Zone (Karol Bagh & Rohini)",
            badgeNumber = "LM-INSP-2024-884"
        ),
        roleTitle = "Field Enforcement Officer",
        description = "Mobile OCR scanning, on-spot Rule 6 violation tagging, Form IV notice generation"
    )

    val admin = DemoAccount(
        email = "admin.controller@legalmetrology.gov.in",
        passwordHint = "admin123",
        user = User(
            id = "USR-ADM-002",
            name = "Dr. Ananya Sundaram (IAS)",
            email = "admin.controller@legalmetrology.gov.in",
            role = UserRole.ENFORCEMENT_ADMIN,
            region = "National Capital Headquarters & State Directorate",
            badgeNumber = "LM-HQ-EXEC-002"
        ),
        roleTitle = "State Enforcement Controller",
        description = "Macro compliance analytics, district heatmaps, officer audit trails & legal directives"
    )

    val citizen = DemoAccount(
        email = "citizen.rahul@gmail.com",
        passwordHint = "citizen123",
        user = User(
            id = "USR-CITIZEN-902",
            name = "Amitabh Sharma",
            email = "citizen.rahul@gmail.com",
            role = UserRole.PUBLIC,
            region = "New Delhi Consumer Circle",
            badgeNumber = "CITIZEN-VERIFIED"
        ),
        roleTitle = "Citizen Consumer",
        description = "Camera scanner for packaged goods, instant overcharge detection & 1-click grievance filing"
    )

    val all = listOf(inspector, admin, citizen)
}
