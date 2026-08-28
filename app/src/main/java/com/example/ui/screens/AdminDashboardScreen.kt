package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AuditLog
import com.example.data.model.ScanStatus
import com.example.ui.theme.*
import com.example.ui.viewmodel.PackCheckViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AdminDashboardScreen(
    viewModel: PackCheckViewModel,
    modifier: Modifier = Modifier
) {
    val scans by viewModel.allScans.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()
    val totalScans = scans.size.coerceAtLeast(1)
    val compliantCount = scans.count { it.status == ScanStatus.COMPLIANT }
    val violationCount = scans.count { it.status == ScanStatus.VIOLATION_DETECTED }
    val noticeCount = scans.count { it.noticeGenerated }
    val complianceRate = (compliantCount.toFloat() / totalScans.toFloat() * 100).toInt()

    var activeAdminTab by remember { mutableStateOf(0) } // 0: Overview, 1: Zonal Heatmap, 2: Audit Ledger

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Admin Command Center Header
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "State Enforcement Command Center",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Legal Metrology Packaged Commodities (LMPC) Oversight",
                                    color = Slate400,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4-Card Macro Metric Grid
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        AdminStatCard(
                            title = "Compliance Rate",
                            value = "$complianceRate%",
                            sub = "${compliantCount} passed",
                            icon = Icons.Filled.Verified,
                            accentColor = EmeraldLight,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatCard(
                            title = "Active Breaches",
                            value = "$violationCount",
                            sub = "tagged in field",
                            icon = Icons.Filled.ReportProblem,
                            accentColor = CrimsonLight,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        AdminStatCard(
                            title = "Form IV Notices",
                            value = "$noticeCount",
                            sub = "statutory notices",
                            icon = Icons.Filled.Gavel,
                            accentColor = BrandBlueLight,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatCard(
                            title = "Assessed Penalties",
                            value = "₹${noticeCount * 25}K",
                            sub = "compoundable sum",
                            icon = Icons.Filled.AccountBalance,
                            accentColor = GoldAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Tab Navigation
        item {
            TabRow(
                selectedTabIndex = activeAdminTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = activeAdminTab == 0,
                    onClick = { activeAdminTab = 0 },
                    text = { Text("Macro Analytics", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
                Tab(
                    selected = activeAdminTab == 1,
                    onClick = { activeAdminTab = 1 },
                    text = { Text("Zonal Heatmap", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
                Tab(
                    selected = activeAdminTab == 2,
                    onClick = { activeAdminTab = 2 },
                    text = { Text("Audit Trail", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
            }
        }

        // Tab Content
        when (activeAdminTab) {
            0 -> {
                // Category Breakdown
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Compliance by Commodity Category",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            CategoryComplianceBar(name = "FMCG / Spices & Groceries", rate = 72, color = EmeraldCompliant)
                            Spacer(modifier = Modifier.height(8.dp))
                            CategoryComplianceBar(name = "Cosmetics & Skincare", rate = 64, color = AmberWarning)
                            Spacer(modifier = Modifier.height(8.dp))
                            CategoryComplianceBar(name = "Electronics & Gadgets", rate = 54, color = CrimsonViolation)
                            Spacer(modifier = Modifier.height(8.dp))
                            CategoryComplianceBar(name = "Edible Oils & Foods", rate = 91, color = EmeraldCompliant)
                        }
                    }
                }

                // Top Non-compliance Drivers
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Top Non-Compliance Drivers (All Sectors)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            DriverProgressRow(rule = "Rule 6(1)(n): Missing Consumer Care Email/Phone", share = "32% of breaches", percent = 0.32f, color = CrimsonViolation)
                            Spacer(modifier = Modifier.height(8.dp))
                            DriverProgressRow(rule = "Rule 6(1)(ab): Missing Country of Origin", share = "28% of breaches", percent = 0.28f, color = CrimsonViolation)
                            Spacer(modifier = Modifier.height(8.dp))
                            DriverProgressRow(rule = "Rule 6(1)(e): Omission of Unit Sale Price (USP)", share = "18% of breaches", percent = 0.18f, color = AmberWarning)
                            Spacer(modifier = Modifier.height(8.dp))
                            DriverProgressRow(rule = "Rule 7 / Sch. II: Typography Below Min mm Size", share = "12% of breaches", percent = 0.12f, color = AmberWarning)
                            Spacer(modifier = Modifier.height(8.dp))
                            DriverProgressRow(rule = "Rule 18(2): Dual MRP & Altered Stickers", share = "10% of breaches", percent = 0.10f, color = CrimsonViolation)
                        }
                    }
                }

                // Field Officers Performance Table
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Field Officer Inspection Productivity",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OfficerStatRow(name = "Inspector Rajesh K. Verma", zone = "Delhi North Zone", audits = 42, notices = 14)
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            OfficerStatRow(name = "Officer Sneha Deshmukh", zone = "Mumbai Central Zone", audits = 38, notices = 9)
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            OfficerStatRow(name = "Officer Vikram Singh", zone = "Bengaluru Urban Zone", audits = 29, notices = 7)
                        }
                    }
                }
            }

            1 -> {
                // Zonal Non-Compliance Heatmap
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Market Non-Compliance Heatmap",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Live Risk Index",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrimsonViolation,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            MarketRiskItem(market = "Gaffar Market & Karol Bagh Wholesale", city = "New Delhi", breachRate = "48% Non-compliant", risk = "HIGH RISK", riskColor = CrimsonViolation)
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            MarketRiskItem(market = "T. Nagar Commercial & Electronics Hub", city = "Chennai", breachRate = "42% Non-compliant", risk = "HIGH RISK", riskColor = CrimsonViolation)
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            MarketRiskItem(market = "APMC Grain & Spices Mandi, Vashi", city = "Navi Mumbai", breachRate = "34% Non-compliant", risk = "MEDIUM RISK", riskColor = AmberWarning)
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            MarketRiskItem(market = "Sector 18 Commercial District", city = "Noida", breachRate = "22% Non-compliant", risk = "MEDIUM RISK", riskColor = AmberWarning)
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            MarketRiskItem(market = "Connaught Place Supermarkets", city = "Central Delhi", breachRate = "8% Non-compliant", risk = "LOW RISK", riskColor = EmeraldCompliant)
                        }
                    }
                }
            }

            2 -> {
                // Audit Trail Ledger
                item {
                    Text(
                        text = "Real-Time Inspection & Action Audit Ledger",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(auditLogs, key = { it.id }) { log ->
                    AuditLogRow(log = log)
                }
            }
        }
    }
}

@Composable
fun AdminStatCard(
    title: String,
    value: String,
    sub: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Slate800,
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate700),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = title, style = MaterialTheme.typography.labelSmall, color = Slate400)
                Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Color.White)
            Text(text = sub, style = MaterialTheme.typography.labelSmall, color = Slate400, fontSize = 10.sp)
        }
    }
}

