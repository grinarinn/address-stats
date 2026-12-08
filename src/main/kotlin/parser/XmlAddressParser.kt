package parser

import model.Address
import java.nio.file.Files
import java.nio.file.Path
import javax.xml.stream.XMLInputFactory
import javax.xml.stream.XMLStreamConstants
import javax.xml.stream.XMLStreamException
import javax.xml.stream.XMLStreamReader

/**
 * Парсер XML вида:
 * <root>
 *   <item city="Барнаул" street="Дальняя улица" house="56" floor="2" />
 * </root>
 *
 * Используется StAX (XMLStreamReader) из стандартной библиотеки Java:
 * он читает файл по одному элементу и не строит всё дерево в памяти
 */
class XmlAddressParser : AddressParser {

    override val extensions = setOf("xml")

    private val factory: XMLInputFactory = XMLInputFactory.newInstance().apply {
        // отключаем загрузку внешних сущностей и DTD — они не нужны и небезопасны
        setProperty(XMLInputFactory.SUPPORT_DTD, false)
        setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false)
    }

    override fun parse(file: Path, onRecord: (Address) -> Unit): Int {
        var skipped = 0
        Files.newInputStream(file).buffered().use { stream ->
            val reader = try {
                factory.createXMLStreamReader(stream)
            } catch (e: XMLStreamException) {
                throw ParseException("Не удалось открыть XML: ${e.message}", e)
            }
            try {
                while (reader.hasNext()) {
                    if (reader.next() == XMLStreamConstants.START_ELEMENT && reader.localName == ITEM_TAG) {
                        val address = toAddress(reader)
                        if (address != null) onRecord(address) else skipped++
                    }
                }
            } catch (e: XMLStreamException) {
                // файл обрезан или в нём ошибка разметки
                throw ParseException("Ошибка в XML (строка ${e.location?.lineNumber ?: "?"}).", e)
            } finally {
                reader.close()
            }
        }
        return skipped
    }

    private fun toAddress(reader: XMLStreamReader): Address? {
        // getAttributeValue(null, имя) вернёт null, если такого атрибута нет
        val city = reader.getAttributeValue(null, "city")?.trim()
        val street = reader.getAttributeValue(null, "street")?.trim()
        val house = reader.getAttributeValue(null, "house")?.trim()
        val floor = reader.getAttributeValue(null, "floor")?.trim()?.toIntOrNull()
        if (city.isNullOrEmpty() || street.isNullOrEmpty() || house.isNullOrEmpty() || floor == null) {
            return null
        }
        return Address(city, street, house, floor)
    }

    private companion object {
        const val ITEM_TAG = "item"
    }
}
