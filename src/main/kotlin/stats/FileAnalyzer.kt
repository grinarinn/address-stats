package stats

import parser.AddressParser
import java.nio.file.Path

/**
 * Связывает парсер и сборщик статистики и замеряет время обработки
 * Не знает, какой формат у файла — работает с любым [AddressParser]
 */
class FileAnalyzer {

    fun analyze(file: Path, parser: AddressParser): Statistics {
        val start = System.nanoTime()

        val collector = StatisticsCollector()
        // каждую прочитанную запись сразу отдаём в сборщик
        val skipped = parser.parse(file) { address -> collector.add(address) }

        // время меряем до построения итогов включительно, но без вывода на экран
        val timeMs = (System.nanoTime() - start) / 1_000_000
        return collector.build(skipped, timeMs)
    }
}
