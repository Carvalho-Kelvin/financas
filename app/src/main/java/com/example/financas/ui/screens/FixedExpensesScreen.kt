package com.example.financas.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.financas.data.entity.FixedExpense
import com.example.financas.ui.FinanceViewModel
import com.example.financas.ui.components.AddFixedExpenseBottomSheet
import com.example.financas.ui.theme.Error
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FixedExpensesScreen(viewModel: FinanceViewModel) {
    val state by viewModel.state.collectAsState()
    val expenses = state.fixedExpenses
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    
    var expenseToEdit by remember { mutableStateOf<FixedExpense?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Text(
            text = "Fixed Expenses",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 8.dp)
        )
        Text(
            text = "${state.currentMonth}/${state.currentYear}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 24.dp)
        )

        if (expenses.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No fixed expenses for this month.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(expenses) { expense ->
                    FixedExpenseItemCard(
                        expense = expense,
                        dateFormat = dateFormat,
                        onEdit = { expenseToEdit = expense },
                        onDelete = { viewModel.deleteFixedExpense(expense) },
                        onTogglePaid = { isChecked -> viewModel.toggleFixedExpensePaid(expense, isChecked) }
                    )
                }
            }
        }
    }

    if (expenseToEdit != null) {
        AddFixedExpenseBottomSheet(
            selectedMonth = state.currentMonth,
            selectedYear = state.currentYear,
            expenseToEdit = expenseToEdit,
            onDismiss = { expenseToEdit = null },
            onSave = { updatedExpense ->
                viewModel.updateFixedExpense(updatedExpense)
                expenseToEdit = null
            }
        )
    }
}

@Composable
fun FixedExpenseItemCard(
    expense: FixedExpense, 
    dateFormat: SimpleDateFormat, 
    onEdit: () -> Unit, 
    onDelete: () -> Unit,
    onTogglePaid: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = buildString {
                        if (expense.isRecurring) append("Recurring • ")
                        append(dateFormat.format(Date(expense.dueDate)))
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (expense.totalInstallments != null) {
                    Text(
                        text = "Payment ${expense.currentInstallment}/${expense.totalInstallments}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Checkbox(
                        checked = expense.isPaid,
                        onCheckedChange = onTogglePaid,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = if (expense.isPaid) "Paid" else "Due",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (expense.isPaid) Color(0xFF2E7D32) else MaterialTheme.colorScheme.outline
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "-$${String.format("%.2f", expense.amount)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Error
                )
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}
