package com.shadow.info.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shadow.info.model.LogLevel
import com.shadow.info.model.MainUiState
import com.shadow.info.ui.theme.NeonBlack
import com.shadow.info.ui.theme.NeonBorder
import com.shadow.info.ui.theme.NeonCard
import com.shadow.info.ui.theme.NeonCyan
import com.shadow.info.ui.theme.NeonGreen
import com.shadow.info.ui.theme.NeonTextPrimary
import com.shadow.info.ui.theme.NeonTextSecondary
import com.shadow.info.util.FirmwareHelper
import com.shadow.info.util.tr

@Composable
fun FindFirmwareScreen(
    uiState: MainUiState,
    onAddLog: (LogLevel, String) -> Unit
) {
    val context = LocalContext.current
    val isBn = uiState.isBangla
    val info = uiState.deviceInfo

    val brandPortal = FirmwareHelper.getBrandPortal(info)
    val exactBuildUrl = FirmwareHelper.getExactBuildSearchUrl(info)
    val secondaryArchive = FirmwareHelper.getSecondaryArchiveRoute(info)

    fun openUrl(url: String, label: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            onAddLog(LogLevel.INFO, "Opened $label: $url")
        } catch (e: Exception) {
            Toast.makeText(
                context,
                tr(isBn, "No browser found!", "কোনো ব্রাউজার পাওয়া যায়নি!"),
                Toast.LENGTH_SHORT
            ).show()
            onAddLog(LogLevel.ERROR, "Failed to open $label: ${e.message}")
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NeonCard(borderColor = NeonGreen) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(isBn, "FIND STOCK FIRMWARE / OTA", "স্টক ফার্মওয়্যার / OTA খুঁজুন"),
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = NeonBorder)

                FirmwareMetaRow(tr(isBn, "Brand / Model", "ব্র্যান্ড / মডেল"), "${info.manufacturer} ${info.model}")
                FirmwareMetaRow(tr(isBn, "Codename", "কোডনেম"), info.device)
                FirmwareMetaRow(tr(isBn, "Android OS", "Android ভার্সন"), "${info.androidVersion} (API ${info.sdkInt})")
                FirmwareMetaRow(tr(isBn, "Build Display", "বিল্ড নম্বর"), info.buildDisplay)
                FirmwareMetaRow(tr(isBn, "Incremental", "ইনক্রিমেন্টাল"), info.buildIncremental)
                FirmwareMetaRow(tr(isBn, "Security Patch", "সিকিউরিটি প্যাচ"), info.securityPatch)
                FirmwareMetaRow(tr(isBn, "Active Slot", "সক্রিয় স্লট"), uiState.currentSlot)

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { openUrl(brandPortal.url, "Brand Firmware Portal") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = NeonBlack)
                ) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBn) brandPortal.titleBn else brandPortal.titleEn,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { openUrl(exactBuildUrl, "Exact Build Firmware Search") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, NeonCyan)
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr(isBn, "SEARCH EXACT BUILD FIRMWARE", "সঠিক বিল্ড অনুযায়ী ফার্মওয়্যার খুঁজুন"),
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { openUrl(secondaryArchive.url, "Firmware Archive") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, NeonBorder)
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = tr(isBn, "ARCHIVE / INFO", "আর্কাইভ / তথ্য"),
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonGreen
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val summary = "${info.manufacturer} ${info.model} | Device: ${info.device} | Build: ${info.buildDisplay} | Incremental: ${info.buildIncremental} | Android ${info.androidVersion}"
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("Build Info", summary))
                            Toast.makeText(
                                context,
                                tr(isBn, "Build info copied!", "বিল্ড তথ্য কপি হয়েছে!"),
                                Toast.LENGTH_SHORT
                            ).show()
                            onAddLog(LogLevel.INFO, "Copied build info: $summary")
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, NeonBorder)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = NeonTextPrimary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = tr(isBn, "COPY BUILD", "বিল্ড কপি"),
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonTextPrimary
                        )
                    }
                }
            }
        }

        item {
            NeonCard {
                Text(
                    text = tr(isBn, "FIRMWARE & IMAGE VERIFICATION TIP", "ফার্মওয়্যার ও ইমেজ যাচাই নির্দেশনা"),
                    style = MaterialTheme.typography.titleSmall
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = NeonBorder)
                Text(
                    text = tr(
                        isBn,
                        "After downloading an official OTA package, use the Checker tab to inspect boot.img, init_boot.img, vendor_boot.img, or vendor.img headers, AVB signatures, and build fingerprints offline.",
                        "অফিশিয়াল OTA প্যাকেজ ডাউনলোড করার পর Checker ট্যাব দিয়ে অফলাইনেই boot.img, init_boot.img, vendor_boot.img বা vendor.img-এর হেডার, AVB সিগনেচার ও বিল্ড ফিঙ্গারপ্রিন্ট যাচাই করতে পারবেন।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonTextSecondary
                )
            }
        }
    }
}

@Composable
private fun FirmwareMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = NeonTextSecondary,
            modifier = Modifier.weight(0.38f)
        )
        Text(
            text = value.ifBlank { "N/A" },
            style = MaterialTheme.typography.bodySmall,
            color = NeonTextPrimary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.62f)
        )
    }
}
