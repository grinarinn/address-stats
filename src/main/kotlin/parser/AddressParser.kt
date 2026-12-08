package parser

import model.Address
import java.nio.file.Path

/**
 * Общий контракт для всех парсеров справочника
 *
 */
interface AddressParser {

    /** Расширения файлов, которые понимает парсер, без точки и в нижнем регистре */
    val extensions: Set<String>

    /**
     * Читает файл и по очереди отдаёт каждую запись в [onRecord]
     *
     * Записи не собираются в один большой список: так быстрее и
     * не нужно держать весь файл в памяти
     *
     * @return сколько строк/элементов пришлось пропустить из-за ошибок в данных
     * @throws ParseException если файл повреждён настолько, что читать дальше нельзя
     */
    fun parse(file: Path, onRecord: (Address) -> Unit): Int
}

/** Ошибка формата файла с понятным для пользователя текстом */
class ParseException(message: String, cause: Throwable? = null) : Exception(message, cause)
