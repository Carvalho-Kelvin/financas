package com.example.financas.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.financas.data.entity.FixedExpense
import com.example.financas.data.entity.Income
import com.example.financas.data.entity.VariableExpense
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddIncomeBottomSheet(
    selectedMonth: Int,
    selectedYear: Int,
    onDismiss: () -> Unit,
    onSave: (Income) -> Unit,
    incomeToEdit: Income? = null
) {
    var source by remember { mutableStateOf(incomeToEdit?.source ?: "") }
    var amount by remember { mutableStateOf(incomeToEdit?.amount?.toString() ?: "") }
    val frequencies = listOf("NONE", "WEEKLY", "BI-WEEKLY", "MONTHLY", "YEARLY")
    var expanded by remember { mutableStateOf(false) }
    var selectedFrequency by remember { 
        mutableStateOf(incomeToEdit?.recurrenceFrequency ?: if (incomeToEdit?.isRecurring == true) "MONTHLY" else frequencies[0]) 
    }

    val calendar = remember { 
        Calendar.getInstance().apply {
            if (incomeToEdit != null) {
                timeInMillis = incomeToEdit.date
            } else {
                set(Calendar.MONTH, selectedMonth - 1)
                set(Calendar.YEAR, selectedYear)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(calendar.timeInMillis) }
    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    if (showDatePicker) {
        val utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            val localCal = Calendar.getInstance().apply { timeInMillis = selectedDate }
            set(localCal.get(Calendar.YEAR), localCal.get(Calendar.MONTH), localCal.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = utcCalendar.timeInMillis)
        
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { utcMillis ->
                        val resultUtcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
                        val localResultCal = Calendar.getInstance().apply {
                            set(resultUtcCal.get(Calendar.YEAR), resultUtcCal.get(Calendar.MONTH), resultUtcCal.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        selectedDate = localResultCal.timeInMillis
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, dragHandle = { BottomSheetDefaults.DragHandle() }) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = if (incomeToEdit == null) "New Income" else "Edit Income", 
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(24.dp))
            
            PremiumTextField(
                value = source,
                onValueChange = { source = it },
                label = "Source",
                icon = Icons.Default.Description
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            PremiumTextField(
                value = amount,
                onValueChange = { amount = it },
                label = "Amount",
                icon = Icons.Default.AttachMoney,
                keyboardType = KeyboardType.Decimal
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = dateFormatter.format(Date(selectedDate)),
                onValueChange = {},
                readOnly = true,
                label = { Text("Date") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Select Date")
                    }
                }
            )

            if (incomeToEdit == null) {
                Spacer(modifier = Modifier.height(16.dp))
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedFrequency,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Recurrence") },
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        frequencies.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = { Text(selectionOption) },
                                onClick = {
                                    selectedFrequency = selectionOption
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    val parsedAmount = amount.toDoubleOrNull() ?: 0.0
                    if (source.isNotBlank() && parsedAmount > 0) {
                        val isRecurring = if (incomeToEdit == null) selectedFrequency != "NONE" else incomeToEdit.isRecurring
                        val income = (incomeToEdit ?: Income(
                            source = source,
                            amount = parsedAmount,
                            date = selectedDate,
                            referenceMonth = selectedMonth,
                            referenceYear = selectedYear,
                            isRecurring = isRecurring,
                            recurrenceFrequency = if (isRecurring) selectedFrequency else null,
                            recurrenceEndDate = null
                        )).copy(
                            source = source,
                            amount = parsedAmount,
                            date = selectedDate
                        )
                        onSave(income)
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (incomeToEdit == null) "Create Income" else "Update Income", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFixedExpenseBottomSheet(
    selectedMonth: Int,
    selectedYear: Int,
    onDismiss: () -> Unit,
    onSave: (FixedExpense) -> Unit,
    expenseToEdit: FixedExpense? = null
) {
    var name by remember { mutableStateOf(expenseToEdit?.name ?: "") }
    var amount by remember { mutableStateOf(expenseToEdit?.amount?.toString() ?: "") }
    val frequencies = listOf("NONE", "WEEKLY", "BI-WEEKLY", "MONTHLY", "YEARLY")
    var expanded by remember { mutableStateOf(false) }
    var selectedFrequency by remember { 
        mutableStateOf(expenseToEdit?.recurrenceFrequency ?: if (expenseToEdit?.isRecurring == true) "MONTHLY" else frequencies[3]) 
    }
    
    // Installments State
    var hasLimitedPayments by remember { mutableStateOf(expenseToEdit?.totalInstallments != null) }
    var totalInstallmentsStr by remember { mutableStateOf(expenseToEdit?.totalInstallments?.toString() ?: "") }

    val calendar = remember { 
        Calendar.getInstance().apply {
            if (expenseToEdit != null) {
                timeInMillis = expenseToEdit.dueDate
            } else {
                set(Calendar.MONTH, selectedMonth - 1)
                set(Calendar.YEAR, selectedYear)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(calendar.timeInMillis) }
    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    if (showDatePicker) {
        val utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            val localCal = Calendar.getInstance().apply { timeInMillis = selectedDate }
            set(localCal.get(Calendar.YEAR), localCal.get(Calendar.MONTH), localCal.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = utcCalendar.timeInMillis)
        
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { utcMillis ->
                        val resultUtcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
                        val localResultCal = Calendar.getInstance().apply {
                            set(resultUtcCal.get(Calendar.YEAR), resultUtcCal.get(Calendar.MONTH), resultUtcCal.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        selectedDate = localResultCal.timeInMillis
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, dragHandle = { BottomSheetDefaults.DragHandle() }) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = if (expenseToEdit == null) "New Fixed Expense" else "Edit Fixed Expense", 
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(24.dp))
            
            PremiumTextField(value = name, onValueChange = { name = it }, label = "Name", icon = Icons.Default.Description)
            Spacer(modifier = Modifier.height(16.dp))
            PremiumTextField(value = amount, onValueChange = { amount = it }, label = "Amount", icon = Icons.Default.AttachMoney, keyboardType = KeyboardType.Decimal)
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = dateFormatter.format(Date(selectedDate)),
                onValueChange = {},
                readOnly = true,
                label = { Text("Date") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Select Date")
                    }
                }
            )

            if (expenseToEdit == null) {
                Spacer(modifier = Modifier.height(16.dp))
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedFrequency,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Recurrence") },
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        frequencies.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = { Text(selectionOption) },
                                onClick = {
                                    selectedFrequency = selectionOption
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // Installments Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Has limited payments?", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = hasLimitedPayments, onCheckedChange = { hasLimitedPayments = it })
            }
            
            if (hasLimitedPayments) {
                Spacer(modifier = Modifier.height(8.dp))
                PremiumTextField(
                    value = totalInstallmentsStr,
                    onValueChange = { totalInstallmentsStr = it },
                    label = "Total number of payments",
                    icon = Icons.Default.Category,
                    keyboardType = KeyboardType.Number
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    val parsedAmount = amount.toDoubleOrNull() ?: 0.0
                    val totalInst = if (hasLimitedPayments) totalInstallmentsStr.toIntOrNull() else null
                    
                    if (name.isNotBlank() && parsedAmount > 0) {
                        val isRecurring = if (expenseToEdit == null) selectedFrequency != "NONE" else expenseToEdit.isRecurring
                        val expense = (expenseToEdit ?: FixedExpense(
                            name = name,
                            amount = parsedAmount,
                            dueDate = selectedDate,
                            isPaid = false,
                            referenceMonth = selectedMonth,
                            referenceYear = selectedYear,
                            isRecurring = isRecurring,
                            recurrenceFrequency = if (isRecurring) selectedFrequency else null,
                            recurrenceEndDate = null,
                            installmentInfo = null,
                            totalInstallments = totalInst,
                            currentInstallment = if (totalInst != null) 1 else null
                        )).copy(
                            name = name,
                            amount = parsedAmount,
                            dueDate = selectedDate,
                            totalInstallments = totalInst,
                            currentInstallment = if (totalInst != null && expenseToEdit == null) 1 else expenseToEdit?.currentInstallment
                        )
                        onSave(expense)
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (expenseToEdit == null) "Save Expense" else "Update Expense", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddVariableExpenseBottomSheet(
    selectedMonth: Int,
    selectedYear: Int,
    onDismiss: () -> Unit,
    onSave: (VariableExpense) -> Unit,
    expenseToEdit: VariableExpense? = null
) {
    var place by remember { mutableStateOf(expenseToEdit?.place ?: "") }
    var category by remember { mutableStateOf(expenseToEdit?.category ?: "") }
    var amount by remember { mutableStateOf(expenseToEdit?.amount?.toString() ?: "") }

    val calendar = remember { 
        Calendar.getInstance().apply {
            if (expenseToEdit != null) {
                timeInMillis = expenseToEdit.date
            } else {
                set(Calendar.MONTH, selectedMonth - 1)
                set(Calendar.YEAR, selectedYear)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(calendar.timeInMillis) }
    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    if (showDatePicker) {
        val utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            val localCal = Calendar.getInstance().apply { timeInMillis = selectedDate }
            set(localCal.get(Calendar.YEAR), localCal.get(Calendar.MONTH), localCal.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = utcCalendar.timeInMillis)
        
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { utcMillis ->
                        val resultUtcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
                        val localResultCal = Calendar.getInstance().apply {
                            set(resultUtcCal.get(Calendar.YEAR), resultUtcCal.get(Calendar.MONTH), resultUtcCal.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        selectedDate = localResultCal.timeInMillis
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, dragHandle = { BottomSheetDefaults.DragHandle() }) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = if (expenseToEdit == null) "New Daily Expense" else "Edit Daily Expense", 
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(24.dp))
            
            PremiumTextField(value = place, onValueChange = { place = it }, label = "Place / Store", icon = Icons.Default.Store)
            Spacer(modifier = Modifier.height(16.dp))
            PremiumTextField(value = category, onValueChange = { category = it }, label = "Category", icon = Icons.Default.Category)
            Spacer(modifier = Modifier.height(16.dp))
            PremiumTextField(value = amount, onValueChange = { amount = it }, label = "Amount", icon = Icons.Default.AttachMoney, keyboardType = KeyboardType.Decimal)
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = dateFormatter.format(Date(selectedDate)),
                onValueChange = {},
                readOnly = true,
                label = { Text("Date") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Select Date")
                    }
                }
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    val parsedAmount = amount.toDoubleOrNull() ?: 0.0
                    if (place.isNotBlank() && category.isNotBlank() && parsedAmount > 0) {
                        val expense = (expenseToEdit ?: VariableExpense(
                            place = place,
                            category = category,
                            amount = parsedAmount,
                            date = selectedDate,
                            description = null
                        )).copy(
                            place = place,
                            category = category,
                            amount = parsedAmount,
                            date = selectedDate
                        )
                        onSave(expense)
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (expenseToEdit == null) "Save" else "Update", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun PremiumTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true
    )
}
