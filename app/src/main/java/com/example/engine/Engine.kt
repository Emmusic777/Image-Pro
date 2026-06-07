package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import java.io.ByteArrayOutputStream

object Engine {

    /**
     * Compresses an image (JPEG/PNG) to fit strictly below or near a custom target size in KB.
     * Uses binary search to select the highest acceptable quality, and scales down resolution if necessary.
     */
    fun compressImageToTargetSize(
        context: Context,
        imageUri: Uri,
        targetSizeKb: Long,
        onProgress: (Float) -> Unit
    ): ByteArray? {
        val contentResolver = context.contentResolver
        var inputStream = contentResolver.openInputStream(imageUri) ?: return null
        
        // First check dimensions to avoid OutOfMemory errors on ultra high-res images
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeStream(inputStream, null, options)
        inputStream.close()

        val maxWidth = 3000
        val maxHeight = 3000
        var sampleSize = 1
        while (options.outWidth / sampleSize > maxWidth || options.outHeight / sampleSize > maxHeight) {
            sampleSize *= 2
        }

        inputStream = contentResolver.openInputStream(imageUri) ?: return null
        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
        }
        val originalBitmap = BitmapFactory.decodeStream(inputStream, null, decodeOptions)
        inputStream.close()
        
        var bitmap = originalBitmap ?: return null
        val targetBytes = targetSizeKb * 1024
        
        var scale = 1.0f
        var attempts = 0
        val maxAttempts = 6
        
        while (attempts < maxAttempts) {
            onProgress(0.1f + (attempts.toFloat() / maxAttempts) * 0.8f)
            
            val scaledBitmap = if (scale == 1.0f) {
                bitmap
            } else {
                val w = (bitmap.width * scale).toInt().coerceAtLeast(1)
                val h = (bitmap.height * scale).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(bitmap, w, h, true)
            }
            
            // Binary search to find optimal compression quality
            var lowQuality = 1
            var highQuality = 100
            var bestQuality = 75
            var bestData: ByteArray? = null
            
            while (lowQuality <= highQuality) {
                val midQuality = (lowQuality + highQuality) / 2
                val tempStream = ByteArrayOutputStream()
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, midQuality, tempStream)
                val data = tempStream.toByteArray()
                
                if (data.size <= targetBytes) {
                    bestQuality = midQuality
                    bestData = data
                    lowQuality = midQuality + 1 // try higher quality
                } else {
                    highQuality = midQuality - 1 // must compress more
                }
            }
            
            if (bestData != null) {
                if (scaledBitmap != bitmap) {
                    scaledBitmap.recycle()
                }
                bitmap.recycle()
                onProgress(1.0f)
                return bestData
            }
            
