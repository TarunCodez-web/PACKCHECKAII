package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.BrandBluePrimary
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.utils.BitmapProcessor

@Composable
fun ImagePreprocessingDialog(
    initialBitmap: Bitmap,
    onDismiss: () -> Unit,
    onApplyProcessedBitmap: (Bitmap) -> Unit
) {
    var rotationAngle by remember { mutableFloatStateOf(0f) }
    var brightness by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(1f) }
    var isHighContrastFilterEnabled by remember { mutableStateOf(false) }

    val processedBitmap by remember(initialBitmap, rotationAngle, brightness, contrast, isHighContrastFilterEnabled) {
        derivedStateOf {
            var result = BitmapProcessor.rotateBitmap(initialBitmap, rotationAngle)
            result = BitmapProcessor.adjustBrightnessAndContrast(result, brightness, contrast)
            if (isHighContrastFilterEnabled) {
                result = BitmapProcessor.applyHighContrastFilter(result)
            }
            result
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Slate900,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Tune, contentDescription = null, tint = EmeraldLight)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Image Preprocessing & OCR Sharpening",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Preview Area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Slate800)
                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = processedBitmap.asImageBitmap(),
                        contentDescription = "Preprocessed Image Preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Controls
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Rotate & High Contrast Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { rotationAngle = (rotationAngle + 90f) % 360f },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.RotateRight, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Rotate 90°", color = Color.White, fontSize = 12.sp)
                        }

                        FilterChip(
                            selected = isHighContrastFilterEnabled,
                            onClick = { isHighContrastFilterEnabled = !isHighContrastFilterEnabled },
                            label = { Text("Grayscale B&W", fontSize = 12.sp) },
                            leadingIcon = {
                                Icon(Icons.Filled.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Brightness Slider
                    Column {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Brightness", color = Color.White, style = MaterialTheme.typography.labelSmall)
                            Text("${brightness.toInt()}", color = EmeraldLight, style = MaterialTheme.typography.labelSmall)
                        }
                        Slider(
                            value = brightness,
                            onValueChange = { brightness = it },
                            valueRange = -80f..80f,
                            colors = SliderDefaults.colors(thumbColor = EmeraldLight, activeTrackColor = EmeraldLight)
                        )
                    }

                    // Contrast Slider
                    Column {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Contrast Sharpening", color = Color.White, style = MaterialTheme.typography.labelSmall)
                            Text(String.format("%.1fx", contrast), color = EmeraldLight, style = MaterialTheme.typography.labelSmall)
                        }
                        Slider(
                            value = contrast,
                            onValueChange = { contrast = it },
                            valueRange = 0.5f..2.5f,
                            colors = SliderDefaults.colors(thumbColor = EmeraldLight, activeTrackColor = EmeraldLight)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Confirm / Cancel Buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text("Reset & Cancel", color = Color.White)
                    }

                    Button(
                        onClick = {
                            onApplyProcessedBitmap(processedBitmap)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBluePrimary),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Apply & Audit", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
