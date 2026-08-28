package com.example.data.model

object SampleCommodityLibrary {
    val samples = listOf(
        CommoditySample(
            id = "sample_namaste_foods",
            name = "Namaste Foods Pvt Ltd - Spice Mix 1kg",
            brand = "Namaste Foods Pvt Ltd",
            category = "Packaged Groceries & Spices",
            expectedCompliance = ScanStatus.REQUIRES_REVIEW,
            issueDescription = "Font height verification required and missing unit sale price breakdown.",
            sampleImageUrl = "res/drawable/namaste_food_pack_1787634729651.jpg",
            sampleExtracted = ExtractedData(
                mrp = "Rs. 65.00 (incl. all taxes)",
                mrpValue = 65.0,
                unitSalePrice = "", // not declared
                netQuantity = "1 kg",
                netQuantityUnit = "kg",
                manufactureDate = "01/2026",
                expiryDate = "01/2027",
                countryOfOrigin = "India",
                manufacturerDetails = "Namaste Foods Pvt Ltd, Plot 12, Andheri East, Mumbai 400069",
                customerCarePhone = "1800-123-4567",
                customerCareEmail = "care@namaste.in",
                customerCareAddress = "Plot 12, Andheri East, Mumbai 400069",
                measuredFontHeightMm = 0.0, // not found
                minRequiredFontHeightMm = 4.0,
                isDualPricingDetected = false,
                isTaxInclusiveDeclared = true,
                rawExtractedText = "Namaste Foods Pvt Ltd. 1 kg. Mfg Date: 01/2026. MRP Rs. 65.00 (incl. all taxes). Country of Origin: India. care@namaste.in, Phone: 1800-123-4567."
            ),
            sampleViolations = listOf(
                Violation(
                    id = "VIO-N1",
                    ruleCode = "LMPC-R6(1)(e)-USP",
                    severity = ViolationSeverity.WARNING,
                    title = "Missing Unit Sale Price (USP)",
                    description = "Commodity packaged in 1kg package must declare Unit Sale Price (e.g. ₹65.00/kg or ₹0.065/g).",
                    recommendation = "Print conspicuous Unit Sale Price alongside MRP.",
                    legalSection = "Rule 6(1)(e) of LMPC Rules 2011",
                    statutoryPenalty = "Compoundable notice under Section 36(1)"
                ),
                Violation(
                    id = "VIO-N2",
                    ruleCode = "LMPC-R7-FONT",
                    severity = ViolationSeverity.WARNING,
                    title = "Font Height Missing / Unverified",
                    description = "Numerals for net quantity require verification against Schedule II standards for 1kg package.",
                    recommendation = "Ensure numeral height is at least 4.0mm.",
                    legalSection = "Rule 7 and Schedule II of LMPC Rules 2011",
                    statutoryPenalty = "Rectification notice"
                ),
                Violation(
                    id = "VIO-N3",
                    ruleCode = "LMPC-R6(1)(d)",
                    severity = ViolationSeverity.WARNING,
                    title = "Expiry Date Format Verification",
                    description = "Best before period must be conspicuously declared alongside manufacture date.",
                    recommendation = "Affix clear 'Best Before' declaration.",
                    legalSection = "Rule 6(1)(d) of LMPC Rules 2011",
                    statutoryPenalty = "Advisory"
                )
            )
        ),
        CommoditySample(
            id = "sample_kishor_atta_5kg",
            name = "Kishor Food Products - Trishakti Bhog Atta 5kg",
            brand = "Kishor Food Products",
            category = "Staples & Flours",
            expectedCompliance = ScanStatus.VIOLATION_DETECTED,
            issueDescription = "Missing MRP, Manufacture Date, Origin, and Customer Care declarations.",
            sampleImageUrl = "res/drawable/atta_pack_sample_1787634714023.jpg",
            sampleExtracted = ExtractedData(
                mrp = "", // - not found -
                mrpValue = 0.0,
                unitSalePrice = "", // - not found -
                netQuantity = "5 kg",
                netQuantityUnit = "kg",
                manufactureDate = "", // - not found -
                expiryDate = "",
                countryOfOrigin = "", // - not found -
                manufacturerDetails = "Kishor Food Products, Industrial Area, Phase II",
                customerCarePhone = "", // - not found -
                customerCareEmail = "", // - not found -
                customerCareAddress = "",
                measuredFontHeightMm = 0.0, // - not found -
                minRequiredFontHeightMm = 6.0,
                isDualPricingDetected = false,
                isTaxInclusiveDeclared = false,
                rawExtractedText = "Trishakti Bhog Atta. Net Quantity: 5 kg. Kishor Food Products, Industrial Area, Phase II."
            ),
            sampleViolations = listOf(
                Violation(
                    id = "VIO-A1",
                    ruleCode = "LMPC-R6(1)(e)-MRP",
                    severity = ViolationSeverity.CRITICAL,
                    title = "Omission of Maximum Retail Price (MRP)",
                    description = "Package completely omits the mandatory printed Maximum Retail Price inclusive of all taxes.",
                    recommendation = "Do not distribute package without conspicuous printed MRP.",
                    legalSection = "Section 36(1) of LM Act, 2009 & Rule 6(1)(e)",
                    statutoryPenalty = "₹25,000 fine + Stock seizure under Section 15"
                ),
                Violation(
                    id = "VIO-A2",
                    ruleCode = "LMPC-R6(1)(d)-DATE",
                    severity = ViolationSeverity.CRITICAL,
                    title = "Omission of Month & Year of Packing",
                    description = "Mandatory packing date is completely missing from package label.",
                    recommendation = "Print clear Month/Year of packing (MM/YYYY).",
                    legalSection = "Rule 6(1)(d) of LMPC Rules, 2011",
                    statutoryPenalty = "Compoundable fine ₹25,000"
                ),
                Violation(
                    id = "VIO-A3",
                    ruleCode = "LMPC-R6(1)(ab)-ORIGIN",
                    severity = ViolationSeverity.CRITICAL,
                    title = "Missing Country of Origin",
                    description = "Country of origin declaration is mandatory on all packaged commodities in India.",
                    recommendation = "Affix 'Country of Origin: India' conspicuously.",
                    legalSection = "Rule 6(1)(ab) of LMPC Rules, 2011",
                    statutoryPenalty = "Section 36(1) penalty"
                ),
                Violation(
                    id = "VIO-A4",
                    ruleCode = "LMPC-R6(1)(n)-CARE",
                    severity = ViolationSeverity.CRITICAL,
                    title = "Absence of Consumer Care Details",
                    description = "Package contains no consumer helpline phone number or grievance email address.",
                    recommendation = "Add telephone and email contact for consumer redressal.",
                    legalSection = "Rule 6(1)(n) of LMPC Rules, 2011",
                    statutoryPenalty = "Compoundable penalty ₹10,000"
                ),
                Violation(
                    id = "VIO-A5",
                    ruleCode = "LMPC-R6(1)(a)-ADDR",
                    severity = ViolationSeverity.WARNING,
                    title = "Incomplete Manufacturer Postal Address",
                    description = "Manufacturer address lacks city, state, and 6-digit Postal PIN code.",
                    recommendation = "Provide complete postal address with PIN code.",
                    legalSection = "Rule 6(1)(a) of LMPC Rules, 2011",
                    statutoryPenalty = "Advisory notice"
                ),
                Violation(
                    id = "VIO-A6",
                    ruleCode = "LMPC-R7-FONT",
                    severity = ViolationSeverity.WARNING,
                    title = "Font Height Non-Compliance",
                    description = "Net quantity of 5kg requires minimum 6.0mm numeral height under Schedule II.",
                    recommendation = "Increase font height to at least 6.0mm.",
                    legalSection = "Rule 7 and Schedule II of LMPC Rules, 2011",
                    statutoryPenalty = "Advisory"
                )
            )
        ),
        CommoditySample(
            id = "sample_masala_100g",
            name = "Everest Super Garam Masala 100g",
            brand = "Everest Spices Ltd.",
            category = "FMCG / Food Spices",
            expectedCompliance = ScanStatus.VIOLATION_DETECTED,
            issueDescription = "Missing Unit Sale Price (USP) & missing customer care email address.",
            sampleImageUrl = "res/drawable/banner_inspection.jpg",
            sampleExtracted = ExtractedData(
                mrp = "₹92.00",
                mrpValue = 92.0,
                unitSalePrice = "", // Missing!
                netQuantity = "100 g",
                netQuantityUnit = "g",
                manufactureDate = "05/2024",
                expiryDate = "05/2025",
                countryOfOrigin = "India",
                manufacturerDetails = "Everest Food Products Pvt. Ltd., Plot No. 12, GIDC, Vapi, Gujarat - 396195",
                customerCarePhone = "+91 22 2850 1234",
                customerCareEmail = "", // Missing!
                customerCareAddress = "Consumer Cell, Everest Food Products Pvt. Ltd., Vapi, Gujarat",
                measuredFontHeightMm = 1.2,
                minRequiredFontHeightMm = 1.5,
                isDualPricingDetected = false,
                isTaxInclusiveDeclared = true,
                rawExtractedText = "EVEREST SUPER GARAM MASALA. Net Wt: 100g. Mfg: 05/2024. Best Before 12 months. MRP Rs. 92.00 (Incl. of all taxes). Everest Food Products Pvt Ltd, Plot 12 GIDC Vapi. Helpline: 022-28501234."
            ),
            sampleViolations = listOf(
                Violation(
                    id = "VIO-01",
                    ruleCode = "LMPC-R6(1)(e)-USP",
                    severity = ViolationSeverity.CRITICAL,
                    title = "Missing Unit Sale Price (USP)",
                    description = "As per amended Rule 6(1)(e) of LMPC Rules 2011, commodities pre-packaged with weight > 100g or liquid > 100ml must declare Unit Sale Price (e.g. ₹0.92 per gram).",
                    recommendation = "Affix compliant Unit Sale Price declaration on principal display panel.",
                    legalSection = "Section 36(1) of Legal Metrology Act, 2009 read with Rule 6(1)(e)",
                    statutoryPenalty = "Compoundable fine ₹25,000 for 1st offence"
                ),
                Violation(
                    id = "VIO-02",
                    ruleCode = "LMPC-R6(1)(n)-CARE",
                    severity = ViolationSeverity.WARNING,
                    title = "Incomplete Consumer Care Details",
                    description = "Rule 6(1)(n) mandates both a working contact number and an email address for consumer grievances. Email is absent.",
                    recommendation = "Provide dedicated grievance officer email id.",
                    legalSection = "Rule 6(1)(n) of LMPC Rules, 2011",
                    statutoryPenalty = "Compoundable fine ₹10,000"
                ),
                Violation(
                    id = "VIO-03",
                    ruleCode = "LMPC-R7-FONT",
                    severity = ViolationSeverity.WARNING,
                    title = "Font Height Below Schedule II Standard",
                    description = "Measured net weight numeral font height is 1.2mm, below minimum prescribed 1.5mm for package area 85 sq cm.",
                    recommendation = "Increase net quantity declaration font height to min 1.5mm.",
                    legalSection = "Rule 7 and Schedule II of LMPC Rules, 2011",
                    statutoryPenalty = "Notice for rectification within 14 days"
                )
            )
        ),
        CommoditySample(
            id = "sample_earbuds_tws",
            name = "AeroPods Pro Wireless TWS Earbuds",
            brand = "SonicAudio Tech",
            category = "Electronics & Gadgets",
            expectedCompliance = ScanStatus.VIOLATION_DETECTED,
            issueDescription = "Missing Country of Origin & Importer complete postal address.",
            sampleImageUrl = "res/drawable/banner_inspection.jpg",
            sampleExtracted = ExtractedData(
                mrp = "₹2,499.00",
                mrpValue = 2499.0,
                unitSalePrice = "₹2499.00 per N",
                netQuantity = "1 N (1 Pair Earbuds + Case)",
                netQuantityUnit = "N",
                manufactureDate = "02/2024",
                expiryDate = "N/A",
                countryOfOrigin = "", // Missing!
                manufacturerDetails = "Manufactured for SonicAudio Tech, Shenzhen, Guangdong",
                importerDetails = "Imported by: SonicAudio India, New Delhi", // Incomplete!
                customerCarePhone = "1800-456-7890",
                customerCareEmail = "support@sonicaudio.in",
                customerCareAddress = "SonicAudio India Support Cell, Okhla Phase III, New Delhi - 110020",
                measuredFontHeightMm = 2.2,
                minRequiredFontHeightMm = 2.0,
                isDualPricingDetected = false,
                isTaxInclusiveDeclared = true,
                rawExtractedText = "SonicAudio AeroPods Pro. Net Quantity: 1 N. Import Date: 02/2024. MRP Rs. 2499.00 (Incl. of all taxes). Imported by SonicAudio India, New Delhi. Care: 1800-456-7890, support@sonicaudio.in"
            ),
            sampleViolations = listOf(
                Violation(
                    id = "VIO-04",
                    ruleCode = "LMPC-R6(1)(ab)-ORIGIN",
                    severity = ViolationSeverity.CRITICAL,
                    title = "Omission of Country of Origin",
                    description = "Mandatory under Rule 6(1)(ab) of LMPC Rules 2011. Every imported package must conspicuously state the Country of Origin on the front/back label.",
                    recommendation = "Print clear 'Country of Origin: [Country Name]' on package before retail distribution.",
                    legalSection = "Section 36(1) of Legal Metrology Act, 2009 & Rule 6(1)(ab)",
                    statutoryPenalty = "Immediate Seizure under Section 15 + ₹25,000 fine"
                ),
                Violation(
                    id = "VIO-05",
                    ruleCode = "LMPC-R6(1)(a)-ADDR",
                    severity = ViolationSeverity.WARNING,
                    title = "Incomplete Importer Postal Address",
                    description = "Importer address lacks complete street address and 6-digit Postal PIN code.",
                    recommendation = "Provide full legal registered address with PIN code.",
                    legalSection = "Rule 6(1)(a) of LMPC Rules, 2011",
                    statutoryPenalty = "Notice under Rule 32"
                )
            )
        ),
        CommoditySample(
            id = "sample_sunflower_oil_1l",
            name = "Fortune Sunlite Refined Sunflower Oil 1L",
            brand = "Adani Wilmar Ltd.",
            category = "Edible Oils & Foods",
            expectedCompliance = ScanStatus.COMPLIANT,
            issueDescription = "Fully compliant with all Rule 6 declarations, correct font height, clear USP.",
            sampleImageUrl = "res/drawable/banner_inspection.jpg",
            sampleExtracted = ExtractedData(
                mrp = "₹145.00",
                mrpValue = 145.0,
                unitSalePrice = "₹145.00 per L (₹0.16 per ml)",
                netQuantity = "1 L / 910 g",
                netQuantityUnit = "L",
                manufactureDate = "06/2024",
                expiryDate = "03/2025",
                countryOfOrigin = "India",
                manufacturerDetails = "Adani Wilmar Limited, Fortune House, Near Navrangpura Railway Crossing, Ahmedabad - 380009, Gujarat",
                customerCarePhone = "1800 233 9999",
                customerCareEmail = "customercare@adaniwilmar.in",
                customerCareAddress = "Consumer Care Cell, Adani Wilmar Ltd, Ahmedabad, Gujarat - 380009",
                measuredFontHeightMm = 4.2,
                minRequiredFontHeightMm = 4.0,
                isDualPricingDetected = false,
                isTaxInclusiveDeclared = true,
                rawExtractedText = "FORTUNE SUNLITE REFINED SUNFLOWER OIL. Net Quantity: 1 Litre (910g at 30°C). Mfg Date: 06/2024. Expiry: 9 months from mfg. MRP ₹145.00 (Inclusive of all taxes). Unit Sale Price: ₹145.00/L. Country of Origin: India. Adani Wilmar Ltd. Toll Free: 1800 233 9999, customercare@adaniwilmar.in"
            ),
            sampleViolations = emptyList()
        ),
        CommoditySample(
            id = "sample_water_bottle_altered",
            name = "Bisleri Mineral Water 500ml",
            brand = "Bisleri International Pvt. Ltd.",
            category = "Beverages & Water",
            expectedCompliance = ScanStatus.VIOLATION_DETECTED,
            issueDescription = "Dual pricing / Altered sticker charging ₹25 over official printed MRP of ₹10.",
            sampleImageUrl = "res/drawable/banner_inspection.jpg",
            sampleExtracted = ExtractedData(
                mrp = "₹10.00 (Sticker altered to ₹25.00)",
                mrpValue = 25.0,
                unitSalePrice = "₹20.00 per L",
                netQuantity = "500 ml",
                netQuantityUnit = "ml",
                manufactureDate = "05/2024",
                expiryDate = "11/2024",
                countryOfOrigin = "India",
                manufacturerDetails = "Bisleri International Pvt Ltd, Western Express Highway, Andheri East, Mumbai - 400099",
                customerCarePhone = "1800-121-1007",
                customerCareEmail = "care@bisleri.co.in",
                customerCareAddress = "Bisleri Consumer Care, Andheri East, Mumbai - 400099",
                measuredFontHeightMm = 2.5,
                minRequiredFontHeightMm = 2.0,
                isDualPricingDetected = true, // Critical!
                isTaxInclusiveDeclared = true,
                rawExtractedText = "Bisleri with added minerals. Net Volume: 500 ml. Original printed MRP ₹10.00. Retailer handwritten sticker affixed: ₹25.00. Mfg: 05/2024. Best Before 6 months."
            ),
            sampleViolations = listOf(
                Violation(
                    id = "VIO-06",
                    ruleCode = "LMPC-R18(2)-OVERCHARGE",
                    severity = ViolationSeverity.CRITICAL,
                    title = "Overcharging & Sticker Alteration of MRP",
                    description = "Under Rule 18(2) of LMPC Rules 2011 and Section 36(1) of LM Act 2009, no person shall alter, smudge, or affix a higher price sticker over the pre-printed MRP, nor sell at a price exceeding the declared MRP.",
                    recommendation = "Seize affected batch stock and issue compound notice under Section 36(1).",
                    legalSection = "Section 36(1) of Legal Metrology Act, 2009 read with Rule 18(2)",
                    statutoryPenalty = "Fine up to ₹25,000 for 1st offence; ₹50,000 for 2nd offence; imprisonment up to 1 year for subsequent"
                )
            )
        ),
        CommoditySample(
            id = "sample_face_cream_50g",
            name = "Glow Radiance Anti-Aging Cream 50g",
            brand = "LuxeGlow Cosmetics",
            category = "Cosmetics & Skincare",
            expectedCompliance = ScanStatus.REQUIRES_REVIEW,
            issueDescription = "Font height below 1.5mm threshold and month/year format missing slash.",
            sampleImageUrl = "res/drawable/banner_inspection.jpg",
            sampleExtracted = ExtractedData(
                mrp = "₹349.00",
                mrpValue = 349.0,
                unitSalePrice = "₹6.98 per g",
                netQuantity = "50 g",
                netQuantityUnit = "g",
                manufactureDate = "0424", // Ambiguous
                expiryDate = "0426",
                countryOfOrigin = "India",
                manufacturerDetails = "LuxeGlow Labs, Sector 62, Noida, UP - 201301",
                customerCarePhone = "+91 120 9876543",
                customerCareEmail = "help@luxeglow.in",
                customerCareAddress = "LuxeGlow Consumer Cell, Noida - 201301",
                measuredFontHeightMm = 0.9, // Below standard!
                minRequiredFontHeightMm = 1.5,
                isDualPricingDetected = false,
                isTaxInclusiveDeclared = true,
                rawExtractedText = "LuxeGlow Anti-Aging Cream. 50g. MRP Rs.349.00 incl taxes. USP Rs.6.98/g. Pkd: 0424. Use before: 0426. LuxeGlow Labs Noida 201301. Ph: 0120-9876543, help@luxeglow.in"
            ),
            sampleViolations = listOf(
                Violation(
                    id = "VIO-07",
                    ruleCode = "LMPC-R7-FONT",
                    severity = ViolationSeverity.WARNING,
                    title = "Font Height Below 1.5mm Minimum",
                    description = "Schedule II mandates min 1.5mm font height for packages up to 100g. Measured height is only 0.9mm.",
                    recommendation = "Re-print packaging with conforming typographic standards.",
                    legalSection = "Rule 7 and Schedule II of LMPC Rules, 2011",
                    statutoryPenalty = "Advisory / Notice for rectification within 14 days"
                ),
                Violation(
                    id = "VIO-08",
                    ruleCode = "LMPC-R6(1)(d)-DATE",
                    severity = ViolationSeverity.WARNING,
                    title = "Ambiguous Date Format '0424'",
                    description = "Rule 6(1)(d) requires month and year to be distinct (e.g. '04/2024' or 'Apr 2024'). Four continuous digits create consumer ambiguity.",
                    recommendation = "Use slash or alphabetical month abbreviation.",
                    legalSection = "Rule 6(1)(d) of LMPC Rules, 2011",
                    statutoryPenalty = "Rule 32 Notice"
                )
            )
        )
    )

