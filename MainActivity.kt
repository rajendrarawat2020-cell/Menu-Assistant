package in.hotelaries.menuassistant

import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = MenuDatabase.get(this)
        val repo = MenuRepository(db.menuDao())
        lifecycleScope.launchWhenCreated { repo.seedIfEmpty() }
        setContent { MaterialTheme { MenuHome(repo) } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuHome(repo: MenuRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val all by repo.items.collectAsStateWithLifecycle(initialValue = emptyList())
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<MenuItem?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var categoryFilter by remember { mutableStateOf("All") }
    var voiceReply by remember { mutableStateOf(false) }
    val tts = remember { TextToSpeech(context) {}
    }
    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) query = spoken
    }
    val categories = listOf("All") + all.map { it.category }.distinct().sorted()
    val filtered = all.filter { it.active && (categoryFilter == "All" || it.category == categoryFilter) &&
        (query.isBlank() || it.name.contains(query, true) || it.aliases.contains(query, true) || it.category.contains(query, true)) }
    Scaffold(topBar = {
        TopAppBar(title = { Column { Text("HOTEL ARIES", fontWeight = FontWeight.Bold); Text("Menu Assistant", style = MaterialTheme.typography.labelMedium) } },
            actions = { TextButton(onClick = { showEditor = true; editing = null }) { Icon(Icons.Default.Add, null); Text("Add") } })
    }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("Item search / rate search") },
                leadingIcon = { Icon(Icons.Default.Search, null) }, trailingIcon = {
                    IconButton(onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak food item name")
                        }
                        runCatching { speechLauncher.launch(intent) }
                    }) { Icon(Icons.Default.Mic, "Voice search") }
                }, singleLine = true)
            Spacer(Modifier.height(10.dp))
            Text("Category", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.take(4).forEach { c ->
                    FilterChip(selected = categoryFilter == c, onClick = { categoryFilter = c }, label = { Text(c) })
                }
            }
            Text("${filtered.size} items", style = MaterialTheme.typography.labelMedium)
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered, key = { it.id }) { item ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(item.name, fontWeight = FontWeight.SemiBold)
                                Text(item.category, style = MaterialTheme.typography.labelSmall)
                            }
                            Text("₹${item.price}", fontWeight = FontWeight.Bold)
                            IconButton(onClick = { editing = item; showEditor = true }) { Icon(Icons.Default.Edit, "Edit") }
                            IconButton(onClick = { scope.launch { repo.delete(item) } }) { Icon(Icons.Default.Delete, "Delete") }
                        }
                    }
                }
            }
            Text("Admin access: open • No PIN", style = MaterialTheme.typography.labelSmall)
        }
    }
    if (showEditor) {
        ItemEditor(editing, onDismiss = { showEditor = false }, onSave = { item ->
            scope.launch { repo.save(item) }
            showEditor = false
        })
    }
}

@Composable
fun ItemEditor(existing: MenuItem?, onDismiss: () -> Unit, onSave: (MenuItem) -> Unit) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "") }
    var price by remember { mutableStateOf(existing?.price?.toString() ?: "") }
    var aliases by remember { mutableStateOf(existing?.aliases ?: "") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (existing == null) "Add menu item" else "Edit menu item") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Item name") }, singleLine = true)
            OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true)
            OutlinedTextField(price, { price = it.filter(Char::isDigit) }, label = { Text("Price (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            OutlinedTextField(aliases, { aliases = it }, label = { Text("Search aliases (optional)") })
        } },
        confirmButton = { TextButton(enabled = name.isNotBlank() && category.isNotBlank() && price.toIntOrNull() != null,
            onClick = { onSave(MenuItem(id = existing?.id ?: 0, name = name.trim(), category = category.trim(), price = price.toInt(), aliases = aliases, active = true)) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}
