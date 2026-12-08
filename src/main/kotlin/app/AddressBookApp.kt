package app

import parser.ParseException
import parser.ParserRegistry
import stats.FileAnalyzer
import ui.ConsoleInput
import ui.StatisticsPrinter
import java.io.IOException
import java.nio.file.Files
import java.nio.file.InvalidPathException
import java.nio.file.Path

/**
 * Главный цикл: спросить путь -> проверить файл -> посчитать статистику -> вывести
 * Любая ошибка выводится сообщением, после чего программа снова ждёт путь
 */
class AddressBookApp(
    private val input: ConsoleInput,
    private val registry: ParserRegistry,
    private val analyzer: FileAnalyzer,
    private val printer: StatisticsPrinter
) {

    fun run() {
        println("=== Статистика по справочнику адресов ===")
        println("Поддерживаемые форматы: ${registry.supportedExtensions.joinToString()}")
        while (true) {
            val pathText = input.readPathOrExit() ?: break
            processFile(pathText)
        }
        println("Работа завершена.")
    }

    private fun processFile(pathText: String) {
        val file = try {
            Path.of(pathText)
        } catch (e: InvalidPathException) {
            printer.printError("некорректный путь: $pathText")
            return
        }

        if (!Files.isRegularFile(file)) {
            printer.printError("файл не найден: $file")
            return
        }
        if (!Files.isReadable(file)) {
            printer.printError("нет прав на чтение файла: $file")
            return
        }

        val parser = registry.findFor(file)
        if (parser == null) {
            printer.printError("формат не поддерживается. Нужен файл: ${registry.supportedExtensions.joinToString()}")
            return
        }

        try {
            val stats = analyzer.analyze(file, parser)
            printer.print(file.fileName.toString(), stats)
        } catch (e: ParseException) {
            printer.printError(e.message ?: "файл повреждён")
        } catch (e: IOException) {
            printer.printError("не удалось прочитать файл (${e.message})")
        } catch (e: OutOfMemoryError) {
            // очень маловероятно, но падать программа не должна
            printer.printError("файл слишком большой для обработки")
        }
    }
}
