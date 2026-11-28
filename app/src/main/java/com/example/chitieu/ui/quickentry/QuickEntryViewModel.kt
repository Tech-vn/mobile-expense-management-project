package com.example.chitieu.ui.quickentry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chitieu.data.local.entity.CategoryEntity
import com.example.chitieu.data.local.entity.TransactionEntity
import com.example.chitieu.data.local.entity.TransactionType
import com.example.chitieu.data.repository.CategoryRepository
import com.example.chitieu.data.repository.TransactionRepository
import com.example.chitieu.di.AppModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class QuickEntryPreview(
    val rawText: String,
    val title: String,
    val amount: Long?,
    val dateMillis: Long,
    val category: CategoryEntity?,
    val predictedCategoryId: String?,
    val suggestions: List<CategoryEntity>,
    val warnings: List<String>
) {
    val type: TransactionType get() = category?.type ?: TransactionType.EXPENSE
}

class QuickEntryViewModel : ViewModel() {
    private val categoryRepo = CategoryRepository.getInstance()
    private val transactionRepo = TransactionRepository.getInstance()

    private val _input = MutableStateFlow("")
    val input: StateFlow<String> = _input

    private val _preview = MutableStateFlow<QuickEntryPreview?>(null)
    val preview: StateFlow<QuickEntryPreview?> = _preview

    fun setInput(text: String) {
        _input.value = text
    }

    fun analyze() {
        val text = _input.value
        if (text.isBlank()) return
        viewModelScope.launch {
            val categories = categoryRepo.categories.first()
            _preview.value = withContext(Dispatchers.Default) { buildPreview(text, categories) }
        }
    }

    private fun buildPreview(text: String, categories: List<CategoryEntity>): QuickEntryPreview {
        val parsed = AppModule.smartEntryParser.parse(text)
        val ranked = parsed.predictions.mapNotNull { p -> categories.find { it.id == p.label } }
        val category = ranked.firstOrNull() ?: categories.firstOrNull { it.type == TransactionType.EXPENSE }
        return QuickEntryPreview(
            rawText = text,
            title = parsed.title,
            amount = parsed.amount,
            dateMillis = parsed.dateMillis,
            category = category,
            predictedCategoryId = category?.id,
            suggestions = ranked.take(4),
            warnings = parsed.warnings
        )
    }

    fun selectCategory(category: CategoryEntity) {
        _preview.value = _preview.value?.copy(category = category)
    }

    fun dismiss() {
        _preview.value = null
    }

    /** Lưu giao dịch. Nếu người dùng đổi danh mục khác với gợi ý tự động thì app ghi nhớ lựa chọn đó. */
    fun confirm(): QuickEntryPreview? {
        val p = _preview.value ?: return null
        val amount = p.amount ?: return null
        val category = p.category ?: return null
        transactionRepo.addTransaction(
            title = p.title.ifBlank { category.name },
            amount = amount.toDouble(),
            type = category.type,
            categoryId = category.id,
            categoryName = category.name,
            dateMillis = p.dateMillis,
            note = ""
        )
        learnIfCorrected(p, category.id)
        _preview.value = null
        _input.value = ""
        return p
    }

    fun toDraft(p: QuickEntryPreview): TransactionEntity = TransactionEntity(
        id = "draft",
        title = p.title,
        amount = p.amount?.toDouble() ?: 0.0,
        type = p.type,
        categoryId = p.category?.id ?: "",
        categoryName = p.category?.name ?: "",
        dateMillis = p.dateMillis,
        note = ""
    )

    /** Gọi sau khi người dùng lưu từ form chi tiết (đã có thể đổi danh mục). */
    fun onFormSaved(p: QuickEntryPreview, chosenCategoryId: String) {
        learnIfCorrected(p, chosenCategoryId)
        _preview.value = null
        _input.value = ""
    }

    private fun learnIfCorrected(p: QuickEntryPreview, chosenCategoryId: String) {
        if (chosenCategoryId != p.predictedCategoryId) {
            AppModule.categoryModel.learn(p.rawText, chosenCategoryId)
        }
    }
}
