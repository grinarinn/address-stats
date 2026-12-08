package parser

import java.nio.file.Path

/**
 * Подбирает парсер по расширению файла
 */
class ParserRegistry(parsers: List<AddressParser>) {

    // расширение -> парсер, например "csv" -> CsvAddressParser
    private val byExtension: Map<String, AddressParser> =
        parsers.flatMap { parser -> parser.extensions.map { it to parser } }.toMap()

    val supportedExtensions: Set<String>
        get() = byExtension.keys

    /** @return подходящий парсер или null, если формат не поддерживается */
    fun findFor(file: Path): AddressParser? {
        val extension = file.fileName?.toString()?.substringAfterLast('.', "")?.lowercase()
        return byExtension[extension]
    }
}
