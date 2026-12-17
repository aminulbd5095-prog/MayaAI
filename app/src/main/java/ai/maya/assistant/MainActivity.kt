package ai.maya.assistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.util.Locale

private val Mist = Color(0xFFDCE8F8)
private val Blue = Color(0xFF287FCB)
private val Ink = Color(0xFF263650)
private val Surface = Color(0xFFF5F7FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MayaApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MayaApp() {
    val context = LocalContext.current
    var page by remember { mutableStateOf("Home") }
    var drawer by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var chat by remember { mutableStateOf(listOf("Maya: Namaste! Main Maya hoon. Aap kya karna chahenge?")) }
    var listening by remember { mutableStateOf(false) }
    var reminder by remember { mutableStateOf(true) }
    var scanResult by remember { mutableStateOf("Camera scan ke liye permission dein.") }

    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted && SpeechRecognizer.isRecognitionAvailable(context)) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Maya ko boliye...")
            }
            try {
                context.startActivity(intent)
                listening = true
            } catch (_: Exception) { listening = false }
        }
    }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        scanResult = if (granted) "Camera permission mil gayi. Live camera preview agle build step mein add kiya ja sakta hai." else "Camera permission deny hui."
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Mist, surface = Surface)) {
        Box(Modifier.fillMaxSize().background(Mist)) {
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, shadowElevation = 8.dp, color = Surface, modifier = Modifier.size(54.dp).clickable { drawer = true }) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Menu, "Menu", tint = Ink) }
                    }
                    Text(page, Modifier.weight(1f).padding(start = 18.dp), style = MaterialTheme.typography.headlineMedium, color = Ink)
                    Surface(shape = CircleShape, shadowElevation = 8.dp, color = Surface, modifier = Modifier.size(54.dp).clickable { page = "Notifications" }) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Notifications, "Notifications", tint = Ink) }
                    }
                }

                when (page) {
                    "Home" -> HomePage(
                        onNavigate = { page = it },
                        onVoice = { if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                            if (SpeechRecognizer.isRecognitionAvailable(context)) {
                                val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                                }
                                try { context.startActivity(i); listening = true } catch (_: Exception) {}
                            }
                        } else micPermission.launch(Manifest.permission.RECORD_AUDIO) }
                    )
                    "Chat" -> ChatPage(chat, message, { message = it }, {
                        if (message.isNotBlank()) {
                            chat = chat + "You: $message" + "Maya: Main abhi demo mode mein hoon. AI API connect karne par jawab de sakungi."
                            message = ""
                        }
                    })
                    "Scanner" -> Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CenterFocusStrong, null, tint = Blue, modifier = Modifier.size(100.dp))
                        Text("MAYA VISION", color = Blue, fontWeight = FontWeight.Bold)
                        Text(scanResult, color = Ink, modifier = Modifier.padding(16.dp))
                        Button(onClick = { cameraPermission.launch(Manifest.permission.CAMERA) }) { Text("Open scanner") }
                    }
                    "Yaadein" -> MemoriesPage(reminder) { reminder = it }
                    "Notifications" -> Column(Modifier.padding(22.dp)) {
                        Text("1 notification", color = Ink)
                        Card(Modifier.fillMaxWidth().padding(top = 18.dp), colors = CardDefaults.cardColors(containerColor = Surface)) {
                            Column(Modifier.padding(20.dp)) {
                                Text("Maya AI • Welcome", style = MaterialTheme.typography.titleLarge, color = Ink)
                                Text("Voice input, chat, scanner aur reminders ke basic controls ready hain. Background wake-word aur phone automation ko alag se secure permissions ke saath configure karna hoga.", color = Ink)
                            }
                        }
                    }
                    "Settings" -> SettingsPage()
                    else -> Column(Modifier.padding(24.dp)) { Text(page, style = MaterialTheme.typography.headlineSmall, color = Ink); Text("Yeh section starter build mein placeholder hai.", color = Ink) }
                }
                Spacer(Modifier.weight(1f))
                NavigationBar(containerColor = Surface, tonalElevation = 12.dp) {
                    listOf("Home", "Scanner", "Voice", "Yaadein", "Chat").forEach { item ->
                        NavigationBarItem(
                            selected = page == item || (item == "Voice" && listening),
                            onClick = { if (item == "Voice") {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                    val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply { putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM) }
                                    try { context.startActivity(i); listening = true } catch (_: Exception) {}
                                } else micPermission.launch(Manifest.permission.RECORD_AUDIO)
                            } else page = if (item == "Scanner") "Scanner" else item },
                            icon = { Icon(when(item) { "Home" -> Icons.Default.Home; "Scanner" -> Icons.Default.CenterFocusStrong; "Voice" -> Icons.Default.Mic; "Yaadein" -> Icons.Default.Psychology; else -> Icons.Default.Chat }, null) },
                            label = { Text(item) }
                        )
                    }
                }
            }
            if (drawer) {
                Row(Modifier.fillMaxSize().background(Color(0x66000000))) {
                    Column(Modifier.fillMaxHeight().fillMaxWidth(.82f).background(Mist).padding(20.dp)) {
                        Text("Maya", style = MaterialTheme.typography.headlineMedium, color = Ink)
                        Text("by Maya AI", color = Blue, modifier = Modifier.padding(bottom = 24.dp))
                        listOf("Home", "Settings", "Maya ke rules", "PC ⇄ Phone", "Privacy Policy", "About", "Upgrade", "Notifications").forEach { entry ->
                            Card(Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable { page = entry; drawer = false }, colors = CardDefaults.cardColors(containerColor = Surface)) {
                                Text(entry, Modifier.padding(18.dp), color = Ink)
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        Text("Maya AI • v1.0.0", color = Ink)
                    }
                    Spacer(Modifier.fillMaxSize().clickable { drawer = false })
                }
            }
        }
    }
}

