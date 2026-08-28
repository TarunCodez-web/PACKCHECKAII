package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class FmcgItem(
    val id: Int,
    val itemName: String,
    val brandName: String,
    val category: String,
    val subCategory: String,
    val ingredients: String,
    val servingSizeG: Double,
    val caloriesKcal: Double,
    val carbohydratesG: Double,
    val proteinsG: Double,
    val totalFatG: Double,
    val saturatedFatG: Double,
    val transFatG: Double,
    val sugarG: Double,
    val sodiumMg: Double,
    val priceInr: Double,
    val sourceOfData: String = "ZEPTO / FMCG Audit 2025-2026",
    val collectionDate: String = "2025-2026"
)

data class LegalMetrologyAmendment(
    val affectedRule: String,
    val amendment: String,
    val notificationEffectiveDate: String
)

object LegalMetrologyAmendmentsData {
    val amendments = listOf(
        LegalMetrologyAmendment(
            affectedRule = "Rule 5 proviso",
            amendment = "Non-standard size declaration proviso withdrawn",
            notificationEffectiveDate = "GSR 748(E) dated 24.10.2011, w.e.f. 01.07.2012"
        ),
        LegalMetrologyAmendment(
            affectedRule = "Rule 6(1)(d) proviso",
            amendment = "Rubber stamp month/year proviso withdrawn; pre-printed or indelible date mandatory",
            notificationEffectiveDate = "GSR 748(E) dated 24.10.2011, w.e.f. 01.07.2012"
        ),
        LegalMetrologyAmendment(
            affectedRule = "Rule 6(6)",
            amendment = "Deadline for exhausting old packaging material extended",
            notificationEffectiveDate = "GSR 734(E) dated 30.09.2011 (extended to 31 March 2012)"
        ),
        LegalMetrologyAmendment(
            affectedRule = "Rule 12(6)",
            amendment = "Wording on misleading quantity expressions amended/broadened",
            notificationEffectiveDate = "GSR 748(E) dated 24.10.2011, w.e.f. 01.07.2012"
        ),
        LegalMetrologyAmendment(
            affectedRule = "Rule 19(8)",
            amendment = "Wording on release of packages after seizure amended",
            notificationEffectiveDate = "GSR 748(E) dated 24.10.2011, w.e.f. 01.07.2012"
        ),
        LegalMetrologyAmendment(
            affectedRule = "Rule 26(a) proviso",
            amendment = "Declaration proviso for 10-20g/ml small packages withdrawn",
            notificationEffectiveDate = "GSR 748(E) dated 24.10.2011, w.e.f. 01.07.2012"
        ),
        LegalMetrologyAmendment(
            affectedRule = "Fourth Schedule, Sl. No. 15",
            amendment = "Ice cream declaration unit mandatory by Weight (g/kg), changed from Volume",
            notificationEffectiveDate = "GSR 748(E) dated 24.10.2011, w.e.f. 01.07.2012"
        )
    )
}
