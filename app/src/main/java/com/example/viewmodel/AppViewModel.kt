package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.engine.Engine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface UIState {
    object Idle : UIState
    object Processing : UIState
    data class Success(val message: String) : UIState
    data class Error(val error: String) : UIState
}

class AppViewModel : ViewModel() {

    // --- Compression Screen State ---
    private val _compressSourceUri = MutableStateFlow<Uri?>(null)
    val compressSourceUri: StateFlow<Uri?> = _compressSourceUri.asStateFlow()

    private val _compressSourceName = MutableStateFlow("")
    val compressSourceName: StateFlow<String> = _compressSourceName.asStateFlow()

    private val _compressSourceSize = MutableStateFlow(0L)
    val compressSourceSize: StateFlow<Long> = _compressSourceSize.asStateFlow()

    private val _compressTargetSizeText = MutableStateFlow("200") // Default target size
    val compressTargetSizeText: StateFlow<String> = _compressTargetSizeText.asStateFlow()

    // Size unit: true for KB, false for MB
    private val _compressSizeUnitIsKb = MutableStateFlow(true)
    val compressSizeUnitIsKb: StateFlow<Boolean> = _compressSizeUnitIsKb.asStateFlow()

    private val _compressResultBytes = MutableStateFlow<ByteArray?>(null)
    val compressResultBytes: StateFlow<ByteArray?> = _compressResultBytes.asStateFlow()

    private val _compressState = MutableStateFlow<UIState>(UIState.Idle)
    val compressState: StateFlow<UIState> = _compressState.asStateFlow()

    private val _compressProgress = MutableStateFlow(0f)
    val compressProgress: StateFlow<Float> = _compressProgress.asStateFlow()

    private val _compressProgressMessage = MutableStateFlow("")
    val compressProgressMessage: StateFlow<String> = _compressProgressMessage.asStateFlow()


    // --- Conversion Screen State ---
    // true for JPG to PDF, false for PDF to JPG
    private val _isJpgToPdfDirection = MutableStateFlow(true)
    val isJpgToPdfDirection: StateFlow<Boolean> = _isJpgToPdfDirection.asStateFlow()

    private val _convertSourceUri = MutableStateFlow<Uri?>(null)
    val convertSourceUri: StateFlow<Uri?> = _convertSourceUri.asStateFlow()

    private val _convertSourceName = MutableStateFlow("")
    val convertSourceName: StateFlow<String> = _convertSourceName.asStateFlow()

    private val _convertSourceSize = MutableStateFlow(0L)
    val convertSourceSize: StateFlow<Long> = _convertSourceSize.asStateFlow()

    // For JPG to PDF, result is a single PDF Document byte array
    private val _convertPdfResultBytes = MutableStateFlow<ByteArray?>(null)
    val convertPdfResultBytes: StateFlow<ByteArray?> = _convertPdfResultBytes.asStateFlow()

    // For PDF to JPG, result is a list of page JPEG files
    private val _convertJpgResultList = MutableStateFlow<List<ByteArray>?>(null)
    val convertJpgResultList: StateFlow<List<ByteArray>?> = _convertJpgResultList.asStateFlow()

    private val _convertState = MutableStateFlow<UIState>(UIState.Idle)
    val convertState: StateFlow<UIState> = _convertState.asStateFlow()

    private val _convertProgress = MutableStateFlow(0f)
    val convertProgress: StateFlow<Float> = _convertProgress.asStateFlow()

    private val _convertProgressMessage = MutableStateFlow("")
    val convertProgressMessage: StateFlow<String> = _convertProgressMessage.asStateFlow()


    // --- Helper to resolve Uri details (Name / Size) ---
    fun setCompressSource(context: Context, uri: Uri) {
        _compressSourceUri.value = uri
        val details = getFileNameAndSize(context, uri)
        _compressSourceName.value = details.first
        _compressSourceSize.value = details.second
        _compressResultBytes.value = null
        _compressState.value = UIState.Idle
        _compressProgress.value = 0f
    }

    fun setConvertSource(context: Context, uri: Uri) {
        _convertSourceUri.value = uri
        val details = getFileNameAndSize(context, uri)
        _convertSourceName.value = details.first
        _convertSourceSize.value = details.second
        _convertPdfResultBytes.value = null
        _convertJpgResultList.value = null
        _convertState.value = UIState.Idle
        _convertProgress.value = 0f
    }

    fun setCompressTargetSizeText(text: String) {
        _compressTargetSizeText.value = text.filter { it.isDigit() }
    }

    fun setCompressSizeUnitIsKb(isKb: Boolean) {
        _compressSizeUnitIsKb.value = isKb
    }

    fun setConversionDirection(isJpgToPdf: Boolean) {
        _isJpgToPdfDirection.value = isJpgToPdf
        _convertSourceUri.value = null
        _convertSourceName.value = ""
        _convertSourceSize.value = 0L
        _convertPdfResultBytes.value = null
        _convertJpgResultList.value = null
        _convertState.value = UIState.Idle
        _convertProgress.value = 0f
    }


    // --- Core Operations ---

