package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.data.local.ExpenseCategory
import com.example.data.local.SessionStatus
import com.example.ui.KhawajaUiState
import com.example.ui.KhawajaViewModel
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MetricCard
import com.example.ui.components.SectionHeader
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
fun LedgerScreen(
    uiState: KhawajaUiState,
    viewModel: KhawajaViewModel,
    modifier: Modifier = Modifier,
) {
    val todayKey = remember { Formatters.todayDateKey() }
    var selectedDateKey by remember { mutableStateOf(todayKey) }
    var showAddExpense by remember { mutableStateOf(false) }

    // Archive dates gathered automatically from all records
    val availableDates = remember(uiState.allSessions, uiState.expenses, uiState.debtPayments, todayKey) {
        buildSet {
            add(todayKey)
            uiState.allSessions.forEach { add(it.dateKey) }
            uiState.expenses.forEach { add(it.dateKey) }
            uiState.debtPayments.forEach { add(it.dateKey) }
        }.toList().sortedDescending()
    }

    val dayCashSessions = remember(uiState.allSessions, selectedDateKey) {
        uiState.allSessions.filter { it.dateKey == selectedDateKey && it.status == SessionStatus.CLOSED_CASH }
    }
    val dayDebtPayments = remember(uiState.debtPayments, selectedDateKey) {
        uiState.debtPayments.filter { it.dateKey == selectedDateKey }
    }
    val dayExpenses = remember(uiState.expenses, selectedDateKey) {
        uiState.expenses.filter { it.dateKey == selectedDateKey }
    }

    val gamingIncome = remember(dayCashSessions) { dayCashSessions.sumOf { it.timeChargeSyp } }
    val buffetIncome = remember(dayCashSessions) { dayCashSessions.sumOf { it.ordersTotalSyp } }
    val totalCashSessions = remember(dayCashSessions) { dayCashSessions.sumOf { it.totalSyp } }
    val debtCollected = remember(dayDebtPayments) { dayDebtPayments.sumOf { it.amountSyp } }
    val grossIncome = totalCashSessions + debtCollected
    val totalExpenses = remember(dayExpenses) { dayExpenses.sumOf { it.amountSyp } }
    val netProfit = grossIncome - totalExpenses

    Scaffold(
        containerColor = BgObsidian,
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddExpense = true },
                containerColor = SteelBlue,
                contentColor = Color(0xFF04131E),
                modifier = Modifier
                    .padding(bottom = 78.dp)
                    .testTag("add_expense_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "إضافة مصروف")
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
                    Text("الصندوق والجرد اليومي", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text(
                        text = Formatters.formatDateArabic(selectedDateKey),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            // Archive Date Switcher
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    availableDates.forEach { dk ->
                        FilterChip(
                            selected = dk == selectedDateKey,
                            onClick = { selectedDateKey = dk },
                            label = {
                                Text(if (dk == todayKey) "اليوم" else dk)
                            },
                        )
                    }
                }
            }

            // Net Cash Hero Card
            item {
                val isPositive = netProfit >= 0L
                Surface(
                    color = if (isPositive) EmeraldContainer else CrimsonContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isPositive) EmeraldReady.copy(alpha = 0.5f) else CrimsonBusy.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (isPositive) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                                contentDescription = null,
                                tint = if (isPositive) EmeraldReady else CrimsonBusy,
                            )
                            Text(
                                text = "الصافي الحقيقي للصندوق",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextSecondary,
                            )
                        }
                        Text(
                            text = Formatters.formatSyp(netProfit),
                            style = MaterialTheme.typography.displaySmall.tabular(),
                            color = if (isPositive) EmeraldReady else CrimsonBusy,
                        )
                        Text(
                            text = "إجمالي الدخل ${Formatters.formatSyp(grossIncome)} − المصاريف ${Formatters.formatSyp(totalExpenses)}",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = TextSecondary,
                        )
                    }
                }
            }

            // Income Breakdown Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricCard(
                        title = "وقت اللعب",
                        value = Formatters.formatSyp(gamingIncome),
                        accentColor = SteelBlue,
                        icon = Icons.Rounded.SportsEsports,
                        modifier = Modifier.weight(1f),
                    )
                    MetricCard(
                        title = "المقصف",
                        value = Formatters.formatSyp(buffetIncome),
                        accentColor = AmberWarn,
                        icon = Icons.Rounded.LocalCafe,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricCard(
                        title = "تسديد ديون",
                        value = Formatters.formatSyp(debtCollected),
                        accentColor = EmeraldReady,
                        icon = Icons.Rounded.Payments,
                        modifier = Modifier.weight(1f),
                    )
                    MetricCard(
                        title = "المصاريف",
                        value = Formatters.formatSyp(totalExpenses),
                        accentColor = CrimsonBusy,
                        icon = Icons.Rounded.ReceiptLong,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Daily Expenses List
            item {
                SectionHeader(
                    title = "المصاريف اليومية (${dayExpenses.size})",
                )
            }

            if (dayExpenses.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.PointOfSale,
                        title = "لا توجد مصاريف مسجلة",
                        description = "اضغط + لتسجيل كهرباء، مولد، صيانة، أو مشتريات مقصف لهذا اليوم.",
                    )
                }
            } else {
                items(dayExpenses, key = { it.id }) { exp ->
                    Surface(
                        color = SurfaceSlate,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(exp.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    text = "${ExpenseCategory.labelAr(exp.category)} • ${Formatters.formatTimeOnly(exp.createdAtMs)}",
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = TextMuted,
                                )
                            }
                            Text(
                                text = "- ${Formatters.formatSyp(exp.amountSyp)}",
                                style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                color = CrimsonBusy,
                            )
                            IconButton(onClick = { viewModel.deleteExpense(exp.id) }) {
                                Icon(Icons.Rounded.Delete, "حذف", tint = TextMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Closed Cash Sessions log for the selected day
            if (dayCashSessions.isNotEmpty()) {
                item {
                    SectionHeader(title = "الجلسات المغلقة نقداً (${dayCashSessions.size})")
                }
                items(dayCashSessions, key = { it.id }) { s ->
                    val devName = uiState.devices.find { it.id == s.deviceId }?.name ?: "جهاز"
                    Surface(
                        color = SurfaceSlate,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("$devName • ${s.customerName}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    text = "وقت ${Formatters.formatAmount(s.timeChargeSyp)} + مقصف ${Formatters.formatAmount(s.ordersTotalSyp)}",
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = TextSecondary,
                                )
                            }
                            Text(
                                text = Formatters.formatSyp(s.totalSyp),
                                style = MaterialTheme.typography.titleSmall.tabular(),
                                color = EmeraldReady,
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(150.dp)) }
        }
    }

    if (showAddExpense) {
        AddExpenseDialog(
            onDismiss = { showAddExpense = false },
            onSave = { cat, title, amount ->
                viewModel.addExpense(selectedDateKey, cat, title, amount)
                showAddExpense = false
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddExpenseDialog(
    onDismiss: () -> Unit,
    onSave: (category: String, title: String, amountSyp: Long) -> Unit,
) {
    var category by remember { mutableStateOf(ExpenseCategory.ELECTRICITY) }
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = { Text("تسجيل مصروف يومي") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExpenseCategory.all.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(ExpenseCategory.labelAr(cat)) },
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("البيان / الوصف") },
                    placeholder = { Text("مثال: مازوت مولد / شراء قهوة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter(Char::isDigit) },
                    label = { Text("المبلغ (ل.س)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
        confirmButton = {
            Button(
                onClick = { onSave(category, title, amountText.toLongOrNull() ?: 0L) },
                enabled = title.isNotBlank() && (amountText.toLongOrNull() ?: 0L) > 0L,
            ) {
                Text("تسجيل")
            }
        },
    )
}
