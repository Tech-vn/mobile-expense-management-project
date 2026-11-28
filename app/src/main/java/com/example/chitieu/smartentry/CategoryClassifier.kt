package com.example.chitieu.smartentry

import kotlin.math.exp

data class Prediction(val label: String, val probability: Double)

data class MemoryEntry(val label: String, val text: String)

/**
 * Mô hình học máy nhỏ, chỉ làm một việc: đoán danh mục từ câu chi tiêu.
 *  - Phần chính: hồi quy softmax trên đặc trưng băm, train sẵn bằng smartentry-training/train.py (không bao giờ bị sửa trên máy).
 *  - Phần học thêm trên máy: bộ nhớ theo ví dụ. Câu người dùng đã sửa danh mục được nhớ lại, câu mới đủ giống
 *    thì nghiêng về lựa chọn đó. Cách này không làm lệch dự đoán của các câu không liên quan.
 */
class CategoryClassifier private constructor(
    private val labels: List<String>,
    private val weights: Map<String, DoubleArray>,
    private val bias: Map<String, Double>
) {
    private class Remembered(val label: String, val text: String, val vector: Map<Int, Double>)

    private val memory = ArrayList<Remembered>()

    @Synchronized
    fun labelIds(): List<String> = labels.toList()

    @Synchronized
    fun predict(text: String): List<Prediction> {
        val x = TextFeatures.features(text)
        var result = probabilities(x)

        var best: Remembered? = null
        var bestSimilarity = 0.0
        for (m in memory) {
            val sim = similarity(m.vector, x)
            if (sim > bestSimilarity) {
                bestSimilarity = sim
                best = m
            }
        }
        if (best != null && bestSimilarity > MEMORY_LOW) {
            val w = minOf(1.0, (bestSimilarity - MEMORY_LOW) / (MEMORY_HIGH - MEMORY_LOW))
            val scaled = result.map { Prediction(it.label, it.probability * (1 - w)) }.toMutableList()
            val index = scaled.indexOfFirst { it.label == best.label }
            if (index >= 0) scaled[index] = Prediction(best.label, scaled[index].probability + w)
            else scaled.add(Prediction(best.label, w))
            result = scaled
        }
        return result.sortedByDescending { it.probability }
    }

    /** Ghi nhớ lựa chọn của người dùng. Gõ lại đúng câu cũ với danh mục khác thì thay bằng lựa chọn mới. */
    @Synchronized
    fun remember(text: String, label: String) {
        val x = TextFeatures.features(text)
        if (x.isEmpty()) return
        memory.removeAll { similarity(it.vector, x) >= SAME_SENTENCE }
        memory.add(Remembered(label, text, x))
        while (memory.size > MAX_MEMORY) memory.removeAt(0)
    }

    @Synchronized
    fun memoryEntries(): List<MemoryEntry> = memory.map { MemoryEntry(it.label, it.text) }

    @Synchronized
    fun restoreMemory(entries: List<MemoryEntry>) {
        memory.clear()
        for (e in entries) {
            val x = TextFeatures.features(e.text)
            if (x.isNotEmpty()) memory.add(Remembered(e.label, e.text, x))
        }
        while (memory.size > MAX_MEMORY) memory.removeAt(0)
    }

    @Synchronized
    fun clearMemory() = memory.clear()

    private fun similarity(a: Map<Int, Double>, b: Map<Int, Double>): Double {
        val (small, large) = if (a.size <= b.size) a to b else b to a
        var dot = 0.0
        for ((i, v) in small) dot += v * (large[i] ?: 0.0)
        return dot
    }

    private fun probabilities(x: Map<Int, Double>): List<Prediction> {
        if (labels.isEmpty()) return emptyList()
        val logits = DoubleArray(labels.size) { k ->
            val w = weights.getValue(labels[k])
            var z = bias.getValue(labels[k])
            for ((i, v) in x) z += w[i] * v
            z
        }
        val max = logits.max()
        val exps = DoubleArray(logits.size) { exp(logits[it] - max) }
        val total = exps.sum()
        return labels.indices.map { Prediction(labels[it], exps[it] / total) }
    }

    companion object {
        private const val HEADER = "CHITIEU_CAT_MODEL 1"
        private const val MEMORY_LOW = 0.6
        private const val MEMORY_HIGH = 0.8
        private const val SAME_SENTENCE = 0.97
        private const val MAX_MEMORY = 500

        fun parse(lines: List<String>): CategoryClassifier {
            require(lines.size >= 3 && lines[0].trim() == HEADER) { "File model không hợp lệ" }
            require(lines[1].trim() == "dim ${TextFeatures.DIM}") { "Sai kích thước đặc trưng" }
            val labels = lines[2].removePrefix("labels ").split(',').map { it.trim() }.filter { it.isNotEmpty() }
            val weights = HashMap<String, DoubleArray>()
            val bias = HashMap<String, Double>()
            for (line in lines.drop(3)) {
                if (line.isBlank()) continue
                val parts = line.split('\t')
                val label = parts[0]
                bias[label] = parts[1].toDouble()
                val w = DoubleArray(TextFeatures.DIM)
                parts.getOrNull(2)?.split(' ')?.filter { it.isNotEmpty() }?.forEach { pair ->
                    val index = pair.substringBefore(':').toInt()
                    if (index in w.indices) w[index] = pair.substringAfter(':').toDouble()
                }
                weights[label] = w
            }
            return CategoryClassifier(labels.filter { it in weights }, weights, bias)
        }
    }
}
