package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.DebtEntity
import com.example.ui.KhawajaUiState
import com.example.ui.KhawajaViewModel
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MetricCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonBusy
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.SteelBlue
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceSlate
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tabular
import com.example.util.Formatters

@Composable
fun DebtsScreen(
    uiState: KhawajaUiState,
    viewModel: KhawajaViewModel,
    modifier: Modifier = Modifier,
) {
    var showSettled by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var debtToPay by remember { mutableStateOf<DebtEntity?>(null) }
    var showAddDebt by remember { mutableStateOf(false) }

    val openDebts = remember(uiState.debts) { uiState.debts.filter { !it.isSettled } }
    val totalOutstanding = remember(openDebts) { openDebts.sumOf { it.remainingSyp } }
    val todayKey = Formatters.todayDateKey()
    val collectedToday = remember(uiState.debtPayments, todayKey) {
        uiState.debtPayments.filter { it.dateKey == todayKey }.sumOf { it.amountSyp }
    }

    val displayed = remember(uiState.debts, showSettled, searchQuery) {
        uiState.debts.filter { d ->
            val matchStatus = if (showSettled) d.isSettled else !d.isSettled
            val matchSearch = searchQuery.isBlank() ||
                d.customerName.contains(searchQuery, ignoreCase = true) ||
                d.description.contains(searchQuery, ignoreCase = true)
            matchStatus && matchSearch
        }
    }

    Scaffold(
        containerColor = BgObsidian,
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDebt = true },
                containerColor = CrimsonBusy,
                contentColor = Color.White,
                modifier = Modifier
                    .padding(bottom = 78.dp)
                    .testTag("add_debt_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "تسجيل دين")
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("الديون والذمم المالية", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text(
                        text = "تحصيل أي دفعة يُضاف تلقائياً وفوراً إلى رصيد صندوق اليوم",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricCard(
                        title = "إجمالي الديون المفتوحة",
                        value = Formatters.formatSyp(totalOutstanding),
                        subtitle = "${openDebts.size} حساب غير مسدّد",
                        accentColor = CrimsonBusy,
                        icon = Icons.Rounded.AccountBalanceWallet,
                        modifier = Modifier.weight(1f),
                    )
                    MetricCard(
                        title = "المحصّل اليوم",
                        value = Formatters.formatSyp(collectedToday),
                        subtitle = "دخل للصندوق فوراً",
                        accentColor = EmeraldReady,
                        icon = Icons.Rounded.Payments,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("بحث باسم الزبون...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showSettled,
                        onClick = { showSettled = false },
                        label = { Text("مفتوحة (${openDebts.size})") },
                    )
                    FilterChip(
                        selected = showSettled,
                        onClick = { showSettled = true },
                        label = { Text("مسدّدة (${uiState.debts.count { it.isSettled }})") },
                    )
                }
            }

            if (displayed.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = if (showSettled) Icons.Rounded.CheckCircle else Icons.Rounded.AccountBalanceWallet,
                        title = if (showSettled) "لا توجد ديون مسدّدة بعد" else "سجل الديون نظيف",
                        description = if (showSettled) "ستظهر الحسابات المغلقة هنا بعد التحصيل الكامل."
                        else "عند تحويل فاتورة جلسة إلى الآجل ستُحفظ هنا بتفاصيلها الكاملة.",
                    )
                }
            } else {
                items(displayed, key = { it.id }) { debt ->
                    Surface(
                        color = SurfaceSlate,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = debt.customerName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                    )
                                    Text(
                                        text = "${debt.dateKey} • ${debt.description}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                    )
                                }
                                StatusPill(
                                    label = if (debt.isSettled) "مسدّد" else "متبقي",
                                    accentColor = if (debt.isSettled) EmeraldReady else CrimsonBusy,
                                    containerColor = if (debt.isSettled) EmeraldContainer else CrimsonContainer,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                if (debt.timePortionSyp > 0) {
                                    Text(
                                        text = "وقت لعب: ${Formatters.formatSyp(debt.timePortionSyp)}",
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = SteelBlue,
                                    )
                                }
                                if (debt.buffetPortionSyp > 0) {
                                    Text(
                                        text = "مقصف: ${Formatters.formatSyp(debt.buffetPortionSyp)}",
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = AmberWarn,
                                    )
                                }
                            }

                            if (debt.phone.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Rounded.Phone, null, tint = TextMuted, modifier = Modifier.size(13.dp))
                                    Text(debt.phone, style = MaterialTheme.typography.labelSmall.tabular(), color = TextMuted)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = if (debt.isSettled) {
                                            "الأصل: ${Formatters.formatSyp(debt.originalAmountSyp)}"
                                        } else {
                                            "المتبقي: ${Formatters.formatSyp(debt.remainingSyp)}"
                                        },
                                        style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                        color = if (debt.isSettled) EmeraldReady else CrimsonBusy,
                                    )
                                    if (debt.paidAmountSyp > 0L && !debt.isSettled) {
                                        Text(
                                            text = "مدفوع سابقاً: ${Formatters.formatSyp(debt.paidAmountSyp)}",
                                            style = MaterialTheme.typography.labelSmall.tabular(),
                                            color = EmeraldReady,
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (!debt.isSettled) {
                                        OutlinedButton(
                                            onClick = { debtToPay = debt },
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, SteelBlue.copy(alpha = 0.5f)),
                                        ) {
                                            Text("دفعة جزئية", color = SteelBlue, style = MaterialTheme.typography.labelMedium)
                                        }
                                        Button(
                                            onClick = { viewModel.payDebt(debt.id, debt.remainingSyp) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = EmeraldReady,
                                                contentColor = Color(0xFF041F17),
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                        ) {
                                            Text("تسديد", style = MaterialTheme.typography.labelMedium)
                                        }
                                    } else {
                                        IconButton(onClick = { viewModel.deleteDebt(debt.id) }) {
                                            Icon(Icons.Rounded.Delete, "حذف السجل", tint = TextMuted, modifier = Modifier.size(19.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(150.dp)) }
        }
    }

    debtToPay?.let { debt ->
        var amountText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { debtToPay = null },
            containerColor = SurfaceElevated,
            title = { Text("تسجيل دفعة • ${debt.customerName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "المبلغ المتبقي: ${Formatters.formatSyp(debt.remainingSyp)}",
                        style = MaterialTheme.typography.bodyMedium.tabular(),
                        color = CrimsonBusy,
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter(Char::isDigit) },
                        label = { Text("قيمة الدفعة (ل.س)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { debtToPay = null }) { Text("إلغاء") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountText.toLongOrNull() ?: 0L
                        if (amt > 0L) viewModel.payDebt(debt.id, amt)
                        debtToPay = null
                    },
                    enabled = (amountText.toLongOrNull() ?: 0L) > 0L,
                ) {
                    Text("تأكيد القبض")
                }
            },
        )
    }

    if (showAddDebt) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var timeAmt by remember { mutableStateOf("") }
        var buffetAmt by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDebt = false },
            containerColor = SurfaceElevated,
            title = { Text("تسجيل ذمة مالية جديدة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("اسم الزبون") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(phone, { phone = it }, label = { Text("الهاتف (اختياري)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(desc, { desc = it }, label = { Text("الوصف (مثال: بلياردو + قهوة)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(timeAmt, { timeAmt = it.filter(Char::isDigit) }, label = { Text("قيمة وقت اللعب (ل.س)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(buffetAmt, { buffetAmt = it.filter(Char::isDigit) }, label = { Text("قيمة طلبات المقصف (ل.س)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                }
            },
            dismissButton = { TextButton(onClick = { showAddDebt = false }) { Text("إلغاء") } },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addManualDebt(
                            name, phone, desc,
                            timeAmt.toLongOrNull() ?: 0L,
                            buffetAmt.toLongOrNull() ?: 0L,
                        )
                        showAddDebt = false
                    },
                    enabled = name.isNotBlank() && ((timeAmt.toLongOrNull() ?: 0L) + (buffetAmt.toLongOrNull() ?: 0L)) > 0L,
                ) {
                    Text("حفظ الدين")
                }
            },
        )
    }
}
