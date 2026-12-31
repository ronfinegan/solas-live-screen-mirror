package io.github.jqssun.airplay.ui

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Environment
import android.widget.VideoView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import io.github.jqssun.airplay.R
import io.github.jqssun.airplay.capture.CaptureTransferServer
import io.github.jqssun.airplay.viewmodel.MainViewModel
import androidx.compose.ui.viewinterop.AndroidView
import java.io.File

@Composable
fun CapturesScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val address by viewModel.networkAddress.collectAsState()
    val noNetworkMessage = stringResource(R.string.captures_no_network)
    val captureFailedMessage = stringResource(R.string.capture_failed)
    val shareTitle = stringResource(R.string.captures_share)
    fun files(): List<File> = listOf(Environment.DIRECTORY_PICTURES, Environment.DIRECTORY_MOVIES)
        .flatMap { folder -> context.getExternalFilesDir(folder)?.listFiles()?.toList().orEmpty() }
        .filter { it.isFile && it.name.startsWith("FireMirror_") && it.extension in setOf("png", "mp4") }
        .sortedByDescending { it.lastModified() }

    var captures by remember { mutableStateOf(files()) }
    var toDelete by remember { mutableStateOf<File?>(null) }
    var toPreview by remember { mutableStateOf<File?>(null) }
    var transfer by remember { mutableStateOf<CaptureTransferServer?>(null) }
    var transferFile by remember { mutableStateOf<File?>(null) }
    var transferError by remember { mutableStateOf<String?>(null) }
    DisposableEffect(transfer) { onDispose { transfer?.close() } }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 36.dp, vertical = 24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.captures_title), style = MaterialTheme.typography.headlineMedium)
            FilledTonalButton(onClick = { captures = files() }, modifier = Modifier.dpadFocus()) {
                Text(stringResource(R.string.captures_refresh))
            }
        }
        Spacer(Modifier.height(20.dp))
        if (captures.isEmpty()) {
            Text(
                stringResource(R.string.captures_empty),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            LazyColumn {
                items(captures, key = { it.absolutePath }) { file ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(if (file.extension == "mp4") Icons.Default.Movie else Icons.Default.Photo, null)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(file.name, style = MaterialTheme.typography.titleMedium)
                            Text("${file.length() / 1024} KB", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = { toPreview = file }, modifier = Modifier.dpadFocus()) {
                            Text(stringResource(R.string.captures_preview))
                        }
                        TextButton(onClick = {
                            if (address == null) {
                                transferError = noNetworkMessage
                            } else {
                                runCatching { CaptureTransferServer(file, address!!) }
                                    .onSuccess { transferFile = file; transfer = it }
                                    .onFailure { transferError = it.message ?: captureFailedMessage }
                            }
                        }, modifier = Modifier.dpadFocus()) {
                            Text(stringResource(R.string.captures_download))
                        }
                        TextButton(onClick = {
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                            val mime = if (file.extension == "mp4") "video/mp4" else "image/png"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = mime
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, shareTitle))
                        }, modifier = Modifier.dpadFocus()) {
                            Text(stringResource(R.string.captures_share))
                        }
                        TextButton(onClick = { toDelete = file }, modifier = Modifier.dpadFocus()) {
                            Icon(Icons.Default.Delete, null)
                            Text(stringResource(R.string.captures_delete))
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }

    toPreview?.let { file ->
        CapturePreview(file = file, onClose = { toPreview = null })
    }

    transfer?.let { server ->
        AlertDialog(
            onDismissRequest = { transfer = null },
            title = { Text(stringResource(R.string.captures_download_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(transferFile?.name ?: "Screen Mirror capture")
                    Text(stringResource(R.string.captures_download_hint))
                    Text(server.url, color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleMedium)
                }
            },
            confirmButton = {
                TextButton(onClick = { transfer = null }, modifier = Modifier.dpadFocus()) {
                    Text(stringResource(R.string.captures_cancel))
                }
            }
        )
    }

    transferError?.let { error ->
        AlertDialog(
            onDismissRequest = { transferError = null },
            title = { Text(stringResource(R.string.capture_failed)) },
            text = { Text(error) },
            confirmButton = {
                TextButton(onClick = { transferError = null }, modifier = Modifier.dpadFocus()) {
                    Text(stringResource(R.string.btn_ok))
                }
            }
        )
    }

    toDelete?.let { file ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text(stringResource(R.string.captures_delete_title)) },
            text = { Text(stringResource(R.string.captures_delete_message, file.name)) },
            confirmButton = {
                TextButton(onClick = {
                    file.delete()
                    captures = files()
                    toDelete = null
                }, modifier = Modifier.dpadFocus()) { Text(stringResource(R.string.captures_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }, modifier = Modifier.dpadFocus()) {
                    Text(stringResource(R.string.captures_cancel))
                }
            }
        )
    }
}

@Composable
private fun CapturePreview(file: File, onClose: () -> Unit) {
    var video by remember(file) { mutableStateOf<VideoView?>(null) }
    DisposableEffect(file) { onDispose { video?.stopPlayback() } }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(file.name) },
        text = {
            if (file.extension == "png") {
                val bitmap = remember(file) { BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() }
                if (bitmap != null) {
                    Image(bitmap, null, modifier = Modifier.fillMaxWidth().height(360.dp))
                } else {
                    Text(stringResource(R.string.capture_failed))
                }
            } else {
                Column {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setVideoPath(file.absolutePath)
                                setOnPreparedListener { start() }
                                video = this
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(360.dp)
                    )
                    TextButton(onClick = {
                        video?.let { if (it.isPlaying) it.pause() else it.start() }
                    }, modifier = Modifier.dpadFocus()) {
                        Text(stringResource(R.string.captures_play_pause))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose, modifier = Modifier.dpadFocus()) {
                Text(stringResource(R.string.captures_close))
            }
        }
    )
}
