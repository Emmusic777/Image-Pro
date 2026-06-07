package com.example

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.DeepCharcoal
import com.example.ui.theme.SurfaceCharcoal
import com.example.ui.theme.CardBorderCharcoal
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ErrorRed
import com.example.viewmodel.AppViewModel
import com.example.viewmodel.UIState
import java.io.OutputStream
import java.io.IOException

enum class Screen {
    Home,
    Compressor,
    Converter
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContainer()
            }
        }
    }
}

@Composable
fun MainAppContainer() {
    val context = LocalContext.current
    val vm: AppViewModel = viewModel()
    var currentScreen by remember { mutableStateOf(Screen.Home) }

    // Implement back arrow standard system navigation callback support
    BackHandler(enabled = currentScreen != Screen.Home) {
        if (currentScreen == Screen.Compressor) {
            vm.resetCompressor()
        } else if (currentScreen == Screen.Converter) {
            vm.resetConverter()
        }
        currentScreen = Screen.Home
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepCharcoal)
    ) {
        Crossfade(
            targetState = currentScreen,
            label = "ScreenTransition"
        ) { screen ->
            when (screen) {
                Screen.Home -> HomeScreen(
                    onNavigate = { screenSelection ->
                        currentScreen = screenSelection
                    }
                )
                Screen.Compressor -> CompressorScreen(
                    vm = vm,
                    onBack = {
                        vm.resetCompressor()
                        currentScreen = Screen.Home
                    }
                )
                Screen.Converter -> ConverterScreen(
                    vm = vm,
                    onBack = {
                        vm.resetConverter()
                        currentScreen = Screen.Home
                    }
                )
            }
        }
    }
}

// ==========================================
// 1. HOME SCREEN - Strictly No-Scroll
// ==========================================
@Composable
fun HomeScreen(onNavigate: (Screen) -> Unit) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .testTag("home_screen_container")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Image Pro",
                        color = GoldAccent,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        )
                    )
                    Text(
                        text = "PREMIUM UTILITY",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(SurfaceCharcoal, RoundedCornerShape(24.dp))
                        .border(1.dp, GoldAccent.copy(alpha = 0.3f), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .border(2.dp, GoldAccent, RoundedCornerShape(3.dp))
                    )
                }
            }

            // Balanced cards fitted to remaining vertical space
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HomeScreenFeatureCard(
                    title = "Compressor",
                    description = "Reduce file size for JPG and PDF while maintaining pristine visual and document clarity.",
                    icon = Icons.Default.Compress,
                    tag = "compressor",
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = 12.dp),
                    onClick = { onNavigate(Screen.Compressor) }
                )

                HomeScreenFeatureCard(
                    title = "Converter",
                    description = "Seamless lossless format switching between high-fidelity JPG images and structured PDF documents.",
                    icon = Icons.Default.SwapHoriz,
                    tag = "converter",
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    onClick = { onNavigate(Screen.Converter) }
                )
            }

            // Fixed Material-style Bottom Bar (Simulated)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .border(1.dp, CardBorderCharcoal, RoundedCornerShape(16.dp))
                    .background(SurfaceCharcoal)
                    .padding(vertical = 8.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Home (Active)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.clickable { /* Already on Home */ }
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 48.dp, height = 28.dp)
                            .background(GoldAccent.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home tab",
                            tint = GoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Home",
                        color = GoldAccent,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                // History (Inactive simulated)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clickable { 
                            android.widget.Toast.makeText(context, "History is stored in native device local folders", android.widget.Toast.LENGTH_SHORT).show()
                        }
                        .padding(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "History tab",
                        tint = TextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "History",
                        color = TextSecondary.copy(alpha = 0.4f),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                // Settings (Inactive simulated)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clickable { 
                            android.widget.Toast.makeText(context, "All engine settings are optimized for high-performance", android.widget.Toast.LENGTH_SHORT).show()
                        }
                        .padding(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings tab",
                        tint = TextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Settings",
                        color = TextSecondary.copy(alpha = 0.4f),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Fixed Mandatory Copyright Footer in a deluxe dark container to represent the footer bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A0A0A), RoundedCornerShape(8.dp))
                    .padding(8.dp)
                    .testTag("copyright_footer"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "© 2026 Image Pro. All rights reserved. Proprietary software developed by Ehesanul Monir. Unauthorized duplication or distribution is strictly prohibited under international intellectual property laws.",
                    color = TextSecondary.copy(alpha = 0.4f),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 8.sp,
                        lineHeight = 11.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(0.9f)
                )
            }
        }
    }
}

