package io.github.jqssun.airplay.ui

import android.content.ComponentName
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.jqssun.airplay.R

/** Opens the exported Fire OS receiver; Windows + K uses the system's Miracast stack. */
@Composable
internal fun WindowsMirroringControls(enabled: Boolean, onReceiverOpened: () -> Unit) {
    val context = LocalContext.current
    var unavailable by remember { mutableStateOf(false) }
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            enabled = enabled,
            modifier = Modifier.dpadFocus(),
            onClick = {
                val intent = Intent().setComponent(ComponentName(
                    "com.amazon.cast.sink", "com.amazon.cast.sink.DisplayMirroringSinkActivity"
                )).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                // Never stop AirPlay when the receiver cannot be opened.
                if (context.packageManager.resolveActivity(intent, 0) == null) {
                    unavailable = true
                } else {
                    val opened = runCatching { context.startActivity(intent) }.isSuccess
                    if (opened) onReceiverOpened() else unavailable = true
                }
            }
        ) { Text(stringResource(R.string.ptv_windows_button)) }
        Text(
            text = stringResource(if (enabled) R.string.ptv_windows_hint else R.string.ptv_windows_busy),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
    }
    if (unavailable) {
        AlertDialog(
            onDismissRequest = { unavailable = false },
            title = { Text(stringResource(R.string.ptv_windows_unavailable_title)) },
            text = { Text(stringResource(R.string.ptv_windows_unavailable)) },
            confirmButton = {
                TextButton(onClick = { unavailable = false }, modifier = Modifier.dpadFocus()) {
                    Text(stringResource(R.string.btn_ok))
                }
            }
        )
    }
}
