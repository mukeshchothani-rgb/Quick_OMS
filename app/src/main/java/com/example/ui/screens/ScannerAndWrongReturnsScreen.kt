package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.data.ClaimTicketEntity
import com.example.data.OrderEntity
import com.example.data.OrderStatus
import com.example.ui.ScanOutcome
import com.example.ui.components.MarketplaceBadge
import com.example.ui.components.ProductThumbnail
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.BorderLight
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.ProfitGreenContainer
import com.example.ui.theme.ScanAmber
import com.example.ui.theme.ScanBlue
import com.example.ui.theme.ScanGreen
import com.example.ui.theme.ScanPink
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.theme.WisdomIndigo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerAndWrongReturnsScreen(
    mode: String, // DISPATCH, CANCELLED, RETURNS, WRONG_RETURNS
    allOrders: List<OrderEntity>,
    scanOutcome: ScanOutcome,
    scannedHistory: List<OrderEntity>,
    latestTicket: ClaimTicketEntity?,
    onScanCode: (String, String) -> Unit,
    onLinkPacket: (OrderEntity, String) -> Unit,
    onDismissScanOutcome: () -> Unit,
    onRaiseWrongReturnTicket: (
        order: OrderEntity,
        issueReason: String,
        packetCondition: String,
        description: String,
        packetId: String,
        productPhotoUri: String,
        labelPhotoUri: String,
        barcodePhotoUri: String,
        videoUri: String
    ) -> Unit,
    onDismissTicketDialog: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    val (title, headerBg, headerFg) = when (mode) {
        "DISPATCH" -> Triple("Scan Dispatched", ScanBlue, Color.White)
        "CANCELLED" -> Triple("Scan Cancelled", ScanPink, Color.White)
        "RETURNS" -> Triple("Scan Returns", ScanGreen, Color.White)
        else -> Triple("Wrong Returns", ScanAmber, TextPrimary)
    }

    var manualAwb by remember { mutableStateOf("") }
    var packetInput by remember { mutableStateOf("PKT3799625925") }

    // Sample quick-scan barcodes relevant to each mode
    val quickSamples = remember(mode, allOrders) {
        when (mode) {
            "DISPATCH" -> {
                val packed = allOrders.filter { it.orderStatusEnum == OrderStatus.PACKED }.take(3)
                val cancelled = allOrders.filter { it.orderStatusEnum == OrderStatus.CANCELLED }.take(1)
                (packed + cancelled).map {
                    Triple(
                        it.awb,
                        if (it.orderStatusEnum == OrderStatus.CANCELLED) "Cancelled: ${it.awb}" else "${it.courier}: ${it.awb}",
                        it.orderStatusEnum == OrderStatus.CANCELLED
                    )
                }
            }
            "CANCELLED" -> allOrders.filter { it.orderStatusEnum == OrderStatus.CANCELLED }.take(3).map {
                Triple(it.awb, "Cancelled: ${it.awb}", true)
            }
            "RETURNS" -> allOrders.filter { it.orderStatusEnum == OrderStatus.RETURN_PENDING }.take(3).map {
                Triple(it.awb, "${it.courier}: ${it.awb}", false)
            }
            else -> allOrders.filter { it.orderStatusEnum == OrderStatus.RETURN_PENDING }.take(3).map {
                Triple(it.awb, "${it.sku}: ${it.awb}", false)
            }
        }
    }

    // If Wrong Return order was scanned, render the Raise Wrong Ticket form!
    if (mode == "WRONG_RETURNS" && scanOutcome is ScanOutcome.WrongReturnReady) {
        RaiseWrongTicketScreen(
            order = scanOutcome.order,
            latestTicket = latestTicket,
            onBack = onDismissScanOutcome,
            onSubmit = onRaiseWrongReturnTicket,
            onDismissTicketDialog = {
                onDismissTicketDialog()
                onDismissScanOutcome()
            }
        )
        return
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = headerBg,
                    titleContentColor = headerFg,
                    navigationIconContentColor = headerFg,
                    actionIconContentColor = headerFg
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Text(title, fontWeight = FontWeight.Bold)
                },
                actions = {
                    if (!hasCameraPermission) {
                        IconButton(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Enable Camera")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Top Status Banner / Camera Scanner Box
            when (scanOutcome) {
                is ScanOutcome.DispatchScanned -> {
                    Surface(
                        color = ScanGreen,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Scanned",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = scanOutcome.order.awb,
                                color = Color.White.copy(alpha = 0.95f),
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                is ScanOutcome.ReturnScanned -> {
                    Surface(
                        color = ScanGreen,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Scanned & Stock Restored", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                            Text(scanOutcome.order.awb, color = Color.White, fontFamily = JetBrainsMonoFamily)
                        }
                    }
                }
                is ScanOutcome.NotFound -> {
                    Surface(
                        color = AlertRed,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("No order found for ${scanOutcome.code}", color = Color.White, fontWeight = FontWeight.Bold)
                            TextButton(onClick = onDismissScanOutcome) { Text("OK", color = Color.White) }
                        }
                    }
                }
                else -> {}
            }

            // Camera Viewfinder / Reticle Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .background(Color(0xFF1F2937)),
                contentAlignment = Alignment.Center
            ) {
                if (hasCameraPermission) {
                    CameraPreviewBox(modifier = Modifier.fillMaxSize())
                }
                ScannerReticleOverlay(hasCamera = hasCameraPermission)
                if (!hasCameraPermission) {
                    Surface(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Tap to enable live camera", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Quick-tap sample barcodes for instant testing
            if (quickSamples.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quick Scan:",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontWeight = FontWeight.Bold
                    )
                    quickSamples.forEach { (awb, label, isDanger) ->
                        Surface(
                            onClick = {
                                manualAwb = awb
                                onScanCode(awb, mode)
                            },
                            color = if (isDanger) AlertRedContainer else SurfaceSubtle,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (isDanger) AlertRed else BorderLight),
                            modifier = Modifier.testTag("quick_scan_$awb")
                        ) {
                            Text(
                                text = label,
                                color = if (isDanger) AlertRed else TextPrimary,
                                fontSize = 11.sp,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Spacer(Modifier.height(8.dp))

                if (mode == "DISPATCH") {
                    Surface(
                        color = WarningAmberContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Packet scanning is ON: keep old/reused packaging material at RTD & return orders separate.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF78350F)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                // Counters
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = Color(0xFFDBEAFE),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Scanned OK: ${scannedHistory.size}",
                            color = ScanBlue,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                    Surface(
                        color = Color(0xFFDCFCE7),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Scanned Items: ${scannedHistory.sumOf { it.qty }}",
                            color = ProfitGreen,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                // Meesho Packet Linking Prompt
                if (scanOutcome is ScanOutcome.DispatchScanned) {
                    Spacer(Modifier.height(8.dp))
                    if (scanOutcome.awaitingPacket) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, WisdomIndigo),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Scan the QR on the Meesho packet for AWB",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(onClick = { onLinkPacket(scanOutcome.order, "SKIPPED") }) {
                                        Text("Skip packet", fontSize = 12.sp)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = packetInput,
                                        onValueChange = { packetInput = it },
                                        label = { Text("Enter Packet Id") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        onClick = { onLinkPacket(scanOutcome.order, packetInput) },
                                        colors = ButtonDefaults.buttonColors(containerColor = WisdomIndigo),
                                        modifier = Modifier.height(52.dp)
                                    ) {
                                        Text("Link")
                                    }
                                }
                            }
                        }
                    } else if (scanOutcome.packetLinked) {
                        Surface(
                            color = ProfitGreenContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ProfitGreen)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Packet linked: ${scanOutcome.order.packetId}",
                                    color = ProfitGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = JetBrainsMonoFamily
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                if (scannedHistory.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("No scans yet", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
                            Text(
                                text = "Tap a quick-scan parcel above or enter an AWB / Suborder below",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(scannedHistory, key = { it.orderId }) { item ->
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, BorderLight),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ProductThumbnail(imageKey = item.imageKey, size = 56.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Order: ${item.orderId}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("SKU: ${item.sku} • Size: ${item.size}", fontSize = 12.sp, color = TextSecondary)
                                        Text("AWB: ${item.awb}", fontSize = 12.sp, fontFamily = JetBrainsMonoFamily, color = ScanBlue)
                                        if (item.packetId.isNotBlank()) {
                                            Surface(
                                                color = ProfitGreenContainer,
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier.padding(top = 4.dp)
                                            ) {
                                                Text(
                                                    text = "Packet ID: ${item.packetId}",
                                                    color = ProfitGreen,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    MarketplaceBadge(item.marketplace, size = 24.dp)
                                }
                            }
                        }
                    }
                }

                // Bottom Manual AWB / Suborder Input Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = manualAwb,
                        onValueChange = { manualAwb = it },
                        placeholder = { Text("Enter AWB/ Suborder No") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("manual_awb_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Button(
                        onClick = { onScanCode(manualAwb, mode) },
                        colors = ButtonDefaults.buttonColors(containerColor = WisdomIndigo),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("scan_go_button")
                    ) {
                        Text("Go", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // ORDER CANCELLED Dramatic Red Alert Dialog
    if (scanOutcome is ScanOutcome.CancelledAlert) {
        AlertDialog(
            onDismissRequest = onDismissScanOutcome,
            containerColor = Color.White,
            title = {
                Surface(
                    color = AlertRed,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Error, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("ORDER CANCELLED", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = scanOutcome.order.awb,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "This order is cancelled - do not dispatch it. Keep the parcel aside.",
                        color = AlertRed,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${scanOutcome.order.productName} (${scanOutcome.order.sku}) • ${scanOutcome.order.storeName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = onDismissScanOutcome,
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
                ) {
                    Text("Dismiss")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissScanOutcome) {
                    Text("Try again")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RaiseWrongTicketScreen(
    order: OrderEntity,
    latestTicket: ClaimTicketEntity?,
    onBack: () -> Unit,
    onSubmit: (
        order: OrderEntity,
        issueReason: String,
        packetCondition: String,
        description: String,
        packetId: String,
        productPhotoUri: String,
        labelPhotoUri: String,
        barcodePhotoUri: String,
        videoUri: String
    ) -> Unit,
    onDismissTicketDialog: () -> Unit
) {
    var issueReason by remember { mutableStateOf("Wrong Product") }
    var issueExpanded by remember { mutableStateOf(false) }
    var packetCondition by remember { mutableStateOf("Intact") }
    var conditionExpanded by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf("") }
    var packetId by remember { mutableStateOf("") }

    var productPhotoUri by remember { mutableStateOf("") }
    var labelPhotoUri by remember { mutableStateOf("") }
    var barcodePhotoUri by remember { mutableStateOf("") }
    var videoUri by remember { mutableStateOf("") }

    val productPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) productPhotoUri = uri.toString()
    }
    val labelPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) labelPhotoUri = uri.toString()
    }
    val barcodePhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) barcodePhotoUri = uri.toString()
    }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) videoUri = uri.toString()
    }

    val stillNeeded = buildList {
        if (productPhotoUri.isBlank()) add("1 product photo")
        if (labelPhotoUri.isBlank()) add("1 label photo")
        if (videoUri.isBlank()) add("the unboxing video")
        if (packetId.isBlank()) add("the packet id")
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            TopAppBar(
                title = { Text("Raise Wrong Ticket", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Surface(color = ScanGreen, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Scanned", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(order.awb, color = Color.White, fontFamily = JetBrainsMonoFamily, fontSize = 12.sp)
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        ProductThumbnail(order.imageKey, size = 60.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Order: ${order.orderId}", fontWeight = FontWeight.Bold)
                            Text("SKU: ${order.sku} | Qty: ${order.qty}", style = MaterialTheme.typography.bodySmall)
                            Text("COURIER: ${order.courier} • ${order.marketplace}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = issueExpanded, onExpandedChange = { issueExpanded = !issueExpanded }) {
                    OutlinedTextField(
                        value = issueReason,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Issue Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = issueExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = issueExpanded, onDismissRequest = { issueExpanded = false }) {
                        listOf("Wrong Product", "Damaged / Used Item", "Empty Box", "Missing Item", "Different Size").forEach {
                            DropdownMenuItem(
                                text = { Text(it) },
                                onClick = {
                                    issueReason = it
                                    issueExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(expanded = conditionExpanded, onExpandedChange = { conditionExpanded = !conditionExpanded }) {
                    OutlinedTextField(
                        value = packetCondition,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Packet Condition") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = conditionExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = conditionExpanded, onDismissRequest = { conditionExpanded = false }) {
                        listOf("Intact", "Tampered", "Torn / Opened").forEach {
                            DropdownMenuItem(
                                text = { Text(it) },
                                onClick = {
                                    packetCondition = it
                                    conditionExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = packetId,
                    onValueChange = { packetId = it },
                    label = { Text("Enter Packet Id") },
                    trailingIcon = {
                        IconButton(onClick = { packetId = "PKT55527301946" }) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "Auto-fill QR Packet ID")
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("wrong_return_packet_id")
                )

                // Zero-permission Photo Picker rows
                MediaAttachRow(
                    title = "Product Photos (required)",
                    subtitle = "The item that came back",
                    selectedUri = productPhotoUri,
                    isVideo = false,
                    onAttachClick = {
                        productPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onQuickSampleClick = { productPhotoUri = "sample://product_photo" }
                )
                MediaAttachRow(
                    title = "Label Photos (required)",
                    subtitle = "The courier label on the return parcel",
                    selectedUri = labelPhotoUri,
                    isVideo = false,
                    onAttachClick = {
                        labelPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onQuickSampleClick = { labelPhotoUri = "sample://label_photo" }
                )
                MediaAttachRow(
                    title = "Barcode Photos",
                    subtitle = "Optional AWB barcode close-up",
                    selectedUri = barcodePhotoUri,
                    isVideo = false,
                    onAttachClick = {
                        barcodePhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onQuickSampleClick = { barcodePhotoUri = "sample://barcode_photo" }
                )
                MediaAttachRow(
                    title = "Video (required)",
                    subtitle = "Unboxing video from sealed parcel to claim, up to 3 min",
                    selectedUri = videoUri,
                    isVideo = true,
                    onAttachClick = {
                        videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                    },
                    onQuickSampleClick = { videoUri = "sample://unboxing_video" }
                )

                if (stillNeeded.isNotEmpty()) {
                    Surface(
                        color = AlertRedContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Still needed: ${stillNeeded.joinToString(", ")}",
                            color = AlertRed,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        onSubmit(
                            order,
                            issueReason,
                            packetCondition,
                            description.ifBlank { "$issueReason received in return parcel" },
                            packetId.ifBlank { "PKT55527301946" },
                            productPhotoUri,
                            labelPhotoUri,
                            barcodePhotoUri,
                            videoUri
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WisdomIndigo),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("raise_ticket_submit_button")
                ) {
                    Text("Raise Ticket", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (latestTicket != null) {
        AlertDialog(
            onDismissRequest = onDismissTicketDialog,
            title = { Text("Ticket Details", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Your Ticket ID is: ${latestTicket.ticketId}",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        color = WisdomIndigo
                    )
                    Text("Message: Ticket raised with the marketplace (${latestTicket.marketplace}).")
                }
            },
            confirmButton = {
                Button(
                    onClick = onDismissTicketDialog,
                    colors = ButtonDefaults.buttonColors(containerColor = WisdomIndigo)
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun MediaAttachRow(
    title: String,
    subtitle: String,
    selectedUri: String,
    isVideo: Boolean,
    onAttachClick: () -> Unit,
    onQuickSampleClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
            Surface(
                onClick = onAttachClick,
                color = AlertRed,
                shape = CircleShape,
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, contentDescription = "Attach $title", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
            if (selectedUri.isBlank()) {
                Text(
                    text = "Quick Demo",
                    color = WisdomIndigo,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable { onQuickSampleClick() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        if (selectedUri.isNotBlank()) {
            if (!selectedUri.startsWith("sample://") && !isVideo) {
                AsyncImage(
                    model = selectedUri,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, BorderLight, RoundedCornerShape(10.dp))
                )
            } else {
                Surface(
                    color = ProfitGreenContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isVideo) Icons.Default.VideoFile else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = ProfitGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isVideo) "Unboxing video attached" else "Evidence photo attached",
                            color = ProfitGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerReticleOverlay(hasCamera: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_line")
    val lineOffset by infiniteTransition.animateFloat(
        initialValue = -58f,
        targetValue = 58f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "line_y"
    )

    Box(
        modifier = Modifier
            .size(width = 240.dp, height = 140.dp)
            .border(2.5.dp, Color(0xFFEF4444), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (!hasCamera) {
            Text(
                text = "Scan a code",
                color = Color.White.copy(alpha = 0.7f),
                fontWeight = FontWeight.Medium
            )
        }
        Box(
            modifier = Modifier
                .offset(y = lineOffset.dp)
                .fillMaxWidth(0.9f)
                .height(2.dp)
                .background(Color(0xFFEF4444))
        )
    }
}

@Composable
private fun CameraPreviewBox(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        cameraProviderFuture.addListener({
            runCatching {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview
                )
            }
        }, executor)

        onDispose {
            runCatching { cameraProviderFuture.get().unbindAll() }
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}