@Composable
fun HomeScreenFeatureCard(
    title: String,
    description: String,
    icon: ImageVector,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.testTag("${tag}_entry_card"),
        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
        border = BorderStroke(1.dp, CardBorderCharcoal),
        shape = RoundedCornerShape(32.dp) // Professional Polish radius
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                // Icon in delicate gold background
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(GoldAccent.copy(alpha = 0.1f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 18.sp
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "OPEN TOOL",
                    color = GoldAccent,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}


// ==========================================
// 2. COMPRESSOR SCREEN - Responsive Layout
// ==========================================
@Composable
fun CompressorScreen(vm: AppViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Collect flow states
    val sourceUri by vm.compressSourceUri.collectAsState()
    val sourceName by vm.compressSourceName.collectAsState()
    val sourceSize by vm.compressSourceSize.collectAsState()
    val targetSizeText by vm.compressTargetSizeText.collectAsState()
    val sizeUnitIsKb by vm.compressSizeUnitIsKb.collectAsState()
    val compressState by vm.compressState.collectAsState()
    val progress by vm.compressProgress.collectAsState()
    val progressMessage by vm.compressProgressMessage.collectAsState()
    val resultBytes by vm.compressResultBytes.collectAsState()

    // Activity launcher for choosing file: supports JPEGs and PDFs
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            vm.setCompressSource(context, uri)
        }
    }

    // Determine target save MIME Type
    val isPdf = sourceName.endsWith(".pdf", ignoreCase = true)
    val saveMimeType = if (isPdf) "application/pdf" else "image/jpeg"
    val defaultSaveName = if (isPdf) "compressed_${sourceName}" else "compressed_${sourceName.substringBeforeLast(".")}.jpg"

    // Document creation launcher to save the optimized file
    val fileSaverLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(saveMimeType)
    ) { uri ->
        if (uri != null && resultBytes != null) {
            writeBytesToUri(context, uri, resultBytes!!)
            // We can also trigger a visual confirmation toast
            android.widget.Toast.makeText(context, "Saved optimized file successfully!", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("compressor_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Navigate back",
                        tint = GoldAccent
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Advanced Compressor",
                        color = GoldAccent,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "JPG & PDF Local Size Reduction",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        containerColor = DeepCharcoal
    ) { innerPadding ->
        // Adaptive wrapping container centring column horizontally up to 600.dp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 600.dp)
                    .fillMaxHeight()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Step 1: Upload box
                if (sourceUri == null) {
                    Card(
                        onClick = { filePickerLauncher.launch(arrayOf("image/jpeg", "image/png", "application/pdf")) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .testTag("compressor_upload_box"),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal.copy(alpha = 0.5f)),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(GoldAccent.copy(alpha = 0.1f), RoundedCornerShape(50))
                                    .border(1.dp, GoldAccent.copy(alpha = 0.5f), RoundedCornerShape(50)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Publish,
                                    contentDescription = "Upload trigger",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "SELECT JPG OR PDF FILE",
                                color = TextPrimary,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Processes securely in device memory.",
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    // File Information block
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("compressor_file_card"),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                        border = BorderStroke(1.dp, CardBorderCharcoal),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isPdf) Icons.Default.Description else Icons.Default.Image,
                                    contentDescription = "File indicator",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = sourceName,
                                        color = TextPrimary,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "Original Size: " + vm.formatBytesCount(sourceSize),
                                        color = TextSecondary,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                            IconButton(onClick = { vm.resetCompressor() }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear selected file",
                                    tint = Color.Gray
                                )
                            }
                        }
                    }

                    // Numeric parameters controls
                    if (compressState !is UIState.Processing && resultBytes == null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                            border = BorderStroke(1.dp, CardBorderCharcoal),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp)
                            ) {
                                Text(
                                    text = "TARGET OPTIMIZATION BUDGET",
                                    color = GoldAccent,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    fontSize = 12.sp,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = targetSizeText,
                                        onValueChange = { vm.setCompressTargetSizeText(it) },
                                        label = { Text("Budget Value", color = GoldAccent) },
                                        singleLine = true,
                                        maxLines = 1,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary,
                                            focusedBorderColor = GoldAccent,
                                            unfocusedBorderColor = CardBorderCharcoal,
                                            cursorColor = GoldAccent
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("target_size_input")
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))

                                    // Custom KB/MB Toggle
                                    Row(
                                        modifier = Modifier
                                            .height(56.dp)
                                            .border(1.dp, CardBorderCharcoal, RoundedCornerShape(4.dp))
                                            .background(DeepCharcoal)
                                            .padding(2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .width(52.dp)
                                                .background(
                                                    if (sizeUnitIsKb) GoldAccent else Color.Transparent,
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .clickable { vm.setCompressSizeUnitIsKb(true) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "KB",
                                                color = if (sizeUnitIsKb) DeepCharcoal else TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .width(52.dp)
                                                .background(
                                                    if (!sizeUnitIsKb) GoldAccent else Color.Transparent,
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .clickable { vm.setCompressSizeUnitIsKb(false) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "MB",
                                                color = if (!sizeUnitIsKb) DeepCharcoal else TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Core Trigger
                        Button(
                            onClick = { vm.runCompression(context) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("compress_action_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    tint = DeepCharcoal
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "COMPRESS FILE",
                                    color = DeepCharcoal,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }

                // Progress state panel
                if (compressState is UIState.Processing) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = GoldAccent,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = progressMessage,
                                color = TextPrimary,
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = GoldAccent,
                                trackColor = CardBorderCharcoal
                            )
                        }
                    }
                }

                // Success Output with Save action
                if (compressState is UIState.Success && resultBytes != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("compression_success_card"),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                        border = BorderStroke(1.dp, GoldAccent),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Success tick",
                                tint = GoldAccent,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = (compressState as UIState.Success).message,
                                color = GoldAccent,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Analytics comparing size
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(DeepCharcoal, RoundedCornerShape(6.dp))
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("BEFORE", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(vm.formatBytesCount(sourceSize), color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(30.dp)
                                        .background(CardBorderCharcoal)
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("OPTIMIZED", color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(vm.formatBytesCount(resultBytes!!.size.toLong()), color = GoldAccent, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = { fileSaverLauncher.launch(defaultSaveName) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("download_compressed_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = null,
                                        tint = DeepCharcoal
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "SAVE TO DEVICE",
                                        color = DeepCharcoal,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedButton(
                                onClick = { vm.resetCompressor() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                border = BorderStroke(1.dp, CardBorderCharcoal),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("COMPRESS ANOTHER FILE", fontSize = 13.sp)
                            }
                        }
                    }
                }

                // Error State handler
                if (compressState is UIState.Error) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                        border = BorderStroke(1.dp, ErrorRed),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Error notification",
                                tint = ErrorRed,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = (compressState as UIState.Error).error,
                                color = ErrorRed,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { vm.resetCompressor() },
                                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text("Retry Selector", color = DeepCharcoal, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}


// ==========================================
// 3. CONVERTER SCREEN - Direction Toggles
// ==========================================
@Composable
fun ConverterScreen(vm: AppViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Collect flow states
    val isJpgToPdf by vm.isJpgToPdfDirection.collectAsState()
    val sourceUri by vm.convertSourceUri.collectAsState()
    val sourceName by vm.convertSourceName.collectAsState()
    val sourceSize by vm.convertSourceSize.collectAsState()
    val convertState by vm.convertState.collectAsState()
    val progress by vm.convertProgress.collectAsState()
    val progressMessage by vm.convertProgressMessage.collectAsState()
    val pdfResultBytes by vm.convertPdfResultBytes.collectAsState()
    val jpgResultList by vm.convertJpgResultList.collectAsState()

    // Horizontal pagination index for rendering PDF-to-JPG images sequence
    var currentJpgPageIndex by remember { mutableStateOf(0) }

    // On directional updates, revert horizontal index
    LaunchedEffect(isJpgToPdf, jpgResultList) {
        currentJpgPageIndex = 0
    }

    // Launch pickers matching direction parameters
    val singlePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            vm.setConvertSource(context, uri)
        }
    }

    // For JPG to PDF, output is single PDF Document
    val pdfSaverLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null && pdfResultBytes != null) {
            writeBytesToUri(context, uri, pdfResultBytes!!)
            android.widget.Toast.makeText(context, "Saved PDF converted file successfully!", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    // For PDF to JPG, saves the actively chosen page to downloads
    val activeJpgBytes = if (jpgResultList != null && currentJpgPageIndex < jpgResultList!!.size) {
        jpgResultList!![currentJpgPageIndex]
    } else {
        null
    }

    val jpgSaverLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/jpeg")
    ) { uri ->
        if (uri != null && activeJpgBytes != null) {
            writeBytesToUri(context, uri, activeJpgBytes)
            android.widget.Toast.makeText(context, "Saved Page ${currentJpgPageIndex + 1} Image successfully!", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("converter_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Navigate back",
                        tint = GoldAccent
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Format Converter",
                        color = GoldAccent,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Lossless File Type Engineering",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        containerColor = DeepCharcoal
    ) { innerPadding ->
        // Adaptive container capped at 600.dp to support tabs beautifully on all screens
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 600.dp)
                    .fillMaxHeight()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Feature Swap Toggles (disabled during compute cycles for state stability)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .height(52.dp)
                        .border(1.dp, CardBorderCharcoal, RoundedCornerShape(8.dp))
                        .background(SurfaceCharcoal)
                        .padding(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .background(
                                if (isJpgToPdf) GoldAccent else Color.Transparent,
                                RoundedCornerShape(6.dp)
                            )
                            .clickable(enabled = convertState !is UIState.Processing) {
                                vm.setConversionDirection(true)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "IMAGE TO PDF",
                            color = if (isJpgToPdf) DeepCharcoal else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .background(
                                if (!isJpgToPdf) GoldAccent else Color.Transparent,
                                RoundedCornerShape(6.dp)
                            )
                            .clickable(enabled = convertState !is UIState.Processing) {
                                vm.setConversionDirection(false)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "PDF TO IMAGES",
                            color = if (!isJpgToPdf) DeepCharcoal else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                // File selector box
                if (sourceUri == null) {
                    Card(
                        onClick = {
                            if (isJpgToPdf) {
                                singlePickerLauncher.launch(arrayOf("image/jpeg", "image/png"))
                            } else {
                                singlePickerLauncher.launch(arrayOf("application/pdf"))
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("converter_upload_box"),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal.copy(alpha = 0.4f)),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(GoldAccent.copy(alpha = 0.1f), RoundedCornerShape(50))
                                    .border(1.dp, GoldAccent.copy(alpha = 0.4f), RoundedCornerShape(50)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isJpgToPdf) Icons.Default.Image else Icons.Default.Description,
                                    contentDescription = "Content picker icon",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (isJpgToPdf) "SELECT JPG PICTURE" else "SELECT PDF DOCUMENT",
                                color = TextPrimary,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Bypasses servers. Formulates locally offline.",
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    // Selected info
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                        border = BorderStroke(1.dp, CardBorderCharcoal),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isJpgToPdf) Icons.Default.Image else Icons.Default.Description,
                                    contentDescription = "Picker type",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = sourceName,
                                        color = TextPrimary,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "Size: " + vm.formatBytesCount(sourceSize),
                                        color = TextSecondary,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                            IconButton(
                                onClick = { vm.resetConverter() },
                                enabled = convertState !is UIState.Processing
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear source",
                                    tint = Color.Gray
                                )
                            }
                        }
                    }

                    // Action buttons (non-loading state)
                    if (convertState !is UIState.Processing && pdfResultBytes == null && jpgResultList == null) {
                        Button(
                            onClick = { vm.runConversion(context) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("convert_action_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CompareArrows,
                                    contentDescription = null,
                                    tint = DeepCharcoal
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isJpgToPdf) "FORMULATE TO PDF" else "DECOMPILE TO JPGs",
                                    color = DeepCharcoal,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }

                // Process spinner
                if (convertState is UIState.Processing) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = GoldAccent,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = progressMessage,
                                color = TextPrimary,
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = GoldAccent,
                                trackColor = CardBorderCharcoal
                            )
                        }
                    }
                }

                // SUCCESS TARGETS
                // Direction jpg to pdf success outcome
                if (convertState is UIState.Success && isJpgToPdf && pdfResultBytes != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("converter_success_card_jpg_to_pdf"),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                        border = BorderStroke(1.dp, GoldAccent),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Tick",
                                tint = GoldAccent,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "PDF Packaged Successfully!",
                                color = GoldAccent,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Engine compiled image layers into standard PDF vector page.",
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    val proposedName = sourceName.substringBeforeLast(".") + ".pdf"
                                    pdfSaverLauncher.launch(proposedName)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("converter_save_pdf_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = null,
                                        tint = DeepCharcoal
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "SAVE NATIVE PDF",
                                        color = DeepCharcoal,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { vm.resetConverter() },
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, CardBorderCharcoal)
                            ) {
                                Text("CONVERT ANOTHER FILE", color = TextPrimary)
                            }
                        }
                    }
                }

                // Direction pdf to jpg success outcome
                if (convertState is UIState.Success && !isJpgToPdf && jpgResultList != null && jpgResultList!!.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("converter_success_card_pdf_to_jpg"),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                        border = BorderStroke(1.dp, GoldAccent),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Tick",
                                tint = GoldAccent,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Extracted ${jpgResultList!!.size} Crisp Image Pages!",
                                color = GoldAccent,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Page Viewer Container
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp),
                                border = BorderStroke(1.dp, CardBorderCharcoal),
                                colors = CardDefaults.cardColors(containerColor = DeepCharcoal)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (activeJpgBytes != null) {
                                        // Load bitmap from byte arrays securely in-place
                                        val pageBitmap = remember(activeJpgBytes) {
                                            BitmapFactory.decodeByteArray(activeJpgBytes, 0, activeJpgBytes.size)?.asImageBitmap()
                                        }
                                        if (pageBitmap != null) {
                                            Image(
                                                bitmap = pageBitmap,
                                                contentDescription = "Converted Page Screen",
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(12.dp)
                                            )
                                        } else {
                                            Text(
                                                text = "Image Loading Interrupted",
                                                color = ErrorRed,
                                                modifier = Modifier.align(Alignment.Center)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Swiper page trackers
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        currentJpgPageIndex = (currentJpgPageIndex - 1).coerceAtLeast(0)
                                    },
                                    enabled = currentJpgPageIndex > 0
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowLeft,
                                        contentDescription = "Previous page",
                                        tint = if (currentJpgPageIndex > 0) GoldAccent else Color.DarkGray
                                    )
                                }

                                Text(
                                    text = "Page ${currentJpgPageIndex + 1} of ${jpgResultList!!.size}",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                IconButton(
                                    onClick = {
                                        currentJpgPageIndex = (currentJpgPageIndex + 1).coerceAtMost(jpgResultList!!.size - 1)
                                    },
                                    enabled = currentJpgPageIndex < jpgResultList!!.size - 1
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowRight,
                                        contentDescription = "Next page",
                                        tint = if (currentJpgPageIndex < jpgResultList!!.size - 1) GoldAccent else Color.DarkGray
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    val suggestedImageName = sourceName.substringBeforeLast(".") + "_page_${currentJpgPageIndex + 1}.jpg"
                                    jpgSaverLauncher.launch(suggestedImageName)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("converter_save_jpg_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = null,
                                        tint = DeepCharcoal
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "SAVE PAGE IMAGE",
                                        color = DeepCharcoal,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { vm.resetConverter() },
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, CardBorderCharcoal)
                            ) {
                                Text("CONVERT ANOTHER FILE", color = TextPrimary)
                            }
                        }
                    }
                }

                // Error State handler
                if (convertState is UIState.Error) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
                        border = BorderStroke(1.dp, ErrorRed),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Error notification",
                                tint = ErrorRed,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = (convertState as UIState.Error).error,
                                color = ErrorRed,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { vm.resetConverter() },
                                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text("Retry Selector", color = DeepCharcoal, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

// Write helper function
fun writeBytesToUri(context: Context, uri: Uri, bytes: ByteArray): Boolean {
    var outputStream: OutputStream? = null
    return try {
        outputStream = context.contentResolver.openOutputStream(uri)
        if (outputStream != null) {
            outputStream.write(bytes)
            outputStream.flush()
            true
        } else {
            false
        }
    } catch (e: IOException) {
        e.printStackTrace()
        false
    } finally {
        try {
            outputStream?.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}
