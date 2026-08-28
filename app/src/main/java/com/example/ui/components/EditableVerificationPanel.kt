package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ExtractedData
import com.example.ui.theme.*

@Composable
fun SideBySideVerificationView(
    bitmap: Bitmap?,
    extractedData: ExtractedData,
    onDataUpdated: (ExtractedData) -> Unit,
    modifier: Modifier = Modifier
) {
    var mrpState by remember(extractedData) { mutableStateOf(extractedData.mrp) }
    var mrpValueState by remember(extractedData) { mutableStateOf(extractedData.mrpValue.toString()) }
    var unitSalePriceState by remember(extractedData) { mutableStateOf(extractedData.unitSalePrice) }
    var netQtyState by remember(extractedData) { mutableStateOf(extractedData.netQuantity) }
    var mfgDateState by remember(extractedData) { mutableStateOf(extractedData.manufactureDate) }
    var originState by remember(extractedData) { mutableStateOf(extractedData.countryOfOrigin) }
    var mfgDetailsState by remember(extractedData) { mutableStateOf(extractedData.manufacturerDetails) }
    var carePhoneState by remember(extractedData) { mutableStateOf(extractedData.customerCarePhone) }
    var careEmailState by remember(extractedData) { mutableStateOf(extractedData.customerCareEmail) }
    var fontHeightState by remember(extractedData) { mutableFloatStateOf(extractedData.measuredFontHeightMm.toFloat()) }
    var isDualPricingState by remember(extractedData) { mutableStateOf(extractedData.isDualPricingDetected) }

    var selectedBoundingBox by remember { mutableStateOf<String?>("mrp") }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // Mode Header
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Slate900),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Compare,
                        contentDescription = null,
                        tint = EmeraldLight,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Side-by-Side Label & Field Inspector Panel",
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandBluePrimary.copy(alpha = 0.2f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BrandBluePrimary)
                ) {
                    Text(
                        text = "Interactive Edit Mode",
                        color = BrandBlueLight,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Side-by-Side Container (Stacked or 2-column layout)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Section 1: Image with Bounding Boxes Overlay
                Text(
                    text = "1. OCR Spatial Text Detection (Bounding Boxes)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap bounding box tags to highlight corresponding fields in the inspector panel.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Slate900)
                        .border(1.dp, Slate700, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Annotated Package",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.banner_inspection),
                            contentDescription = "Annotated Package",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Bounding Boxes Canvas Overlay
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // 1. MRP Box (Top Right)
                        val mrpColor = if (selectedBoundingBox == "mrp") Color.Green else Color.Green.copy(alpha = 0.6f)
                        drawRect(
                            color = mrpColor,
                            topLeft = Offset(w * 0.55f, h * 0.12f),
                            size = Size(w * 0.38f, h * 0.22f),
                            style = Stroke(width = 3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
                        )

                        // 2. Net Quantity Box (Top Left)
                        val netQtyColor = if (selectedBoundingBox == "netQty") Color.Cyan else Color.Cyan.copy(alpha = 0.6f)
                        drawRect(
                            color = netQtyColor,
                            topLeft = Offset(w * 0.08f, h * 0.15f),
                            size = Size(w * 0.38f, h * 0.20f),
                            style = Stroke(width = 3.dp.toPx())
                        )

                        // 3. Date Stamp Box (Middle Left)
                        val dateColor = if (selectedBoundingBox == "date") Color.Yellow else Color.Yellow.copy(alpha = 0.6f)
                        drawRect(
                            color = dateColor,
                            topLeft = Offset(w * 0.08f, h * 0.45f),
                            size = Size(w * 0.42f, h * 0.18f),
                            style = Stroke(width = 3.dp.toPx())
                        )

                        // 4. Origin & Mfg Details Box (Bottom)
                        val mfgColor = if (selectedBoundingBox == "mfg") Color(0xFFFF9800) else Color(0xFFFF9800).copy(alpha = 0.6f)
                        drawRect(
                            color = mfgColor,
                            topLeft = Offset(w * 0.08f, h * 0.68f),
                            size = Size(w * 0.84f, h * 0.25f),
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }

                    // Interactive Bounding Box Tags
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FilterChip(
                                selected = selectedBoundingBox == "netQty",
                                onClick = { selectedBoundingBox = "netQty" },
                                label = { Text("Box: Net Qty (${extractedData.netQuantity.ifBlank { "500g" }})", fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(containerColor = Color.Black.copy(alpha = 0.7f), labelColor = Color.Cyan)
                            )
                            FilterChip(
                                selected = selectedBoundingBox == "mrp",
                                onClick = { selectedBoundingBox = "mrp" },
                                label = { Text("Box: MRP (${extractedData.mrp.ifBlank { "₹120" }})", fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(containerColor = Color.Black.copy(alpha = 0.7f), labelColor = Color.Green)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FilterChip(
                                selected = selectedBoundingBox == "date",
                                onClick = { selectedBoundingBox = "date" },
                                label = { Text("Box: Date (${extractedData.manufactureDate.ifBlank { "05/2024" }})", fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(containerColor = Color.Black.copy(alpha = 0.7f), labelColor = Color.Yellow)
                            )
                            FilterChip(
                                selected = selectedBoundingBox == "mfg",
                                onClick = { selectedBoundingBox = "mfg" },
                                label = { Text("Box: Manufacturer & Origin", fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(containerColor = Color.Black.copy(alpha = 0.7f), labelColor = Color(0xFFFF9800))
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Section 2: Editable Verification Panel
                Text(
                    text = "2. Editable Inspector Verification Panel",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Inspectors can directly override or correct OCR values before generating Form IV notices.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = mrpState,
                            onValueChange = { mrpState = it },
                            label = { Text("MRP (Rule 6(1)(e))") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_mrp_input")
                        )
                        OutlinedTextField(
                            value = unitSalePriceState,
                            onValueChange = { unitSalePriceState = it },
                            label = { Text("Unit Sale Price (USP)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_usp_input")
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = netQtyState,
                            onValueChange = { netQtyState = it },
                            label = { Text("Net Quantity (Metric)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_net_qty_input")
                        )
                        OutlinedTextField(
                            value = mfgDateState,
                            onValueChange = { mfgDateState = it },
                            label = { Text("Mfg Date (MM/YYYY)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_mfg_date_input")
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = originState,
                            onValueChange = { originState = it },
                            label = { Text("Country of Origin") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_origin_input")
                        )
                        OutlinedTextField(
                            value = carePhoneState,
                            onValueChange = { carePhoneState = it },
                            label = { Text("Customer Care Phone") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_care_phone_input")
                        )
                    }

                    OutlinedTextField(
                        value = careEmailState,
                        onValueChange = { careEmailState = it },
                        label = { Text("Customer Care Email (Rule 6(1)(n))") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_care_email_input")
                    )

                    OutlinedTextField(
                        value = mfgDetailsState,
                        onValueChange = { mfgDetailsState = it },
                        label = { Text("Manufacturer / Packer Address with PIN Code") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_mfg_details_input")
                    )

                    // Font Height Slider
                    Column {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Measured Numeral Font Height (Schedule II):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = String.format("%.1f mm", fontHeightState),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = fontHeightState,
                            onValueChange = { fontHeightState = it },
                            valueRange = 0.5f..8.0f,
                            steps = 15,
                            modifier = Modifier.testTag("edit_font_height_slider")
                        )
                    }

                    // Dual Pricing Switch
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Dual Pricing / Sticker Alteration Detected",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Switch(
                            checked = isDualPricingState,
                            onCheckedChange = { isDualPricingState = it },
                            modifier = Modifier.testTag("edit_dual_pricing_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Re-Evaluate Button
                    Button(
                        onClick = {
                            val updated = extractedData.copy(
                                mrp = mrpState,
                                mrpValue = mrpValueState.toDoubleOrNull() ?: extractedData.mrpValue,
                                unitSalePrice = unitSalePriceState,
                                netQuantity = netQtyState,
                                manufactureDate = mfgDateState,
                                countryOfOrigin = originState,
                                manufacturerDetails = mfgDetailsState,
                                customerCarePhone = carePhoneState,
                                customerCareEmail = careEmailState,
                                measuredFontHeightMm = fontHeightState.toDouble(),
                                isDualPricingDetected = isDualPricingState
                            )
                            onDataUpdated(updated)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBluePrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("apply_field_edits_btn")
                    ) {
                        Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Re-Audit & Sync Compliance", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
