package com.example.chitieu.ui.transaction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chitieu.data.local.entity.CategoryEntity
import com.example.chitieu.data.local.entity.TransactionEntity
import com.example.chitieu.data.local.entity.TransactionType
import com.example.chitieu.ui.components.AmountText
import com.example.chitieu.ui.components.CategoryIcon
import com.example.chitieu.ui.components.ConfirmDeleteDialog
import com.example.chitieu.ui.theme.PrimaryColor
import com.example.chitieu.ui.theme.TextSecondary
import com.example.chitieu.util.CurrencyFormatter
import com.example.chitieu.util.DateUtils

@Composable
fun TransactionListScreen(
    viewModel: TransactionViewModel,
    onOpenAddTransaction: (TransactionType) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val transactions by viewModel.filteredTransactions.collectAsState()
    val categories by viewModel.categories.collectAsState()

    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<TransactionEntity?>(null) }

    editingTransaction?.let { editing ->
        AddEditTransactionDialog(
            editingTransaction = editing,
            categories = categories,
            onDismiss = { editingTransaction = null },
            onSave = { title, amount, type, categoryId, categoryName, dateMillis, note ->
                viewModel.updateTransaction(
                    editing.copy(
                        title = title,
                        amount = amount,
                        type = type,
                        categoryId = categoryId,
                        categoryName = categoryName,
                        dateMillis = dateMillis,
                        note = note
                    )
                )
            }
        )
    }

    pendingDelete?.let { tx ->
        ConfirmDeleteDialog(
            message = "Xóa giao dịch \"${tx.title}\"? Số dư sẽ được tính lại.",
            onConfirm = { viewModel.deleteTransaction(tx.id) },
            onDismiss = { pendingDelete = null }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            placeholder = { Text("Tìm theo tên, danh mục, ghi chú...") },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryColor,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterOption("Tất cả", selectedFilter == TransactionFilter.ALL) {
                viewModel.setFilter(TransactionFilter.ALL)
            }
            FilterOption("Chi tiêu", selectedFilter == TransactionFilter.EXPENSE) {
                viewModel.setFilter(TransactionFilter.EXPENSE)
            }
            FilterOption("Thu nhập", selectedFilter == TransactionFilter.INCOME) {
                viewModel.setFilter(TransactionFilter.INCOME)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (searchQuery.isNotEmpty()) {
                    Text("Không tìm thấy giao dịch nào", color = TextSecondary)
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Chưa có giao dịch nào", color = TextSecondary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onOpenAddTransaction(TransactionType.EXPENSE) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
                        ) {
                            Text("Ghi khoản đầu tiên")
                        }
                    }
                }
            }
        } else {
            val grouped = remember(transactions) {
                transactions.groupBy { DateUtils.formatDate(it.dateMillis) }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                grouped.forEach { (day, dayTransactions) ->
                    item(key = "day_$day") { DayHeader(dayTransactions) }
                    items(dayTransactions, key = { it.id }) { tx ->
                        TransactionRow(
                            tx = tx,
                            category = categories.find { it.id == tx.categoryId },
                            onClick = { editingTransaction = tx },
                            onDelete = { pendingDelete = tx }
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(88.dp)) }
            }
        }
    }
}

@Composable
private fun FilterOption(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = PrimaryColor,
            selectedLabelColor = androidx.compose.ui.graphics.Color.White
        )
    )
}

@Composable
private fun DayHeader(dayTransactions: List<TransactionEntity>) {
    val spent = dayTransactions
        .filter { it.type == TransactionType.EXPENSE }
        .sumOf { it.amount }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = DateUtils.relativeDayLabel(dayTransactions.first().dateMillis),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = TextSecondary
        )
        if (spent > 0) {
            Text(
                text = "Chi: ${CurrencyFormatter.formatVnd(spent)}",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionRow(
    tx: TransactionEntity,
    category: CategoryEntity?,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryIcon(
                iconName = category?.iconName ?: "",
                colorHex = category?.colorHex ?: "#107C66"
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${tx.categoryName} • ${DateUtils.formatDate(tx.dateMillis, "HH:mm")}",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                if (tx.note.isNotEmpty()) {
                    Text(
                        text = tx.note,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            AmountText(
                amount = tx.amount,
                type = tx.type,
                fontSize = 14.sp
            )
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Xóa",
                    tint = TextSecondary.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
