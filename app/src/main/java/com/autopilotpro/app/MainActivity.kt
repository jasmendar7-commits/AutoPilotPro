package com.autopilotpro.app

import android.os.Bundle
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val Blue = Color(0xFF1768B8)
private val Pale = Color(0xFFEAF3FC)
private val Page = Color(0xFFF5F8FC)
private val Ink = Color(0xFF202833)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AutoPilotApp() }
    }
}

@Composable
fun AutoPilotApp() {
    var page by remember { mutableIntStateOf(0) }
    var welcome by remember { mutableStateOf(true) }
    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, secondary = Color(0xFF16A6A0), background = Page, surface = Color.White, surfaceVariant = Color(0xFFF0F3F7))) {
        if (welcome) WelcomePage { welcome = false }
        else Scaffold(
            containerColor = Page,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    val labels = listOf("Home", "Automations", "VPN", "Testing Lab", "Profile")
                    val icons = listOf(Icons.Default.Home, Icons.Default.AutoMode, Icons.Default.Shield, Icons.Default.Science, Icons.Default.Person)
                    labels.forEachIndexed { i, label ->
                        NavigationBarItem(selected = page == i, onClick = { page = i }, icon = { Icon(icons[i], null) }, label = { Text(label) })
                    }
                }
            }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad)) {
                when (page) {
                    0 -> HomePage { page = 1 }
                    1 -> AutomationPage()
                    2 -> VpnPage()
                    3 -> TestingLabPage()
                    else -> ProfilePage()
                }
            }
        }
    }
}

@Composable
private fun WelcomePage(onContinue: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Page).padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
        Spacer(Modifier.height(10.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(15.dp)) {
            Box(Modifier.size(104.dp).background(Pale, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.SmartToy, null, tint = Blue, modifier = Modifier.size(66.dp))
            }
            Text("Welcome to AutoPilot", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Ink)
            Text("Local Browser & QA Tools", color = Color.Gray)
            listOf("Local browser tools", "Testing Lab sandbox", "Private on-device settings", "No account required").forEach {
                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, null, tint = Blue)
                    Spacer(Modifier.width(14.dp))
                    Text(it, fontWeight = FontWeight.Medium)
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(18.dp)) {
                Text("Continue", fontWeight = FontWeight.Bold)
            }
            Text("No login · No registration · Data stays on this device", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun Page(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Page).verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink)
        content()
    }
}

@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(1.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
private fun HomePage(onNew: () -> Unit) {
    Page("🤖 AutoPilot") {
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Hi, User", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Ready to automate", color = Color.Gray)
                }
                AssistChip(onClick = {}, label = { Text("Idle") }, leadingIcon = { Icon(Icons.Default.Circle, null, tint = Color(0xFF16A36A)) })
            }
            Row(Modifier.fillMaxWidth().background(Color(0xFFF1F3F6), RoundedCornerShape(14.dp)).padding(14.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Metric("0", "Active")
                Metric("0", "Schedules")
                Metric("50", "Max tabs")
            }
            Button(onClick = onNew, modifier = Modifier.fillMaxWidth().height(54.dp)) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("New Automation") }
        }
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Shield, null, tint = Blue)
                Spacer(Modifier.width(8.dp))
                Text("Non-Root Mode", fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("Preview", color = Blue)
            }
            Text("Use the Testing Lab to run local QA sessions and inspect sandbox events.", color = Color.Gray)
        }
        Text("Active tasks", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        EmptyRow("No active tasks")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Schedules", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onNew) { Text("+ Add") }
        }
        EmptyRow("No schedules")
    }
}

