package com.shadow.info.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.shadow.info.model.LogLevel
import com.shadow.info.model.MainUiState
import com.shadow.info.ui.theme.NeonBlack
import com.shadow.info.ui.theme.NeonBorder
import com.shadow.info.ui.theme.NeonCard
import com.shadow.info.ui.theme.NeonCyan
import com.shadow.info.ui.theme.NeonGreen
import com.shadow.info.ui.theme.NeonSurfaceVariant
import com.shadow.info.ui.theme.NeonTextPrimary
import com.shadow.info.ui.theme.NeonTextSecondary
import com.shadow.info.util.tr

@Composable
fun ToolsScreen(
    uiState: MainUiState,
    onAddLog: (LogLevel, String) -> Unit
) {
    val context = LocalContext.current
    val isBn = uiState.isBangla

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = tr(
                    isBn,
                    "// OFFICIAL ANDROID RESOURCES (${uiState.resources.size})",
                    "// অফিশিয়াল অ্যান্ড্রয়েড রিসোর্স (${uiState.resources.size})"
                ),
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tr(
                    isBn,
                    "Official documentation & Google developer tools",
                    "গুগলের অফিশিয়াল ডকুমেন্টেশন ও ডেভেলপার রিসোর্স"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = NeonTextSecondary
            )
        }

        items(uiState.resources, key = { it.id }) { res ->
            NeonCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Build, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = res.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonGreen
                        )
                    }
                    Box(
                        modifier = Modifier
                            .border(1.dp, NeonCyan, RoundedCornerShape(4.dp))
                            .background(NeonSurfaceVariant, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = res.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = NeonBorder)

                Text(
                    text = "${tr(isBn, "Source:", "উৎস:")} ${res.source}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonTextPrimary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(res.url))
                            context.startActivity(intent)
                            onAddLog(LogLevel.INFO, "Opened resource: ${res.name}")
                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                tr(isBn, "No browser found!", "কোনো ব্রাউজার পাওয়া যায়নি!"),
                                Toast.LENGTH_SHORT
                            ).show()
                            onAddLog(LogLevel.ERROR, "Failed to open URL: ${e.message}")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = NeonBlack)
                ) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr(isBn, "OPEN OFFICIAL PAGE", "অফিশিয়াল পেজ দেখুন"),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
