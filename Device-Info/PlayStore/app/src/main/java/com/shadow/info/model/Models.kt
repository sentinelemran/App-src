package com.shadow.info.model

enum class LogLevel {
    INFO,
    SUCCESS,
    WARN,
    ERROR,
    CMD
}

data class LogEntry(
    val id: Long,
    val timestamp: String,
    val level: LogLevel,
    val message: String
)

data class ToolResource(
    val id: String,
    val name: String,
    val source: String,
    val category: String,
    val url: String
)

enum class ImageRootStatus {
    STOCK,
    PATCHED,
    UNKNOWN,
    NOT_APPLICABLE
}

data class SparseImageInfo(
    val majorVersion: Int,
    val minorVersion: Int,
    val blockSize: Long,
    val totalBlocks: Long,
    val totalChunks: Long,
    val uncompressedSizeBytes: Long
)

data class ImageCheckResult(
    val fileName: String = "",
    val fileSizeBytes: Long = 0L,
    val imageType: String = "",
    val roleSummaryEn: String = "",
    val roleSummaryBn: String = "",
    val magic: String = "",
    val avbSigned: Boolean = false,
    val detectedBrand: String? = null,
    val detectedModel: String? = null,
    val detectedDevice: String? = null,
    val detectedFingerprint: String? = null,
    val dtbModel: String? = null,
    val dtbCompatible: String? = null,
    val ramdiskClues: List<String> = emptyList(),
    val avbProperties: Map<String, String> = emptyMap(),
    val headerVersion: Long? = null,
    val pageSize: Long? = null,
    val kernelSize: Long? = null,
    val kernelOffset: Long? = null,
    val ramdiskSize: Long? = null,
    val ramdiskOffset: Long? = null,
    val dtbSize: Long? = null,
    val signatureSize: Long? = null,
    val osVersion: String? = null,
    val securityPatch: String? = null,
    val cmdline: String? = null,
    val filesystemType: String? = null,
    val sparseInfo: SparseImageInfo? = null,
    val vendorProperties: Map<String, String> = emptyMap(),
    val kernelCompression: String? = null,
    val ramdiskCompression: String? = null,
    val linuxKernelVersion: String? = null,
    val rootStatus: ImageRootStatus = ImageRootStatus.NOT_APPLICABLE,
    val detectedMarkers: List<String> = emptyList(),
    val warningsEn: List<String> = emptyList(),
    val warningsBn: List<String> = emptyList(),
    val formattedReport: String = ""
)

data class DeviceInfoReport(
    val manufacturer: String = "",
    val model: String = "",
    val brand: String = "",
    val device: String = "",
    val product: String = "",
    val hardware: String = "",
    val board: String = "",
    val socInfo: String = "",
    val androidVersion: String = "",
    val sdkInt: Int = 0,
    val securityPatch: String = "",
    val buildId: String = "",
    val buildDisplay: String = "",
    val buildIncremental: String = "",
    val buildType: String = "",
    val bootloader: String = "",
    val radioVersion: String = "",
    val kernelVersion: String = "",
    val uptime: String = "",
    val activeSlot: String = "",
    val verifiedBootState: String = "",
    val fingerprint: String = "",
    val cpuAbis: String = "",
    val cpuCores: Int = 0,
    val cpuFreqRange: String = "",
    val glEsVersion: String = "",
    val totalRamBytes: Long = 0L,
    val availableRamBytes: Long = 0L,
    val swapTotalBytes: Long = 0L,
    val swapFreeBytes: Long = 0L,
    val totalStorageBytes: Long = 0L,
    val freeStorageBytes: Long = 0L,
    val rootStorageTotalBytes: Long = 0L,
    val rootStorageFreeBytes: Long = 0L,
    val batteryLevel: Int = 0,
    val batteryStatus: String = "",
    val batteryHealth: String = "",
    val batteryTempCelsius: Float = 0f,
    val batteryVoltageMv: Int = 0,
    val batteryCurrentMa: Int = 0,
    val batteryTech: String = "",
    val batteryPlugged: String = "",
    val displayResolution: String = "",
    val displayDensityDpi: Int = 0,
    val displayDensityBucket: String = "",
    val displayRefreshRateHz: Float = 0f,
    val displaySupportedRates: String = "",
    val displayHdrSupport: String = "",
    val camerasSummary: List<String> = emptyList(),
    val networkStatus: String = "",
    val networkInterface: String = "",
    val networkIps: String = "",
    val networkDns: String = "",
    val networkBandwidth: String = "",
    val sensorCount: Int = 0,
    val sensorNames: List<String> = emptyList(),
    val formattedTextReport: String = ""
)

data class MainUiState(
    val isBangla: Boolean = false,
    val autoRefreshEnabled: Boolean = false,
    val deviceInfo: DeviceInfoReport = DeviceInfoReport(),
    val isLoadingDeviceInfo: Boolean = true,
    val currentSlot: String = "Checking...",
    val isCheckingImage: Boolean = false,
    val imageCheckResult: ImageCheckResult? = null,
    val imageCheckError: String? = null,
    val logs: List<LogEntry> = emptyList(),
    val resources: List<ToolResource> = emptyList()
)
