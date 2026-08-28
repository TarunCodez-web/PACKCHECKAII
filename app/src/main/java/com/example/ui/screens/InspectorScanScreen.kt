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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.SampleCommodityLibrary
import com.example.data.model.ScanStatus
import com.example.data.model.Violation
import com.example.data.model.ViolationSeverity
import com.example.ui.components.ImagePreprocessingDialog
import com.example.ui.components.SideBySideVerificationView
import com.example.ui.components.SeverityChip
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.PackCheckViewModel

@Composable
fun InspectorScanScreen(
    viewModel: PackCheckViewModel,
    onNavigateToNotice: () -> Unit,
    onNavigateToFeed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val selectedSample by viewModel.selectedSample.collectAsState()
    val capturedBitmap by viewModel.capturedBitmap.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val scanProgressStep by viewModel.scanProgressStep.collectAsState()
    val extracted by viewModel.currentExtracted.collectAsState()
    val violations by viewModel.currentViolations.collectAsState()
    val status by viewModel.currentStatus.collectAsState()

    val productName by viewModel.productNameInput.collectAsState()
    val brand by viewModel.brandInput.collectAsState()
    val storeName by viewModel.storeNameInput.collectAsState()
    val storeLocation by viewModel.storeLocationInput.collectAsState()
    val batchNumber by viewModel.batchNumberInput.collectAsState()
    val notes by viewModel.inspectorNotesInput.collectAsState()

    var showSuccessSnackbar by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf("") }
    var packageArea by remember { mutableStateOf(120.0) }

    var showPreprocessingDialog by remember { mutableStateOf(false) }
    var activeViewTab by remember { mutableIntStateOf(0) } // 0 = Standard Audit, 1 = Side-by-Side Verification

    if (showPreprocessingDialog && capturedBitmap != null) {
        ImagePreprocessingDialog(
            initialBitmap = capturedBitmap!!,
            onDismiss = { showPreprocessingDialog = false },
            onApplyProcessedBitmap = { processed ->
                viewModel.setCapturedBitmap(processed)
                viewModel.runScanProcess(processed)
                Toast.makeText(context, "Sharpened image applied to Legal Metrology OCR!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.setCapturedBitmap(bitmap)
            viewModel.runScanProcess(bitmap)
            Toast.makeText(context, "Field photo captured! Analyzing with Gemini Vision AI...", Toast.LENGTH_SHORT).show()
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
                viewModel.runScanProcess(bitmap)
                Toast.makeText(context, "Package specimen loaded!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load image: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            takePictureLauncher.launch(null)
        } else {
            Toast.makeText(context, "Camera permission is required for field audits", Toast.LENGTH_LONG).show()
        }
    }

    fun triggerCamera() {
        val permissionCheck = ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA)
        if (permissionCheck == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            takePictureLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Scan Card & Viewfinder
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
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
                                imageVector = Icons.Filled.DocumentScanner,
                                contentDescription = null,
                                tint = EmeraldLight,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Legal Metrology OCR Viewfinder",
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        StatusBadge(status = status)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Viewfinder Simulation Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Slate800)
                            .border(1.dp, Slate700, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (capturedBitmap != null) {
                            Image(
                                bitmap = capturedBitmap!!.asImageBitmap(),
                                contentDescription = "Captured Inspection Specimen",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.banner_inspection),
                                contentDescription = "Commodity Inspection",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Dark tint overlay
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.42f))
                        )

                        // Target Crosshair Grid
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "[Rule 6(1)(e): MRP Area]",
                                    color = EmeraldLight,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "[Rule 6(1)(d): Date Stamp]",
                                    color = BrandBlueLight,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (isScanning) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.Black.copy(alpha = 0.85f))
                                        .padding(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = EmeraldLight,
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = scanProgressStep,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Color.Black.copy(alpha = 0.65f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                                ) {
                                    Text(
                                        text = if (capturedBitmap != null) "📸 Live Camera Photo Loaded" else "${selectedSample?.name ?: productName} • Focus on Label",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "[Rule 6(1)(ab): Origin]",
                                    color = AmberLight,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "[Rule 7: Font Height]",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Camera, Gallery & Preprocess Quick Action Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilledTonalButton(
                            onClick = { triggerCamera() },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Slate800,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("inspector_camera_btn")
                        ) {
                            Icon(Icons.Filled.PhotoCamera, null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Camera", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        FilledTonalButton(
                            onClick = { pickImageLauncher.launch("image/*") },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Slate800,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("inspector_gallery_btn")
                        ) {
                            Icon(Icons.Filled.FolderOpen, null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Upload", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        FilledTonalButton(
                            onClick = {
                                if (capturedBitmap != null) {
                                    showPreprocessingDialog = true
                                } else {
                                    Toast.makeText(context, "Please capture or select an image first", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Slate800,
                                contentColor = EmeraldLight
                            ),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(42.dp)
                                .testTag("inspector_preprocess_btn")
                        ) {
                            Icon(Icons.Filled.Tune, null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Preprocess", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Scan Action Button
                    Button(
                        onClick = { viewModel.runScanProcess() },
                        enabled = !isScanning,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandBluePrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("run_ai_scan_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isScanning) "Auditing Declarations..." else "Run Legal Metrology AI Audit",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        // Test Commodity Samples Carousel
        item {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Field Inspection Samples",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Quick Load",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(SampleCommodityLibrary.samples) { sample ->
                        val isSelected = selectedSample?.id == sample.id
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .width(220.dp)
                                .clickable { viewModel.selectSample(sample) }
                                .testTag("sample_item_${sample.id}")
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    StatusBadge(status = sample.expectedCompliance)
                                    Text(
                                        text = sample.category.take(12),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = sample.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = sample.issueDescription,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // View Mode Selector Tab Row
        item {
            TabRow(
                selectedTabIndex = activeViewTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = activeViewTab == 0,
                    onClick = { activeViewTab = 0 },
                    text = { Text("Standard Audit Checklist", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    icon = { Icon(Icons.Filled.Checklist, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = activeViewTab == 1,
                    onClick = { activeViewTab = 1 },
                    text = { Text("Side-by-Side Verification", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    icon = { Icon(Icons.Filled.Compare, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }
        }

        if (activeViewTab == 1) {
            item {
                SideBySideVerificationView(
                    bitmap = capturedBitmap,
                    extractedData = extracted,
                    onDataUpdated = { updatedExtracted ->
                        viewModel.updateExtractedDataAndReevaluate(updatedExtracted)
                        Toast.makeText(context, "Re-audited! Compliance status updated.", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        } else {
            // Rule 6 Mandatory Declarations Checklist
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
                                text = "Rule 6 Mandatory Declarations",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "LMPC Rules 2011",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // 1. MRP & Unit Sale Price
                        DeclarationItem(
                            rule = "Rule 6(1)(e)",
                            title = "Maximum Retail Price (MRP) & Unit Sale Price",
                            value = "${extracted.mrp} • USP: ${extracted.unitSalePrice.ifBlank { "MISSING" }}",
                            isPassed = extracted.mrp.isNotBlank() && extracted.unitSalePrice.isNotBlank() && !extracted.isDualPricingDetected
                        )

                        Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 8.dp))

                        // 2. Country of Origin
                        DeclarationItem(
                            rule = "Rule 6(1)(ab)",
                            title = "Country of Origin",
                            value = extracted.countryOfOrigin.ifBlank { "NOT DECLARED" },
                            isPassed = extracted.countryOfOrigin.isNotBlank() && !extracted.countryOfOrigin.equals("Unknown", ignoreCase = true)
                        )

                        Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 8.dp))

                        // 3. Net Quantity
                        DeclarationItem(
                            rule = "Rule 6(1)(c)",
                            title = "Net Quantity & Metric Unit",
                            value = extracted.netQuantity.ifBlank { "NOT DECLARED" },
                            isPassed = extracted.netQuantity.isNotBlank()
                        )

                        Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 8.dp))

                        // 4. Date of Mfg / Pkg / Import
                        DeclarationItem(
                            rule = "Rule 6(1)(d)",
                            title = "Month & Year of Mfg / Pkg",
                            value = "Mfg: ${extracted.manufactureDate.ifBlank { "N/A" }} • Exp: ${extracted.expiryDate.ifBlank { "N/A" }}",
                            isPassed = extracted.manufactureDate.isNotBlank() && (extracted.manufactureDate.contains("/") || extracted.manufactureDate.contains("-"))
                        )

                        Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 8.dp))

                        // 5. Consumer Care Email & Phone
                        DeclarationItem(
                            rule = "Rule 6(1)(n)",
                            title = "Consumer Care Telephone & Email",
                            value = "Ph: ${extracted.customerCarePhone.ifBlank { "N/A" }} | Email: ${extracted.customerCareEmail.ifBlank { "MISSING" }}",
                            isPassed = extracted.customerCarePhone.isNotBlank() && extracted.customerCareEmail.isNotBlank()
                        )

                        Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 8.dp))

                        // 6. Manufacturer Address & PIN
                        DeclarationItem(
                            rule = "Rule 6(1)(a)",
                            title = "Manufacturer / Packer Address & PIN",
                            value = extracted.manufacturerDetails.ifBlank { "NOT DECLARED" },
                            isPassed = extracted.manufacturerDetails.isNotBlank() && Regex("""\b[1-9][0-9]{5}\b""").containsMatchIn(extracted.manufacturerDetails)
                        )

                        Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 8.dp))

                        // 7. Schedule II Font Size
                        DeclarationItem(
                            rule = "Rule 7 / Sch. II",
                            title = "Typography Height on Principal Display Panel",
                            value = "Measured: ${extracted.measuredFontHeightMm}mm (Prescribed Min: ${extracted.minRequiredFontHeightMm}mm)",
                            isPassed = extracted.measuredFontHeightMm >= extracted.minRequiredFontHeightMm
                        )
                    }
                }
            }
        }

        // Violations List (if any)
        if (violations.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Detected Violations (${violations.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CrimsonViolation
                        )
                        Text(
                            text = "Section 36(1) Penalties",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    violations.forEach { violation ->
                        ViolationCard(violation = violation)
                    }
                }
            }
        }

        // Field Inspector Memo & Location
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Field Inspection Dossier",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = storeName,
                        onValueChange = { viewModel.updateInputs(storeName = it) },
                        label = { Text("Retail Establishment / Store Name") },
                        leadingIcon = { Icon(Icons.Outlined.Storefront, null) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = storeLocation,
                            onValueChange = { viewModel.updateInputs(storeLocation = it) },
                            label = { Text("Market / Enforcement Zone") },
                            leadingIcon = { Icon(Icons.Outlined.Place, null) },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = batchNumber,
                            onValueChange = { viewModel.updateInputs(batchNumber = it) },
                            label = { Text("Batch / Lot No.") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { viewModel.updateInputs(notes = it) },
                        label = { Text("Inspector Field Remarks & Seizure Notes") },
                        leadingIcon = { Icon(Icons.Outlined.EditNote, null) },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Action Buttons Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        viewModel.saveInspection(isPublic = false) { id ->
                            snackbarMessage = "Inspection Record #SCN-$id successfully registered in State Database!"
                            showSuccessSnackbar = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (status == ScanStatus.COMPLIANT) EmeraldCompliant else BrandBluePrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_inspection_button")
                ) {
                    Icon(imageVector = Icons.Filled.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Inspection Record", fontWeight = FontWeight.Bold)
                }

                if (status == ScanStatus.VIOLATION_DETECTED || status == ScanStatus.REQUIRES_REVIEW) {
                    OutlinedButton(
                        onClick = {
                            viewModel.saveInspection(isPublic = false) { id ->
                                onNavigateToNotice()
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = CrimsonViolation
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, CrimsonViolation),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_notice_button")
                    ) {
                        Icon(imageVector = Icons.Filled.Gavel, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Draft Form IV Seizure Memo & Notice", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showSuccessSnackbar) {
        AlertDialog(
            onDismissRequest = { showSuccessSnackbar = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, null, tint = EmeraldCompliant)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Record Registered")
                }
            },
            text = { Text(snackbarMessage) },
            confirmButton = {
                Button(onClick = {
                    showSuccessSnackbar = false
                    onNavigateToFeed()
                }) {
                    Text("View in Inspection Feed")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSuccessSnackbar = false }) {
                    Text("Continue Scanning")
                }
            }
        )
    }
}

@Composable
fun DeclarationItem(
    rule: String,
    title: String,
    value: String,
    isPassed: Boolean
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = if (isPassed) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
            contentDescription = null,
            tint = if (isPassed) EmeraldCompliant else CrimsonViolation,
            modifier = Modifier
                .size(20.dp)
                .padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = rule,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = FontFamily.Monospace
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                color = if (isPassed) MaterialTheme.colorScheme.onSurfaceVariant else CrimsonViolation,
                fontWeight = if (isPassed) FontWeight.Normal else FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ViolationCard(violation: Violation) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CrimsonBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, CrimsonBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = CrimsonViolation,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = violation.title,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = CrimsonViolation
                    )
                }
                SeverityChip(severity = violation.severity)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = violation.description,
                style = MaterialTheme.typography.labelSmall,
                color = Slate800
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.7f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = violation.legalSection,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = violation.statutoryPenalty,
                    style = MaterialTheme.typography.labelSmall,
                    color = CrimsonViolation,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
