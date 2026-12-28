package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.BuffetCategory
import com.example.data.local.BuffetItemEntity
import com.example.ui.KhawajaUiState
import com.example.ui.KhawajaViewModel
import com.example.ui.components.EmptyStatePanel
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonBusy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.SteelBlue
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceSlate
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrice
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletTournament
import com.example.ui.theme.tabular
import com.example.util.Formatters
import com.example.util.LocalImageStore
import kotlinx.coroutines.launch
import java.io.File

private fun buffetCategoryVisuals(category: String): Triple<ImageVector, Color, Color> = when (category) {
    BuffetCategory.HOT_DRINKS -> Triple(Icons.Outlined.Coffee, Color(0xFFF59E0B), Color(0xFF451A03))
    BuffetCategory.COLD_DRINKS -> Triple(Icons.Outlined.LocalDrink, Color(0xFF38BDF8), Color(0xFF082F49))
    BuffetCategory.SNACKS -> Triple(Icons.Outlined.Fastfood, Color(0xFF10B981), Color(0xFF064E3B))
    else -> Triple(Icons.Outlined.Inventory2, VioletTournament, Color(0xFF2E1065))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuffetScreen(
    uiState: KhawajaUiState,
    viewModel: KhawajaViewModel,
    modifier: Modifier = Modifier,
) {
    var selectedCategory by remember { mutableStateOf("ALL") }
    var targetSessionId by remember { mutableStateOf<Long?>(null) }
    var editingItem by remember { mutableStateOf<BuffetItemEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val effectiveTargetSessionId = remember(targetSessionId, uiState.activeSessions) {
        if (uiState.activeSessions.any { it.id == targetSessionId }) targetSessionId
        else uiState.activeSessions.firstOrNull()?.id
    }

    val filteredItems = remember(uiState.buffetItems, selectedCategory) {
        if (selectedCategory == "ALL") uiState.buffetItems
        else uiState.buffetItems.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0E131D), BgObsidian))
            ),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header with prominent "إضافة منتج جديد" CTA
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "المقصف والمشتريات",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = "أضف منتجات بصورها واطلبها مباشرة لحساب أي جهاز",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = BgObsidian,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("add_buffet_item_button"),
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("إضافة منتج جديد", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                }
            }
        }

        // Active Device Target Selector for 1-Tap Attach
        item {
            Surface(
                color = SurfaceSlate,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "الجهاز المستهدف للطلب السريع:",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                    )
                    if (uiState.activeSessions.isEmpty()) {
                        Text(
                            text = "لا توجد جلسات مفتوحة الآن. افتح جلسة من خريطة الصالة للطلب المباشر.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberWarn,
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            uiState.activeSessions.forEach { session ->
                                val devName = uiState.devices.find { it.id == session.deviceId }?.name ?: "جهاز"
                                val isSelected = session.id == effectiveTargetSessionId
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { targetSessionId = session.id },
                                    label = { Text("$devName • ${session.customerName}", maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldContainer,
                                        selectedLabelColor = EmeraldReady,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedCategory == "ALL",
                    onClick = { selectedCategory = "ALL" },
                    label = { Text("الكل (${uiState.buffetItems.size})") },
                )
                BuffetCategory.all.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(BuffetCategory.labelAr(cat)) },
                    )
                }
            }
        }

        if (filteredItems.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Outlined.LocalCafe,
                    title = "لا توجد منتجات في هذا التصنيف",
                    description = "اضغط «إضافة منتج جديد» لإدخال اسم المنتج وسعره بالليرة السورية وصورته.",
                )
            }
        } else {
            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val columns = when {
                        maxWidth >= 820.dp -> 4
                        maxWidth >= 560.dp -> 3
                        else -> 2
                    }
                    val rows = filteredItems.chunked(columns)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                rowItems.forEach { item ->
                                    BuffetProductCard(
                                        item = item,
                                        canAttach = effectiveTargetSessionId != null && item.isAvailable,
                                        onAttach = {
                                            effectiveTargetSessionId?.let { sid ->
                                                viewModel.addOrderToSession(sid, item, 1)
                                            }
                                        },
                                        onEdit = { editingItem = item },
                                        onDelete = { viewModel.deleteBuffetItem(item.id) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                repeat(columns - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog || editingItem != null) {
        BuffetItemEditorDialog(
            initial = editingItem,
            onDismiss = {
                showAddDialog = false
                editingItem = null
            },
            onSave = { name, cat, price, imagePath ->
                viewModel.saveBuffetItem(editingItem?.id, name, cat, price, imagePath)
                showAddDialog = false
                editingItem = null
            },
            onDelete = editingItem?.let { item ->
                {
                    viewModel.deleteBuffetItem(item.id)
                    editingItem = null
                }
            },
        )
    }
}

@Composable
private fun BuffetProductCard(
    item: BuffetItemEntity,
    canAttach: Boolean,
    onAttach: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (icon, accent, darkGlow) = buffetCategoryVisuals(item.category)
    val customFile = remember(item.imagePath) {
        item.imagePath?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
    }

    Surface(
        color = SurfaceSlate,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier
            .shadow(10.dp, RoundedCornerShape(16.dp), ambientColor = Color.Black, spotColor = Color.Black),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Large Photo or Luxury Dark Gradient Category Icon Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .background(
                        Brush.verticalGradient(listOf(darkGlow.copy(alpha = 0.85f), SurfaceSlate))
                    ),
            ) {
                if (customFile != null) {
                    AsyncImage(
                        model = customFile,
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Transparent,
                                        SurfaceSlate,
                                    )
                                )
                            )
                    )
                } else {
                    // Luxury dark gradient category card with large crisp icon
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(accent.copy(alpha = 0.28f), accent.copy(alpha = 0.08f))
                                    )
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = item.name,
                                tint = accent,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }
                }

                // Subtle Edit & Delete quick icons (full 48dp touch targets)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp),
                ) {
                    IconButton(onClick = onEdit) {
                        Surface(
                            color = Color(0xAA0B0D11),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "تعديل",
                                tint = TextPrice,
                                modifier = Modifier.padding(6.dp).size(15.dp),
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(2.dp),
                ) {
                    Surface(
                        color = Color(0xAA0B0D11),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "حذف",
                            tint = CrimsonBusy,
                            modifier = Modifier.padding(6.dp).size(15.dp),
                        )
                    }
                }
            }

            // Product Details & 1-Tap Order Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 11.dp, end = 11.dp, bottom = 11.dp, top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = BuffetCategory.labelAr(item.category),
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    maxLines = 1,
                )
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (item.isAvailable) TextPrimary else TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = Formatters.formatSyp(item.priceSyp),
                    style = MaterialTheme.typography.labelLarge.tabular().copy(fontWeight = FontWeight.Bold),
                    color = TextPrice,
                    maxLines = 1,
                )
                Spacer(Modifier.height(4.dp))
                Surface(
                    onClick = { if (canAttach) onAttach() else onEdit() },
                    color = if (canAttach) Color.White else Color(0xFF1F2735),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (canAttach) Icons.Rounded.AddShoppingCart else Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = if (canAttach) BgObsidian else TextSecondary,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (canAttach) "طلب للجهاز" else "تعديل",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (canAttach) BgObsidian else TextSecondary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BuffetItemEditorDialog(
    initial: BuffetItemEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, priceSyp: Long, imagePath: String?) -> Unit,
    onDelete: (() -> Unit)?,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: BuffetCategory.COLD_DRINKS) }
    var priceText by remember { mutableStateOf(initial?.priceSyp?.toString() ?: "") }
    var imagePath by remember { mutableStateOf(initial?.imagePath) }
    var isProcessingPhoto by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            isProcessingPhoto = true
            scope.launch {
                val saved = LocalImageStore.saveImageFromUri(context, uri, prefix = "buffet")
                if (saved != null) imagePath = saved
                isProcessingPhoto = false
            }
        }
    }

    val (catIcon, catAccent, catGlow) = buffetCategoryVisuals(category)
    val previewFile = remember(imagePath) {
        imagePath?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = { Text(if (initial == null) "إضافة منتج جديد" else "تعديل المنتج") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Live Image Preview & Zero-Permission Photo Picker
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.verticalGradient(listOf(catGlow, SurfaceSlate)))
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (previewFile != null) {
                        AsyncImage(
                            model = previewFile,
                            contentDescription = "معاينة صورة المنتج",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        IconButton(
                            onClick = { imagePath = null },
                            modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
                        ) {
                            Surface(color = Color(0xCC0B0D11), shape = CircleShape) {
                                Icon(Icons.Rounded.Close, "إزالة الصورة", tint = Color.White, modifier = Modifier.padding(5.dp).size(16.dp))
                            }
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(catIcon, null, tint = catAccent, modifier = Modifier.size(38.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Outlined.AddPhotoAlternate, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (isProcessingPhoto) "جارٍ تجهيز الصورة..." else "اضغط لرفع صورة من الهاتف (اختياري)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم المنتج") },
                    placeholder = { Text("مثال: مشروب طاقة / قهوة إسبريسو") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter(Char::isDigit) },
                    label = { Text("السعر بالليرة السورية (ل.س)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("التصنيف", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BuffetCategory.all.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(BuffetCategory.labelAr(cat)) },
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Outlined.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (previewFile == null) "اختيار صورة من المعرض" else "تغيير الصورة")
                }
            }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.Delete, "حذف المنتج", tint = CrimsonBusy)
                    }
                }
                TextButton(onClick = onDismiss) { Text("إلغاء") }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, category, priceText.toLongOrNull() ?: 0L, imagePath) },
                enabled = name.isNotBlank() && (priceText.toLongOrNull() ?: 0L) > 0L && !isProcessingPhoto,
            ) {
                Text("حفظ المنتج")
            }
        },
    )
}
