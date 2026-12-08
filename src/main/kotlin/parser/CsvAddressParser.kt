package parser

import model.Address
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

/**
 * Парсер CSV вида:
 * "city";"street";"house";"floor"
 * "Барнаул";"Дальняя улица";56;2
 *
 * Разделитель ";" значения могут быть в кавычках
 * Порядок колонок берётся из первой строки-заголовка
 */
class CsvAddressParser(private val delimiter: Char = ';') : AddressParser {

    override val extensions = setOf("csv")

    override fun parse(file: Path, onRecord: (Address) -> Unit): Int {
        var skipped = 0
        Files.newBufferedReader(file, StandardCharsets.UTF_8).use { reader ->
            val headerLine = reader.readLine() ?: throw ParseException("Файл пустой.")
            val columns = readHeader(headerLine)

            // readLine() читает файл по строке, весь файл в память не загружается
            var line = reader.readLine()
            while (line != null) {
                if (line.isNotBlank()) {
                    val address = toAddress(splitLine(line), columns)
                    if (address != null) onRecord(address) else skipped++
                }
                line = reader.readLine()
            }
        }
        return skipped
    }

    /** Находит, в какой колонке лежит каждое поле */
    private fun readHeader(line: String): Map<String, Int> {
        // ﻿ — невидимый символ BOM, который иногда стоит в начале файла
        val names = splitLine(line.removePrefix("﻿")).map { it.trim().lowercase() }
        val result = REQUIRED_COLUMNS.associateWith { names.indexOf(it) }
        val missing = result.filterValues { it < 0 }.keys
        if (missing.isNotEmpty()) {
            throw ParseException("В заголовке CSV нет колонок: ${missing.joinToString()}")
        }
        return result
    }

    private fun toAddress(values: List<String>, columns: Map<String, Int>): Address? {
        // getOrNull вернёт null, если в строке меньше колонок, чем нужно
        val city = values.getOrNull(columns.getValue("city"))?.trim()
        val street = values.getOrNull(columns.getValue("street"))?.trim()
        val house = values.getOrNull(columns.getValue("house"))?.trim()
        val floor = values.getOrNull(columns.getValue("floor"))?.trim()?.toIntOrNull()
        if (city.isNullOrEmpty() || street.isNullOrEmpty() || house.isNullOrEmpty() || floor == null) {
            return null
        }
        return Address(city, street, house, floor)
    }

    /**
     * Делит строку на значения с учётом кавычек:
     * разделитель внутри "..." не считается, а "" внутри кавычек означает одну кавычку
     */
    internal fun splitLine(line: String): List<String> {
        val result = ArrayList<String>(4)
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"')
                    i++ // пропускаем вторую кавычку
                }
                ch == '"' -> inQuotes = !inQuotes
                ch == delimiter && !inQuotes -> {
                    result.add(current.toString())
                    current.setLength(0)
                }
                else -> current.append(ch)
            }
            i++
        }
        result.add(current.toString())
        return result
    }

    private companion object {
        val REQUIRED_COLUMNS = listOf("city", "street", "house", "floor")
    }
}