@Composable
fun HomePage(onNavigate: (String) -> Unit, onVoice: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFC9DDF6)), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Text("Maya AI • Assistant", color = Ink, style = MaterialTheme.typography.titleLarge)
                    Text("Voice, chat, scanner aur daily reminders ek jagah.", color = Ink)
                }
            }
            Text("Good afternoon,", color = Ink, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 18.dp))
            Text("dost", color = Ink, style = MaterialTheme.typography.displaySmall)
            Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureButton("♫  Gaane", Modifier.weight(1f)) { onNavigate("Music") }
                FeatureButton("▤  Padhai", Modifier.weight(1f)) { onNavigate("Study") }
                FeatureButton("✎  Journal", Modifier.weight(1f)) { onNavigate("Journal") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoTile("☀ Mausam", "Weather", Modifier.weight(1f))
                InfoTile("▣ Aaj", "Daily plan", Modifier.weight(1f))
                InfoTile("♥ Mood", "How are you?", Modifier.weight(1f))
            }
            Button(onClick = onVoice, modifier = Modifier.fillMaxWidth().padding(top = 20.dp), shape = RoundedCornerShape(24.dp)) {
                Icon(Icons.Default.Mic, null); Spacer(Modifier.width(8.dp)); Text("Talk to Maya")
            }
            OutlinedButton(onClick = { onNavigate("Chat") }, modifier = Modifier.fillMaxWidth()) { Text("Open chat") }
            OutlinedButton(onClick = { onNavigate("Scanner") }, modifier = Modifier.fillMaxWidth()) { Text("Open scanner") }
            OutlinedButton(onClick = { onNavigate("Yaadein") }, modifier = Modifier.fillMaxWidth()) { Text("My memories & tasks") }
        }
    }
}
@Composable
fun FeatureButton(label: String, modifier: Modifier = Modifier, action: () -> Unit) {
    Card(modifier.clickable { action() }, colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(5.dp)) {
        Text(label, Modifier.padding(vertical = 18.dp, horizontal = 8.dp), color = Ink)
    }
}
@Composable
fun InfoTile(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Card(modifier.height(118.dp), colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.padding(12.dp)) { Text(title, color = Ink); Spacer(Modifier.height(10.dp)); Text(subtitle, color = Blue) }
    }
}
@Composable
fun ChatPage(chat: List<String>, message: String, onMessage: (String) -> Unit, send: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = {}) { Text("Clear") }
            TextButton(onClick = {}) { Text("History") }
        }
        LazyColumn(Modifier.weight(1f), reverseLayout = false) {
            items(chat) { line ->
                Card(Modifier.fillMaxWidth().padding(vertical = 5.dp), colors = CardDefaults.cardColors(containerColor = Surface)) {
                    Text(line, Modifier.padding(14.dp), color = Ink)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = message, onValueChange = onMessage, modifier = Modifier.weight(1f), placeholder = { Text("Maya se kuch bhi poochho...") }, shape = RoundedCornerShape(22.dp))
            IconButton(onClick = send) { Icon(Icons.Default.Send, "Send", tint = Blue) }
        }
    }
}
@Composable
fun MemoriesPage(reminder: Boolean, setReminder: (Boolean) -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        Text("Mere baare me", style = MaterialTheme.typography.headlineSmall, color = Ink)
        Text("Abhi khaali hai. Apni details ya notes add karein.", color = Ink, modifier = Modifier.padding(top = 8.dp, bottom = 28.dp))
        Text("Sikhe hue tasks", style = MaterialTheme.typography.headlineSmall, color = Ink)
        listOf("Gemini se poochho", "ChatGPT se poochho", "Gemini video", "Gemini image", "ChatGPT image").forEach { task ->
            Card(Modifier.fillMaxWidth().padding(vertical = 6.dp), colors = CardDefaults.cardColors(containerColor = Surface)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(task, Modifier.weight(1f), color = Ink)
                    Text("▶ Chalao", color = Blue)
                }
            }
        }
        Card(Modifier.fillMaxWidth().padding(top = 16.dp), colors = CardDefaults.cardColors(containerColor = Surface)) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Baat ke baad yaad rakhe", Modifier.weight(1f), color = Ink)
                Switch(checked = reminder, onCheckedChange = setReminder)
            }
        }
    }
}
@Composable
fun SettingsPage() {
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium, color = Ink)
        listOf("Voice input: tap-to-talk", "Wake word: not enabled in starter build", "Phone automation: confirmation required", "AI API: not connected", "Privacy: microphone only after permission").forEach {
            Card(Modifier.fillMaxWidth().padding(vertical = 6.dp), colors = CardDefaults.cardColors(containerColor = Surface)) {
                Text(it, Modifier.padding(16.dp), color = Ink)
            }
        }
    }
}
