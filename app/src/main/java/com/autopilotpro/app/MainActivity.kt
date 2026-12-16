package com.autopilotpro.app

import android.os.Bundle
import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.graphics.Bitmap
import android.view.ViewGroup
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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
                    val labels = listOf("Home", "Automations", "Video", "VPN", "Profile")
                    val icons = listOf(Icons.Default.Home, Icons.Default.AutoMode, Icons.Default.PlayCircle, Icons.Default.Shield, Icons.Default.Person)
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
                    2 -> VideoAutomationPage()
                    3 -> VpnPage()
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
            listOf("Local browser tools", "20 saved video tabs", "Private on-device settings", "No account required").forEach {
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
            Text("Browse websites and manage your saved video study links.", color = Color.Gray)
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

private data class BrowserTab(val id: Int, val title: String, val url: String)

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun AutomationPage() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("autopilot_browser", Context.MODE_PRIVATE) }
    val savedUrl = remember { prefs.getString("last_url", "https://example.com") ?: "https://example.com" }
    var address by remember { mutableStateOf(savedUrl) }
    var currentUrl by remember { mutableStateOf(savedUrl) }
    var currentTitle by remember { mutableStateOf("New Tab") }
    var refreshSeconds by remember { mutableStateOf(prefs.getString("refresh_seconds", "30") ?: "30") }
    var scrollSeconds by remember { mutableStateOf(prefs.getString("scroll_seconds", "10") ?: "10") }
    var autoRefresh by remember { mutableStateOf(false) }
    var autoScroll by remember { mutableStateOf(false) }
    var taskRunning by remember { mutableStateOf(false) }
    var taskPaused by remember { mutableStateOf(false) }
    var tabCount by remember { mutableIntStateOf(1) }
    val tabs = remember { mutableStateListOf(BrowserTab(1, "Tab 1", savedUrl)) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var pageProgress by remember { mutableIntStateOf(0) }
    var pageError by remember { mutableStateOf("") }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    val keyboard = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    var flowType by remember { mutableStateOf("Full Auto Agent") }
    var showSteps by remember { mutableStateOf(true) }
    var addStepMenu by remember { mutableStateOf(false) }
    var workflowRunning by remember { mutableStateOf(false) }
    var workflowStatus by remember { mutableStateOf("Workflow ready") }
    val workflowSteps = remember { mutableStateListOf<String>().apply { addAll(prefs.getString("workflow_steps", "Dismiss banners|Scroll 35%|Wait 3s|Smart Auto-Click safe CTA/link|Scroll 70%|Wait 4s|Extract h1, h2, main, p")!!.split("|").filter { it.isNotBlank() }) } }
    fun saveWorkflow() { prefs.edit().putString("workflow_steps", workflowSteps.joinToString("|")).apply() }
    fun setFlow(name: String) {
        flowType = name; workflowSteps.clear()
        workflowSteps.addAll(when (name) {
            "Auto-Click Flow" -> listOf("Dismiss banners", "Scroll 35%", "Wait 4s", "Smart Auto-Click safe CTA/link", "Scroll 65%", "Wait 5s")
            "Deep Read Flow" -> listOf("Dismiss banners", "Scroll 45%", "Wait 4s", "Extract h1, h2, main, p", "Scroll bottom", "Wait 3s")
            "Search & Explore" -> listOf("Wait for page", "Scroll 50%", "Wait 4s", "Extract h1, h2, main, p")
            "Monitor & Extract" -> listOf("Wait for page", "Extract h1, h2, p", "Scroll 40%", "Wait 6s")
            else -> listOf("Dismiss banners", "Scroll 35%", "Wait 3s", "Smart Auto-Click safe CTA/link", "Scroll 70%", "Wait 4s", "Extract h1, h2, main, p")
        }); saveWorkflow()
    }

    fun normalizedUrl(raw: String): String {
        val value = raw.trim()
        if (value.isBlank()) return ""
        return if (value.startsWith("http://") || value.startsWith("https://")) value else "https://$value"
    }
    fun load(raw: String) {
        val target = normalizedUrl(raw)
        if (target.isNotBlank()) {
            address = target
            currentUrl = target
            pageError = ""
            prefs.edit().putString("last_url", target).apply()
            if (tabs.isNotEmpty() && selectedTab in tabs.indices) tabs[selectedTab] = tabs[selectedTab].copy(url = target)
            webView?.loadUrl(target)
            keyboard?.hide()
        }
    }
    LaunchedEffect(taskRunning, taskPaused) { while (taskRunning && !taskPaused) { delay(1000L); elapsedSeconds += 1 } }
    LaunchedEffect(taskRunning, taskPaused, autoRefresh, refreshSeconds, autoScroll, scrollSeconds, webView) {
        while (taskRunning && !taskPaused) {
            val waitMs = when {
                autoRefresh && autoScroll -> minOf(refreshSeconds.toLongOrNull() ?: 30L, scrollSeconds.toLongOrNull() ?: 10L) * 1000L
                autoRefresh -> (refreshSeconds.toLongOrNull() ?: 30L) * 1000L
                autoScroll -> (scrollSeconds.toLongOrNull() ?: 10L) * 1000L
                else -> 1000L
            }.coerceAtLeast(1000L)
            delay(waitMs)
            if (taskRunning && !taskPaused) {
                if (autoScroll) webView?.evaluateJavascript("window.scrollBy({top: Math.max(250, window.innerHeight * 0.75), behavior: 'smooth'});", null)
                if (autoRefresh) webView?.reload()
            }
        }
    }

    Column(Modifier.fillMaxSize().background(Page)) {
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("New Automation", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = address, onValueChange = { address = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("URLs (comma-separated)") },
                        placeholder = { Text("https://example.com") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = { load(address) }),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Text("Quick Presets", fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Light", "Balanced", "Stealth Max").forEach { preset ->
                            OutlinedButton(onClick = {
                                when (preset) {
                                    "Light" -> { tabCount = 1; refreshSeconds = "60"; scrollSeconds = "20" }
                                    "Balanced" -> { tabCount = 5; refreshSeconds = "30"; scrollSeconds = "10" }
                                    else -> { tabCount = 10; refreshSeconds = "30"; scrollSeconds = "10" }
                                }
                            }) { Text(preset) }
                        }
                    }
                    Text("Mode", fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("Scroll + Refresh", "Deep Reader", "Tab Switch", "Smart Browse", "Workflow", "Custom JS").forEach { mode ->
                            FilterChip(selected = flowType == mode, onClick = { flowType = mode }, label = { Text(mode) })
                        }
                    }
                    Text("Tabs: $tabCount", fontWeight = FontWeight.SemiBold, color = Blue)
                    Slider(value = tabCount.toFloat(), onValueChange = { tabCount = it.toInt().coerceIn(1, 50) }, valueRange = 1f..50f, steps = 48)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text("Refresh (s)", fontWeight = FontWeight.Medium)
                            Pick(refreshSeconds, listOf("10", "15", "20", "30", "45", "60", "90", "120")) { refreshSeconds = it; prefs.edit().putString("refresh_seconds", it).apply() }
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Scroll (s)", fontWeight = FontWeight.Medium)
                            Pick(scrollSeconds, listOf("5", "10", "15", "20", "30", "45", "60")) { scrollSeconds = it; prefs.edit().putString("scroll_seconds", it).apply() }
                        }
                    }
                    PreviewSwitch("Device Spoofing", "Disabled · no device identity changes")
                    PreviewSwitch("VPN Tunnel", "Disabled · no VPN connection")
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("AutoPilot Browser", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
                AssistChip(onClick = {}, label = { Text(if (taskRunning && !taskPaused) "Running" else if (taskPaused) "Paused" else "Ready") })
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = address, onValueChange = { address = it }, modifier = Modifier.weight(1f),
                    singleLine = true, placeholder = { Text("Enter website URL") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { load(address) }),
                    shape = RoundedCornerShape(14.dp)
                )
                Button(onClick = { load(address) }, contentPadding = PaddingValues(horizontal = 12.dp)) { Icon(Icons.Default.ArrowForward, "Go") }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = { if (webView?.canGoBack() == true) webView?.goBack() }, enabled = webView?.canGoBack() == true) { Icon(Icons.Default.ArrowBack, "Back") }
                IconButton(onClick = { if (webView?.canGoForward() == true) webView?.goForward() }, enabled = webView?.canGoForward() == true) { Icon(Icons.Default.ArrowForward, "Forward") }
                IconButton(onClick = { webView?.reload() }) { Icon(Icons.Default.Refresh, "Refresh") }
                IconButton(onClick = { webView?.loadUrl(tabs.getOrNull(selectedTab)?.url ?: currentUrl) }) { Icon(Icons.Default.AddToPhotos, "Reload current tab") }
                Text("Tab ${selectedTab + 1} / ${tabs.size}", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                Spacer(Modifier.weight(1f))
                if (pageProgress in 1..99) CircularProgressIndicator(progress = { pageProgress / 100f }, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            }
            Text("Tabs: $tabCount / 50", fontWeight = FontWeight.SemiBold, color = Blue)
            Slider(value = tabCount.toFloat(), onValueChange = { tabCount = it.toInt().coerceIn(1, 50) }, valueRange = 1f..50f, steps = 48)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = {
                    val targets = address.split(",").map { normalizedUrl(it) }.filter { it.isNotBlank() }
                    if (targets.isNotEmpty()) {
                        tabs.clear()
                        repeat(tabCount) { index ->
                            val target = targets.getOrElse(index) { targets.last() }
                            tabs.add(BrowserTab(index + 1, "Tab ${index + 1}", target))
                        }
                        selectedTab = 0
                        address = tabs.first().url
                        currentUrl = tabs.first().url
                        webView?.loadUrl(tabs.first().url)
                        prefs.edit().putString("last_url", tabs.first().url).apply()
                        pageError = "Ready: $tabCount tabs created. Only the selected tab loads; tap a tab to open it."
                    } else {
                        pageError = "Please enter at least one valid website URL."
                    }
                }, modifier = Modifier.weight(1f)) { Text("Create $tabCount Tabs") }
                OutlinedButton(onClick = {
                    if (tabs.size < 50) {
                        val target = normalizedUrl(address).ifBlank { currentUrl }
                        val nextId = (tabs.maxOfOrNull { it.id } ?: 0) + 1
                        tabs.add(BrowserTab(nextId, "Tab ${tabs.size + 1}", target))
                        selectedTab = tabs.lastIndex
                        tabCount = tabs.size
                        address = target
                        currentUrl = target
                        webView?.loadUrl(target)
                        pageError = "New tab added. Enter any website URL for this tab."
                    } else {
                        pageError = "Maximum 50 tabs reached."
                    }
                }, enabled = tabs.size < 50) { Text("New Tab") }
                OutlinedButton(onClick = {
                    if (tabs.size > 1) {
                        tabs.removeAt(selectedTab.coerceIn(0, tabs.lastIndex))
                        selectedTab = selectedTab.coerceAtMost(tabs.lastIndex)
                        tabCount = tabs.size
                        val target = tabs[selectedTab].url
                        address = target
                        webView?.loadUrl(target)
                    }
                }, enabled = tabs.size > 1) { Text("Close") }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                tabs.forEachIndexed { index, tab ->
                    FilterChip(selected = selectedTab == index, onClick = {
                        selectedTab = index
                        address = tab.url
                        currentUrl = tab.url
                        webView?.loadUrl(tab.url)
                    }, label = { Text(tab.title) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                FilterChip(selected = autoScroll, onClick = { autoScroll = !autoScroll }, label = { Text("Auto Scroll") })
                FilterChip(selected = autoRefresh, onClick = { autoRefresh = !autoRefresh }, label = { Text("Auto Refresh") })
                Pick(refreshSeconds, listOf("10", "15", "20", "30", "45", "60", "90", "120")) {
                    refreshSeconds = it; prefs.edit().putString("refresh_seconds", it).apply()
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Scroll interval", style = MaterialTheme.typography.labelMedium)
                Pick(scrollSeconds, listOf("5", "10", "15", "20", "30", "45", "60")) {
                    scrollSeconds = it; prefs.edit().putString("scroll_seconds", it).apply()
                }
                Spacer(Modifier.weight(1f))
                Button(onClick = {
                    if (!taskRunning) {
                        val target = tabs.getOrNull(selectedTab)?.url ?: normalizedUrl(address)
                        if (target.isBlank()) {
                            pageError = "Enter a valid URL and create/select a tab first."
                        } else {
                            address = target
                            currentUrl = target
                            webView?.loadUrl(target)
                            taskRunning = true
                            taskPaused = false
                            pageError = "Started on selected tab only. Other tabs load when selected."
                        }
                    } else {
                        taskPaused = !taskPaused
                        pageError = if (taskPaused) "Automation paused." else "Automation resumed on selected tab."
                    }
                }) { Icon(if (taskRunning && !taskPaused) Icons.Default.Pause else Icons.Default.PlayArrow, null); Text(if (taskRunning && !taskPaused) "Pause" else if (taskPaused) "Resume" else "Start") }
                OutlinedButton(onClick = { taskRunning = false; taskPaused = false; autoScroll = false; autoRefresh = false }) { Text("Stop") }
            }
            if (pageError.isNotBlank()) Text(pageError, color = Color(0xFFB45309), style = MaterialTheme.typography.bodySmall)
            Text("Runtime: " + (elapsedSeconds / 60) + "m " + (elapsedSeconds % 60) + "s", color = Blue, style = MaterialTheme.typography.labelSmall)
            Text(currentTitle, maxLines = 1, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
            }
        }
        AndroidView(
            modifier = Modifier.weight(1.2f).fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadsImagesAutomatically = true
                    settings.javaScriptCanOpenWindowsAutomatically = true
                    settings.setSupportMultipleWindows(false)
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                            currentUrl = url; address = url; pageProgress = 5; pageError = ""
                        }
                        override fun onPageFinished(view: WebView, url: String) {
                            currentUrl = url; address = url; currentTitle = view.title ?: url; pageProgress = 100
                            prefs.edit().putString("last_url", url).apply()
                        }
                        override fun onReceivedError(view: WebView, request: WebResourceRequest, error: android.webkit.WebResourceError) {
                            if (request.isForMainFrame) pageError = "Page load failed: ${error.description}"
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView, newProgress: Int) { pageProgress = newProgress }
                        override fun onReceivedTitle(view: WebView, title: String?) { if (!title.isNullOrBlank()) currentTitle = title }
                    }
                    webView = this
                    loadUrl(savedUrl)
                    layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                }
            },
            update = { webView = it }
        )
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
private fun VideoAutomationPage() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("autopilot_video", Context.MODE_PRIVATE) }
    val slots = remember {
        mutableStateListOf<String>().apply { repeat(20) { i -> add(prefs.getString("video_$i", "") ?: "") } }
    }
    var selected by remember { mutableIntStateOf(0) }
    var address by remember { mutableStateOf(slots[0]) }
    var activeUrl by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Save a video link in any slot, then tap Open.") }
    var videoView by remember { mutableStateOf<WebView?>(null) }

    fun normalize(raw: String): String {
        val value = raw.trim()
        if (value.isBlank()) return ""
        return if (value.startsWith("https://") || value.startsWith("http://")) value else "https://$value"
    }
    fun saveSlot() {
        val url = normalize(address)
        if (url.isBlank()) status = "Please enter a video URL."
        else {
            slots[selected] = url
            prefs.edit().putString("video_$selected", url).apply()
            address = url
            status = "Saved in Video Tab ${selected + 1}."
        }
    }
    fun openVideo() {
        val url = normalize(address).ifBlank { slots[selected] }
        if (url.isBlank()) status = "Is tab mein pehle video link save karein."
        else {
            address = url
            slots[selected] = url
            prefs.edit().putString("video_$selected", url).apply()
            activeUrl = url
            videoView?.loadUrl(url)
            status = "Video page loaded. Playback controls are provided by the video website."
        }
    }

    Column(Modifier.fillMaxSize().background(Page)) {
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Video Automation", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink)
            Text("20 saved study tabs · one video player at a time", color = Color.Gray)
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Video Link", fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = address, onValueChange = { address = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Paste Rumble / coaching video URL") }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go), keyboardActions = KeyboardActions(onGo = { saveSlot(); openVideo() }))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { saveSlot() }, modifier = Modifier.weight(1f)) { Text("Save Tab ${selected + 1}") }
                        Button(onClick = { openVideo() }, modifier = Modifier.weight(1f)) { Text("Open Video") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            val url = normalize(address).ifBlank { slots[selected] }
                            if (url.isNotBlank()) { activeUrl = url; videoView?.loadUrl(url); status = "Video page reloaded. Use the website player to replay." }
                            else status = "No video link saved in this tab."
                        }, modifier = Modifier.weight(1f)) { Icon(Icons.Default.Replay, null); Text("Replay / Reload") }
                        OutlinedButton(onClick = {
                            slots[selected] = ""
                            prefs.edit().remove("video_$selected").apply()
                            address = ""
                            status = "Video Tab ${selected + 1} cleared."
                        }, modifier = Modifier.weight(1f)) { Icon(Icons.Default.Delete, null); Text("Clear Tab") }
                    }
                }
            }
            Text("Your 20 Video Tabs", fontWeight = FontWeight.Bold)
            (0 until 20 step 2).forEach { start ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (start until start + 2).forEach { index ->
                        val saved = slots[index].isNotBlank()
                        OutlinedButton(onClick = {
                            selected = index
                            address = slots[index]
                            status = if (saved) "Tab ${index + 1} selected." else "Tab ${index + 1} is empty. Paste a link and save."
                        }, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(containerColor = if (selected == index) Pale else Color.White)) {
                            Text("Tab ${index + 1}${if (saved) " · Saved" else ""}", maxLines = 1)
                        }
                    }
                }
            }
            Text(status, color = Blue, style = MaterialTheme.typography.bodySmall)
            Text("Note: 20 tabs are saved link slots, not 20 simultaneous video streams. Only the selected tab loads in the player. Rumble or coaching-site playback depends on that website's WebView, account, and simultaneous-session rules.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        }
        AndroidView(modifier = Modifier.fillMaxWidth().weight(1.15f).padding(horizontal = 8.dp, vertical = 4.dp), factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = true
                settings.loadsImagesAutomatically = true
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()
                videoView = this
                if (activeUrl.isNotBlank()) loadUrl(activeUrl)
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            }
        }, update = { videoView = it })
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
