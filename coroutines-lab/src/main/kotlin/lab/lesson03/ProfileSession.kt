package lab.lesson03

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job

/**
 * Создай загрузку, принадлежащую этой области. После успешного запроса передай значение в publish.
 * Если запрос уже начался, release должен выполниться ровно один раз и при успехе, и при отмене.
 */
fun CoroutineScope.startLookup(
    request: suspend () -> String,
    publish: (String) -> Unit,
    release: () -> Unit
): Job = TODO("Урок 3. Управление временем жизни загрузки")

/** Верни результат или null, если истёк собственный тайм-аут. Отмену извне передай вызывающему коду. */
suspend fun lookupBeforeDeadline(
    timeoutMillis: Long,
    request: suspend () -> String
): String? = TODO("Урок 3. Тайм-аут")
