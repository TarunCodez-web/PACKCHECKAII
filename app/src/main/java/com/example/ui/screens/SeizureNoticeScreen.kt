package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ScanRecord
import com.example.ui.theme.*
import com.example.ui.viewmodel.PackCheckViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SeizureNoticeScreen(
    viewModel: PackCheckViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeNoticeDoc by viewModel.activeNoticeDoc.collectAsState()
    val scan = activeNoticeDoc?.first
    val noticeNo = activeNoticeDoc?.second ?: "LM/DL/2024/SEZ-1042"

    val user by viewModel.currentUser.collectAsState()
    val extracted = if (scan != null) viewModel.parseExtracted(scan.extractedJson) else viewModel.currentExtracted.collectAsState().value
    val violations = if (scan != null) viewModel.parseViolations(scan.violationsJson) else viewModel.currentViolations.collectAsState().value

    val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(scan?.timestamp ?: System.currentTimeMillis()))

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Statutory Notice & Seizure Memo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = {
                        Toast.makeText(context, "Notice $noticeNo copied / exported to PDF.", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("export_notice_pdf_btn")
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = "Share Notice")
                }
            }
        }

        // Official Form IV Document Canvas
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                shadowElevation = 4.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Emblem Header
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "GOVERNMENT OF INDIA",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Slate700,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = "DIRECTORATE OF LEGAL METROLOGY",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Black,
                            color = Slate900,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Department of Consumer Affairs, Food & Public Distribution",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate500,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Divider(thickness = 2.dp, color = BrandBluePrimary)
                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = CrimsonBg,
                            border = androidx.compose.foundation.BorderStroke(1.dp, CrimsonBorder)
                        ) {
                            Text(
                                text = "FORM IV: SEIZURE & SHOW-CAUSE NOTICE (RULE 32)",
                                color = CrimsonViolation,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Notice Reference Row
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(text = "Notice Ref:", style = MaterialTheme.typography.labelSmall, color = Slate500)
                            Text(
                                text = noticeNo,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = Slate900
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "Date of Inspection:", style = MaterialTheme.typography.labelSmall, color = Slate500)
                            Text(
                                text = dateStr,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Slate900
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Addressed To
                    Text(text = "TO (RESPONDENT / ESTABLISHMENT):", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Slate700)
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Slate50,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = scan?.storeName ?: viewModel.storeNameInput.collectAsState().value,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Slate900
                            )
                            Text(
                                text = "Location: ${scan?.storeLocation ?: viewModel.storeLocationInput.collectAsState().value}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate600
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Commodity Particulars
                    Text(text = "COMMODITY INSPECTION PARTICULARS:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Slate700)
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Slate50,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(text = "Product Name:", style = MaterialTheme.typography.labelSmall, color = Slate600)
                                Text(text = scan?.productName ?: viewModel.productNameInput.collectAsState().value, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(text = "Batch / Lot No:", style = MaterialTheme.typography.labelSmall, color = Slate600)
                                Text(text = scan?.batchNumber ?: viewModel.batchNumberInput.collectAsState().value, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(text = "Declared MRP:", style = MaterialTheme.typography.labelSmall, color = Slate600)
                                Text(text = extracted.mrp, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(text = "Declared Net Qty:", style = MaterialTheme.typography.labelSmall, color = Slate600)
                                Text(text = extracted.netQuantity, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Contraventions Table
                    Text(
                        text = "SPECIFIED CONTRAVENTIONS OF LEGAL METROLOGY ACT, 2009:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CrimsonViolation
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    violations.forEachIndexed { index, v ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = CrimsonBg,
                            border = androidx.compose.foundation.BorderStroke(1.dp, CrimsonBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${index + 1}. ${v.title}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CrimsonViolation
                                    )
                                    Text(
                                        text = v.ruleCode,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = FontFamily.Monospace,
                                        color = Slate700
                                    )
                                }
                                Text(
                                    text = v.description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate800
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Section: ${v.legalSection} • Statutory Penalty: ${v.statutoryPenalty}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Compounding Sum & Action Order
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AmberBg,
                        border = androidx.compose.foundation.BorderStroke(1.dp, AmberBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "STATUTORY ORDER & COMPOUNDING RECOURSE:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = AmberWarning
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "You are hereby called upon to show cause within FIFTEEN (15) DAYS why prosecution under Section 36(1) of the Legal Metrology Act, 2009 should not be instituted. Alternatively, you may apply for compounding of offences upon payment of statutory sum of ₹25,000.",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate900,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Officer Signature Block
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .border(1.dp, Slate400, RoundedCornerShape(4.dp))
                                    .background(Slate100),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.QrCode2, contentDescription = "QR Code", modifier = Modifier.size(46.dp), tint = Slate800)
                            }
                            Text(text = "E-VERIFY QR", style = MaterialTheme.typography.labelSmall, fontSize = 8.sp, color = Slate500)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Digitally Signed by:",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate500,
                                fontSize = 9.sp
                            )
                            Text(
                                text = user.name,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Slate900
                            )
                            Text(
                                text = "${user.badgeNumber} • ${user.region}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate600,
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }
        }

        // Action Buttons
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        Toast.makeText(context, "Official Notice $noticeNo dispatched to respondent email & portal.", Toast.LENGTH_LONG).show()
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBluePrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("dispatch_notice_btn")
                ) {
                    Icon(Icons.Filled.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Dispatch Legal Notice", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Back")
                }
            }
        }
    }
}
