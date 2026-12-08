import app.AddressBookApp
import parser.CsvAddressParser
import parser.ParserRegistry
import parser.XmlAddressParser
import stats.FileAnalyzer
import ui.ConsoleInput
import ui.StatisticsPrinter

/**
 * мэйн)
 */
fun main() {
    val registry = ParserRegistry(listOf(CsvAddressParser(), XmlAddressParser()))
    AddressBookApp(
        input = ConsoleInput(),
        registry = registry,
        analyzer = FileAnalyzer(),
        printer = StatisticsPrinter()
    ).run()
}
