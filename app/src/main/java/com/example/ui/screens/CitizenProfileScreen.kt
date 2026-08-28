package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ScanStatus
import com.example.data.model.UserRole
import com.example.ui.theme.*
import com.example.ui.viewmodel.PackCheckViewModel

@Composable
fun CitizenProfileScreen(
    viewModel: PackCheckViewModel,
    onSwitchRole: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val allScans by viewModel.allScans.collectAsState()

    var showRightsDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // User Profile Header
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(BrandBluePrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = currentUser.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Text(
                            text = "Verified Citizen Consumer",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Region: ${currentUser.region} • Badge ID: ${currentUser.badgeNumber}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Consumer Helpline Quick Cards
        item {
            Text(
                text = "Government Consumer Helplines",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            Toast.makeText(context, "National Consumer Helpline: 1915", Toast.LENGTH_SHORT).show()
                        }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Filled.PhoneInTalk, null, tint = BrandBluePrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Call 1915",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "National Consumer Helpline",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            showRightsDialog = true
                        }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Filled.MenuBook, null, tint = EmeraldCompliant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Your Rights",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Rule 6 & MRP Guide",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Account & Mode Switcher
        item {
            Text(
                text = "Application Settings",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ListItem(
                        headlineContent = { Text("Switch Role Mode", fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("Currently in Public Citizen view (Switch to Inspector or Admin)") },
                        leadingContent = { Icon(Icons.Filled.SwitchAccount, null, tint = BrandBluePrimary) },
                        trailingContent = { Icon(Icons.Filled.ChevronRight, null) },
                        modifier = Modifier
                            .clickable { onSwitchRole() }
                            .testTag("profile_switch_role_item")
                    )

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                    ListItem(
                        headlineContent = { Text("Legal Metrology Act, 2009", fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("Standards & Packaged Commodities Rules 2011") },
                        leadingContent = { Icon(Icons.Filled.Gavel, null, tint = Slate700) },
                        trailingContent = { Icon(Icons.Filled.ChevronRight, null) },
                        modifier = Modifier.clickable { showRightsDialog = true }
                    )

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                    ListItem(
                        headlineContent = { Text("Consumer Grievance History", fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("${allScans.count { it.status == ScanStatus.VIOLATION_DETECTED }} reports flagged") },
                        leadingContent = { Icon(Icons.Filled.Report, null, tint = CrimsonViolation) },
                        trailingContent = { Icon(Icons.Filled.ChevronRight, null) }
                    )

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                    ListItem(
                        headlineContent = { Text("Sign Out", fontWeight = FontWeight.Bold, color = CrimsonViolation) },
                        supportingContent = { Text("Sign out of ${currentUser.email}") },
                        leadingContent = { Icon(Icons.Filled.Logout, null, tint = CrimsonViolation) },
                        modifier = Modifier
                            .clickable { viewModel.logout() }
                            .testTag("profile_logout_btn")
                    )
                }
            }
        }

        item {
            Text(
                text = "PackCheck AI • Legal Metrology Inspection Assistant v2.4",
                style = MaterialTheme.typography.labelSmall,
                color = Slate500,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }

    if (showRightsDialog) {
        AlertDialog(
            onDismissRequest = { showRightsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.VerifiedUser, null, tint = EmeraldCompliant)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Your Consumer Packaging Rights")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1. **No Overcharging above MRP**: Rule 18(2) strictly forbids selling pre-packaged goods at higher than printed MRP.", style = MaterialTheme.typography.bodySmall)
                    Text("2. **No Cooling Charges**: Sellers cannot legally add extra ₹2-₹5 for refrigerated cold drinks or dairy.", style = MaterialTheme.typography.bodySmall)
                    Text("3. **Mandatory Unit Sale Price (USP)**: Items above 100g/100ml must print per-g / per-ml cost for comparison.", style = MaterialTheme.typography.bodySmall)
                    Text("4. **Country of Origin**: All packaged items must clearly specify where they were produced or imported.", style = MaterialTheme.typography.bodySmall)
                    Text("5. **Mandatory Helpline**: Every pack must list an active customer care number and email ID.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = { showRightsDialog = false }) {
                    Text("Got It")
                }
            }
        )
    }
}
