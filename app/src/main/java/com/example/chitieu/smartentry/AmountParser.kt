package com.example.chitieu.smartentry

data class AmountMatch(val value: Long, val range: IntRange, val hasUnit: Boolean)

/** Đọc số tiền kiểu người Việt: 50k, 50.000, 1tr2, 1,5tr, 2 triệu rưỡi, 300 nghìn, 2 củ. Chạy trên chuỗi đã bỏ dấu. */
object AmountParser {
    private val NUMBER = Regex(
        """(\d+(?:[.,]\d+)*)(?:\s?(trieu|tr|nghin|ngan|k|cu|m|dong|vnd|d)(?![a-z])(?:(\d+)|\s?(ruoi)(?![a-z]))?)?"""
    )
    private val THOUSANDS_GROUPED = Regex("""\d{1,3}([.,]\d{3})+""")
    private val CUE = Regex("""(?:^|\s)(het|ton|mat|tong|gia|tam|khoang)$""")

    private const val MAX_VALUE = 1_000_000_000_000.0

    fun find(folded: String): List<AmountMatch> {
        val result = ArrayList<AmountMatch>()
        for (m in NUMBER.findAll(folded)) {
            val start = m.range.first
            if (start > 0 && folded[start - 1].isLetter()) continue
            val numberText = m.groupValues[1]
            val unit = m.groupValues[2]
            val fraction = m.groupValues[3]
            val half = m.groupValues[4].isNotEmpty()

            val multiplier = when (unit) {
                "trieu", "tr", "m", "cu" -> 1_000_000.0
                "nghin", "ngan", "k" -> 1_000.0
                else -> 1.0
            }
            val thousandsUnit = unit.isEmpty() || multiplier <= 1_000.0
            val base = if (THOUSANDS_GROUPED.matches(numberText) && thousandsUnit) {
                numberText.replace(".", "").replace(",", "").toDouble()
            } else {
                numberText.replace(',', '.').toDoubleOrNull() ?: continue
            }

            var value = base
            if (unit.isNotEmpty()) {
                if (fraction.isNotEmpty() && !numberText.contains('.') && !numberText.contains(',')) {
                    value += fraction.toDouble() / Math.pow(10.0, fraction.length.toDouble())
                }
                if (half) value += 0.5
                value *= multiplier
            } else if (value < 1000.0) {
                value *= 1000.0
            }

            if (value < 1.0 || value > MAX_VALUE) continue
            result.add(AmountMatch(Math.round(value), m.range, unit.isNotEmpty()))
        }
        return result
    }

    fun choose(matches: List<AmountMatch>, folded: String): AmountMatch? {
        if (matches.isEmpty()) return null
        val withUnit = matches.filter { it.hasUnit }
        val pool = if (withUnit.isNotEmpty()) withUnit else matches
        val cued = pool.firstOrNull { match ->
            val before = folded.substring(maxOf(0, match.range.first - 10), match.range.first).trimEnd()
            CUE.containsMatchIn(before)
        }
        return cued ?: if (withUnit.isNotEmpty()) pool.first() else pool.maxBy { it.value }
    }

    fun hasAmbiguity(matches: List<AmountMatch>): Boolean {
        val withUnit = matches.count { it.hasUnit }
        return if (withUnit > 0) withUnit > 1 else matches.count { it.value >= 10_000 } > 1
    }
}
