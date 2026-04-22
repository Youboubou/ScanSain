package com.scansain.app

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

/**
 * Analyseur d'images qui détecte les QR codes en temps réel.
 *
 * ╔════════════════════════════════════════════════════════════════╗
 * ║  IMPORTANT : ML Kit Barcode Scanning (version "bundled")       ║
 * ║  fonctionne 100% EN LOCAL sur le téléphone.                    ║
 * ║  Le modèle de détection est embarqué dans l'APK.               ║
 * ║  AUCUNE image n'est envoyée à Google ou à un serveur.          ║
 * ╚════════════════════════════════════════════════════════════════╝
 *
 * @param onQrCodeDetected Callback appelé avec le contenu du QR code détecté.
 *   N'est appelé qu'une seule fois par détection (évite les doublons).
 */
class QrCodeAnalyzer(
    private val onQrCodeDetected: (String) -> Unit
) : ImageAnalysis.Analyzer {

    // Configure ML Kit pour ne chercher QUE les QR codes (plus rapide)
    private val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_QR_CODE,
                Barcode.FORMAT_AZTEC,
                Barcode.FORMAT_DATA_MATRIX
            )
            .build()
    )

    // Évite de déclencher le callback 50 fois pour le même QR code
    private var lastDetectedValue: String? = null

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        scanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                val firstBarcode = barcodes.firstOrNull()
                val value = firstBarcode?.rawValue

                if (value != null && value != lastDetectedValue) {
                    lastDetectedValue = value
                    onQrCodeDetected(value)
                }
            }
            .addOnCompleteListener {
                // IMPORTANT : toujours fermer l'ImageProxy pour libérer le buffer caméra
                imageProxy.close()
            }
    }

    /**
     * Réinitialise la détection pour pouvoir scanner un nouveau QR code.
     * À appeler quand l'utilisateur ferme le dialogue de résultat.
     */
    fun reset() {
        lastDetectedValue = null
    }
}
