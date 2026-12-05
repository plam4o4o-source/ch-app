package org.chyavorec.core

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Размерът на файл, както го пише сайтът (`/data/files.json`): „393.1 KB“, „988.2 Kb“, „4,1 MB“,
 * „1200 байта“ — число и мерна единица. Единицата е разпозната без значение от регистъра и
 * азбуката, а после се изписва навсякъде еднакво (в приложението — „КБ/МБ“ и „KB/MB“).
 */
data class FileSize(val value: Double, val unit: SizeUnit) {
    enum class SizeUnit { B, KB, MB, GB }

    /**
     * Числото с един знак след [decimalSeparator] („988,2“), без „,0“ („4“); байтовете — цели.
     */
    fun number(decimalSeparator: Char): String {
        val scale = if (unit == SizeUnit.B) 0 else 1
        val rounded = BigDecimal.valueOf(value).setScale(scale, RoundingMode.HALF_UP).stripTrailingZeros()
        return rounded.toPlainString().replace('.', decimalSeparator)
    }

    companion object {
        private val PATTERN = Regex("""^(\d+(?:[.,]\d+)?)\s*(\p{L}*)\.?$""")

        private val UNITS: Map<String, SizeUnit> = buildMap {
            listOf("", "b", "byte", "bytes", "б", "байт", "байта").forEach { put(it, SizeUnit.B) }
            listOf("k", "kb", "kib", "кб").forEach { put(it, SizeUnit.KB) }
            listOf("m", "mb", "mib", "мб").forEach { put(it, SizeUnit.MB) }
            listOf("g", "gb", "gib", "гб").forEach { put(it, SizeUnit.GB) }
        }

        /**
         * Числото и единицата от [raw]; `null`, ако не е размер („около 1 MB“, празно).
         * Над 1024 от една единица — в следващата („2048 KB“ → 2 MB).
         */
        fun parse(raw: String?): FileSize? {
            val m = PATTERN.matchEntire(raw?.trim() ?: return null) ?: return null
            var value = m.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
            var unit = UNITS[m.groupValues[2].lowercase()] ?: return null
            while (value >= 1024 && unit != SizeUnit.GB) {
                value /= 1024
                unit = SizeUnit.entries[unit.ordinal + 1]
            }
            return FileSize(value, unit)
        }
    }
}