    val legalRules = listOf(
        LegalRule(
            code = "LMPC-R6(1)(a)",
            ruleTitle = "Name & Address of Manufacturer / Packer / Importer",
            category = "Mandatory Declarations",
            summary = "Every package must bear the complete postal address including PIN code of manufacturer or packer or importer.",
            fullRuleText = "Rule 6(1)(a): The name and complete address of the manufacturer, or where the manufacturer is not the packer, the name and address of the manufacturer and packer, and in case of imported packages, the name and address of the importer shall be declared.",
            penaltySection = "Section 36(1) of Legal Metrology Act, 2009",
            compoundAmount = "₹25,000 (1st Offence) / ₹50,000 (2nd Offence)"
        ),
        LegalRule(
            code = "LMPC-R6(1)(ab)",
            ruleTitle = "Country of Origin for Domestic & Imported Commodities",
            category = "Origin Compliance",
            summary = "Declaration of Country of Origin is mandatory on every pre-packaged commodity sold in India.",
            fullRuleText = "Rule 6(1)(ab): The name of the country of origin or manufacture or assembly in case of imported products shall be mentioned on the package.",
            penaltySection = "Section 36(1) of LM Act, 2009 & Customs/LMPC guidelines",
            compoundAmount = "₹25,000 + Potential seizure of non-compliant consignment"
        ),
        LegalRule(
            code = "LMPC-R6(1)(c)",
            ruleTitle = "Net Quantity in Standard Units of Weight & Measure",
            category = "Quantity & Measure",
            summary = "The net quantity shall be expressed in standard units (g, kg, ml, l, m, N/U) without non-standard symbols.",
            fullRuleText = "Rule 6(1)(c): The net quantity, in terms of the standard unit of weight or measure, of the commodity contained in the package or where the commodity is packed or sold by number, the number of the commodity contained in the package shall be declared.",
            penaltySection = "Section 36(1) and Section 39 of LM Act, 2009",
            compoundAmount = "₹25,000 to ₹1,00,000"
        ),
        LegalRule(
            code = "LMPC-R6(1)(d)",
            ruleTitle = "Month & Year of Manufacture, Packing or Import",
            category = "Date Compliance",
            summary = "Must clearly state the month and year in format MM/YYYY or Month YYYY (e.g. 05/2024 or May 2024).",
            fullRuleText = "Rule 6(1)(d): The month and year in which the commodity is manufactured or pre-packed or imported shall be mentioned in a clear, unambiguous format.",
            penaltySection = "Section 36(1) of Legal Metrology Act, 2009",
            compoundAmount = "₹20,000 (1st Offence)"
        ),
        LegalRule(
            code = "LMPC-R6(1)(e)",
            ruleTitle = "Maximum Retail Price (MRP) & Unit Sale Price (USP)",
            category = "Pricing Regulations",
            summary = "Must declare MRP inclusive of all taxes, and mandatory Unit Sale Price (e.g. ₹/g, ₹/ml, ₹/piece).",
            fullRuleText = "Rule 6(1)(e): The maximum retail price at which the commodity in packaged form may be sold to the consumer, inclusive of all taxes. For packages containing > 1kg/1L, Unit Sale Price (USP) per kg/litre/gram/piece must be conspicuously displayed.",
            penaltySection = "Section 36(1) & Rule 18(2) of LMPC Rules, 2011",
            compoundAmount = "₹25,000 to ₹50,000 / Court prosecution for repeated breaches"
        ),
        LegalRule(
            code = "LMPC-R6(1)(n)",
            ruleTitle = "Consumer Care Telephone, Email & Postal Address",
            category = "Consumer Grievance",
            summary = "Mandatory name, address, telephone number, and email ID of person/officer who can be contacted for consumer grievances.",
            fullRuleText = "Rule 6(1)(n): The name, address, telephone number, and e-mail address of the person who can be or the office which can be contacted, in case of consumer complaints, shall be mentioned on the package.",
            penaltySection = "Section 36(1) of Legal Metrology Act, 2009",
            compoundAmount = "₹25,000"
        ),
        LegalRule(
            code = "LMPC-R7",
            ruleTitle = "Minimum Height of Numerals & Letters (Schedule II)",
            category = "Typography & Geometry",
            summary = "Font height must meet minimum mm sizes according to the Principal Display Panel (PDP) area or Net Weight.",
            fullRuleText = "Rule 7 & Schedule II: Net weight up to 50g/ml -> min 1.0mm (blown/embossed 2.0mm); 50g-200g -> min 2.0mm; 200g-1kg -> min 4.0mm; > 1kg -> min 6.0mm. Numerals must be bold and high contrast.",
            penaltySection = "Section 36(1) of LM Act, 2009",
            compoundAmount = "₹15,000 to ₹25,000"
        ),
        LegalRule(
            code = "LMPC-R18(2)",
            ruleTitle = "Prohibition of Dual MRP & Overcharging",
            category = "Consumer Protection",
            summary = "No retailer or establishment can charge higher than printed MRP or alter price stickers.",
            fullRuleText = "Rule 18(2): No person shall sell, or cause to be sold, any commodity in packaged form at a price higher than the maximum retail price declared on the package, nor shall any person smudge or alter the price printed on the package.",
            penaltySection = "Section 36(1) of LM Act, 2009 & Section 2(47) of Consumer Protection Act 2019",
            compoundAmount = "₹25,000 (1st Offence) / ₹50,000 (2nd Offence) / Up to 1 year imprisonment"
        )
    )
}
