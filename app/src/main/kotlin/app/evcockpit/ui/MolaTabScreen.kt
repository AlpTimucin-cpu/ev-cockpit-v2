package app.evcockpit.ui

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.foundation.LocalContext
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private const val MOLA_PACKAGE = "me.app.fermataX.auto.mola"
private const val MOLA_RELEASES_URL = "https://github.com/moris545454/mola-apk/releases"

@Composable
fun MolaTabScreen() {
    val context = LocalContext.current
    val packageManager = context.packageManager

    val installed = packageManager.getLaunchIntentForPackage(MOLA_PACKAGE) != null

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Mola Asistan",
            style = MaterialTheme.typography.headlineLarge
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Mola uygulaması kaynak kodunu içermez; mevcut APK üzerinden çalıştırılır.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Paket: $MOLA_PACKAGE",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Durum: ${if (installed) "Kurulu" else "Kurulu değil"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (installed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(32.dp))

        if (installed) {
            Button(
                onClick = {
                    val intent = packageManager.getLaunchIntentForPackage(MOLA_PACKAGE)
                    if (intent != null) {
                        context.startActivity(intent)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Mola'yı Aç")
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Button(
                    onClick = {
                        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(MOLA_RELEASES_URL))
                        context.startActivity(browserIntent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mola APK İndir (GitHub Releases)")
                }

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "İndirdikten sonra APK'yı kurun ve bu sekmeye tekrar dönün.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
