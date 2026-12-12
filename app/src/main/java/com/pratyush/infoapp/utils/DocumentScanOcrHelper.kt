package com.pratyush.infoapp.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.documentscanner.GmsDocumentScanner
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class OcrResult(
    val text: String?,
    val hadError: Boolean = false
)

object DocumentScanOcrHelper {

    private const val MAX_OCR_IMAGE_DIMENSION = 2048
    private const val MAX_PDF_OCR_PAGES = 10
    private const val MAX_PDF_OCR_DIMENSION = 1600
    private const val STAGING_DIR_NAME = "scan_staging"
    private const val STALE_THRESHOLD_MS = 60 * 60 * 1000L

    fun createScannerClient(): GmsDocumentScanner {
        val options = GmsDocumentScannerOptions.Builder()
            .setGalleryImportAllowed(true)
            .setPageLimit(20)
            .setResultFormats(
                GmsDocumentScannerOptions.RESULT_FORMAT_PDF,
                GmsDocumentScannerOptions.RESULT_FORMAT_JPEG
            )
            .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
            .build()
        return GmsDocumentScanning.getClient(options)
    }

    suspend fun stageUriToCache(
        context: Context,
        sourceUri: Uri,
        extension: String
    ): Uri? = withContext(Dispatchers.IO) {
        runCatching {
            val stagingDir = File(context.cacheDir, STAGING_DIR_NAME).apply { mkdirs() }
            val target = File(stagingDir, "staged_${UUID.randomUUID()}.$extension")
            val opened = if (sourceUri.scheme == "file") {
                File(sourceUri.path.orEmpty()).inputStream()
            } else {
                context.contentResolver.openInputStream(sourceUri)
            }
            opened?.use { input ->
                target.outputStream().use { output ->
                    input.copyTo(output)
                }
                Uri.fromFile(target)
            }
        }.getOrNull()
    }

    suspend fun cleanupStaleStagingFiles(context: Context) = withContext(Dispatchers.IO) {
        runCatching {
            val stagingDir = File(context.cacheDir, STAGING_DIR_NAME)
            if (!stagingDir.exists()) return@runCatching
            val cutoff = System.currentTimeMillis() - STALE_THRESHOLD_MS
            stagingDir.listFiles()?.forEach { file ->
                if (file.lastModified() < cutoff) {
                    file.delete()
                }
            }
        }
    }

    suspend fun extractTextFromImages(
        context: Context,
        imageUris: List<Uri>
    ): OcrResult = withContext(Dispatchers.IO) {
        if (imageUris.isEmpty()) return@withContext OcrResult(text = null)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val pageTexts = mutableListOf<String>()
        var hadError = false

        try {
            for (uri in imageUris) {
                val bitmap = decodeSampledBitmap(context, uri, MAX_OCR_IMAGE_DIMENSION)
                if (bitmap == null) {
                    hadError = true
                    continue
                }
                try {
                    val result = recognizer.process(InputImage.fromBitmap(bitmap, 0)).await()
                    val text = result.text.trim()
                    if (text.isNotEmpty()) {
                        pageTexts.add(text)
                    }
                } catch (_: Exception) {
                    hadError = true
                } finally {
                    bitmap.recycle()
                }
            }
        } finally {
            runCatching { recognizer.close() }
        }

        val combined = formatRecognizedPages(pageTexts)
        OcrResult(text = combined.ifBlank { null }, hadError = hadError)
    }

    suspend fun extractTextFromPdf(
        context: Context,
        pdfUri: Uri
    ): OcrResult = withContext(Dispatchers.IO) {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val pageTexts = mutableListOf<String>()
        var hadError = false

        try {
            val pfd = if (pdfUri.scheme == "file") {
                ParcelFileDescriptor.open(
                    File(pdfUri.path.orEmpty()),
                    ParcelFileDescriptor.MODE_READ_ONLY
                )
            } else {
                context.contentResolver.openFileDescriptor(pdfUri, "r")
            }

            if (pfd == null) {
                return@withContext OcrResult(text = null, hadError = true)
            }

            pfd.use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    val count = renderer.pageCount.coerceAtMost(MAX_PDF_OCR_PAGES)
                    for (pageIndex in 0 until count) {
                        var bitmap: Bitmap? = null
                        try {
                            renderer.openPage(pageIndex).use { page ->
                                val scale = minOf(
                                    1f,
                                    MAX_PDF_OCR_DIMENSION.toFloat() / maxOf(page.width, page.height).coerceAtLeast(1)
                                )
                                val width = (page.width * scale).toInt().coerceAtLeast(1)
                                val height = (page.height * scale).toInt().coerceAtLeast(1)
                                bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                                    eraseColor(Color.WHITE)
                                }
                                page.render(bitmap!!, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            }
                            val result = recognizer.process(InputImage.fromBitmap(bitmap!!, 0)).await()
                            val text = result.text.trim()
                            if (text.isNotEmpty()) {
                                pageTexts.add(text)
                            }
                        } catch (_: Exception) {
                            hadError = true
                        } finally {
                            bitmap?.recycle()
                        }
                    }
                }
            }
        } catch (_: Exception) {
            hadError = true
        } finally {
            runCatching { recognizer.close() }
        }

        val combined = formatRecognizedPages(pageTexts)
        OcrResult(text = combined.ifBlank { null }, hadError = hadError)
    }

    internal fun formatRecognizedPages(pageTexts: List<String>): String {
        val cleaned = pageTexts.map { it.trim() }.filter { it.isNotEmpty() }
        return when (cleaned.size) {
            0 -> ""
            1 -> cleaned.first()
            else -> cleaned.mapIndexed { index, text ->
                "--- Page ${index + 1} ---\n$text"
            }.joinToString(separator = "\n\n")
        }
    }

    private fun decodeSampledBitmap(
        context: Context,
        uri: Uri,
        maxDimension: Int
    ): Bitmap? {
        return runCatching {
            val boundsOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            openUriStream(context, uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }
            val rawWidth = boundsOptions.outWidth
            val rawHeight = boundsOptions.outHeight
            if (rawWidth <= 0 || rawHeight <= 0) return null

            var sampleSize = 1
            while (rawWidth / sampleSize > maxDimension || rawHeight / sampleSize > maxDimension) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            openUriStream(context, uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            }
        }.getOrNull()
    }

    private fun openUriStream(context: Context, uri: Uri) =
        if (uri.scheme == "file") {
            File(uri.path.orEmpty()).inputStream()
        } else {
            context.contentResolver.openInputStream(uri)
        }

    private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result ->
            if (cont.isActive) cont.resume(result)
        }
        addOnFailureListener { exception ->
            if (cont.isActive) cont.resumeWithException(exception)
        }
        addOnCanceledListener {
            if (cont.isActive) cont.cancel()
        }
    }
}
