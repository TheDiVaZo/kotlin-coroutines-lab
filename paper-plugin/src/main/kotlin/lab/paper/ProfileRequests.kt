package lab.paper

import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import lab.profile.ChatProfile

/** Создание запросов, изменение карты и отправка результата происходят в одном серверном контексте. */
class ProfileRequests(
    private val newLazyJob: (suspend CoroutineScope.() -> Unit) -> Job,
    private val load: suspend (UUID) -> ChatProfile,
    private val display: (UUID, ChatProfile) -> Unit,
    private val reportFailure: (UUID, Exception) -> Unit,
) {
    private val active = mutableMapOf<UUID, Job>()

    fun request(id: UUID): Job =
        TODO("8.1. Замени предыдущий запрос игрока и запусти новый Job")

    fun leave(id: UUID) {
        TODO("8.2. Убери запрос вышедшего игрока и отмени его")
    }

    fun stop() {
        val jobs = active.values.toList()
        active.clear()
        jobs.forEach { it.cancel() }
    }
}