@Composable
private fun Metric(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Blue, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
        Text(label, color = Color.Gray, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun EmptyRow(label: String) {
    Row(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.HourglassEmpty, null, tint = Color.Gray)
        Spacer(Modifier.width(10.dp))
        Text(label, color = Color.Gray)
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun AutomationPage() {
    var urls by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("Scroll + Refresh") }
    var tabs by remember { mutableFloatStateOf(20f) }
    var refresh by remember { mutableStateOf("30") }
    var scroll by remember { mutableStateOf("10") }
    var environment by remember { mutableStateOf("Mobile") }
    var script by remember { mutableStateOf("") }
    var showAdvanced by remember { mutableStateOf(true) }
    val modes = listOf("Scroll + Refresh", "Deep Reader", "Tab Switch", "Smart Browse", "Workflow", "Custom JS", "Script Editor", "Smart Browser", "Deep Research", "Link Click")
    Page("New Automation") {
        Panel {
            OutlinedTextField(value = urls, onValueChange = { urls = it }, modifier = Modifier.fillMaxWidth(), minLines = 2, placeholder = { Text("Enter URLs (comma-separated)") }, shape = RoundedCornerShape(14.dp), trailingIcon = { Icon(Icons.Default.Link, null) })
            Text("Choose Automation Mode", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = Ink)
            Text("Select what you want the browser to do.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                modes.forEach { name ->
                    FilterChip(
                        selected = mode == name,
                        onClick = { mode = name },
                        label = { Text(name, style = MaterialTheme.typography.labelMedium, maxLines = 1) },
                        modifier = Modifier.height(36.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Pale.copy(alpha = 0.65f)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.TipsAndUpdates, null, tint = Blue, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(mode, color = Ink, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
                        Text(modeDescription(mode), color = Color.DarkGray, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Number of Tabs", fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text(tabs.toInt().toString(), color = Blue, fontWeight = FontWeight.Bold)
            }
            Slider(value = tabs, onValueChange = { tabs = it }, valueRange = 1f..50f, steps = 48)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("Refresh Interval", fontWeight = FontWeight.Medium)
                    Pick(refresh, listOf("10", "15", "20", "30", "45", "60", "90", "120")) { refresh = it }
                }
                Column(Modifier.weight(1f)) {
                    Text("Scroll Interval", fontWeight = FontWeight.Medium)
                    Pick(scroll, listOf("5", "10", "15", "20", "30", "45", "60")) { scroll = it }
                }
            }
            Text("Browser Environment", fontWeight = FontWeight.Bold)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Mobile", "Desktop", "Mixed Auto").forEach { FilterChip(selected = environment == it, onClick = { environment = it }, label = { Text(it) }) }
            }
            Text("Automation Options", fontWeight = FontWeight.Bold)
            PreviewSwitch("Smart Auto-Click", "Preview only · no clicks executed")
            PreviewSwitch("Human Timing", "Preview only · no automated actions")
            PreviewSwitch("Low-Memory Pause", "Preview only")
            PreviewSwitch("Device Spoofing", "Unavailable in Version 1")
            PreviewSwitch("VPN Tunnel", "Unavailable in Version 1")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Advanced Settings", fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { showAdvanced = !showAdvanced }) { Icon(if (showAdvanced) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null) }
            }
            if (showAdvanced) {
                Text("Script Editor", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(value = script, onValueChange = { script = it }, modifier = Modifier.fillMaxWidth(), minLines = 3, placeholder = { Text("Custom JavaScript preview") })
                Text("Workflow Builder", fontWeight = FontWeight.SemiBold)
                listOf("Full Auto Agent", "Auto-Click Flow", "Deep Read Flow", "Search & Explore", "Monitor & Extract").forEach { Text("• $it", color = Color.DarkGray) }
                OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Add, null); Text("Add Workflow Step · Next version") }
            }
            Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth().height(54.dp)) {
                Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(8.dp)); Text("Start Automation · Next version")
            }
            Text("Version 1 is a visual preview. Browser automation, link actions, scripts, VPN and background tasks are not active.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun modeDescription(mode: String): String = when (mode) {
    "Scroll + Refresh" -> "Scroll and refresh controls for authorized website QA."
    "Deep Reader" -> "Read through long pages and inspect page content."
    "Tab Switch" -> "Switch between configured browser tabs."
    "Smart Browse" -> "Explore pages and links on websites you are allowed to test."
    "Workflow" -> "Build multi-step browser QA workflows."
    "Custom JS", "Script Editor" -> "Write custom scripts for your own test environment."
    "Smart Browser" -> "Browser controls and session options."
    "Deep Research" -> "Research pages and collect structured notes."
    else -> "Open and inspect selected links during authorized testing."
}

@Composable
private fun PreviewSwitch(title: String, note: String) {
    var checked by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium)
            Text(note, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
        }
        Switch(checked = checked, onCheckedChange = { checked = it }, enabled = false)
    }
}

