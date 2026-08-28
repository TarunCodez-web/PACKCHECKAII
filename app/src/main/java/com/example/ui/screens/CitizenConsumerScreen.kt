package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.SampleCommodityLibrary
import com.example.data.model.ScanStatus
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.PackCheckViewModel

/**
 * Custom Modifier extension for clean dashed border
 */
fun Modifier.dashedBorder(
    width: Dp = 1.5.dp,
    color: Color = Color(0xFF94A3B8),
    cornerRadius: Dp = 20.dp,
    dashLength: Dp = 8.dp,
    gapLength: Dp = 6.dp
): Modifier = this.drawBehind {
    val stroke = Stroke(
        width = width.toPx(),
        pathEffect = PathEffect.dashPathEffect(
            floatArrayOf(dashLength.toPx(), gapLength.toPx()), 0f
        )
    )
    drawRoundRect(
        color = color,
        style = stroke,
        cornerRadius = CornerRadius(cornerRadius.toPx())
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitizenConsumerScreen(
    viewModel: PackCheckViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val selectedSample by viewModel.selectedSample.collectAsState()
    val capturedBitmap by viewModel.capturedBitmap.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val extracted by viewModel.currentExtracted.collectAsState()
    val violations by viewModel.currentViolations.collectAsState()
    val status by viewModel.currentStatus.collectAsState()
    val citizenStatus by viewModel.citizenComplaintStatus.collectAsState()

    var showComplaintDialog by remember { mutableStateOf(false) }
    var showGalleryPickerSheet by remember { mutableStateOf(false) }
    var complaintStore by remember { mutableStateOf("") }
    var complaintLocation by remember { mutableStateOf("") }
    var complaintProduct by remember { mutableStateOf(selectedSample?.name ?: "Packaged Commodity") }
    var complaintType by remember { mutableStateOf("Overcharging / Charging above printed MRP") }
    var complaintNotes by remember { mutableStateOf("") }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.setCapturedBitmap(bitmap)
            complaintProduct = "Captured Product"
            viewModel.runScanProcess(bitmap)
            Toast.makeText(context, "Package image captured. Analyzing with Gemini AI...", Toast.LENGTH_SHORT).show()
        }
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                        decoder.isMutableRequired = true
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                viewModel.setCapturedBitmap(bitmap)
                complaintProduct = "Uploaded Image Package"
                viewModel.runScanProcess(bitmap)
                Toast.makeText(context, "Image loaded. Analyzing declarations...", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Could not load image: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            takePictureLauncher.launch(null)
        } else {
            Toast.makeText(context, "Camera permission is needed to capture package photos", Toast.LENGTH_LONG).show()
        }
    }

    fun startCameraCapture() {
        val permissionCheck = ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA)
        if (permissionCheck == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            takePictureLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    val hasScanned = status != ScanStatus.REQUIRES_REVIEW || extracted.mrp.isNotBlank()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Clean Header (Matching mockup)
        item {
            Column(modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)) {
                Text(
                    text = "Field Scan",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Capture the label. AI checks LM(PC) Rules 2011.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Viewfinder Area with Dashed Border (Matching mockup)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        if (isScanning || hasScanned) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        else MaterialTheme.colorScheme.surface
                    )
                    .dashedBorder(
                        width = 1.8.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        cornerRadius = 22.dp
                    )
                    .clickable {
                        startCameraCapture()
                    }
                    .testTag("citizen_viewfinder_box"),
                contentAlignment = Alignment.Center
            ) {
                // If a real photo was captured or loaded, display it in the background
                if (capturedBitmap != null) {
                    Image(
                        bitmap = capturedBitmap!!.asImageBitmap(),
                        contentDescription = "Captured Package Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Semi-transparent overlay to ensure contrast
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f))
                    )
                }

                if (isScanning) {
                    // Active Scanning View with Animation
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.75f))
                            .padding(24.dp)
                    ) {
                        CircularProgressIndicator(
                            color = EmeraldLight,
                            strokeWidth = 3.5.dp,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Gemini Vision AI Auditing Label...",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Extracting Rule 6 Declarations & Rates",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate400
                        )
                    }
                } else if (hasScanned) {
                    // Preview of scanned / analyzed package with Status Overlay
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (capturedBitmap != null) Color.Black.copy(alpha = 0.7f) else MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = if (capturedBitmap != null) "📸 Live Camera Photo" else (selectedSample?.name ?: "Scanned Product"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (capturedBitmap != null) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            StatusBadge(status = status)
                        }

                        // Center Viewfinder Bracket
                        Box(contentAlignment = Alignment.Center) {
                            ViewfinderBracketGraphic(
                                modifier = Modifier.size(68.dp),
                                color = if (capturedBitmap != null) Color.White else Slate800
                            )
                            if (status == ScanStatus.VIOLATION_DETECTED) {
                                Icon(
                                    Icons.Filled.WarningAmber,
                                    null,
                                    tint = CrimsonViolation,
                                    modifier = Modifier.size(32.dp)
                                )
                            } else {
                                Icon(
                                    Icons.Filled.CheckCircleOutline,
                                    null,
                                    tint = EmeraldCompliant,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (capturedBitmap != null) Color.Black.copy(alpha = 0.75f) else Color.Transparent
                        ) {
                            Text(
                                text = if (status == ScanStatus.VIOLATION_DETECTED)
                                    "⚠️ LM(PC) Violation Identified in Scanned Label"
                                else
                                    "✅ All Mandatory Declarations Verified",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (status == ScanStatus.VIOLATION_DETECTED) CrimsonViolation else EmeraldCompliant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                } else {
                    // Default Idle Viewfinder (Exactly like screenshot)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        ViewfinderBracketGraphic(modifier = Modifier.size(76.dp))
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "Align the package label or tap to snap",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = Slate700
                        )
                    }
                }
            }
        }

        // Primary Action: Capture Photo Button (Dark navy solid button matching screenshot)
        item {
            Button(
                onClick = {
                    startCameraCapture()
                },
                enabled = !isScanning,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Slate900,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("capture_photo_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.PhotoCamera,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isScanning) "Analyzing Label..." else "Capture Photo with Camera",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Secondary Action: Upload from Gallery Button (White / Outlined button matching screenshot)
        item {
            OutlinedButton(
                onClick = {
                    showGalleryPickerSheet = true
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("upload_gallery_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Image,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Upload from Device / Curated Samples",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Scanned Results / Plain-English Verdict
        if (hasScanned) {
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
                                text = "Verification Verdict",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            StatusBadge(status = status)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        SimplifiedCheckRow(
                            icon = Icons.Filled.CurrencyRupee,
                            title = "Maximum Retail Price (MRP)",
                            value = if (extracted.mrp.isNotBlank()) extracted.mrp else "₹${extracted.mrpValue}",
                            isViolation = extracted.isDualPricingDetected,
                            statusText = if (extracted.isDualPricingDetected) "⚠️ Dual MRP / Tampered Sticker Detected!" else "Legally Declared"
                        )

                        Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 8.dp))

                        SimplifiedCheckRow(
                            icon = Icons.Filled.Public,
                            title = "Country of Origin",
                            value = if (extracted.countryOfOrigin.isNotBlank()) extracted.countryOfOrigin else "Missing / Not Declared",
                            isViolation = extracted.countryOfOrigin.isBlank(),
                            statusText = if (extracted.countryOfOrigin.isNotBlank()) "Rule 6(1)(ab) Compliant" else "⚠️ Mandatory Origin Missing"
                        )

                        Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 8.dp))

                        SimplifiedCheckRow(
                            icon = Icons.Filled.Calculate,
                            title = "Unit Sale Price (USP)",
                            value = if (extracted.unitSalePrice.isNotBlank()) extracted.unitSalePrice else "Not Declared",
                            isViolation = extracted.unitSalePrice.isBlank(),
                            statusText = if (extracted.unitSalePrice.isNotBlank()) "Per-unit rate declared" else "⚠️ Missing per-unit rate"
                        )

                        Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 8.dp))

                        SimplifiedCheckRow(
                            icon = Icons.Filled.SupportAgent,
                            title = "Consumer Grievance Helpline",
                            value = if (extracted.customerCarePhone.isNotBlank()) extracted.customerCarePhone else "Missing Helpline",
                            isViolation = extracted.customerCarePhone.isBlank(),
                            statusText = if (extracted.customerCarePhone.isNotBlank()) "Active Contact Listed" else "⚠️ Contact Info Incomplete"
                        )

                        if (status == ScanStatus.VIOLATION_DETECTED) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { showComplaintDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonViolation),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .testTag("report_to_authorities_btn")
                            ) {
                                Icon(Icons.Filled.Gavel, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Report Overcharging / Tampering", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }

        // Quick Try Samples Carousel
        item {
            Column(modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    text = "Try Packaged Commodity Samples",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(SampleCommodityLibrary.samples) { sample ->
                        val isSelected = selectedSample?.id == sample.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .width(210.dp)
                                .clickable {
                                    viewModel.selectSample(sample)
                                    complaintProduct = sample.name
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                StatusBadge(status = sample.expectedCompliance)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    sample.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    sample.issueDescription,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate600,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Gallery Picker Bottom Sheet
    if (showGalleryPickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGalleryPickerSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Select Package Label Image",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Choose a photograph from your device storage or test specimen:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Direct Device Gallery Picker
                Button(
                    onClick = {
                        showGalleryPickerSheet = false
                        pickImageLauncher.launch("image/*")
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBluePrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pick_from_storage_btn")
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Browse Device Files / Photos", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Or choose standard test commodities:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                SampleCommodityLibrary.samples.forEach { sample ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                viewModel.selectSample(sample)
                                complaintProduct = sample.name
                                showGalleryPickerSheet = false
                                viewModel.runScanProcess()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sample.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                Text(sample.category, style = MaterialTheme.typography.labelSmall, color = Slate500)
                            }
                            StatusBadge(status = sample.expectedCompliance)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Complaint Dialog
    if (showComplaintDialog) {
        AlertDialog(
            onDismissRequest = { showComplaintDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Gavel, null, tint = CrimsonViolation)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("File Consumer Grievance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Your report will be submitted directly to the District Legal Metrology Officer:",
                        style = MaterialTheme.typography.bodySmall
                    )

                    OutlinedTextField(
                        value = complaintProduct,
                        onValueChange = { complaintProduct = it },
                        label = { Text("Product Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = complaintStore,
                        onValueChange = { complaintStore = it },
                        label = { Text("Shop / Vendor Name") },
                        placeholder = { Text("e.g. Railway Kiosk 4, New Delhi Station") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = complaintLocation,
                        onValueChange = { complaintLocation = it },
                        label = { Text("Market / City Location") },
                        placeholder = { Text("e.g. Connaught Place, New Delhi") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = complaintNotes,
                        onValueChange = { complaintNotes = it },
                        label = { Text("Violation Details") },
                        placeholder = { Text("e.g. Charged ₹25 on ₹10 MRP printed bottle") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitCitizenComplaint(
                            storeName = complaintStore.ifBlank { "Local Retailer" },
                            location = complaintLocation.ifBlank { "Delhi NCR" },
                            productName = complaintProduct,
                            complaintType = complaintType,
                            complaintNotes = complaintNotes.ifBlank { "Citizen reported price tampering." }
                        ) {
                            showComplaintDialog = false
                            Toast.makeText(context, "Complaint filed with Legal Metrology Inspector!", Toast.LENGTH_LONG).show()
                        }
                    }
                ) {
                    Text("Submit Grievance")
                }
            },
            dismissButton = {
                TextButton(onClick = { showComplaintDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Success dialog
    citizenStatus?.let { statusMsg ->
        AlertDialog(
            onDismissRequest = { viewModel.clearCitizenStatus() },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, null, tint = EmeraldCompliant)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Grievance Registered")
                }
            },
            text = { Text(statusMsg) },
            confirmButton = {
                Button(onClick = { viewModel.clearCitizenStatus() }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun ViewfinderBracketGraphic(
    modifier: Modifier = Modifier,
    color: Color = Slate800,
    bracketLength: Dp = 18.dp,
    strokeWidth: Dp = 3.5.dp,
    cornerGap: Dp = 4.dp
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val len = bracketLength.toPx()
        val stroke = strokeWidth.toPx()

        // Top Left
        drawLine(color, Offset(0f, 0f), Offset(len, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(0f, 0f), Offset(0f, len), strokeWidth = stroke, cap = StrokeCap.Round)

        // Top Right
        drawLine(color, Offset(width - len, 0f), Offset(width, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(width, 0f), Offset(width, len), strokeWidth = stroke, cap = StrokeCap.Round)

        // Bottom Left
        drawLine(color, Offset(0f, height - len), Offset(0f, height), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(0f, height), Offset(len, height), strokeWidth = stroke, cap = StrokeCap.Round)

        // Bottom Right
        drawLine(color, Offset(width - len, height), Offset(width, height), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(width, height - len), Offset(width, height), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
fun SimplifiedCheckRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    isViolation: Boolean,
    statusText: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (isViolation) CrimsonBg else EmeraldBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isViolation) CrimsonViolation else EmeraldCompliant,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                color = Slate700
            )
        }

        Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (isViolation) CrimsonBg else EmeraldBg
        ) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (isViolation) CrimsonViolation else EmeraldCompliant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                fontSize = 11.sp
            )
        }
    }
}
