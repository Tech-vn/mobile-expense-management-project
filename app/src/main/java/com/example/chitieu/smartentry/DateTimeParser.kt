package com.example.chitieu.smartentry

import java.util.Calendar

data class DateTimeInfo(
    val dayOffset: Int? = null,
    val day: Int? = null,
    val month: Int? = null,
    val year: Int? = null,
    val hour: Int? = null,
    val minute: Int? = null,
    val periodHour: Int? = null,
    val spans: List<IntRange> = emptyList()
)

/** Đọc ngày giờ trong câu: hôm nay, hôm qua, tối qua, 15/11, ngày 3 tháng 11, 7h30, 7 giờ tối. Chạy trên chuỗi đã bỏ dấu. */
object DateTimeParser {
    private val DAY_MONTH_WORDS = Regex("""\bngay\s+(\d{1,2})\s+thang\s+(\d{1,2})(?:\s+nam\s+(\d{4}))?\b""")
    private val FULL_DATE = Regex("""(?:\bngay\s+)?\b(\d{1,2})\s*[/\-]\s*(\d{1,2})(?:\s*[/\-]\s*(\d{4}|\d{2}))?\b""")
    private val DAY_ONLY = Regex("""\bngay\s+(\d{1,2})\b""")
    private val MONTH_ONLY = Regex("""\bthang\s+(\d{1,2})\b""")
    private val TIME = Regex("""\b(\d{1,2})(?:\s*(?:h|gio)\s*(\d{1,2})?|:(\d{2}))(?![a-z0-9])(?:\s+(sang|trua|chieu|toi|dem)\b)?""")
    private val PERIOD_WORDS = setOf("sang", "trua", "chieu", "toi", "dem")
    private val RELATIVE = Regex("""\b(hom kia|hom qua|hom nay|hom truoc|(?:sang|trua|chieu|toi|dem) (?:qua|nay))\b""")

    fun extract(folded: String): DateTimeInfo {
        val work = StringBuilder(folded)
        val spans = ArrayList<IntRange>()
        var dayOffset: Int? = null
        var day: Int? = null
        var month: Int? = null
        var year: Int? = null
        var hour: Int? = null
        var minute: Int? = null
        var periodHour: Int? = null

        fun consume(range: IntRange) {
            spans.add(range)
            for (i in range) work.setCharAt(i, ' ')
        }

        DAY_MONTH_WORDS.find(work)?.let { m ->
            val d = m.groupValues[1].toInt()
            val mo = m.groupValues[2].toInt()
            if (d in 1..31 && mo in 1..12) {
                day = d; month = mo
                year = m.groupValues[3].takeIf { it.isNotEmpty() }?.toInt()
                consume(m.range)
            }
        }

        if (day == null) {
            for (m in FULL_DATE.findAll(work)) {
                val d = m.groupValues[1].toInt()
                val mo = m.groupValues[2].toInt()
                if (d in 1..31 && mo in 1..12) {
                    day = d; month = mo
                    year = m.groupValues[3].takeIf { it.isNotEmpty() }?.let { y -> if (y.length == 2) 2000 + y.toInt() else y.toInt() }
                    consume(m.range)
                    break
                }
            }
        }

        if (day == null) {
            DAY_ONLY.find(work)?.let { m ->
                val d = m.groupValues[1].toInt()
                if (d in 1..31) {
                    day = d
                    consume(m.range)
                }
            }
        }

        MONTH_ONLY.find(work)?.let { m ->
            if (m.groupValues[1].toInt() in 1..12) consume(m.range)
        }

        TIME.find(work)?.let { m ->
            val h = m.groupValues[1].toInt()
            val min = (m.groupValues[2].ifEmpty { m.groupValues[3] }).takeIf { it.isNotEmpty() }?.toInt() ?: 0
            if (h in 0..23 && min in 0..59) {
                val period = m.groupValues[4]
                hour = when {
                    (period == "chieu" || period == "toi") && h in 1..11 -> h + 12
                    period == "trua" && h in 1..4 -> h + 12
                    period == "dem" && h in 6..11 -> h + 12
                    else -> h
                }
                minute = min
                consume(m.range)
            }
        }

        RELATIVE.find(work)?.let { m ->
            val phrase = m.groupValues[1]
            dayOffset = when {
                phrase == "hom kia" -> -2
                phrase == "hom nay" -> 0
                phrase == "hom qua" || phrase == "hom truoc" -> -1
                phrase.endsWith("qua") -> -1
                else -> 0
            }
            val words = phrase.split(' ')
            val hasPeriod = words.size == 2 && words[0] in PERIOD_WORDS
            if (hasPeriod) {
                periodHour = when (words[0]) {
                    "sang" -> 8
                    "trua" -> 12
                    "chieu" -> 17
                    "toi" -> 19
                    else -> 22
                }
            }
            val removal = if (hasPeriod && m.range.first > 0) {
                (m.range.first + words[0].length + 1)..m.range.last
            } else {
                m.range
            }
            consume(removal)
        }

        return DateTimeInfo(dayOffset, day, month, year, hour, minute, periodHour, spans)
    }

    fun mask(folded: String, spans: List<IntRange>): String {
        val chars = folded.toCharArray()
        for (span in spans) for (i in span) chars[i] = ' '
        return String(chars)
    }

    fun resolve(info: DateTimeInfo, nowMillis: Long): Long {
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        var target = now.clone() as Calendar

        if (info.dayOffset != null) {
            target.add(Calendar.DAY_OF_YEAR, info.dayOffset)
        } else if (info.day != null && info.month != null) {
            val y = info.year ?: now.get(Calendar.YEAR)
            var candidate = dateOrNull(y, info.month, info.day)
            if (candidate != null && info.year == null && candidate.after(now)) {
                candidate = dateOrNull(y - 1, info.month, info.day)
            }
            if (candidate != null) target = candidate
        } else if (info.day != null) {
            val c = now.clone() as Calendar
            if (info.day > now.get(Calendar.DAY_OF_MONTH)) c.add(Calendar.MONTH, -1)
            c.set(Calendar.DAY_OF_MONTH, minOf(info.day, c.getActualMaximum(Calendar.DAY_OF_MONTH)))
            target = c
        }

        val hour: Int
        val minute: Int
        when {
            info.hour != null -> { hour = info.hour; minute = info.minute ?: 0 }
            info.periodHour != null -> { hour = info.periodHour; minute = 0 }
            else -> { hour = now.get(Calendar.HOUR_OF_DAY); minute = now.get(Calendar.MINUTE) }
        }
        target.set(Calendar.HOUR_OF_DAY, hour)
        target.set(Calendar.MINUTE, minute)
        target.set(Calendar.SECOND, 0)
        target.set(Calendar.MILLISECOND, 0)

        if (info.hour == null && info.periodHour != null && target.timeInMillis > nowMillis) return nowMillis
        return target.timeInMillis
    }

    private fun dateOrNull(year: Int, month: Int, day: Int): Calendar? {
        val c = Calendar.getInstance()
        c.clear()
        c.isLenient = false
        return try {
            c.set(year, month - 1, day)
            c.timeInMillis
            c
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
