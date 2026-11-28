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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StudioApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudioApp() {
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var prompt by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("Internet") }
    var status by remember { mutableStateOf("Wybierz zdjęcie i opisz, co chcesz zmienić.") }
    var endpoint by remember { mutableStateOf("") }
    var apiKey by remember { mutableStateOf("") }
    var showSettings by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { imageUri = it }
    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold(topBar = {
            TopAppBar(title = { Text("ALL AI PHOTO") }, actions = {
                IconButton(onClick = { showSettings = !showSettings }) { Icon(Icons.Default.Settings, "Ustawienia") }
            })
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("UNLIMITED STUDIO", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text("Edytor zdjęć AI • interfejs polski", style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = mode == "Internet", onClick = { mode = "Internet" }, label = { Text("Modele online") })
                    FilterChip(selected = mode == "Lokalny", onClick = { mode = "Lokalny" }, label = { Text("Modele lokalne") })
                }
                OutlinedButton(onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.AddPhotoAlternate, null); Spacer(Modifier.width(8.dp)); Text("Wybierz zdjęcie")
                }
                imageUri?.let { AsyncImage(model = it, contentDescription = "Wybrane zdjęcie", modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp)) }
                OutlinedTextField(value = prompt, onValueChange = { prompt = it }, modifier = Modifier.fillMaxWidth(), minLines = 3, label = { Text("Co mam zmienić na zdjęciu?") }, placeholder = { Text("Np. zmień ubranie, tło lub oświetlenie…") })
                Button(onClick = {
                    status = when {
                        imageUri == null -> "Najpierw wybierz zdjęcie."
                        prompt.isBlank() -> "Wpisz opis edycji."
                        mode == "Lokalny" -> "Tryb lokalny: nie skonfigurowano jeszcze lokalnego silnika generowania. Sam interfejs nie wykonuje edycji AI."
                        endpoint.isBlank() -> "Dodaj adres zgodnego API modelu w Ustawieniach, aby uruchomić edycję online."
                        else -> "Połączenie z API nie jest jeszcze wdrożone. To wersja bazowa interfejsu."
                    }
                }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.AutoFixHigh, null); Spacer(Modifier.width(8.dp)); Text("Edytuj zdjęcie AI") }
                Text(status, style = MaterialTheme.typography.bodySmall)
                if (showSettings) {
                    HorizontalDivider()
                    Text("Konfiguracja modeli", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = endpoint, onValueChange = { endpoint = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Adres API zgodnego z OpenAI") }, placeholder = { Text("https://…/v1") })
                    OutlinedTextField(value = apiKey, onValueChange = { apiKey = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Klucz API (opcjonalny)") })
                    Text("Klucz jest przechowywany tylko w pamięci tej sesji. Nie wpisuj danych, którym nie ufasz.", style = MaterialTheme.typography.bodySmall)
                    Text("Silniki lokalne wymagają osobnego modelu i pamięci urządzenia; duże modele obrazu mogą przekraczać możliwości telefonu.", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(20.dp))
                Text("Wersja rozwojowa 0.1 • aplikacja nie wysyła zdjęć ani nie wykonuje jeszcze transformacji.", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
