package com.example.chitieu.ui.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chitieu.data.local.entity.CategoryEntity
import com.example.chitieu.data.local.entity.TransactionEntity
import com.example.chitieu.data.local.entity.TransactionType
import com.example.chitieu.ui.components.CategoryIcon
import com.example.chitieu.ui.components.ThousandSeparatorTransformation
import com.example.chitieu.ui.theme.ExpenseColor
import com.example.chitieu.ui.theme.IncomeColor
import com.example.chitieu.ui.theme.PrimaryColor
import com.example.chitieu.util.DateUtils
import java.util.Calendar
import java.util.TimeZone
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val QuickAmounts = listOf(10_000L, 20_000L, 50_000L, 100_000L, 200_000L, 500_000L)
private const val ONE_DAY_MILLIS = 86_400_000L
private const val MAX_AMOUNT = 999_999_999_999L

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTransactionDialog(
    initialType: TransactionType = TransactionType.EXPENSE,
    editingTransaction: TransactionEntity? = null,
    prefill: TransactionEntity? = null,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (title: String, amount: Double, type: TransactionType, categoryId: String, categoryName: String, dateMillis: Long, note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val seed = editingTransaction ?: prefill

    fun closeSheet() {
        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
    }

    var type by remember { mutableStateOf(seed?.type ?: initialType) }
    var amountText by remember { mutableStateOf(seed?.amount?.toLong()?.takeIf { it > 0 }?.toString() ?: "") }
    var title by remember { mutableStateOf(seed?.title ?: "") }
    var note by remember { mutableStateOf(seed?.note ?: "") }
    var dateMillis by remember { mutableLongStateOf(seed?.dateMillis ?: System.currentTimeMillis()) }
    var selectedCategoryId by remember(type) {
        mutableStateOf(seed?.takeIf { it.type == type }?.categoryId)
    }
    var showDatePicker by remember { mutableStateOf(false) }

    val typeCategories = remember(categories, type) { categories.filter { it.type == type } }
    val selectedCategory = typeCategories.find { it.id == selectedCategoryId } ?: typeCategories.firstOrNull()
    val amountValue = amountText.toLongOrNull() ?: 0L
    val amountColor = if (type == TransactionType.EXPENSE) ExpenseColor else IncomeColor

    LaunchedEffect(Unit) {
        if (seed == null) {
            delay(200)
            runCatching { focusRequester.requestFocus() }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = toUtcMidnight(dateMillis))
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { picked ->
                        dateMillis = mergeDateKeepingTime(picked, dateMillis)
                    }
                    showDatePicker = false
                }) { Text("Chọn") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Hủy") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (editingTransaction == null) "Thêm giao dịch" else "Sửa giao dịch",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )

            TypeToggle(type = type, onChange = { type = it })

            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    amountText = input.filter { it.isDigit() }.take(12).trimStart('0')
                },
                placeholder = { Text("0", fontSize = 28.sp, fontWeight = FontWeight.Bold) },
                suffix = { Text("đ", fontSize = 20.sp, color = amountColor) },
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    color = amountColor,
                    fontWeight = FontWeight.Bold
                ),
                visualTransformation = ThousandSeparatorTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = amountColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickAmounts.forEach { increment ->
                    AssistChip(
                        onClick = {
                            amountText = (amountValue + increment).coerceAtMost(MAX_AMOUNT).toString()
                        },
                        label = { Text("+${increment / 1000}K") }
                    )
                }
            }

            Text("Danh mục", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            if (typeCategories.isEmpty()) {
                Text(
                    text = "Chưa có danh mục. Hãy tạo trong Cài đặt → Quản lý danh mục.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    typeCategories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory?.id == category.id,
                            onClick = { selectedCategoryId = category.id },
                            label = { Text(category.name) },
                            leadingIcon = {
                                CategoryIcon(
                                    iconName = category.iconName,
                                    colorHex = category.colorHex,
                                    size = 22.dp,
                                    iconSize = 14.dp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryColor.copy(alpha = 0.18f)
                            )
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Nội dung (không bắt buộc)") },
                placeholder = { Text("Ví dụ: Ăn phở, Nhận lương...") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryColor),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Ngày", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            val now = System.currentTimeMillis()
            val isToday = DateUtils.isSameDay(dateMillis, now)
            val isYesterday = DateUtils.isSameDay(dateMillis, now - ONE_DAY_MILLIS)
            val isCustomDate = !isToday && !isYesterday
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = isToday,
                    onClick = { dateMillis = System.currentTimeMillis() },
                    label = { Text("Hôm nay") }
                )
                FilterChip(
                    selected = isYesterday,
                    onClick = { dateMillis = System.currentTimeMillis() - ONE_DAY_MILLIS },
                    label = { Text("Hôm qua") }
                )
                FilterChip(
                    selected = isCustomDate,
                    onClick = { showDatePicker = true },
                    label = { Text(if (isCustomDate) DateUtils.formatDate(dateMillis) else "Chọn ngày") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Ghi chú (không bắt buộc)") },
                maxLines = 2,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryColor),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val category = selectedCategory ?: return@Button
                    onSave(
                        title.trim().ifBlank { category.name },
                        amountValue.toDouble(),
                        type,
                        category.id,
                        category.name,
                        dateMillis,
                        note.trim()
                    )
                    closeSheet()
                },
                enabled = amountValue > 0 && selectedCategory != null,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = if (editingTransaction == null) "Lưu giao dịch" else "Lưu thay đổi",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
private fun TypeToggle(
    type: TransactionType,
    onChange: (TransactionType) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        TypeToggleItem(
            label = "Chi tiêu",
            selected = type == TransactionType.EXPENSE,
            color = ExpenseColor,
            onClick = { onChange(TransactionType.EXPENSE) },
            modifier = Modifier.weight(1f)
        )
        TypeToggleItem(
            label = "Thu nhập",
            selected = type == TransactionType.INCOME,
            color = IncomeColor,
            onClick = { onChange(TransactionType.INCOME) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TypeToggleItem(
    label: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) color else Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** DatePicker làm việc với 00:00 UTC của ngày được chọn. */
private fun toUtcMidnight(millis: Long): Long {
    val local = Calendar.getInstance().apply { timeInMillis = millis }
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

/** Đổi sang ngày vừa chọn nhưng giữ nguyên giờ:phút của giao dịch. */
private fun mergeDateKeepingTime(pickedUtcMillis: Long, baseMillis: Long): Long {
    val picked = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = pickedUtcMillis }
    return Calendar.getInstance().apply {
        timeInMillis = baseMillis
        set(picked.get(Calendar.YEAR), picked.get(Calendar.MONTH), picked.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}