            // If even quality 1 was too large, scale down the bitmap resolution and try again
            scale *= 0.70f
            if (scaledBitmap != bitmap) {
                scaledBitmap.recycle()
            }
            attempts++
        }
        
        // Absolute fallback: extreme compression on the smallest version
        val fallbackStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 10, fallbackStream)
        bitmap.recycle()
        onProgress(1.0f)
        return fallbackStream.toByteArray()
    }

    /**
     * Compresses a PDF file to fit strictly below or near a custom target size in KB.
     * Renders each page into a high-fidelity white-canvas Bitmap, optimizes compression per-page,
     * and compiles back into a native multi-page PdfDocument.
     */
    fun compressPdfToTargetSize(
        context: Context,
        pdfUri: Uri,
        targetSizeKb: Long,
        onProgress: (Float) -> Unit
    ): ByteArray? {
        val contentResolver = context.contentResolver
        val parcelFileDescriptor = contentResolver.openFileDescriptor(pdfUri, "r") ?: return null
        
        val pdfRenderer = try {
            PdfRenderer(parcelFileDescriptor)
        } catch (e: Exception) {
            parcelFileDescriptor.close()
            return null
        }
        
        val pageCount = pdfRenderer.pageCount
        if (pageCount == 0) {
            pdfRenderer.close()
            parcelFileDescriptor.close()
            return null
        }
        
        val totalTargetBytes = targetSizeKb * 1024
        // Allocate space per page (at least 20KB budget to maintain essential legibility)
        val targetBytesPerPage = (totalTargetBytes / pageCount).coerceAtLeast(20480)
        val outputPdf = PdfDocument()
        
        try {
            for (i in 0 until pageCount) {
                onProgress((i.toFloat() / pageCount) * 0.9f)
                val page = pdfRenderer.openPage(i)
                
                // Render Page at double size for crisp legibility
                val w = page.width * 2
                val h = page.height * 2
                val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                canvas.drawColor(Color.WHITE)
                
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                
                // Scale / compress binary search to fit allocated page budget
                var scale = 1.0f
                var compressedPageBytes: ByteArray? = null
                var attempts = 0
                val maxAttempts = 5
                
                while (attempts < maxAttempts && compressedPageBytes == null) {
                    val scaledBitmap = if (scale == 1.0f) {
                        bitmap
                    } else {
                        val sw = (bitmap.width * scale).toInt().coerceAtLeast(1)
                        val sh = (bitmap.height * scale).toInt().coerceAtLeast(1)
                        Bitmap.createScaledBitmap(bitmap, sw, sh, true)
                    }
                    
                    var lowQ = 1
                    var highQ = 90
                    var bestData: ByteArray? = null
                    
                    while (lowQ <= highQ) {
                        val midQ = (lowQ + highQ) / 2
                        val tempStream = ByteArrayOutputStream()
                        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, midQ, tempStream)
                        val data = tempStream.toByteArray()
                        
                        if (data.size <= targetBytesPerPage) {
                            bestData = data
                            lowQ = midQ + 1
                        } else {
                            highQ = midQ - 1
                        }
                    }
                    
                    if (bestData != null) {
                        compressedPageBytes = bestData
                    } else {
                        scale *= 0.70f
                    }
                    if (scaledBitmap != bitmap) {
                        scaledBitmap.recycle()
                    }
                    attempts++
                }
                
                val finalPageBytes = compressedPageBytes ?: run {
                    val stream = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 15, stream)
                    stream.toByteArray()
                }
                bitmap.recycle()
                
                // Write compressed image onto new PDF Document Page
                val compressedBitmap = BitmapFactory.decodeByteArray(finalPageBytes, 0, finalPageBytes.size)
                val pageInfo = PdfDocument.PageInfo.Builder(page.width, page.height, i).create()
                val pdfPage = outputPdf.startPage(pageInfo)
                
                val pdfCanvas = pdfPage.canvas
                val destRect = Rect(0, 0, page.width, page.height)
                pdfCanvas.drawBitmap(compressedBitmap, null, destRect, null)
                
                outputPdf.finishPage(pdfPage)
                compressedBitmap.recycle()
            }
        } catch (e: Exception) {
            outputPdf.close()
            pdfRenderer.close()
            parcelFileDescriptor.close()
            return null
        }
        
        pdfRenderer.close()
        parcelFileDescriptor.close()
        
        val finalStream = ByteArrayOutputStream()
        outputPdf.writeTo(finalStream)
        outputPdf.close()
        
        onProgress(1.0f)
        return finalStream.toByteArray()
    }

    /**
     * Converts a single image to a standard PDF document containing the visual.
     */
    fun convertJpgToPdf(
        context: Context,
        imageUri: Uri,
        onProgress: (Float) -> Unit
    ): ByteArray? {
        val contentResolver = context.contentResolver
        val inputStream = contentResolver.openInputStream(imageUri) ?: return null
        
        // Set standard safe decode options
        val options = BitmapFactory.Options().apply {
            inSampleSize = 1
        }
        val bitmap = BitmapFactory.decodeStream(inputStream, null, options)
        inputStream.close()
        if (bitmap == null) return null
        
        onProgress(0.5f)
        
        val outputPdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, 0).create()
        val page = outputPdf.startPage(pageInfo)
        
        val canvas = page.canvas
        canvas.drawBitmap(bitmap, 0f, 0f, null)
        outputPdf.finishPage(page)
        
        val finalStream = ByteArrayOutputStream()
        outputPdf.writeTo(finalStream)
        outputPdf.close()
        bitmap.recycle()
        
        onProgress(1.0f)
        return finalStream.toByteArray()
    }

    /**
     * Converts all pages of a PDF into discrete JPEG visual byte arrays.
     */
    fun convertPdfToJpg(
        context: Context,
        pdfUri: Uri,
        onProgress: (Float) -> Unit
    ): List<ByteArray>? {
        val contentResolver = context.contentResolver
        val parcelFileDescriptor = contentResolver.openFileDescriptor(pdfUri, "r") ?: return null
        
        val pdfRenderer = try {
            PdfRenderer(parcelFileDescriptor)
        } catch (e: java.lang.Exception) {
            parcelFileDescriptor.close()
            return null
        }
        
        val pageCount = pdfRenderer.pageCount
        if (pageCount == 0) {
            pdfRenderer.close()
            parcelFileDescriptor.close()
            return null
        }
        
        val pageByteArrays = mutableListOf<ByteArray>()
        
        try {
            for (i in 0 until pageCount) {
                onProgress((i.toFloat() / pageCount) * 0.9f)
                val page = pdfRenderer.openPage(i)
                
                // Render at high double-size clarity (e.g. standard A4 is ~600x800, so render at 1200x1600)
                val w = page.width * 2
                val h = page.height * 2
                val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                canvas.drawColor(Color.WHITE)
                
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                
                val tempStream = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, tempStream)
                pageByteArrays.add(tempStream.toByteArray())
                bitmap.recycle()
            }
        } catch (e: Exception) {
            pdfRenderer.close()
            parcelFileDescriptor.close()
            return null
        }
        
        pdfRenderer.close()
        parcelFileDescriptor.close()
        onProgress(1.0f)
        return pageByteArrays
    }
}
