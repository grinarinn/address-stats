package stats

import model.Address

/**
 * Готовая сводная статистика по одному файлу
 * Только данные, без логики подсчёта и без вывода на экран
 */
class Statistics(
    /** Дублирующиеся записи и сколько раз каждая встретилась, по убыванию количества */
    val duplicates: List<Pair<Address, Int>>,
    /** Город -> количество зданий с 1..5 этажами (индекс 0 — одноэтажные), города по алфавиту */
    val floorsByCity: Map<String, IntArray>,
    val totalRecords: Int,
    val uniqueBuildings: Int,
    /** Сколько зданий с этажностью вне 1..5 ,в таблицу этажей они не попадают */
    val otherFloors: Int,
    /** Сколько записей пропущено из-за ошибок в данных */
    val skippedRecords: Int,
    val processingTimeMs: Long
)
