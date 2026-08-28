package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ExtractedData
import com.example.data.model.ScanRecord
import com.example.data.model.ScanStatus
import com.example.data.model.Violation
import com.example.ui.theme.*
import com.example.ui.viewmodel.PackCheckViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitizenHistoryScreen(
    viewModel: PackCheckViewModel,
    modifier: Modifier = Modifier
) {
    val scans by viewModel.allScans.collectAsState()
    var selectedScanForModal by remember { mutableStateOf<ScanRecord?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Title matching Screenshot 2
        Text(
            text = "Scan History",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A),
            fontSize = 28.sp,
            letterSpacing = (-0.5).sp
        )
        Text(
            text = "${scans.size} records",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF64748B),
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 2.dp, bottom = 20.dp)
        )

        if (scans.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "No Scans Yet",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = "Use the Scan tab to check packaged commodity declarations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B),
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(scans, key = { it.id }) { scan ->
                    ScanHistoryItemCard(
                        scan = scan,
                        issueCount = viewModel.parseViolations(scan.violationsJson).size,
                        onClick = { selectedScanForModal = scan }
                    )
                }
            }
        }
    }

    // Detail Bottom Sheet Modal matching Screenshot 3 & 4
    selectedScanForModal?.let { scan ->
        val extracted = viewModel.parseExtracted(scan.extractedJson)
        val violations = viewModel.parseViolations(scan.violationsJson)

        ModalBottomSheet(
            onDismissRequest = { selectedScanForModal = null },
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 8.dp)
                        .width(48.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFFCBD5E1))
                )
            }
        ) {
            ScanDetailSheetContent(
                scan = scan,
                extracted = extracted,
                violations = violations,
                onDismiss = { selectedScanForModal = null }
            )
        }
    }
}

@Composable
fun ScanHistoryItemCard(
    scan: ScanRecord,
    issueCount: Int,
    onClick: () -> Unit
) {
    // Formatted date matching Screenshot 2: "24/08/2026, 19:22:51"
    val dateStr = SimpleDateFormat("dd/MM/yyyy, HH:mm:ss", Locale.getDefault()).format(Date(scan.timestamp))

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFFF8FAFC),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("scan_history_item_${scan.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left row with status dot and title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Status dot (Amber for Review, Red for Violation, Green for Compliant)
                val dotColor = when (scan.status) {
                    ScanStatus.COMPLIANT -> EmeraldCompliant
                    ScanStatus.REQUIRES_REVIEW -> AmberReview
                    ScanStatus.VIOLATION_DETECTED -> CrimsonViolation
                }

                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = scan.brand.ifBlank { scan.productName },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A),
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$dateStr • $issueCount ${if (issueCount == 1) "issue" else "issues"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right pill badge matching Screenshot 2 ("Review", "Violation", "Compliant")
            when (scan.status) {
                ScanStatus.REQUIRES_REVIEW -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF59E0B)
                    ) {
                        Text(
                            text = "Review",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
                ScanStatus.VIOLATION_DETECTED -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFDC2626)
                    ) {
                        Text(
                            text = "Violation",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
                ScanStatus.COMPLIANT -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF16A34A)
                    ) {
                        Text(
                            text = "Compliant",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScanDetailSheetContent(
    scan: ScanRecord,
    extracted: ExtractedData,
    violations: List<Violation>,
    onDismiss: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
            .padding(bottom = 36.dp)
    ) {
        // Status pill badge matching Screenshot 3 & 4
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            when (scan.status) {
                ScanStatus.VIOLATION_DETECTED -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFDC2626)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                        ) {
                            Icon(Icons.Filled.Cancel, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Violation",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                ScanStatus.REQUIRES_REVIEW -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF59E0B)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Review",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                ScanStatus.COMPLIANT -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF16A34A)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Compliant",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Product Packaging Image banner matching Screenshot 3
        val imageRes = if (scan.productName.contains("Atta", ignoreCase = true) || scan.brand.contains("Kishor", ignoreCase = true)) {
            R.drawable.atta_pack_sample_1787634714023
        } else if (scan.brand.contains("Namaste", ignoreCase = true)) {
            R.drawable.namaste_food_pack_1787634729651
        } else {
            R.drawable.banner_inspection
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF1F5F9),
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = scan.productName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Section Title matching Screenshot 3 & 4
        Text(
            text = "EXTRACTED DATA",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF334155),
            fontSize = 13.sp,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Extracted fields table matching Screenshot 3 & 4
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // MRP
                ExtractedDataRow(
                    label = "MRP",
                    value = extracted.mrp
                )

                HorizontalDivider(color = Color(0xFFF1F5F9))

                // Net Quantity
                ExtractedDataRow(
                    label = "Net Quantity",
                    value = extracted.netQuantity
                )

                HorizontalDivider(color = Color(0xFFF1F5F9))

                // Manufacture Date
                ExtractedDataRow(
                    label = "Manufacture Date",
                    value = extracted.manufactureDate
                )

                HorizontalDivider(color = Color(0xFFF1F5F9))

                // Country of Origin
                ExtractedDataRow(
                    label = "Country of Origin",
                    value = extracted.countryOfOrigin
                )

                HorizontalDivider(color = Color(0xFFF1F5F9))

                // Manufacturer
                ExtractedDataRow(
                    label = "Manufacturer",
                    value = extracted.manufacturerDetails
                )

                HorizontalDivider(color = Color(0xFFF1F5F9))

                // Customer Care
                val careText = when {
                    extracted.customerCareEmail.isNotBlank() && extracted.customerCarePhone.isNotBlank() ->
                        "${extracted.customerCareEmail}, Phone: ${extracted.customerCarePhone}"
                    extracted.customerCarePhone.isNotBlank() ->
                        "Phone: ${extracted.customerCarePhone}"
                    extracted.customerCareEmail.isNotBlank() ->
                        extracted.customerCareEmail
                    else -> ""
                }
                ExtractedDataRow(
                    label = "Customer Care",
                    value = careText
                )

                HorizontalDivider(color = Color(0xFFF1F5F9))

                // Font Height
                val fontText = if (extracted.measuredFontHeightMm > 0) {
                    "${extracted.measuredFontHeightMm} mm (Req: ${extracted.minRequiredFontHeightMm} mm)"
                } else ""
                ExtractedDataRow(
                    label = "Font Height",
                    value = fontText
                )
            }
        }

        if (violations.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "VIOLATION BREAKDOWN (${violations.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = CrimsonViolation,
                fontSize = 13.sp,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            violations.forEach { violation ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CrimsonViolation.copy(alpha = 0.06f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CrimsonViolation.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = violation.ruleCode,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CrimsonViolation
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "• " + violation.title,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = violation.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF475569),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExtractedDataRow(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF64748B),
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        if (value.isBlank()) {
            Text(
                text = "— not found —",
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Monospace,
                fontStyle = FontStyle.Italic,
                color = Color(0xFFDC2626),
                fontSize = 14.sp
            )
        } else {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF0F172A),
                fontSize = 14.sp
            )
        }
    }
}