    fun runCompression(context: Context) {
        val uri = _compressSourceUri.value ?: run {
            _compressState.value = UIState.Error("No source file selected.")
            return
        }
        val name = _compressSourceName.value
        val isPdf = name.endsWith(".pdf", ignoreCase = true)
        
        val targetText = _compressTargetSizeText.value
        val targetValue = targetText.toLongOrNull()
        if (targetValue == null || targetValue <= 0) {
            _compressState.value = UIState.Error("Please enter a valid target size.")
            return
        }
        
        // Convert to KB
        val targetInKb = if (_compressSizeUnitIsKb.value) targetValue else targetValue * 1024

        _compressState.value = UIState.Processing
        _compressProgress.value = 0f
        _compressProgressMessage.value = "Starting offline compression..."

        viewModelScope.launch {
            try {
                val outputBytes = withContext(Dispatchers.IO) {
                    if (isPdf) {
                        Engine.compressPdfToTargetSize(context, uri, targetInKb) { prog ->
                            _compressProgress.value = prog
                            _compressProgressMessage.value = "Processing and rendering document pages (${(prog * 100).toInt()}%)..."
                        }
                    } else {
                        Engine.compressImageToTargetSize(context, uri, targetInKb) { prog ->
                            _compressProgress.value = prog
                            _compressProgressMessage.value = "Running multi-pass binary size search (${(prog * 100).toInt()}%)..."
                        }
                    }
                }

                if (outputBytes != null && outputBytes.isNotEmpty()) {
                    _compressResultBytes.value = outputBytes
                    val savedSize = formatBytesCount(outputBytes.size.toLong())
                    _compressState.value = UIState.Success("File optimized to $savedSize successfully!")
                } else {
                    _compressState.value = UIState.Error("Compression returned empty data. The file may be corrupt or secured.")
                }
            } catch (e: Exception) {
                _compressState.value = UIState.Error("Offline error during compression: ${e.localizedMessage}")
            }
        }
    }

    fun runConversion(context: Context) {
        val uri = _convertSourceUri.value ?: run {
            _convertState.value = UIState.Error("No source file selected.")
            return
        }
        val directionIsJpgToPdf = _isJpgToPdfDirection.value

        _convertState.value = UIState.Processing
        _convertProgress.value = 0.1f
        _convertProgressMessage.value = "Initiating converter engine..."

        viewModelScope.launch {
            try {
                if (directionIsJpgToPdf) {
                    val pdfBytes = withContext(Dispatchers.IO) {
                        Engine.convertJpgToPdf(context, uri) { prog ->
                            _convertProgress.value = prog
                            _convertProgressMessage.value = "Assembling PDF document layers (${(prog * 100).toInt()}%)..."
                        }
                    }
                    if (pdfBytes != null) {
                        _convertPdfResultBytes.value = pdfBytes
                        _convertState.value = UIState.Success("Converted safely to highly structured PDF!")
                    } else {
                        _convertState.value = UIState.Error("PDF compiler returned null.")
                    }
                } else {
                    val jpgList = withContext(Dispatchers.IO) {
                        Engine.convertPdfToJpg(context, uri) { prog ->
                            _convertProgress.value = prog
                            _convertProgressMessage.value = "Decompiling PDF pages to JPGs (${(prog * 100).toInt()}%)..."
                        }
                    }
                    if (jpgList != null && jpgList.isNotEmpty()) {
                        _convertJpgResultList.value = jpgList
                        _convertState.value = UIState.Success("Decompressed ${jpgList.size} elegant page images!")
                    } else {
                        _convertState.value = UIState.Error("PDF renderer was unable to extract pages.")
                    }
                }
            } catch (e: Exception) {
                _convertState.value = UIState.Error("Offline processing error: ${e.localizedMessage}")
            }
        }
    }

    // Resetting screen state
    fun resetCompressor() {
        _compressSourceUri.value = null
        _compressSourceName.value = ""
        _compressSourceSize.value = 0L
        _compressResultBytes.value = null
        _compressState.value = UIState.Idle
        _compressProgress.value = 0f
    }

    fun resetConverter() {
        _convertSourceUri.value = null
        _convertSourceName.value = ""
        _convertSourceSize.value = 0L
        _convertPdfResultBytes.value = null
        _convertJpgResultList.value = null
        _convertState.value = UIState.Idle
        _convertProgress.value = 0f
    }


    // --- File queries ---
    private fun getFileNameAndSize(context: Context, uri: Uri): Pair<String, Long> {
        var name = "unknown_file"
        var size = 0L
        
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex != -1) {
                        name = cursor.getString(nameIndex) ?: "Selected File"
                    }
                    if (sizeIndex != -1) {
                        size = cursor.getLong(sizeIndex)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        if (size == 0L) {
            try {
                context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                    size = afd.length
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        return Pair(name, size)
    }

    fun formatBytesCount(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB")
        val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
        val formattedValue = String.format("%.2f", bytes / Math.pow(1024.0, digitGroups.toDouble()))
        return "$formattedValue ${units[digitGroups]}"
    }
}
