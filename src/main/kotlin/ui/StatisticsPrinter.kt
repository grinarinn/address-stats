package ui

import stats.Statistics
import stats.StatisticsCollector

/**
 * Вывод статистики на экран
 *
 * Весь текст сначала собирается в StringBuilder и печатается одним вызовом:
 * тысячи отдельных println заметно медленнее
 */
class StatisticsPrinter {

    fun print(fileName: String, stats: Statistics) {
        val out = StringBuilder()
        out.appendLine()
        out.appendLine("========== Статистика: $fileName ==========")
        out.appendLine("Всего записей: ${stats.totalRecords}, уникальных зданий: ${stats.uniqueBuildings}")
        if (stats.skippedRecords > 0) {
            out.appendLine("Пропущено записей с ошибками: ${stats.skippedRecords}")
        }

        appendDuplicates(out, stats)
        appendFloors(out, stats)

        out.appendLine()
        out.appendLine("Время обработки файла: ${stats.processingTimeMs} мс")
        out.appendLine("=".repeat(44))
        print(out)
    }

    fun printError(message: String) {
        println("Ошибка: $message")
    }

    private fun appendDuplicates(out: StringBuilder, stats: Statistics) {
        out.appendLine()
        out.appendLine("--- Дублирующиеся записи (${stats.duplicates.size}) ---")
        if (stats.duplicates.isEmpty()) {
            out.appendLine("Дубликатов нет.")
            return
        }
        for ((address, count) in stats.duplicates) {
            out.appendLine("$address — повторений: $count")
        }
    }

    private fun appendFloors(out: StringBuilder, stats: Statistics) {
        out.appendLine()
        out.appendLine("--- Количество зданий по этажности ---")
        // ширина первой колонки — по самому длинному названию города
        val cityWidth = maxOf(5, stats.floorsByCity.keys.maxOfOrNull { it.length } ?: 0)
        out.append("Город".padEnd(cityWidth))
        for (floor in 1..StatisticsCollector.MAX_FLOOR) {
            out.append(" | ").append("$floor эт.".padStart(6))
        }
        out.appendLine()
        for ((city, floors) in stats.floorsByCity) {
            out.append(city.padEnd(cityWidth))
            for (count in floors) {
                out.append(" | ").append(count.toString().padStart(6))
            }
            out.appendLine()
        }
        if (stats.otherFloors > 0) {
            out.appendLine("Зданий с этажностью вне 1-5: ${stats.otherFloors}")
        }
    }
}