@Composable
fun CategoryComplianceBar(name: String, rate: Int, color: Color) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            Text(text = "$rate% Compliant", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { rate / 100f },
            color = color,
            trackColor = Slate200,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
fun DriverProgressRow(rule: String, share: String, percent: Float, color: Color) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = rule, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(text = share, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { percent },
            color = color,
            trackColor = Slate200,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
fun OfficerStatRow(name: String, zone: String, audits: Int, notices: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Text(text = zone, style = MaterialTheme.typography.labelSmall, color = Slate500)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "$audits Audits", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Text(text = "$notices Notices", style = MaterialTheme.typography.labelSmall, color = CrimsonViolation)
            }
        }
    }
}

@Composable
fun MarketRiskItem(market: String, city: String, breachRate: String, risk: String, riskColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = market, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Text(text = "$city • $breachRate", style = MaterialTheme.typography.labelSmall, color = Slate600)
        }
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = riskColor.copy(alpha = 0.15f),
            border = androidx.compose.foundation.BorderStroke(1.dp, riskColor)
        ) {
            Text(
                text = risk,
                color = riskColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun AuditLogRow(log: AuditLog) {
    val dateStr = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(log.timestamp))

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = BrandBlueLight.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = log.action,
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandBluePrimary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(text = dateStr, style = MaterialTheme.typography.labelSmall, color = Slate500)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = log.details, style = MaterialTheme.typography.bodySmall, color = Slate900)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Actor: ${log.actorName} (${log.actorRole})", style = MaterialTheme.typography.labelSmall, color = Slate500)
        }
    }
}
