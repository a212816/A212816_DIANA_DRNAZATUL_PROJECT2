package com.example.a212816_diana_drnazatul_project

import android.Manifest
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

// ── SCREEN 7: BARCODE SCANNER ─────────────────────────────────────────────────
// Sensor: Camera (ML Kit barcode scanning)
// API:    OpenFoodFacts (fetches product by barcode)
// Cloud:  Firebase donate button

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarcodeScannerScreen(
    userViewModel: UserViewModel,
    navController: NavController
) {
    val context = LocalContext.current
    var hasCameraPermission by remember { mutableStateOf(false) }
    var isScanning by remember { mutableStateOf(true) }
    var lastBarcode by remember { mutableStateOf("") }

    val apiState = userViewModel.apiState
    val donateState = userViewModel.donateState

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        val permission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        )
        hasCameraPermission = (permission == android.content.pm.PackageManager.PERMISSION_GRANTED)
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    // Reset on leave
    DisposableEffect(Unit) {
        onDispose { userViewModel.resetApiState() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Scan Food Item",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        },
        bottomBar = { BottomNavBarUI(navController) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Camera Preview or Permission Request
            if (!hasCameraPermission) {
                PermissionCard { permissionLauncher.launch(Manifest.permission.CAMERA) }
            } else {
                // Camera viewfinder card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (isScanning) {
                            CameraPreview(
                                onBarcodeDetected = { barcode ->
                                    if (barcode != lastBarcode && apiState !is ApiState.Loading) {
                                        lastBarcode = barcode
                                        isScanning = false
                                        userViewModel.fetchProductByBarcode(barcode)
                                    }
                                }
                            )
                            // Scanning overlay
                            ScanOverlay()
                        } else {
                            // Paused - show last barcode
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("📷", fontSize = 40.sp)
                                    Spacer(Modifier.height(8.dp))
                                    Text("Barcode: $lastBarcode", style = MaterialTheme.typography.bodySmall)
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(onClick = {
                                        isScanning = true
                                        lastBarcode = ""
                                        userViewModel.resetApiState()
                                    }) {
                                        Icon(Icons.Default.Refresh, null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Scan Again")
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Instructions
                if (apiState is ApiState.Idle && isScanning) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("📦", fontSize = 20.sp)
                            Text(
                                "Point camera at a barcode to look up food product information from OpenFoodFacts API.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // ── Loading state
                AnimatedVisibility(visible = apiState is ApiState.Loading) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            Text("Fetching product data from OpenFoodFacts API…")
                        }
                    }
                }

                // ── Error state
                AnimatedVisibility(visible = apiState is ApiState.Error) {
                    val errorMsg = (apiState as? ApiState.Error)?.message ?: ""
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "❌ $errorMsg",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = {
                                isScanning = true
                                lastBarcode = ""
                                userViewModel.resetApiState()
                            }) { Text("Try Again") }
                        }
                    }
                }

                // ── Success: show product card
                AnimatedVisibility(
                    visible = apiState is ApiState.Success<*>,
                    enter = slideInVertically() + fadeIn(),
                    exit = fadeOut()
                ) {
                    val item = (apiState as? ApiState.Success<ScannedFoodItem>)?.data
                    if (item != null) {
                        ScannedProductCard(
                            item = item,
                            donateState = donateState,
                            onDonate = { userViewModel.donateToFoodBank(item) },
                            onResetDonate = { userViewModel.resetDonateState() },
                            onNavigateFoodBank = { navController.navigate(NavRoutes.FOOD_BANK) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannedProductCard(
    item: ScannedFoodItem,
    donateState: ApiState<Unit>,
    onDonate: () -> Unit,
    onResetDonate: () -> Unit,
    onNavigateFoodBank: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(52.dp)
                ) { Box(contentAlignment = Alignment.Center) { Text("🛒", fontSize = 26.sp) } }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(item.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(item.brand, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            HorizontalDivider()

            // Details grid
            listOf(
                "📂 Category" to item.category,
                "⚖️ Quantity"  to item.quantity,
                "🔥 Calories"  to item.calories,
                "🔢 Barcode"   to item.barcode
            ).forEach { (label, value) ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
            }

            HorizontalDivider()

            // Donate section
            Text(
                "🤝 Can't finish this item?",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Donate it to the Community Food Bank — your neighbours will appreciate it!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            when (donateState) {
                is ApiState.Idle -> {
                    Button(
                        onClick = onDonate,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.Favorite, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Donate to Food Bank", fontWeight = FontWeight.Bold)
                    }
                }
                is ApiState.Loading -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Uploading to Firebase…", style = MaterialTheme.typography.bodySmall)
                    }
                }
                is ApiState.Success -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("✅ Donated successfully to Firebase!", fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = onResetDonate, modifier = Modifier.weight(1f)) {
                                    Text("Donate Again")
                                }
                                Button(onClick = onNavigateFoodBank, modifier = Modifier.weight(1f)) {
                                    Text("View Bank")
                                }
                            }
                        }
                    }
                }
                is ApiState.Error -> {
                    Text("❌ ${(donateState).message}", color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun ScanOverlay() {
    Box(modifier = Modifier.fillMaxSize()) {
        // Semi-transparent overlay with a clear centre window
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .align(Alignment.TopCenter)
                .background(Color.Black.copy(alpha = 0.4f))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.4f))
        )
        // Target frame
        Box(
            modifier = Modifier
                .size(200.dp, 80.dp)
                .align(Alignment.Center)
                .border(2.dp, Color.Green, RoundedCornerShape(8.dp))
        )
        Text(
            "Align barcode within the frame",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
            color = Color.White,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun PermissionCard(onRequest: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("📷", fontSize = 40.sp)
            Text("Camera Permission Required", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text("To scan barcodes, please allow camera access.", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer)
            Button(onClick = onRequest) { Text("Grant Permission") }
        }
    }
}

// ── CAMERA PREVIEW COMPOSABLE (CameraX + ML Kit) ──────────────────────────────

@Composable
private fun CameraPreview(onBarcodeDetected: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    AndroidView(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp)),
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setTargetResolution(Size(1280, 720))
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analysis ->
                        analysis.setAnalyzer(executor, BarcodeAnalyzer { barcode ->
                            onBarcodeDetected(barcode)
                        })
                    }

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        }
    )

    DisposableEffect(Unit) {
        onDispose { executor.shutdown() }
    }
}

// ── ML KIT BARCODE ANALYSER ───────────────────────────────────────────────────

class BarcodeAnalyzer(private val onDetected: (String) -> Unit) : ImageAnalysis.Analyzer {
    private val scanner = BarcodeScanning.getClient()

    @androidx.camera.core.ExperimentalGetImage
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image ?: run { imageProxy.close(); return }
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                barcodes.firstOrNull { it.format != Barcode.FORMAT_UNKNOWN }
                    ?.rawValue
                    ?.let { onDetected(it) }
            }
            .addOnCompleteListener { imageProxy.close() }
    }
}
