package com.example.chitieu.smartentry

import android.content.Context
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Giữ mô hình đoán danh mục trong bộ nhớ.
 *  - Mô hình gốc: assets/smartentry/category_model.txt (train bằng smartentry-training/train.py, chỉ đọc).
 *  - Những gì người dùng đã sửa: file category_memory.tsv trong bộ nhớ riêng của app (mỗi dòng: danh mục, tab, câu gõ).
 *    File này tách riêng nên khi phát hành model mới, lựa chọn của người dùng vẫn còn.
 *    Có thể chép nội dung file này vào smartentry-training/data/extra_train.csv để train lại model gốc.
 */
class CategoryModelStore(
    private val context: Context,
    private val scope: CoroutineScope
) {
    val classifier: CategoryClassifier by lazy { load() }

    private fun memoryFile() = File(context.filesDir, MEMORY_FILE)

    private fun load(): CategoryClassifier {
        val model = context.assets.open(ASSET_FILE).bufferedReader().use { CategoryClassifier.parse(it.readLines()) }
        val file = memoryFile()
        if (file.exists()) {
            val entries = file.readLines().mapNotNull { line ->
                val label = line.substringBefore('\t', "")
                val text = line.substringAfter('\t', "")
                if (label.isEmpty() || text.isEmpty()) null else MemoryEntry(label, text)
            }
            model.restoreMemory(entries)
        }
        return model
    }

    fun learn(text: String, categoryId: String) {
        classifier.remember(text, categoryId)
        scope.launch { save() }
    }

    fun resetLearning() {
        classifier.clearMemory()
        scope.launch { memoryFile().delete() }
    }

    private fun save() {
        val target = memoryFile()
        val temp = File(target.parentFile, "$MEMORY_FILE.tmp")
        temp.writeText(
            classifier.memoryEntries().joinToString("\n") { e ->
                e.label + "\t" + e.text.replace('\t', ' ').replace('\n', ' ')
            }
        )
        temp.renameTo(target)
    }

    private companion object {
        const val ASSET_FILE = "smartentry/category_model.txt"
        const val MEMORY_FILE = "category_memory.tsv"
    }
}
