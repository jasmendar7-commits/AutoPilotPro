package com.autopilotpro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AutoPilotApp() }
    }
}

@Composable
fun AutoPilotApp() {
    var targetUrl by remember { mutableStateOf("https://example.com") }
    var status by remember { mutableStateOf("Ready to test your website") }
    var result by remember { mutableStateOf("") }
    var running by remember { mutableStateOf(false) }
    var tabCount by remember { mutableStateOf("1") }
    var timeout by remember { mutableStateOf("15") }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = darkColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF60A5FA),
        secondary = androidx.compose.ui.graphics.Color(0xFF34D399)
    )) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier.size(52.dp).background(
                            Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF06B6D4))),
                            CircleShape
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    Column {
                        Text("AutoPilot Pro", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("Website QA & Monitoring", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                    }
                }

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().background(
                            Brush.linearGradient(listOf(Color(0xFF172554), Color(0xFF0E7490), Color(0xFF064E3B)))
                        ).padding(horizontal = 20.dp, vertical = 22.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("SMART WEBSITE TESTING", style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFBAE6FD), fontWeight = FontWeight.Bold)
                            Text("Your website.\nUnder control.", style = MaterialTheme.typography.headlineMedium,
                                color = Color.White, fontWeight = FontWeight.ExtraBold)
                            Text("Quick availability checks with AutoPilot Pro",
                                style = MaterialTheme.typography.bodyMedium, color = Color(0xFFE0F2FE))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF86EFAC), modifier = Modifier.size(16.dp))
                                Text("Simple · Fast · Reliable", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Language, null)
                            Text("Website target", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedTextField(
                            value = targetUrl,
                            onValueChange = { targetUrl = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Website URL") },
                            placeholder = { Text("https://yourwebsite.com") }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = tabCount, onValueChange = { if (it.length <= 1 && (it.isEmpty() || (it.toIntOrNull()?.let { n -> n in 1..3 } == true))) tabCount = it },
                                modifier = Modifier.weight(1f), singleLine = true, label = { Text("QA tabs (1–3)") }
                            )
                            OutlinedTextField(
                                value = timeout, onValueChange = { if (it.length <= 2 && (it.isEmpty() || (it.toIntOrNull()?.let { n -> n in 5..30 } == true))) timeout = it },
                                modifier = Modifier.weight(1f), singleLine = true, label = { Text("Timeout (5–30s)") }
                            )
                        }
                        Text("Testing is limited to a single availability request for the URL you provide. Use only websites you own or have permission to test.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(
                            enabled = !running && targetUrl.isNotBlank(),
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val input = targetUrl.trim().let { if (it.startsWith("http://") || it.startsWith("https://")) it else "https://$it" }
                                running = true
                                status = "Checking website…"
                                result = ""
                                scope.launch {
                                    val response = withContext(Dispatchers.IO) {
                                        try {
                                            val connection = (URL(input).openConnection() as HttpURLConnection).apply {
                                                requestMethod = "GET"
                                                connectTimeout = (timeout.toIntOrNull() ?: 15) * 1000
                                                readTimeout = (timeout.toIntOrNull() ?: 15) * 1000
                                                instanceFollowRedirects = true
                                                setRequestProperty("User-Agent", "AutoPilotPro-QA/1.0")
                                            }
                                            try {
                                                val code = connection.responseCode
                                                "HTTP $code · ${connection.responseMessage ?: "Response received"}"
                                            } finally { connection.disconnect() }
                                        } catch (e: Exception) {
                                            "Check failed · ${e.localizedMessage ?: "Network error"}"
                                        }
                                    }
                                    result = response
                                    status = if (response.startsWith("HTTP 2")) "Website is reachable" else "Check completed"
                                    running = false
                                }
                            }
                        ) {
                            if (running) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            else { Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(6.dp)); Text("Run website check") }
                        }
                        OutlinedButton(
                            enabled = running,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { running = false; status = "Stopped"; result = "The current request will finish or time out." }
                        ) {
                            Icon(Icons.Default.Stop, null); Spacer(Modifier.width(6.dp)); Text("Stop")
                        }
                    }
                }

                Card(shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.secondary)
                            Text("Test status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        }
                        Text(status, style = MaterialTheme.typography.bodyLarge)
                        if (result.isNotBlank()) Text(result, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }

                Text("More tools — coming next", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Scheduled checks · Screenshot reports · Test history · Browser workflow", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("AutoPilot Pro · Initial dashboard", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
