package com.win.emulator

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WinEmulatorApp(filesDir) }
    }
}

private data class DeviceProfile(
    val model: String,
    val android: String,
    val abis: String,
    val cores: Int,
    val totalRamMb: Long,
    val freeRamMb: Long,
    val freeStorageGb: Double
)

private fun deviceProfile(context: android.content.Context): DeviceProfile {
    val memory = android.app.ActivityManager.MemoryInfo()
    (context.getSystemService(android.content.Context.ACTIVITY_SERVICE) as android.app.ActivityManager)
        .getMemoryInfo(memory)
    val storage = StatFs(Environment.getDataDirectory().path)
    return DeviceProfile(
        Build.MANUFACTURER + " " + Build.MODEL,
        "Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")",
        Build.SUPPORTED_ABIS.joinToString(),
        Runtime.getRuntime().availableProcessors(),
        memory.totalMem / 1_048_576,
        memory.availMem / 1_048_576,
        storage.availableBytes.toDouble() / 1_073_741_824.0
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WinEmulatorApp(filesDir: File) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val device = remember { deviceProfile(context) }
    var machineName by remember { mutableStateOf("My Windows PC") }
    var isoUri by remember { mutableStateOf<Uri?>(null) }
    var isoLabel by remember { mutableStateOf("No ISO selected") }
    var cpu by remember { mutableFloatStateOf(2f) }
    var ram by remember { mutableFloatStateOf(2f) }
    var disk by remember { mutableFloatStateOf(64f) }
    var status by remember { mutableStateOf("Create a machine profile to get started.") }

    val isoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            isoUri = uri
            isoLabel = uri.lastPathSegment ?: "Windows ISO selected"
            status = "ISO selected. Save your machine configuration."
        }
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold(topBar = { TopAppBar(title = { Text("WIN Emulator") }) }) { insets ->
            Column(
                Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Your Windows PC", style = MaterialTheme.typography.headlineMedium)
                Text("Build a persistent virtual machine on your phone.")
                OutlinedTextField(
                    value = machineName,
                    onValueChange = { machineName = it },
                    label = { Text("Machine name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Windows installer", style = MaterialTheme.typography.titleMedium)
                        Text(isoLabel)
                        Button(onClick = {
                            isoPicker.launch(arrayOf("application/x-iso9660-image", "application/octet-stream", "*/*"))
                        }) { Text("Select ISO from storage") }
                    }
                }
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Virtual hardware", style = MaterialTheme.typography.titleMedium)
                        Text("Guest CPU cores: " + cpu.toInt())
                        Slider(value = cpu, onValueChange = { cpu = it }, valueRange = 1f..device.cores.coerceAtLeast(1).toFloat())
                        Text("Guest RAM: " + ram.toInt() + " GB")
                        Slider(value = ram, onValueChange = { ram = it }, valueRange = 1f..(device.totalRamMb / 1024f).coerceAtLeast(1f))
                        Text("Virtual disk: " + disk.toInt() + " GB")
                        Slider(value = disk, onValueChange = { disk = it }, valueRange = 16f..256f)
                        Text("Planned emulated platform: QEMU + UEFI, configurable chipset, display, audio and NAT networking.")
                    }
                }
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("Detected phone specifications", style = MaterialTheme.typography.titleMedium)
                        SpecRow("Device", device.model)
                        SpecRow("Android", device.android)
                        SpecRow("CPU architecture", device.abis)
                        SpecRow("Available CPU cores", device.cores.toString())
                        SpecRow("Total RAM", device.totalRamMb.toString() + " MB")
                        SpecRow("Available RAM", device.freeRamMb.toString() + " MB")
                        SpecRow("Free internal storage", String.format(Locale.US, "%.1f GB", device.freeStorageGb))
                    }
                }
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val safeName = machineName.trim().ifBlank { "Windows" }
                            .replace(Regex("[^A-Za-z0-9_-]"), "_")
                        val folder = File(filesDir, "machines/" + safeName).apply { mkdirs() }
                        val config = listOf(
                            "name=" + machineName,
                            "cpuCores=" + cpu.toInt(),
                            "ramGb=" + ram.toInt(),
                            "diskGb=" + disk.toInt(),
                            "isoUri=" + (isoUri?.toString() ?: "")
                        ).joinToString("\n")
                        File(folder, "machine.properties").writeText(config)
                        status = if (isoUri == null) {
                            "Machine profile saved. Select a Windows ISO next."
                        } else {
                            "Machine profile and ISO reference saved. QEMU engine integration is the next milestone."
                        }
                    }
                ) { Text("Save machine") }
                Text(status, color = MaterialTheme.colorScheme.secondary)
                Text(
                    "Important: this is the Android frontend foundation. Windows will not boot until the native QEMU engine and UEFI firmware are integrated.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
