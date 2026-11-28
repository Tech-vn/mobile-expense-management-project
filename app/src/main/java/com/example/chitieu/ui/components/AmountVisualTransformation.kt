package com.example.chitieu.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/** Hiển thị chuỗi số thành dạng có dấu chấm ngăn cách hàng nghìn: 1500000 -> 1.500.000 */
object ThousandSeparatorTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val formatted = StringBuilder()
        val separatorPositions = mutableListOf<Int>()

        digits.forEachIndexed { index, char ->
            if (index > 0 && (digits.length - index) % 3 == 0) {
                separatorPositions.add(formatted.length)
                formatted.append('.')
            }
            formatted.append(char)
        }

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                var separators = 0
                for (i in 1 until offset) {
                    if ((digits.length - i) % 3 == 0) separators++
                }
                return (offset + separators).coerceIn(0, formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val separatorsBefore = separatorPositions.count { it < offset }
                return (offset - separatorsBefore).coerceIn(0, digits.length)
            }
        }

        return TransformedText(AnnotatedString(formatted.toString()), mapping)
    }
}
