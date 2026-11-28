package pl.allai.photostudio

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StudioApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudioApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("studio_settings", 0) }
    val scope = rememberCoroutineScope()
    var sourceUri by remember { mutableStateOf<Uri?>(null) }
    var resultBytes by remember { mutableStateOf<ByteArray?>(null) }
    var prompt by remember { mutableStateOf("") }
    var endpoint by remember { mutableStateOf(prefs.getString("endpoint", "") ?: "") }
    var model by remember { mutableStateOf(prefs.getString("model", "gpt-image-1") ?: "gpt-image-1") }
    var apiKey by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("Internet") }
    var generateFromText by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Wybierz zdjęcie albo przełącz na tworzenie od zera. Skonfiguruj zgodne API w ustawieniach.") }
    var savedUri by remember { mutableStateOf<String?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        sourceUri = it
        resultBytes = null
        savedUri = null
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold(topBar = {
            TopAppBar(title = { Text("ALL AI PHOTO") }, actions = {
                IconButton(onClick = { showSettings = !showSettings }) {
                    Icon(Icons.Default.Settings, contentDescription = "Ustawienia")
                }
            })
        }) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("UNLIMITED STUDIO", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text("Edytuj zdjęcia lub twórz obrazy z opisu.", style = MaterialTheme.typography.bodyMedium)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !generateFromText, onClick = { generateFromText = false }, label = { Text("Edytuj zdjęcie") })
                    FilterChip(selected = generateFromText, onClick = { generateFromText = true }, label = { Text("Utwórz od zera") })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = mode == "Internet", onClick = { mode = "Internet" }, label = { Text("API internetowe") })
                    FilterChip(selected = mode == "Lokalny", onClick = { mode = "Lokalny" }, label = { Text("Serwer lokalny / LAN") })
                }

                if (!generateFromText) {
                    OutlinedButton(onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (sourceUri == null) "Wybierz zdjęcie" else "Zmień zdjęcie")
                    }
                    sourceUri?.let { AsyncImage(model = it, contentDescription = "Zdjęcie źródłowe", modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)) }
                }

                OutlinedTextField(
                    value = prompt, onValueChange = { prompt = it }, modifier = Modifier.fillMaxWidth(),
                    minLines = 3, label = { Text(if (generateFromText) "Opisz obraz do wygenerowania" else "Opisz dokładnie edycję") },
                    placeholder = { Text(if (generateFromText) "Np. realistyczny portret w świetle studyjnym…" else "Np. zmień ubranie na sportowe, zachowaj twarz i tło…") }
                )

                Button(
                    enabled = !busy && prompt.isNotBlank() && (generateFromText || sourceUri != null),
                    onClick = {
                        val base = endpoint.trim().trimEnd('/')
                        val selectedImage = sourceUri
                        if (base.isBlank()) {
                            status = "Otwórz Ustawienia i wpisz adres API zakończony zwykle na /v1."
                        } else if (mode == "Lokalny" && !base.startsWith("http://") && !base.startsWith("https://")) {
                            status = "Adres serwera musi zaczynać się od http:// lub https://."
                        } else {
                            busy = true
                            status = "Wysyłanie zadania do modelu…"
                            resultBytes = null
                            savedUri = null
                            scope.launch {
                                try {
                                    val bytes = if (generateFromText) {
                                        ImageApi.generate(base, apiKey.trim(), model.trim(), prompt.trim())
                                    } else {
                                        ImageApi.edit(context, base, apiKey.trim(), model.trim(), selectedImage!!, prompt.trim())
                                    }
                                    resultBytes = bytes
                                    status = "Gotowe. Sprawdź wynik poniżej i zapisz go w galerii."
                                } catch (e: Exception) {
                                    status = "Błąd: ${e.message ?: "Nie udało się wykonać zadania."}"
                                } finally { busy = false }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Default.AutoFixHigh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (busy) "Przetwarzanie…" else if (generateFromText) "Generuj obraz AI" else "Edytuj zdjęcie AI")
                }

                Text(status, style = MaterialTheme.typography.bodySmall)
                resultBytes?.let { bytes ->
                    HorizontalDivider()
                    Text("Wynik", style = MaterialTheme.typography.titleMedium)
                    AsyncImage(model = bytes, contentDescription = "Wygenerowany obraz", modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp))
                    Button(onClick = {
                        try {
                            savedUri = ImageSaver.save(context, bytes)
                            status = "Zapisano obraz w galerii: Pictures/ALL AI PHOTO"
                        } catch (e: Exception) {
                            status = "Błąd zapisu: ${e.message}"
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.SaveAlt, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (savedUri == null) "Zapisz w galerii" else "Zapisano w galerii")
                    }
                }

                if (showSettings) {
                    HorizontalDivider()
                    Text("Ustawienia silnika AI", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = endpoint, onValueChange = { endpoint = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("Adres API (np. https://…/v1)") }
                    )
                    OutlinedTextField(
                        value = model, onValueChange = { model = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("Nazwa modelu obrazów") }
                    )
                    OutlinedTextField(
                        value = apiKey, onValueChange = { apiKey = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("Klucz API") }, placeholder = { Text("Wklej klucz dostawcy") }
                    )
                    Button(onClick = {
                        prefs.edit().putString("endpoint", endpoint.trim()).putString("model", model.trim()).apply()
                        status = "Zapisano adres API i nazwę modelu. Klucz API pozostaje tylko w pamięci tej sesji."
                    }, modifier = Modifier.fillMaxWidth()) { Text("Zapisz ustawienia") }
                    Text(
                        "Tryb API internetowego łączy się z dostawcą przez HTTPS. Tryb serwera lokalnego/LAN łączy się z własnym serwerem modeli w sieci. To nie jest jeszcze wbudowany silnik offline działający samodzielnie na telefonie. Klucz API nie jest trwale zapisywany.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    "Obsługiwane są zgodne z OpenAI Images API endpointy /images/edits i /images/generations. Dostawca może wymagać własnego klucza, modelu i opłat.",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}
