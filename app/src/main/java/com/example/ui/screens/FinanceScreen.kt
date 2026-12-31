package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.data.ExpenseEntity
import com.example.ui.MainUiState
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LifeCard
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.formatCurrency
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.SageSuccess

@Composable
fun FinanceScreen(
    state: MainUiState,
    onAddExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (Long) -> Unit,
    onUpdateBudget: (Double) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    BackHandler { onBack() }
    val strings = LocalAppStrings.current
    var showAddDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }

    val monthPrefix = DateUtils.currentMonthPrefix()
    val monthExpenses = state.expenses.filter { it.dateIso.startsWith(monthPrefix) }
    val totalMonth = monthExpenses.sumOf { it.amount }
    val budget = state.prefs.monthlyBudget
    val remaining = budget - totalMonth
    val budgetProgress = if (budget <= 0) 0f else (totalMonth / budget).toFloat().coerceIn(0f, 1f)

    val categories = listOf(
        "Food" to strings.catFood,
        "Transport" to strings.catTransport,
        "Housing" to strings.catHousing,
        "Work" to strings.catWork,
        "Health" to strings.catHealth,
        "Leisure" to strings.catLeisure
    )
    val categoryTotals = categories.mapNotNull { (key, label) ->
        val sum = monthExpenses.filter { it.category.equals(key, ignoreCase = true) }.sumOf { it.amount }
        if (sum > 0) Triple(key, label, sum) else null
    }.sortedByDescending { it.third }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            SubScreenTopBar(title = strings.financeTitle, onBack = onBack)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = strings.financeDisclaimer,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Monthly summary card
                item {
                    LifeCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = strings.monthlyTotal,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatCurrency(totalMonth),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("finance_monthly_total")
                                )
                            }
                            IconButton(
                                onClick = { showBudgetDialog = true },
                                modifier = Modifier.testTag("edit_budget_button")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.editBudget)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        AnimatedProgressBar(
                            progress = budgetProgress,
                            fillColor = when {
                                remaining < 0 -> CoralAlert
                                budgetProgress > 0.8f -> AmberAccent
                                else -> MaterialTheme.colorScheme.primary
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${strings.monthlyBudget}: ${formatCurrency(budget)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${strings.remainingBudget}: ${formatCurrency(remaining)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (remaining < 0) CoralAlert else SageSuccess,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Category breakdown
                if (categoryTotals.isNotEmpty()) {
                    item {
                        LifeCard {
                            Text(
                                text = strings.categoryTotals,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                categoryTotals.forEach { (_, label, sum) ->
                                    val share = if (totalMonth <= 0) 0f else (sum / totalMonth).toFloat()
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(label, style = MaterialTheme.typography.bodySmall)
                                            Text(
                                                text = formatCurrency(sum),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        AnimatedProgressBar(progress = share, height = 6.dp)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = strings.recentExpenses,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                if (state.expenses.isEmpty()) {
                    item {
                        EmptyStateCard(
                            message = strings.emptyExpensesMsg,
                            actionLabel = strings.addExpense,
                            onAction = { showAddDialog = true },
                            icon = Icons.Rounded.AccountBalanceWallet
                        )
                    }
                } else {
                    items(state.expenses, key = { it.id }) { exp ->
                        val catLabel = categories.firstOrNull { it.first.equals(exp.category, ignoreCase = true) }?.second ?: exp.category
                        LifeCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = exp.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$catLabel · ${exp.dateIso}" +
                                            if (exp.paymentMethod.isNotBlank()) " · ${exp.paymentMethod}" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (exp.note.isNotBlank()) {
                                        Text(
                                            text = exp.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = formatCurrency(exp.amount),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { onDeleteExpense(exp.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = strings.delete,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("finance_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = strings.addExpense)
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var amountStr by remember { mutableStateOf("") }
        var date by remember { mutableStateOf(state.todayIso) }
        var category by remember { mutableStateOf("Food") }
        var note by remember { mutableStateOf("") }
        var payment by remember { mutableStateOf("Card") }
        var titleError by remember { mutableStateOf(false) }
        var amountError by remember { mutableStateOf(false) }

        @OptIn(ExperimentalLayoutApi::class)
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(strings.addExpense) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            titleError = false
                        },
                        label = { Text(strings.titleLabel) },
                        isError = titleError,
                        supportingText = if (titleError) ({ Text(strings.requiredFieldError) }) else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("expense_title_input")
                    )
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = {
                            amountStr = it
                            amountError = false
                        },
                        label = { Text(strings.amountLabel) },
                        isError = amountError,
                        supportingText = if (amountError) ({ Text(strings.invalidNumberError) }) else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("expense_amount_input")
                    )
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text(strings.dateLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.forEach { (key, label) ->
                            FilterChip(selected = category == key, onClick = { category = key }, label = { Text(label) })
                        }
                    }
                    OutlinedTextField(
                        value = payment,
                        onValueChange = { payment = it },
                        label = { Text(strings.paymentMethodLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(strings.notesLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = amountStr.replace(',', '.').toDoubleOrNull()
                        titleError = title.trim().isEmpty()
                        amountError = parsed == null || parsed <= 0.0
                        if (!titleError && !amountError && parsed != null) {
                            onAddExpense(
                                ExpenseEntity(
                                    title = title.trim(),
                                    amount = parsed,
                                    dateIso = date.trim().ifEmpty { state.todayIso },
                                    category = category,
                                    note = note.trim(),
                                    paymentMethod = payment.trim()
                                )
                            )
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("expense_save_button")
                ) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text(strings.cancel) } }
        )
    }

    if (showBudgetDialog) {
        var budgetStr by remember { mutableStateOf(budget.toInt().toString()) }
        var error by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            title = { Text(strings.editBudget) },
            text = {
                OutlinedTextField(
                    value = budgetStr,
                    onValueChange = {
                        budgetStr = it
                        error = false
                    },
                    label = { Text(strings.monthlyBudget) },
                    isError = error,
                    supportingText = if (error) ({ Text(strings.invalidNumberError) }) else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val parsed = budgetStr.replace(',', '.').toDoubleOrNull()
                    if (parsed == null || parsed <= 0) error = true
                    else {
                        onUpdateBudget(parsed)
                        showBudgetDialog = false
                    }
                }) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = { showBudgetDialog = false }) { Text(strings.cancel) } }
        )
    }
}
