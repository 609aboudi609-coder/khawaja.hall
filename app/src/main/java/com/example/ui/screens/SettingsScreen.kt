package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.DeviceCategory
import com.example.data.local.DeviceEntity
import com.example.ui.KhawajaUiState
import com.example.ui.KhawajaViewModel
import com.example.ui.components.DevicePhotoImage
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonBusy
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.SteelBlue
import com.example.ui.theme.SteelContainer
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceSlate
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tabular
import com.example.util.Formatters
import com.example.util.LocalImageStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: KhawajaUiState,
    viewModel: KhawajaViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var psRate by remember { mutableStateOf(uiState.settings.playstationRateSyp.toString()) }
    var wheelRate by remember { mutableStateOf(uiState.settings.wheelRateSyp.toString()) }
    var foosballRate by remember { mutableStateOf(uiState.settings.foosballRateSyp.toString()) }
    var billiardsRate by remember { mutableStateOf(uiState.settings.billiardsRateSyp.toString()) }
    var minBillingText by remember { mutableStateOf(uiState.settings.minBillingMinutes.toString()) }
    var roundingStep by remember { mutableLongStateOf(uiState.settings.roundingStepSyp) }
    var soundEnabled by remember { mutableStateOf(uiState.settings.soundEnabled) }

    LaunchedEffect(uiState.settings) {
        psRate = uiState.settings.playstationRateSyp.toString()
        wheelRate = uiState.settings.wheelRateSyp.toString()
        foosballRate = uiState.settings.foosballRateSyp.toString()
        billiardsRate = uiState.settings.billiardsRateSyp.toString()
        minBillingText = uiState.settings.minBillingMinutes.toString()
        roundingStep = uiState.settings.roundingStepSyp
        soundEnabled = uiState.settings.soundEnabled
    }

    var editingDevice by remember { mutableStateOf<DeviceEntity?>(null) }
    var showAddDevice by remember { mutableStateOf(false) }
    var photoTargetDeviceId by remember { mutableStateOf<Long?>(null) }
    var backupStatus by remember { mutableStateOf<String?>(null) }

    // Zero-permission gallery picker specifically for changing any device photo from Settings
    val devicePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val targetId = photoTargetDeviceId
        if (uri != null && targetId != null) {
            scope.launch {
                val savedPath = LocalImageStore.saveImageFromUri(context, uri, prefix = "device")
                if (savedPath != null) {
                    viewModel.updateDeviceImage(targetId, savedPath)
                }
            }
        }
        photoTargetDeviceId = null
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = viewModel.exportBackupJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                }.onSuccess {
                    backupStatus = "تم تصدير النسخة الاحتياطية مع جميع الصور المخصصة بنجاح"
                }.onFailure {
                    backupStatus = "تعذر تصدير النسخة: ${it.message}"
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                            ?: error("تعذر قراءة الملف")
                    }
                }.onSuccess { json ->
                    viewModel.importBackupJson(json)
                    backupStatus = "جارٍ استعادة البيانات والصور..."
                }.onFailure {
                    backupStatus = "تعذر قراءة الملف: ${it.message}"
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("الإعدادات والأسعار والصور", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(
                    text = "إدارة تسعيرة الساعة بالليرة السورية، وتخصيص صور الأجهزة، والنسخ الاحتياطي",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }

        // Hourly Rates Card
        item {
            Surface(
                color = SurfaceSlate,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionHeader(title = "أسعار الساعة (ل.س)")
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = psRate,
                            onValueChange = { psRate = it.filter(Char::isDigit) },
                            label = { Text("بلايستيشن") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = wheelRate,
                            onValueChange = { wheelRate = it.filter(Char::isDigit) },
                            label = { Text("عجلة القيادة") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = foosballRate,
                            onValueChange = { foosballRate = it.filter(Char::isDigit) },
                            label = { Text("الفيشة") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = billiardsRate,
                            onValueChange = { billiardsRate = it.filter(Char::isDigit) },
                            label = { Text("البلياردو") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                        )
                    }

                    OutlinedTextField(
                        value = minBillingText,
                        onValueChange = { minBillingText = it.filter(Char::isDigit) },
                        label = { Text("الحد الأدنى لاحتساب الوقت (بالدقائق)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text("تقريب الفاتورة النهائية", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1L to "بدون تقريب", 500L to "أقرب 500 ل.س", 1000L to "أقرب 1,000 ل.س").forEach { (step, label) ->
                            FilterChip(
                                selected = roundingStep == step,
                                onClick = { roundingStep = step },
                                label = { Text(label) },
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, tint = SteelBlue)
                            Text("التنبيه الصوتي قبل الانتهاء وعند الانتهاء", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                        Switch(checked = soundEnabled, onCheckedChange = { soundEnabled = it })
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.testSoundAlert() },
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("تجربة الصوت")
                        }
                        Button(
                            onClick = {
                                viewModel.saveSettings(
                                    uiState.settings.copy(
                                        playstationRateSyp = psRate.toLongOrNull() ?: uiState.settings.playstationRateSyp,
                                        wheelRateSyp = wheelRate.toLongOrNull() ?: uiState.settings.wheelRateSyp,
                                        foosballRateSyp = foosballRate.toLongOrNull() ?: uiState.settings.foosballRateSyp,
                                        billiardsRateSyp = billiardsRate.toLongOrNull() ?: uiState.settings.billiardsRateSyp,
                                        minBillingMinutes = (minBillingText.toIntOrNull() ?: 15).coerceAtLeast(1),
                                        roundingStepSyp = roundingStep,
                                        soundEnabled = soundEnabled,
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldReady,
                                contentColor = Color(0xFF041F17),
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_settings_button"),
                        ) {
                            Icon(Icons.Rounded.Save, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("حفظ الإعدادات")
                        }
                    }
                }
            }
        }

        // Device Management & Custom Photo Picker
        item {
            SectionHeader(
                title = "أجهزة الصالة وتخصيص صورها (${uiState.devices.size})",
                trailing = {
                    Button(
                        onClick = { showAddDevice = true },
                        colors = ButtonDefaults.buttonColors(containerColor = SteelContainer, contentColor = SteelBlue),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(40.dp),
                    ) {
                        Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("إضافة جهاز", style = MaterialTheme.typography.labelMedium)
                    }
                },
            )
        }

        items(uiState.devices, key = { it.id }) { device ->
            Surface(
                color = SurfaceSlate,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Device Photo Thumbnail (tap to pick a custom photo!)
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                photoTargetDeviceId = device.id
                                devicePhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                    ) {
                        DevicePhotoImage(
                            category = device.category,
                            customImagePath = device.imagePath,
                            contentDescription = device.name,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(device.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(
                            text = "${DeviceCategory.labelAr(device.category)} • ${Formatters.formatSyp(uiState.settings.rateForCategory(device.category))}/س",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = TextSecondary,
                        )
                        if (!device.imagePath.isNullOrBlank()) {
                            Text(
                                text = "صورة مخصصة • استعادة الافتراضية",
                                style = MaterialTheme.typography.labelSmall,
                                color = SteelBlue,
                                modifier = Modifier.clickable { viewModel.updateDeviceImage(device.id, null) },
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            photoTargetDeviceId = device.id
                            devicePhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    ) {
                        Icon(Icons.Outlined.AddPhotoAlternate, "تغيير الصورة", tint = SteelBlue, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = { editingDevice = device }) {
                        Icon(Icons.Outlined.Edit, "تعديل", tint = TextSecondary, modifier = Modifier.size(19.dp))
                    }
                    IconButton(onClick = { viewModel.deleteDevice(device.id) }) {
                        Icon(Icons.Outlined.Delete, "حذف", tint = CrimsonBusy, modifier = Modifier.size(19.dp))
                    }
                }
            }
        }

        // JSON Backup & Restore (now includes embedded Base64 photos!)
        item {
            Surface(
                color = SurfaceSlate,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionHeader(title = "النسخ الاحتياطي المحلي (JSON)")
                    Text(
                        text = "يحفظ جميع بيانات الصالة والصور المخصصة المرفوعة محلياً دون الحاجة للإنترنت.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    if (backupStatus != null) {
                        Text(backupStatus!!, style = MaterialTheme.typography.labelMedium, color = EmeraldReady)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                exportLauncher.launch("khawaja_backup_${Formatters.todayDateKey()}.json")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = BgObsidian),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_backup_button"),
                        ) {
                            Icon(Icons.Rounded.Backup, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تصدير JSON")
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            border = BorderStroke(1.dp, BorderSubtle),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_backup_button"),
                        ) {
                            Icon(Icons.Rounded.Restore, null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("استعادة JSON", color = TextPrimary)
                        }
                    }
                }
            }
        }
    }

    if (showAddDevice || editingDevice != null) {
        DeviceEditDialog(
            initial = editingDevice,
            onDismiss = {
                showAddDevice = false
                editingDevice = null
            },
            onSave = { name, cat, imgPath ->
                viewModel.saveDevice(editingDevice?.id, name, cat, imgPath)
                showAddDevice = false
                editingDevice = null
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DeviceEditDialog(
    initial: DeviceEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, imagePath: String?) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: DeviceCategory.PLAYSTATION) }
    var imagePath by remember { mutableStateOf(initial?.imagePath) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = LocalImageStore.saveImageFromUri(context, uri, prefix = "device")
                if (saved != null) imagePath = saved
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = { Text(if (initial == null) "إضافة جهاز أو طاولة" else "تعديل الجهاز") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                ) {
                    DevicePhotoImage(
                        category = category,
                        customImagePath = imagePath,
                        contentDescription = name,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("الاسم الظاهر في الخريطة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("فئة الجهاز", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DeviceCategory.all.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(DeviceCategory.labelAr(cat)) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Outlined.AddPhotoAlternate, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("رفع صورة")
                    }
                    if (!imagePath.isNullOrBlank()) {
                        TextButton(onClick = { imagePath = null }) { Text("الافتراضية") }
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
        confirmButton = {
            Button(onClick = { onSave(name, category, imagePath) }, enabled = name.isNotBlank()) {
                Text("حفظ")
            }
        },
    )
}
