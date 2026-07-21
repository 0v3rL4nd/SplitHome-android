package com.ambieni.splithome

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class ReceiptScannerActivity : AppCompatActivity() {

    private lateinit var cameraExecutor: ExecutorService
    private var imageCapture: ImageCapture? = null
    private lateinit var previewView: PreviewView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_receipt_scanner)

        previewView = findViewById(R.id.previewView)
        progressBar = findViewById(R.id.progressBar)
        val fabCapture = findViewById<FloatingActionButton>(R.id.fab_capture)

        cameraExecutor = Executors.newSingleThreadExecutor()

        startCamera()

        fabCapture.setOnClickListener { takePhoto() }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageCapture
                )
            } catch (exc: Exception) {
                Toast.makeText(this, "Errore avvio fotocamera", Toast.LENGTH_SHORT).show()
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        val imageCapture = imageCapture ?: return

        progressBar.visibility = View.VISIBLE

        imageCapture.takePicture(
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    processImage(image)
                }

                override fun onError(exception: ImageCaptureException) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(baseContext, "Errore scatto", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    @OptIn(ExperimentalGetImage::class)
    private fun processImage(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val total = extractTotal(visionText.text)
                    if (total != null) {
                        val resultIntent = Intent()
                        resultIntent.putExtra("TOTAL_AMOUNT", total)
                        
                        // Salviamo l'immagine su disco per passarla indietro
                        val imagePath = saveImageToDisk(imageProxy)
                        if (imagePath != null) {
                            resultIntent.putExtra("IMAGE_PATH", imagePath)
                        }

                        setResult(Activity.RESULT_OK, resultIntent)
                        finish()
                    } else {
                        Toast.makeText(this, "Totale non trovato, riprova", Toast.LENGTH_LONG).show()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Errore OCR", Toast.LENGTH_SHORT).show()
                }
                .addOnCompleteListener {
                    progressBar.visibility = View.GONE
                    imageProxy.close()
                }
        }
    }

    private fun saveImageToDisk(imageProxy: ImageProxy): String? {
        val bitmap = imageProxy.toBitmap()
        val file = java.io.File(getExternalFilesDir(null), "receipt_${System.currentTimeMillis()}.jpg")
        return try {
            java.io.FileOutputStream(file).use { out ->
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, out)
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun ImageProxy.toBitmap(): android.graphics.Bitmap {
        val buffer = planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        return android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }

    private fun extractTotal(text: String): Double? {
        // Logica semplice per cercare importi: cerca pattern come "TOTALE 12,34" o "EUR 12.34"
        val lines = text.lines()
        val regex = Regex("""(\d+[,.]\d{2})""")
        
        // Cerchiamo la riga che contiene parole chiave come "TOTALE" o "TOTAL"
        val totalLines = lines.filter { line ->
            line.contains("TOTALE", ignoreCase = true) || 
            line.contains("TOTAL", ignoreCase = true) ||
            line.contains("EUR", ignoreCase = true)
        }

        // Se troviamo righe con "TOTALE", cerchiamo il numero più grande in quelle righe o nelle righe adiacenti
        var possibleAmounts = mutableListOf<Double>()
        
        for (line in totalLines) {
            regex.find(line)?.value?.replace(",", ".")?.toDoubleOrNull()?.let {
                possibleAmounts.add(it)
            }
        }

        // Se non abbiamo trovato nulla con le parole chiave, proviamo a prendere il numero più grande in assoluto
        // (spesso il totale è l'ultimo o il più grande numero)
        if (possibleAmounts.isEmpty()) {
            regex.findAll(text).forEach { match ->
                match.value.replace(",", ".")?.toDoubleOrNull()?.let {
                    possibleAmounts.add(it)
                }
            }
        }

        return possibleAmounts.maxOrNull()
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}