package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ScanRecord
import com.example.data.model.ScanStatus
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.PackCheckViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun InspectionFeedScreen(
    viewModel: PackCheckViewModel,
    onViewNotice: (ScanRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val scans by viewModel.allScans.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") }
    var selectedScanDetail by remember { mutableStateOf<ScanRecord?>(null) }

    val filteredScans = remember(scans, searchQuery, selectedFilter) {
        scans.filter { scan ->
            val matchesSearch = searchQuery.isBlank() ||
                    scan.productName.contains(searchQuery, ignoreCase = true) ||
                    scan.storeName.contains(searchQuery, ignoreCase = true) ||
                    scan.storeLocation.contains(searchQuery, ignoreCase = true) ||
                    scan.batchNumber.contains(searchQuery, ignoreCase = true) ||
                    (scan.noticeNumber?.contains(searchQuery, ignoreCase = true) == true)

            val matchesFilter = when (selectedFilter) {
                "COMPLIANT" -> scan.status == ScanStatus.COMPLIANT
                "VIOLATION" -> scan.status == ScanStatus.VIOLATION_DETECTED
                "REVIEW" -> scan.status == ScanStatus.REQUIRES_REVIEW
                "NOTICES" -> scan.noticeGenerated
                "PUBLIC" -> scan.isPublicSubmission
                else -> true
            }

            matchesSearch && matchesFilter
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search product, store, notice ref, batch...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Clear")
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_inspections_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Filter Chips Row
        val filters = listOf(
            Pair("ALL", "All Audits (${scans.size})"),
            Pair("VIOLATION", "Violations (${scans.count { it.status == ScanStatus.VIOLATION_DETECTED }})"),
            Pair("COMPLIANT", "Compliant (${scans.count { it.status == ScanStatus.COMPLIANT }})"),
            Pair("NOTICES", "Notices (${scans.count { it.noticeGenerated }})"),
            Pair("PUBLIC", "Public Grievances (${scans.count { it.isPublicSubmission }})")
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(filters) { (key, label) ->
                FilterChip(
                    selected = selectedFilter == key,
                    onClick = { selectedFilter = key },
                    label = { Text(label, fontSize = 12.sp, fontWeight = if (selectedFilter == key) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // List of Scans
        if (filteredScans.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.SearchOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No inspection records found",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Try adjusting your search query or filter tags.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredScans, key = { it.id }) { scan ->
                    InspectionRecordCard(
                        scan = scan,
                        onViewDossier = { selectedScanDetail = scan },
                        onViewNotice = { onViewNotice(scan) },
                        onDelete = { viewModel.deleteScan(scan.id) }
                    )
                }
            }
        }
    }

    // Inspection Detail BottomSheet / Dialog
    selectedScanDetail?.let { scan ->
        val extracted = viewModel.parseExtracted(scan.extractedJson)
        val violations = viewModel.parseViolations(scan.violationsJson)

        AlertDialog(
            onDismissRequest = { selectedScanDetail = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = scan.productName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    StatusBadge(status = scan.status)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Store: ${scan.storeName} (${scan.storeLocation})",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Inspector: ${scan.inspectorName} • Batch: ${scan.batchNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Divider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(text = "Extracted Declarations:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Text(text = "• MRP: ${extracted.mrp} (USP: ${extracted.unitSalePrice})", style = MaterialTheme.typography.labelSmall)
                    Text(text = "• Net Qty: ${extracted.netQuantity} | Mfg: ${extracted.manufactureDate}", style = MaterialTheme.typography.labelSmall)
                    Text(text = "• Origin: ${extracted.countryOfOrigin} | Care: ${extracted.customerCarePhone}", style = MaterialTheme.typography.labelSmall)

                    if (violations.isNotEmpty()) {
                        Divider(modifier = Modifier.padding(vertical = 4.dp))
                        Text(text = "Violations (${violations.size}):", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = CrimsonViolation)
                        violations.forEach { v ->
                            Text(text = "• [${v.ruleCode}] ${v.title}", style = MaterialTheme.typography.labelSmall, color = CrimsonViolation)
                        }
                    }

                    if (scan.notes.isNotBlank()) {
                        Text(text = "Notes: ${scan.notes}", style = MaterialTheme.typography.labelSmall, color = Slate700)
                    }
                }
            },
            confirmButton = {
                if (scan.status == ScanStatus.VIOLATION_DETECTED || scan.noticeGenerated) {
                    Button(onClick = {
                        selectedScanDetail = null
                        onViewNotice(scan)
                    }) {
                        Text("View Legal Notice")
                    }
                } else {
                    TextButton(onClick = { selectedScanDetail = null }) {
                        Text("Close")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedScanDetail = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun InspectionRecordCard(
    scan: ScanRecord,
    onViewDossier: () -> Unit,
    onViewNotice: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(scan.timestamp))

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewDossier() }
            .testTag("scan_record_card_${scan.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                StatusBadge(status = scan.status)
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = scan.productName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${scan.storeName} • ${scan.storeLocation}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (scan.noticeGenerated) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = CrimsonBg,
                            border = androidx.compose.foundation.BorderStroke(1.dp, CrimsonBorder)
                        ) {
                            Text(
                                text = "Notice: ${scan.noticeNumber ?: "Active"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrimsonViolation,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else if (scan.penaltyAmount > 0) {
                        Text(
                            text = "Penalty: ₹${scan.penaltyAmount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrimsonViolation,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "No Breach Tagged",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldCompliant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (scan.status == ScanStatus.VIOLATION_DETECTED || scan.noticeGenerated) {
                        TextButton(
                            onClick = onViewNotice,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Filled.Description, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Notice", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
