package lab.lesson06

import kotlinx.coroutines.channels.ReceiveChannel

/**
 * Обработай каждое значение ровно одним из workerCount получателей. Все получатели принадлежат
 * этому вызову. Когда отправитель закрыл канал и очередь опустела, дождись завершения обработки.
 * Владелец канала закрывает его сам. Для workerCount < 1 выброси IllegalArgumentException.
 */
suspend fun processQueue(
    input: ReceiveChannel<String>,
    workerCount: Int,
    process: suspend (String) -> Unit
): Unit = TODO("Урок 6. Канал с несколькими получателями")

/** Оба канала открыты. Забери ровно одно значение из любого готового канала. Используй select. */
suspend fun receiveReady(first: ReceiveChannel<String>, second: ReceiveChannel<String>): String =
    TODO("Урок 6. Ожидание двух каналов")
