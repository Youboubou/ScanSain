package com.scansain.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors

/**
 * Écran principal du scanner QR.
 *
 * Affiche la prévisualisation caméra avec un cadre central de visée.
 * Quand un QR code est détecté, affiche un dialogue avec :
 * - le contenu brut du QR code
 * - un bouton "Copier" pour le presse-papier
 * - un bouton "Ouvrir" si c'est un lien (avec demande de confirmation)
 * - un bouton "Scanner à nouveau"
 */
@Composable
fun ScannerScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Contenu du QR code détecté (null = pas encore détecté)
    var detectedContent by remember { mutableStateOf<String?>(null) }

    // Référence vers l'analyseur pour pouvoir le reset
    val analyzer = remember {
        QrCodeAnalyzer { content ->
            detectedContent = content
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // ═══ PRÉVISUALISATION CAMÉRA ═══
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)

                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()

                    // Configuration de la prévisualisation
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }

                    // Configuration de l'analyse d'image (QR scanning)
                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also {
                            it.setAnalyzer(Executors.newSingleThreadExecutor(), analyzer)
                        }

                    // Caméra arrière
                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageAnalysis
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // ═══ CADRE DE VISÉE ═══
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Cadre central
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .border(3.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            )
        }

        // ═══ INDICATION EN BAS ═══
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Place un QR code dans le cadre",
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .background(
                        Color.Black.copy(alpha = 0.5f),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            )
        }

        // ═══ TITRE EN HAUT ═══
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(top = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(
                        Color.Black.copy(alpha = 0.5f),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Icon(
                    Icons.Filled.QrCodeScanner,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "ScanSain",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // ═══ DIALOGUE DE RÉSULTAT ═══
    if (detectedContent != null) {
        QrResultDialog(
            content = detectedContent!!,
            onDismiss = {
                detectedContent = null
                analyzer.reset()
            },
            onOpenLink = { url ->
                // Ouvre le lien dans le navigateur par défaut
                // (pas dans notre app — on n'a pas Internet)
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                detectedContent = null
                analyzer.reset()
            },
            onCopy = { text ->
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("QR Code", text))
                Toast.makeText(context, "Copié dans le presse-papier", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

/**
 * Dialogue qui affiche le contenu du QR code détecté.
 *
 * Détecte automatiquement si le contenu est un lien (http/https)
 * et propose le bouton "Ouvrir dans le navigateur" le cas échéant.
 */
@Composable
private fun QrResultDialog(
    content: String,
    onDismiss: () -> Unit,
    onOpenLink: (String) -> Unit,
    onCopy: (String) -> Unit
) {
    val isUrl = content.startsWith("http://") || content.startsWith("https://")

    // État de confirmation avant ouverture
    var showConfirmation by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Filled.QrCodeScanner,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = if (isUrl) "Lien détecté" else "QR Code détecté",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                // Contenu du QR code
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = content,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp),
                        maxLines = 10,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Bouton copier
                OutlinedButton(
                    onClick = { onCopy(content) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Copier")
                }

                // Bouton ouvrir (seulement si c'est un lien)
                if (isUrl) {
                    Spacer(Modifier.height(8.dp))

                    if (!showConfirmation) {
                        Button(
                            onClick = { showConfirmation = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Ouvrir dans le navigateur")
                        }
                    } else {
                        // Demande de confirmation avant d'ouvrir le lien
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Tu vas quitter ScanSain et ouvrir ce lien dans ton navigateur. Continuer ?",
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { showConfirmation = false },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Non")
                                    }
                                    Button(
                                        onClick = { onOpenLink(content) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Oui, ouvrir")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Scanner à nouveau")
            }
        }
    )
}
