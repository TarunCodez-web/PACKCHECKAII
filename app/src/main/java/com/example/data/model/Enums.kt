package com.example.data.model

enum class UserRole(val displayName: String, val badgeTitle: String) {
    INSPECTOR("Inspector / Field Officer", "Legal Metrology Inspector"),
    ENFORCEMENT_ADMIN("Enforcement Admin", "Joint Controller & Admin"),
    PUBLIC("Public Citizen", "Verified Consumer")
}

enum class ScanStatus(val label: String) {
    COMPLIANT("Compliant"),
    VIOLATION_DETECTED("Violation Detected"),
    REQUIRES_REVIEW("Requires Review")
}

enum class ViolationSeverity(val label: String) {
    CRITICAL("Critical Breach"),
    WARNING("Procedural Warning"),
    INFO("Observation")
}
