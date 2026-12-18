package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SampleDataSeeder
import com.example.data.SupportMessageEntity
import com.example.data.TaskNotificationEntity
import com.example.ui.theme.AlertRed
import com.example.ui.theme.BorderLight
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.ProfitGreenContainer
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WisdomIndigo
import com.example.ui.theme.WisdomLavenderSurface
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryOtpScreen(
    isFlipkart: Boolean,
    onBack: () -> Unit
) {
    val entries = remember(isFlipkart) {
        if (isFlipkart) SampleDataSeeder.flipkartHandoverOtps else SampleDataSeeder.initialDeliveryOtps
    }
    val grouped = remember(entries) { entries.groupBy { it.courier } }
    var elapsedSeconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            elapsedSeconds++
        }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isFlipkart) "Flipkart Handover OTP" else "Meesho OTP Details",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Total parcels: ${entries.sumOf { it.handoverCount }}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            items(grouped.entries.toList(), key = { it.key }) { (courier, list) ->
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = courier,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${list.sumOf { it.handoverCount }} parcels",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = null, tint = TextMuted)
                        }
                        Spacer(Modifier.height(10.dp))
                        list.forEachIndexed { idx, entry ->
                            val rem = (entry.expirySecondsRemaining - elapsedSeconds).coerceAtLeast(120)
                            val hrs = rem / 3600
                            val mins = (rem % 3600) / 60
                            val secs = rem % 60
                            if (idx > 0) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = BorderLight)
                            }
                            Text(
                                text = "${entry.storeName} • ${entry.maskedPhone} (${entry.storeCode})",
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "OTP: ${entry.otp}",
                                    color = AlertRed,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 16.sp
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Expiry: $hrs hr $mins min $secs sec",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Text(
                                text = "Handover Count: ${entry.handoverCount}",
                                color = ProfitGreen,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    notifications: List<TaskNotificationEntity>,
    onRefresh: () -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            TopAppBar(
                title = { Text("Notifications", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = onClearAll) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Clear")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No task notifications yet", color = TextMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.id }) { item ->
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (item.isProcessing) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ProfitGreen, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = item.title,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Text(
                                text = item.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = WisdomIndigo
                            )
                            Text(
                                text = item.details,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = item.createdAt,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportChatScreen(
    messages: List<SupportMessageEntity>,
    phoneNumber: String,
    onSendMessage: (String) -> Unit,
    onRequestCallback: (topic: String, phone: String, timing: String) -> Unit,
    onBack: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var showCallbackSheet by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text("Quick_OMS Support", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("We reply as soon as we can", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                },
                actions = {
                    Surface(
                        onClick = { showCallbackSheet = true },
                        color = ProfitGreenContainer,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .testTag("open_callback_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(8.dp).background(ProfitGreen, CircleShape)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Open", color = ProfitGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            Surface(
                color = Color.White,
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Type a message...") },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f).testTag("support_message_input")
                    )
                    Surface(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                onSendMessage(inputText)
                                inputText = ""
                            }
                        },
                        color = WisdomIndigo,
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    onClick = { showCallbackSheet = true },
                    color = WisdomLavenderSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, tint = WisdomIndigo)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Need urgent help? Request a call back", fontWeight = FontWeight.Bold, color = WisdomIndigo, fontSize = 13.sp)
                            Text("Tap here or + Open above to schedule a call", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
            items(messages, key = { it.id }) { msg ->
                val isUser = msg.sender == "USER"
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        color = when {
                            msg.isCallbackConfirmation -> ProfitGreenContainer
                            isUser -> WisdomIndigo
                            else -> Color.White
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = if (isUser) null else BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.widthIn(max = 300.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (!isUser) {
                                Text(
                                    text = "Quick_OMS Support",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (msg.isCallbackConfirmation) ProfitGreen else WisdomIndigo
                                )
                                Spacer(Modifier.height(2.dp))
                            }
                            Text(
                                text = msg.message,
                                color = if (isUser) Color.White else TextPrimary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = msg.timestamp,
                                fontSize = 10.sp,
                                color = if (isUser) Color.White.copy(alpha = 0.75f) else TextMuted
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCallbackSheet) {
        var topic by remember { mutableStateOf("") }
        var callOn by remember { mutableStateOf("") }
        var whenTiming by remember { mutableStateOf("As soon as possible") }

        ModalBottomSheet(onDismissRequest = { showCallbackSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Request a call back", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Tell us what it is about so the right person can call you.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)

                OutlinedTextField(
                    value = topic,
                    onValueChange = { if (it.length <= 500) topic = it },
                    label = { Text("What do you need help with?") },
                    placeholder = { Text("e.g. Meesho orders are not syncing since morning") },
                    supportingText = { Text("${topic.length}/500") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("callback_topic_input")
                )

                OutlinedTextField(
                    value = callOn,
                    onValueChange = { callOn = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("Call me on") },
                    placeholder = { Text("Leave blank to use +91 $phoneNumber") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("When", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("As soon as possible", "Later today", "Tomorrow").forEach { option ->
                        val active = option == whenTiming
                        Surface(
                            onClick = { whenTiming = option },
                            color = if (active) WisdomIndigo else SurfaceSubtle,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = option,
                                color = if (active) Color.White else TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showCallbackSheet = false },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            onRequestCallback(topic, callOn, whenTiming)
                            showCallbackSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WisdomIndigo),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("request_call_submit")
                    ) {
                        Text("Request call")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
