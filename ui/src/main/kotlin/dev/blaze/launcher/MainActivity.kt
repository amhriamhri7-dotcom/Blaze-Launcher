package dev.blaze.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*\nimport kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.blaze.versions.GameVersion
import dev.blaze.versions.VersionManifest
import java.io.File

private val Ink = Color(0xFF090D18)
private val Panel = Color(0xFF131B2B)
private val Panel2 = Color(0xFF1A263A)
private val Lime = Color(0xFFB7F36B)
private val Muted = Color(0xFF9AA8BD)
private val Cyan = Color(0xFF69D9E8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BlazeApp(filesDir) }
    }
}

@Composable
private fun BlazeApp(appFiles: File) {
    var page by remember { mutableStateOf("Home") }
    var selectedVersion by remember { mutableStateOf("1.21.4") }
    var versions by remember { mutableStateOf<List<GameVersion>>(emptyList()) }
    var loadingVersions by remember { mutableStateOf(false) }
    var versionError by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var installing by remember { mutableStateOf(false) }
    var installStatus by remember { mutableStateOf<String?>(null) }
    var installError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val gameDir = remember(appFiles) { File(appFiles, "minecraft") }

    LaunchedEffect(page) {
        if (page == "Versions" && versions.isEmpty() && !loadingVersions) {
            loadingVersions = true
            versionError = null
            try { versions = VersionManifest().fetch() }
            catch (t: Throwable) { versionError = t.message ?: "Could not load versions" }
            finally { loadingVersions = false }
        }
    }

    val destinations = listOf("Home" to "⌂", "Versions" to "▦", "Mods" to "✦", "Worlds" to "▣", "Controls" to "⌖", "Settings" to "⚙")
    MaterialTheme(colorScheme = darkColorScheme(primary = Lime, onPrimary = Ink, secondary = Cyan, background = Ink, surface = Panel, onSurface = Color(0xFFF1F5FB), onBackground = Color(0xFFF1F5FB))) {
        Scaffold(containerColor = Ink, bottomBar = {
            NavigationBar(containerColor = Color(0xFF0E1523), tonalElevation = 0.dp) {
                destinations.forEach { (name, glyph) ->
                    NavigationBarItem(selected = page == name, onClick = { page = name },
                        icon = { Text(glyph, fontSize = 18.sp) }, label = { Text(name, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Lime, selectedTextColor = Lime, indicatorColor = Panel2, unselectedIconColor = Muted, unselectedTextColor = Muted))
                }
            }
        }) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (page) {
                    "Home" -> HomeScreen(selectedVersion, { page = "Settings" }, { page = "Versions" }, { page = "Mods" }, gameDir)
                    "Versions" -> VersionsScreen(versions, loadingVersions, versionError, query, { query = it }, selectedVersion, { selectedVersion = it }, installing, installStatus, installError) { version ->\n                        scope.launch {\n                            installing = true; installError = null; installStatus = "Preparing installation…"\n                            try { VanillaInstaller().install(version, gameDir) { installStatus = it }; installStatus = "Installed files for ${version.id}" }\n                            catch (t: Throwable) { installError = t.message ?: "Installation failed" }\n                            finally { installing = false }\n                        }\n                    }
                    "Mods" -> ContentScreen("Mods & Packs", "Manage your game add-ons", gameDir, "mods", "JAR / ZIP")
                    "Worlds" -> ContentScreen("Your Worlds", "World saves stored by Blaze", gameDir, "saves", "Minecraft worlds")
                    "Controls" -> ControlsScreen()
                    "Settings" -> SettingsScreen(gameDir)
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(selectedVersion: String, onSetup: () -> Unit, onVersions: () -> Unit, onMods: () -> Unit, gameDir: File) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("BLAZE", color = Lime, fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
                Text("Launcher", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
            }
            Box(Modifier.size(44.dp).background(Panel2, CircleShape).border(1.dp, Color(0xFF34445D), CircleShape), contentAlignment = Alignment.Center) {
                Text("B", color = Lime, fontWeight = FontWeight.Black, fontSize = 22.sp)
            }
        }
        Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF243B50), Color(0xFF17263A), Color(0xFF24213C))), RoundedCornerShape(26.dp))
            .border(1.dp, Color(0xFF3B5268), RoundedCornerShape(26.dp)).padding(22.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("MINECRAFT  JAVA", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(Modifier.weight(1f))
                    Text("PREVIEW", color = Lime, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.background(Color(0x332C4725), RoundedCornerShape(20.dp)).padding(horizontal = 10.dp, vertical = 5.dp))
                }
                Text("Your next\nadventure starts here.", color = Color.White, fontSize = 29.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold)
                Text("A clean home for your Java worlds, versions and add-ons.", color = Color(0xFFC0CCDA), fontSize = 13.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("SELECTED VERSION", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                        Text(selectedVersion, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(onClick = onSetup, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink), shape = RoundedCornerShape(14.dp), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp)) {
                        Text("SET UP  →", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
        Text("QUICK ACCESS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickCard("▦", "Versions", "Browse game builds", Modifier.weight(1f), onVersions)
            QuickCard("✦", "Mods", "Your add-ons", Modifier.weight(1f), onMods)
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("LAUNCH STATUS", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("NOT READY", color = Color(0xFFFFC36A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Text("Android Java runtime and renderer are not integrated yet. The setup screen shows what is still required before the game can launch.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
        Text("GAME DIRECTORY", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(gameDir.absolutePath, color = Color(0xFF788AA4), fontSize = 10.sp)
    }
}

@Composable
private fun QuickCard(symbol: String, title: String, subtitle: String, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(symbol, color = Lime, fontSize = 22.sp)
            Text(title, color = Color.White, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun VersionsScreen(versions: List<GameVersion>, loading: Boolean, error: String?, query: String, onQuery: (String) -> Unit, selected: String, onSelect: (String) -> Unit, installing: Boolean, installStatus: String?, installError: String?, onInstall: (GameVersion) -> Unit) {
    val filtered = versions.filter { it.id.contains(query, true) }
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeading("Game Versions", "Choose a Minecraft version")
        OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search versions…") }, singleLine = true, shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Lime, unfocusedBorderColor = Color(0xFF34445D), focusedTextColor = Color.White, unfocusedTextColor = Color.White))
        when {
            loading -> Box(Modifier.fillMaxWidth().padding(30.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Lime) }
            error != null -> Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.padding(16.dp)) { Text("Could not fetch version list", color = Color.White, fontWeight = FontWeight.Bold); Text(error, color = Muted, fontSize = 12.sp) }
            }
            versions.isEmpty() -> Text("Connect to the internet to load Mojang's version manifest.", color = Muted)
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered, key = { it.id }) { version ->
                    Card(modifier = Modifier.fillMaxWidth().clickable { onSelect(version.id) }, colors = CardDefaults.cardColors(containerColor = if (selected == version.id) Color(0xFF263B32) else Panel), shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) { Text(version.id, color = Color.White, fontWeight = FontWeight.Bold); Text(version.type.uppercase(), color = Muted, fontSize = 10.sp) }
                            Text(if (selected == version.id) "SELECTED" else "SELECT", color = if (selected == version.id) Lime else Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        val selectedBuild = versions.firstOrNull { it.id == selected }
        Button(onClick = { selectedBuild?.let(onInstall) }, enabled = selectedBuild != null && !installing,
            modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink)) {
            if (installing) CircularProgressIndicator(Modifier.size(18.dp), color = Ink, strokeWidth = 2.dp)
            else Text("INSTALL SELECTED VERSION", fontWeight = FontWeight.ExtraBold)
        }
        installStatus?.let { Text(it, color = Cyan, fontSize = 11.sp) }
        installError?.let { Text(it, color = Color(0xFFFF8B8B), fontSize = 11.sp) }
        Text("This downloads and verifies Mojang's client, common libraries and assets. Android Java runtime and graphics renderer are still required to launch the game.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun ContentScreen(title: String, subtitle: String, root: File, folder: String, type: String) {
    val directory = remember(root, folder) { File(root, folder).apply { mkdirs() } }
    var refresh by remember { mutableIntStateOf(0) }
    val files = remember(directory, refresh) { directory.listFiles()?.filter { it.isFile }?.sortedBy { it.name.lowercase() }.orEmpty() }
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ScreenHeading(title, subtitle)
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${files.size} FILES", color = Lime, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(directory.absolutePath, color = Muted, fontSize = 10.sp)
                Text("Supported content: $type", color = Color.White, fontSize = 12.sp)
            }
        }
        if (files.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (folder == "saves") "▣" else "✦", color = Lime, fontSize = 34.sp)
                    Text(if (folder == "saves") "No worlds found" else "Your add-on folder is empty", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Files placed in this app's game folder will appear here.", color = Muted, fontSize = 11.sp)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(files, key = { it.absolutePath }) { file ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(file.name, color = Color.White, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${file.length() / 1024} KB", color = Muted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
        OutlinedButton(onClick = { refresh++ }, modifier = Modifier.fillMaxWidth()) { Text("REFRESH FOLDER") }
    }
}

@Composable
private fun ControlsScreen() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ScreenHeading("Touch Controls", "Plan your mobile layout")
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("DEFAULT PROFILE", color = Lime, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Box(Modifier.fillMaxWidth().height(190.dp).background(Color(0xFF0B1220), RoundedCornerShape(15.dp))) {
                    Box(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ControlKey("↑")
                            Row { ControlKey("←"); ControlKey("↓"); ControlKey("→") }
                        }
                    }
                    Column(Modifier.align(Alignment.BottomEnd).padding(20.dp), horizontalAlignment = Alignment.End) {
                        ControlKey("JUMP"); Spacer(Modifier.height(8.dp)); ControlKey("SNEAK")
                    }
                    Text("PREVIEW", Modifier.align(Alignment.TopStart).padding(12.dp), color = Muted, fontSize = 9.sp)
                }
                Text("The default touch profile model exists. In-game overlay editing and input injection are not connected yet.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun ControlKey(label: String) {
    Box(Modifier.padding(3.dp).defaultMinSize(minWidth = 42.dp, minHeight = 38.dp).background(Color(0xAA26374E), RoundedCornerShape(10.dp))
        .border(1.dp, Color(0xFF526B83), RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SettingsScreen(gameDir: File) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ScreenHeading("Setup & Settings", "Requirements before the first launch")
        SetupRow("01", "Android Java runtime", "Not installed", "A compatible Java runtime for your device ABI is required.")
        SetupRow("02", "Graphics renderer", "Not integrated", "LWJGL and an Android renderer bridge are still required.")
        SetupRow("03", "Microsoft account", "Not configured", "OAuth app client ID and secure token storage are not configured.")
        SetupRow("04", "Game files", "Not installed", "Version metadata can be browsed; libraries and assets are not yet orchestrated.")
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("GAME DATA LOCATION", color = Lime, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(gameDir.absolutePath, color = Color.White, fontSize = 11.sp)
                Text("App-private storage. This keeps files inside Blaze's sandbox.", color = Muted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun SetupRow(number: String, title: String, status: String, detail: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(number, color = Lime, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold)
                Text(status, color = Color(0xFFFFC36A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(detail, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
    }
}

@Composable
private fun ScreenHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}
