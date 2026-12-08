package model

/**
 * Одна запись справочника: здание по адресу
 *
 * data class сам генерирует equals и hashCode по всем полям,
 * поэтому две одинаковые записи считаются равными
 */
data class Address(
    val city: String,
    val street: String,
    val house: String,
    val floor: Int
) {
    override fun toString(): String = "$city, $street, д. $house, этажей: $floor"
}
