package app.evcockpit.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun MockupScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Volkswagen ID.4 Cockpit",
            style = MaterialTheme.typography.headlineLarge,
            color = Color(0xFF00C853)
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
        Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Gösterge", style = MaterialTheme.typography.titleMedium)
                Text(text = "Hız: 0 km/h   Şarj: %52   Menzil: 180 km", style = MaterialTheme.typography.bodyMedium)
            }
        }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
        Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Rota Planlayıcı", style = MaterialTheme.typography.titleMedium)
                Text(text = "Duraklar: 2 • Varış SoC: %22", style = MaterialTheme.typography.bodyMedium)
            }
        }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
        Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "OBD2 Test", style = MaterialTheme.typography.titleMedium)
                Text(text = "ELM327: Bağlı değil", style = MaterialTheme.typography.bodyMedium)
            }
        }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
        Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Mola Asistan", style = MaterialTheme.typography.titleMedium)
                Text(text = "APK entegrasyonu aktif", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
