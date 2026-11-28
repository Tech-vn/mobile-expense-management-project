package com.example.chitieu.ui.quickentry

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chitieu.ui.components.AmountText
import com.example.chitieu.ui.components.CategoryIcon
import com.example.chitieu.ui.theme.ExpenseColor
import com.example.chitieu.ui.theme.PrimaryColor
import com.example.chitieu.ui.theme.TextSecondary
import com.example.chitieu.util.CurrencyFormatter
import com.example.chitieu.util.DateUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickEntryCard(
    viewModel: QuickEntryViewModel,
    onEditDetails: (QuickEntryPreview) -> Unit
) {
    val input by viewModel.input.collectAsState()
    val preview by viewModel.preview.collectAsState()
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = PrimaryColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Nhập nhanh", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }

            OutlinedTextField(
                value = input,
                onValueChange = { viewModel.setInput(it) },
                placeholder = { Text("Ví dụ: hôm nay ăn phở 50k") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryColor),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { viewModel.analyze() }),
                trailingIcon = {
                    IconButton(onClick = { viewModel.analyze() }, enabled = input.isNotBlank()) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Phân tích",
                            tint = if (input.isNotBlank()) PrimaryColor else TextSecondary
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            preview?.let { p ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = p.title.ifBlank { p.category?.name ?: "Giao dịch" },
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "${DateUtils.relativeDayLabel(p.dateMillis)} ${DateUtils.formatDate(p.dateMillis, "HH:mm")}",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        if (p.amount != null) {
                            AmountText(amount = p.amount.toDouble(), type = p.type, fontSize = 20.sp)
                        } else {
                            Text("Chưa có số tiền", color = ExpenseColor, fontSize = 13.sp)
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        p.suggestions.forEach { category ->
                            FilterChip(
                                selected = p.category?.id == category.id,
                                onClick = { viewModel.selectCategory(category) },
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

                    Text(
                        text = "Danh mục được đoán tự động. Chọn lại nếu sai, app sẽ nhớ lựa chọn của bạn.",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )

                    p.warnings.forEach { warning ->
                        Text(warning, fontSize = 12.sp, color = ExpenseColor)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { viewModel.dismiss() }) { Text("Hủy") }
                        TextButton(onClick = { onEditDetails(p) }) { Text("Sửa chi tiết") }
                        Spacer(modifier = Modifier.width(4.dp))
                        Button(
                            enabled = p.amount != null && p.category != null,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor),
                            onClick = {
                                viewModel.confirm()?.let { saved ->
                                    val money = CurrencyFormatter.formatVnd((saved.amount ?: 0L).toDouble())
                                    Toast.makeText(context, "Đã ghi $money", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Text("Lưu", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
