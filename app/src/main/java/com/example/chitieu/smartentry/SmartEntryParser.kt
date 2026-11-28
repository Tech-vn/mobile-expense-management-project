package com.example.chitieu.smartentry

import java.text.Normalizer

data class ParsedEntry(
    val title: String,
    val amount: Long?,
    val dateMillis: Long,
    val predictions: List<Prediction>,
    val warnings: List<String>
)

/**
 * "hôm nay ăn phở 50k" -> số tiền 50.000, thời điểm hôm nay, tên "Ăn phở", danh mục do mô hình học máy đoán.
 * Số tiền và ngày giờ đọc bằng luật (chính xác hơn học máy cho việc này), danh mục do CategoryClassifier quyết định.
 */
class SmartEntryParser(private val classifier: CategoryClassifier) {

    fun parse(rawText: String, nowMillis: Long = System.currentTimeMillis()): ParsedEntry {
        val text = Normalizer.normalize(rawText.trim(), Normalizer.Form.NFC)
        val folded = TextFeatures.fold(text)

        val dateInfo = DateTimeParser.extract(folded)
        val masked = DateTimeParser.mask(folded, dateInfo.spans)
        val amounts = AmountParser.find(masked)
        val chosen = AmountParser.choose(amounts, masked)

        val warnings = ArrayList<String>()
        if (chosen == null) warnings.add("Chưa thấy số tiền trong câu")
        else if (AmountParser.hasAmbiguity(amounts)) warnings.add("Có nhiều số tiền, đã lấy số đầu tiên phù hợp, hãy kiểm tra lại")

        val removal = dateInfo.spans + amounts.filter { it.hasUnit }.map { it.range } + listOfNotNull(chosen?.range)
        return ParsedEntry(
            title = buildTitle(text, removal),
            amount = chosen?.value,
            dateMillis = DateTimeParser.resolve(dateInfo, nowMillis),
            predictions = classifier.predict(text),
            warnings = warnings
        )
    }

    private fun buildTitle(text: String, removal: List<IntRange>): String {
        val chars = text.toCharArray()
        for (span in removal) for (i in span) if (i in chars.indices) chars[i] = ' '
        val words = String(chars).split(Regex("\\s+")).filter { it.isNotBlank() }.toMutableList()

        fun bare(word: String) = word.trim(',', '.', ';', ':', '-', '+', '=', '(', ')').lowercase()
        while (words.isNotEmpty() && bare(words.first()) in HEAD_FILLERS) words.removeAt(0)
        while (words.isNotEmpty() && bare(words.last()) in TAIL_FILLERS) words.removeAt(words.lastIndex)

        val title = words.joinToString(" ") { it.trim(',', ';', ':', '-', '+', '=') }.trim()
        return title.replaceFirstChar { it.uppercase() }
    }

    private companion object {
        val HEAD_FILLERS = setOf("tôi", "mình", "vừa", "đã", "hết", "tốn", "mất", "khoảng", "tầm", "giá", "hơn", "gần", "là", "chi", "cho", "",)
        val TAIL_FILLERS = setOf("tôi", "mình", "vừa", "đã", "hết", "tốn", "mất", "khoảng", "tầm", "giá", "hơn", "gần", "là", "chi", "")
    }
}
