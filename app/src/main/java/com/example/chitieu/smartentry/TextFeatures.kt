package com.example.chitieu.smartentry

import java.text.Normalizer

/** Tiền xử lý văn bản. Phải khớp từng bước với hàm fold/tokenize/features trong smartentry-training/train.py. */
object TextFeatures {
    const val DIM = 16384

    private val TOKEN = Regex("[a-z0-9]+")

    /** Chữ thường + bỏ dấu tiếng Việt, mỗi ký tự gốc cho đúng một ký tự (độ dài chuỗi không đổi). */
    fun fold(text: String): String {
        val nfc = Normalizer.normalize(text, Normalizer.Form.NFC)
        val sb = StringBuilder(nfc.length)
        for (ch in nfc) {
            val c = ch.lowercaseChar()
            if (c == 'đ') {
                sb.append('d')
                continue
            }
            val base = Normalizer.normalize(c.toString(), Normalizer.Form.NFD)[0]
            sb.append(if (Character.getType(base) == Character.NON_SPACING_MARK.toInt()) ' ' else base)
        }
        return sb.toString()
    }

    fun tokenize(text: String): List<String> =
        TOKEN.findAll(fold(text)).map { match ->
            val token = match.value
            if (token.any { it.isDigit() }) "<num>" else token
        }.toList()

    fun fnv1a(s: String): Int {
        var h = 0x811C9DC5.toInt()
        for (b in s.toByteArray(Charsets.UTF_8)) {
            h = h xor (b.toInt() and 0xFF)
            h *= 16777619
        }
        return h
    }

    fun features(text: String): Map<Int, Double> {
        val tokens = tokenize(text)
        val vec = HashMap<Int, Double>()

        fun add(feature: String) {
            val index = fnv1a(feature) and (DIM - 1)
            vec[index] = (vec[index] ?: 0.0) + 1.0
        }

        for ((i, token) in tokens.withIndex()) {
            add("w:$token")
            if (i + 1 < tokens.size) add("b:${token}_${tokens[i + 1]}")
            if (token != "<num>") {
                val padded = "<$token>"
                for (n in 3..5) {
                    for (start in 0..padded.length - n) add("c:" + padded.substring(start, start + n))
                }
            }
        }

        var sumSquares = 0.0
        for (v in vec.values) sumSquares += v * v
        val norm = Math.sqrt(sumSquares)
        if (norm == 0.0) return emptyMap()
        return vec.mapValues { it.value / norm }
    }
}
