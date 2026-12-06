package com.shadow.info.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shadow.info.data.DeviceInfoCollector
import com.shadow.info.data.ImageCheckerParser
import com.shadow.info.data.ToolsRepository
import com.shadow.info.model.LogEntry
import com.shadow.info.model.LogLevel
import com.shadow.info.model.MainUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val deviceInfoCollector = DeviceInfoCollector(application)
    private val imageCheckerParser = ImageCheckerParser(application)
    private val toolsRepository = ToolsRepository(application)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val logIdCounter = AtomicLong(1L)
    private val timeFormatter = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)
    private var autoRefreshJob: Job? = null

    init {
        addLog(LogLevel.INFO, "Device Info (Play Store Edition) initialized.")
        refreshAllInitial()
    }

    private fun refreshAllInitial() {
        viewModelScope.launch {
            loadResources()
            val slot = detectCurrentSlot()
            _uiState.update { it.copy(currentSlot = slot) }
            refreshDeviceInfo(silent = false)
        }
    }

    @SuppressLint("PrivateApi")
    private fun detectCurrentSlot(): String {
        return try {
            val clazz = Class.forName("android.os.SystemProperties")
            val method = clazz.getMethod("get", String::class.java, String::class.java)
            val slot = (method.invoke(null, "ro.boot.slot_suffix", "") as? String).orEmpty().trim()
            if (slot.isNotBlank()) slot else "Non-A/B"
        } catch (_: Throwable) {
            "Non-A/B"
        }
    }

    fun addLog(level: LogLevel, message: String) {
        val entry = LogEntry(
            id = logIdCounter.getAndIncrement(),
            timestamp = timeFormatter.format(Date()),
            level = level,
            message = message
        )
        _uiState.update { state ->
            val updated = (state.logs + entry).takeLast(500)
            state.copy(logs = updated)
        }
    }

    fun clearLogs() {
        _uiState.update { it.copy(logs = emptyList()) }
        addLog(LogLevel.INFO, "Console logs cleared.")
    }

    fun getLogsAsText(): String {
        return _uiState.value.logs.joinToString("\n") { entry ->
            "[${entry.timestamp}] [${entry.level.name}] ${entry.message}"
        }
    }

    fun toggleLanguage(isBangla: Boolean) {
        _uiState.update { it.copy(isBangla = isBangla) }
        addLog(
            LogLevel.INFO,
            if (isBangla) "Language switched to Bangla (বাংলা)." else "Language switched to English."
        )
    }

    fun toggleAutoRefresh(enabled: Boolean) {
        _uiState.update { it.copy(autoRefreshEnabled = enabled) }
        autoRefreshJob?.cancel()
        if (enabled) {
            addLog(LogLevel.INFO, "Auto-refresh enabled (5s interval).")
            autoRefreshJob = viewModelScope.launch {
                while (isActive) {
                    delay(5000L)
                    refreshDeviceInfo(silent = true)
                }
            }
        } else {
            addLog(LogLevel.INFO, "Auto-refresh disabled.")
        }
    }

    fun refreshDeviceInfo(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) {
                _uiState.update { it.copy(isLoadingDeviceInfo = true) }
            }
            try {
                val report = withContext(Dispatchers.IO) {
                    deviceInfoCollector.collect()
                }
                _uiState.update {
                    it.copy(
                        deviceInfo = report,
                        isLoadingDeviceInfo = false
                    )
                }
                if (!silent) {
                    addLog(
                        LogLevel.SUCCESS,
                        "Device info loaded (${report.manufacturer} ${report.model}, Android ${report.androidVersion})."
                    )
                }
            } catch (e: Throwable) {
                _uiState.update { it.copy(isLoadingDeviceInfo = false) }
                addLog(LogLevel.ERROR, "Device info error: ${e.message}")
            }
        }
    }

    private fun loadResources() {
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = toolsRepository.loadResources()
            _uiState.update { it.copy(resources = loaded) }
            addLog(LogLevel.INFO, "Loaded ${loaded.size} official resources.")
        }
    }

    fun checkImage(uri: Uri) {
        if (_uiState.value.isCheckingImage) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isCheckingImage = true,
                    imageCheckError = null
                )
            }
            addLog(LogLevel.INFO, "Analyzing image URI: $uri")
            try {
                val parsed = withContext(Dispatchers.IO) {
                    imageCheckerParser.parse(uri)
                }
                _uiState.update {
                    it.copy(
                        isCheckingImage = false,
                        imageCheckResult = parsed,
                        imageCheckError = null
                    )
                }
                addLog(
                    LogLevel.SUCCESS,
                    "Image checked: ${parsed.fileName} -> ${parsed.roleSummaryEn}"
                )
            } catch (e: Throwable) {
                val errMsg = e.message ?: "Failed to parse image file."
                _uiState.update {
                    it.copy(
                        isCheckingImage = false,
                        imageCheckError = errMsg
                    )
                }
                addLog(LogLevel.ERROR, "Image check failed: $errMsg")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        autoRefreshJob?.cancel()
    }
}
