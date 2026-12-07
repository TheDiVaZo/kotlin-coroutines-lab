package lab.profile

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore

/** После успешной записи каждое обращение получает новый порядковый номер. */
class LoadCounter {
    private val mutex = Mutex()
    private var total = 0

    suspend fun record(persist: suspend (Int) -> Unit): Int =
        TODO("7.5. Согласуй чтение total, запись через persist и обновление total")
}

class LoadGate(maxParallel: Int = 3) {
    private val permits = Semaphore(maxParallel)

    suspend fun <T> run(load: suspend () -> T): T =
        TODO("7.6. Ограничь число одновременно выполняющихся загрузок")
}
