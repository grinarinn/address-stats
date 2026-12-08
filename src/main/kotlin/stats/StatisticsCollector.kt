package stats

import model.Address

/**
 * Собирает статистику по записям, которые ему передают по одной
 *
 * Всё считается через HashMap: проверка "есть ли уже такая запись"
 * занимает постоянное время, а не перебор всего списка, как было бы с массивом
 */
class StatisticsCollector {

    // запись -> сколько раз встретилась
    private val counts = HashMap<Address, Int>()
    private var total = 0

    /** Учитывает одну запись */
    fun add(address: Address) {
        total++
        // merge: если записи нет — кладём 1, если есть — прибавляем 1
        counts.merge(address, 1, Int::plus)
    }

    /**
     * Формирует итоговую статистику
     * Этажность считается по уникальным зданиям: дубликат — это то же самое здание,
     * поэтому второй раз его не учитываем
     */
    fun build(skippedRecords: Int, processingTimeMs: Long): Statistics {
        val duplicates = counts.entries
            .filter { it.value > 1 }
            .sortedWith(compareByDescending<Map.Entry<Address, Int>> { it.value }.thenBy { it.key.city })
            .map { it.key to it.value }

        val floorsByCity = HashMap<String, IntArray>()
        var otherFloors = 0
        for (address in counts.keys) {
            if (address.floor in 1..MAX_FLOOR) {
                floorsByCity.getOrPut(address.city) { IntArray(MAX_FLOOR) }[address.floor - 1]++
            } else {
                otherFloors++
            }
        }

        return Statistics(
            duplicates = duplicates,
            floorsByCity = floorsByCity.toSortedMap(),
            totalRecords = total,
            uniqueBuildings = counts.size,
            otherFloors = otherFloors,
            skippedRecords = skippedRecords,
            processingTimeMs = processingTimeMs
        )
    }

    companion object {
        const val MAX_FLOOR = 5
    }
}
