package com.example.data.ai

import com.example.data.model.ExtractedData
import com.example.data.model.LegalMetrologyAmendmentsData
import com.example.data.model.ScanStatus
import com.example.data.model.Violation
import com.example.data.model.ViolationSeverity
import com.example.data.repository.FmcgDatasetRepository
import java.util.UUID

object LegalRuleEvaluator {

    fun calculateMinFontHeight(netQuantity: String, areaSqCm: Double): Double {
        val lower = netQuantity.lowercase()
        val numMatch = Regex("""([\d.]+)""").find(lower)?.value?.toDoubleOrNull() ?: 100.0
        
        return when {
            lower.contains("kg") || lower.contains(" l") || (lower.contains("g") && numMatch > 1000) || (lower.contains("ml") && numMatch > 1000) -> 6.0
            lower.contains("g") && numMatch > 200 -> 4.0
            lower.contains("ml") && numMatch > 200 -> 4.0
            lower.contains("g") && numMatch > 50 -> 2.0
            lower.contains("ml") && numMatch > 50 -> 2.0
            areaSqCm > 2500 -> 6.0
            areaSqCm > 500 -> 4.0
            areaSqCm > 100 -> 2.0
            else -> 1.5
        }
    }

    fun evaluateCompliance(extracted: ExtractedData, packageAreaSqCm: Double = 120.0, productNameHint: String = ""): Pair<ScanStatus, List<Violation>> {
        val violations = mutableListOf<Violation>()
        val minRequiredFont = calculateMinFontHeight(extracted.netQuantity, packageAreaSqCm)

        // 1. Dual MRP / Overcharging (Rule 18(2))
        if (extracted.isDualPricingDetected || extracted.mrp.contains("altered", ignoreCase = true) || extracted.mrp.contains("sticker", ignoreCase = true)) {
            violations.add(
                Violation(
                    id = "VIO-${UUID.randomUUID().toString().take(6)}",
                    ruleCode = "LMPC-R18(2)-DUAL_MRP",
                    severity = ViolationSeverity.CRITICAL,
                    title = "Dual Pricing / Overcharging Detected",
                    description = "Smudged, altered sticker or price charged exceeding manufacturer's declared Maximum Retail Price.",
                    recommendation = "Immediate seizure of affected batch & issue compounding notice under Section 36(1).",
                    legalSection = "Section 36(1) of Legal Metrology Act, 2009 read with Rule 18(2)",
                    statutoryPenalty = "Compoundable fine up to ₹25,000 (1st offence) / ₹50,000 (2nd offence)"
                )
            )
        }

        // 2. Country of Origin (Rule 6(1)(ab))
        if (extracted.countryOfOrigin.isBlank() || extracted.countryOfOrigin.equals("Unknown", ignoreCase = true)) {
            violations.add(
                Violation(
                    id = "VIO-${UUID.randomUUID().toString().take(6)}",
                    ruleCode = "LMPC-R6(1)(ab)-ORIGIN",
                    severity = ViolationSeverity.CRITICAL,
                    title = "Missing Country of Origin",
                    description = "Mandatory declaration under Rule 6(1)(ab) of LMPC Rules 2011 is omitted on package label.",
                    recommendation = "Affix compliant Country of Origin label prior to commercial distribution.",
                    legalSection = "Section 36(1) of Legal Metrology Act, 2009",
                    statutoryPenalty = "Fine ₹25,000 + Consignment Seizure"
                )
            )
        }

        // 3. Unit Sale Price (USP) (Rule 6(1)(e))
        if (extracted.unitSalePrice.isBlank()) {
            val netQty = extracted.netQuantity.lowercase()
            val isMultiOrHeavy = netQty.contains("kg") || netQty.contains("l") || netQty.contains("g") || netQty.contains("ml") || netQty.contains("n")
            if (isMultiOrHeavy) {
                violations.add(
                    Violation(
                        id = "VIO-${UUID.randomUUID().toString().take(6)}",
                        ruleCode = "LMPC-R6(1)(e)-USP",
                        severity = ViolationSeverity.CRITICAL,
                        title = "Missing Unit Sale Price (USP)",
                        description = "Mandatory under amended Rule 6(1)(e) (Ref: GSR 748(E) w.e.f. 01.07.2012). Retail packages must declare Unit Sale Price (e.g. ₹/g, ₹/ml, ₹/piece).",
                        recommendation = "Declare unit rate per gram/litre/number beside the MRP.",
                        legalSection = "Rule 6(1)(e) of LMPC Rules, 2011",
                        statutoryPenalty = "Compoundable fine ₹25,000"
                    )
                )
            }
        }

        // 4. Consumer Care Email & Phone (Rule 6(1)(n))
        val hasPhone = extracted.customerCarePhone.isNotBlank()
        val hasEmail = extracted.customerCareEmail.isNotBlank() && extracted.customerCareEmail.contains("@")
        if (!hasPhone && !hasEmail) {
            violations.add(
                Violation(
                    id = "VIO-${UUID.randomUUID().toString().take(6)}",
                    ruleCode = "LMPC-R6(1)(n)-CARE_FULL",
                    severity = ViolationSeverity.CRITICAL,
                    title = "Missing Consumer Care Contact Details",
                    description = "Neither consumer telephone nor email ID is declared on the packaging.",
                    recommendation = "Incorporate designated consumer grievance phone and email.",
                    legalSection = "Rule 6(1)(n) of LMPC Rules, 2011",
                    statutoryPenalty = "Fine ₹25,000"
                )
            )
        } else if (!hasEmail) {
            violations.add(
                Violation(
                    id = "VIO-${UUID.randomUUID().toString().take(6)}",
                    ruleCode = "LMPC-R6(1)(n)-CARE_EMAIL",
                    severity = ViolationSeverity.WARNING,
                    title = "Omission of Consumer Care Email ID",
                    description = "Rule 6(1)(n) requires both telephone number and dedicated email address for consumer complaints.",
                    recommendation = "Add active email id for consumer grievance redressal.",
                    legalSection = "Rule 6(1)(n) of LMPC Rules, 2011",
                    statutoryPenalty = "Notice for rectification within 14 days"
                )
            )
        }

        // 5. Manufacturer Address & PIN Code (Rule 6(1)(a))
        val mfgAddr = extracted.manufacturerDetails
        val pinPattern = Regex("""\b[1-9][0-9]{5}\b""")
        val hasPin = pinPattern.containsMatchIn(mfgAddr) || pinPattern.containsMatchIn(extracted.packerDetails) || pinPattern.containsMatchIn(extracted.importerDetails)
        if (mfgAddr.isBlank()) {
            violations.add(
                Violation(
                    id = "VIO-${UUID.randomUUID().toString().take(6)}",
                    ruleCode = "LMPC-R6(1)(a)-MFG",
                    severity = ViolationSeverity.CRITICAL,
                    title = "Missing Manufacturer / Packer Identity",
                    description = "No clear manufacturer or packer name and registered address printed on packaging.",
                    recommendation = "Print complete registered name and address of manufacturer or packer.",
                    legalSection = "Section 36(1) of Legal Metrology Act, 2009",
                    statutoryPenalty = "Fine ₹25,000"
                )
            )
        } else if (!hasPin) {
            violations.add(
                Violation(
                    id = "VIO-${UUID.randomUUID().toString().take(6)}",
                    ruleCode = "LMPC-R6(1)(a)-PIN",
                    severity = ViolationSeverity.WARNING,
                    title = "Incomplete Postal Address (Missing PIN Code)",
                    description = "Manufacturer / packer address lacks valid 6-digit postal PIN code as required by administrative guidance.",
                    recommendation = "Include complete postal PIN code in registered address line.",
                    legalSection = "Rule 6(1)(a) of LMPC Rules, 2011",
                    statutoryPenalty = "Rule 32 Rectification Notice"
                )
            )
        }

        // 6. Font Height Compliance (Rule 7 & Schedule II)
        if (extracted.measuredFontHeightMm < minRequiredFont) {
            violations.add(
                Violation(
                    id = "VIO-${UUID.randomUUID().toString().take(6)}",
                    ruleCode = "LMPC-R7-FONT_HEIGHT",
                    severity = ViolationSeverity.WARNING,
                    title = "Font Height Below Statutory Minimum",
                    description = "Measured numeral font height (${extracted.measuredFontHeightMm}mm) is below prescribed standard (${minRequiredFont}mm) under Schedule II.",
                    recommendation = "Re-align typography to minimum ${minRequiredFont}mm height on principal display panel.",
                    legalSection = "Rule 7 and Schedule II of LMPC Rules, 2011",
                    statutoryPenalty = "Notice for rectification within 14 days"
                )
            )
        }

        // 7. Manufacturing Date Format (Rule 6(1)(d))
        val dateText = extracted.manufactureDate
        if (dateText.isNotBlank() && !dateText.contains("/") && !dateText.contains("-") && dateText.length == 4 && dateText.all { it.isDigit() }) {
            val dateAmendment = LegalMetrologyAmendmentsData.amendments.find { it.affectedRule.contains("6(1)(d)") }?.notificationEffectiveDate ?: "GSR 748(E)"
            violations.add(
                Violation(
                    id = "VIO-${UUID.randomUUID().toString().take(6)}",
                    ruleCode = "LMPC-R6(1)(d)-DATE_FORMAT",
                    severity = ViolationSeverity.WARNING,
                    title = "Non-standard Date Syntax '$dateText'",
                    description = "Rule 6(1)(d) mandates month and year with clear separation. Proviso allowing rubber stamp date withdrawn via $dateAmendment.",
                    recommendation = "Standardize date stamping format with distinct month and year delimiters (MM/YYYY).",
                    legalSection = "Rule 6(1)(d) of LMPC Rules, 2011",
                    statutoryPenalty = "Rule 32 Advisory"
                )
            )
        }

        // 8. FMCG Canonical Dataset Cross-Match Verification
        if (productNameHint.isNotBlank() || extracted.rawExtractedText.isNotBlank()) {
            val match = FmcgDatasetRepository.findMatchingProduct(productNameHint, extracted.manufacturerDetails)
            if (match != null) {
                // Price Mismatch / Overcharge Check
                if (extracted.mrpValue > 0 && extracted.mrpValue > match.priceInr + 5.0) {
                    violations.add(
                        Violation(
                            id = "VIO-${UUID.randomUUID().toString().take(6)}",
                            ruleCode = "LMPC-DATASET-PRICE-MISMATCH",
                            severity = ViolationSeverity.CRITICAL,
                            title = "Price Discrepancy vs Market Database",
                            description = "Scanned package price (₹${extracted.mrpValue}) exceeds canonical MRP (₹${match.priceInr}) listed for '${match.itemName}' in National FMCG Registry.",
                            recommendation = "Audit point-of-sale pricing and verify whether retailer altered MSRP.",
                            legalSection = "Rule 18(2) of LMPC Rules 2011 & Section 36(1) LM Act 2009",
                            statutoryPenalty = "Fine up to ₹25,000 for retail overcharge"
                        )
                    )
                }
            }
        }

        val status = when {
            violations.any { it.severity == ViolationSeverity.CRITICAL } -> ScanStatus.VIOLATION_DETECTED
            violations.any { it.severity == ViolationSeverity.WARNING } -> ScanStatus.REQUIRES_REVIEW
            else -> ScanStatus.COMPLIANT
        }

        return Pair(status, violations)
    }
}

