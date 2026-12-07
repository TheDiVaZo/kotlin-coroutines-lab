package lab.lesson05

import kotlinx.coroutines.flow.Flow

data class Progress(val completed: Int, val total: Int)

/**
 * Холодный поток. При каждой подписке сначала передай Progress(0, ids.size).
 * Загружай id по порядку. После каждой успешной загрузки передавай новое значение.
 * Если загрузка упала, передай ошибку подписчику.
 */
fun profileProgress(ids: List<String>, load: suspend (String) -> Unit): Flow<Progress> =
    TODO("Урок 5. Прогресс загрузки")