@Composable
private fun Pick(value: String, choices: List<String>, onPick: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("${value}s", modifier = Modifier.weight(1f)); Icon(Icons.Default.ArrowDropDown, null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            choices.forEach { DropdownMenuItem(text = { Text("${it}s") }, onClick = { onPick(it); expanded = false }) }
        }
    }
}

@Composable
private fun VpnPage() {
    Page("VPN Protection") {
        Panel {
            Text("VPN Preview", color = Blue, fontWeight = FontWeight.Bold)
            Text("VPN connection is not active in Version 1. Server entries below are visual placeholders.", color = Color.Gray)
            Text("Max Latency", fontWeight = FontWeight.Medium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("2.0s", "3.5s", "5.0s").forEach { FilterChip(selected = it == "3.5s", onClick = {}, label = { Text(it) }) } }
            Text("Rotate IP", fontWeight = FontWeight.Medium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Off", "5m", "15m").forEach { FilterChip(selected = it == "Off", onClick = {}, label = { Text(it) }) } }
        }
        Text("VPN Server List", fontWeight = FontWeight.Bold)
        listOf("🇫🇷  France · Paris", "🇳🇱  Netherlands · Amsterdam", "🇯🇵  Japan", "🇮🇳  India", "🇵🇱  Poland", "🇰🇷  South Korea", "🇧🇬  Bulgaria").forEach { server ->
            Panel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(server, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    Text("Preview", color = Blue, style = MaterialTheme.typography.labelMedium)
                }
                Text("Server connection unavailable · sample entry", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}


@Composable
private fun TestingLabPage() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("autopilot_lab", Context.MODE_PRIVATE) }
    var sessions by remember { mutableIntStateOf(prefs.getInt("sessions", 0)) }
    var dummyClicks by remember { mutableIntStateOf(prefs.getInt("dummy_clicks", 0)) }
    var flagged by remember { mutableIntStateOf(prefs.getInt("flagged", 0)) }
    var profile by remember { mutableStateOf(prefs.getString("profile", "Android Phone") ?: "Android Phone") }
    var events by remember { mutableStateOf(prefs.getString("events", "Lab ready · local sandbox only") ?: "") }
    var report by remember { mutableStateOf("") }
    fun log(message: String) {
        val stamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        events = "[$stamp] $message\n$events".take(5000)
        prefs.edit().putString("events", events).apply()
    }
    Page("Testing Lab") {
        Panel {
            Text("Local Device Profile", fontWeight = FontWeight.Bold, color = Blue)
            Text("These profiles affect this test lab only. They do not impersonate devices on external services.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            var expanded by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(profile, modifier = Modifier.weight(1f)); Icon(Icons.Default.ArrowDropDown, null)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf("Android Phone", "Android Tablet", "Small Screen", "Desktop Preview").forEach { item ->
                        DropdownMenuItem(text = { Text(item) }, onClick = {
                            profile = item; prefs.edit().putString("profile", item).apply()
                            log("Device profile selected: $item"); expanded = false
                        })
                    }
                }
            }
            Button(onClick = {
                sessions++
                prefs.edit().putInt("sessions", sessions).apply()
                log("Local test session #$sessions started using $profile")
            }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(8.dp)); Text("Run Test Session")
            }
        }
        Panel {
            Text("Dummy Ad Sandbox", fontWeight = FontWeight.Bold, color = Blue)
            Text("Records a fake event inside this app only. It never opens or clicks real ads.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            Button(onClick = {
                dummyClicks++
                prefs.edit().putInt("dummy_clicks", dummyClicks).apply()
                log("Sandbox dummy ad event recorded · event #$dummyClicks")
            }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.TouchApp, null); Spacer(Modifier.width(8.dp)); Text("Record Dummy Ad Event")
            }
        }
        Panel {
            Text("Fraud Pattern Check", fontWeight = FontWeight.Bold, color = Blue)
            Text("Checks sandbox event ratios for unusually high dummy-event activity. This is a test detector, not a platform bypass.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            Button(onClick = {
                val suspicious = dummyClicks > maxOf(3, sessions * 2)
                if (suspicious) {
                    flagged++
                    prefs.edit().putInt("flagged", flagged).apply()
                    log("Fraud check: FLAGGED · dummy events exceed expected test ratio")
                    report = "Flagged: unusually high sandbox event ratio."
                } else {
                    log("Fraud check: PASS · no unusual sandbox ratio detected")
                    report = "Passed: no unusual sandbox ratio detected."
                }
            }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Security, null); Spacer(Modifier.width(8.dp)); Text("Run Fraud Check") }
            if (report.isNotBlank()) Text(report, color = if (report.startsWith("Flagged")) Color(0xFFB45309) else Color(0xFF16834A), fontWeight = FontWeight.SemiBold)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabMetric("Sessions", sessions.toString(), Modifier.weight(1f))
            LabMetric("Dummy events", dummyClicks.toString(), Modifier.weight(1f))
            LabMetric("Flagged", flagged.toString(), Modifier.weight(1f))
        }
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Activity Log", fontWeight = FontWeight.Bold, color = Blue, modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    val summary = "AutoPilot Pro Testing Lab Report\nProfile: $profile\nSessions: $sessions\nDummy events: $dummyClicks\nFlagged: $flagged\n\n$events"
                    report = summary
                    log("Report generated")
                }) { Text("Generate report") }
            }
            Text(events.ifBlank { "No events yet." }, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
            OutlinedButton(onClick = {
                sessions = 0; dummyClicks = 0; flagged = 0; events = "Lab reset · local sandbox only"; report = ""
                prefs.edit().clear().apply()
                log("Lab counters reset")
            }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Delete, null); Spacer(Modifier.width(8.dp)); Text("Reset Lab") }
        }
    }
}

