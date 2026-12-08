package ui

/**
 * Чтение команд пользователя
 */
class ConsoleInput {

    /**
     * Спрашивает путь к файлу
     * @return путь или null, если пользователь хочет завершить работу
     */
    fun readPathOrExit(): String? {
        while (true) {
            print("Путь к файлу (или \"exit\" для выхода): ")
            val line = readlnOrNull() ?: return null   // Ctrl+D / закрытый ввод — тоже выход
            // Windows при "Копировать как путь" добавляет кавычки — убираем их
            val text = line.trim().removeSurrounding("\"").trim()
            when {
                text.isEmpty() -> println("  Введите путь к файлу.")
                text.lowercase() in EXIT_COMMANDS -> return null
                else -> return text
            }
        }
    }

    private companion object {
        val EXIT_COMMANDS = setOf("exit", "выход", "q")
    }
}