@Composable
private fun LabMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = Blue, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            Text(label, color = Color.Gray, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ProfilePage() {
    var theme by remember { mutableStateOf("Auto") }
    Page("Profile") {
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(64.dp).background(Pale, CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, null, tint = Blue, modifier = Modifier.size(38.dp)) }
                Spacer(Modifier.width(12.dp))
                Column { Text("Local User", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold); Text("No account · Stored on this device", color = Color.Gray) }
            }
        }
        Panel {
            Text("Preferences", color = Blue, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("Auto", "Light", "Dark").forEach { FilterChip(selected = theme == it, onClick = { theme = it }, label = { Text(it) }) } }
            Text("Default Tabs · 50 max", fontWeight = FontWeight.Medium)
            var tabs by remember { mutableFloatStateOf(20f) }
            Text(tabs.toInt().toString(), color = Blue, fontWeight = FontWeight.Bold)
            Slider(value = tabs, onValueChange = { tabs = it }, valueRange = 1f..50f, steps = 48)
            Text("Refresh Interval · 30s")
            Text("Scroll Interval · 10s")
        }
        Panel {
            Text("System & Background", color = Blue, fontWeight = FontWeight.Bold)
            listOf("Keep Alive", "Auto-Resume", "Root Access", "Shizuku (Non-Root)", "Notifications", "VPN Permission", "Battery Optimization", "Autostart & App Info").forEach { SettingInfo(it, "Preview · integration in a future version") }
        }
        Panel {
            Text("Storage & Backup", color = Blue, fontWeight = FontWeight.Bold)
            SettingInfo("Database", "Local preview")
            SettingInfo("Web Cache", "0.0 MB")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.weight(1f)) { Icon(Icons.Default.Upload, null); Text("Export") }
                OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.weight(1f)) { Icon(Icons.Default.Delete, null); Text("Clear Cache") }
            }
            Text("Backup controls will be enabled in a future version.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        }
        Panel {
            Text("About AutoPilot Pro", fontWeight = FontWeight.Bold)
            SettingInfo("Version", "1.0 Preview")
            SettingInfo("Help & Support", "Coming soon")
            SettingInfo("Privacy", "Coming soon")
        }
    }
}

@Composable
private fun SettingInfo(title: String, detail: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Medium); Text(detail, color = Color.Gray, style = MaterialTheme.typography.bodySmall) }
        Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
    }
}
