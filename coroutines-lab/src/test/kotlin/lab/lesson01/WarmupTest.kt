package lab.lesson01

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class WarmupTest {
    @Test
    fun bothChildrenFinishBeforeTheCallerResumes() = runTest {
        val events = mutableListOf<Pair<String, Long>>()

        warmup { event -> events += event to currentTime }
        events += "returned" to currentTime

        assertEquals(
            listOf("start" to 0L, "fast" to 50L, "slow" to 200L, "done" to 200L, "returned" to 200L),
            events
        )
    }

    @Test
    fun otherWorkCanRunWhileBothChildrenWait() = runTest {
        val events = mutableListOf<String>()
        val observer = launch {
            delay(100)
            events += "observer"
        }

        warmup { events += it }
        observer.join()

        assertEquals(listOf("start", "fast", "observer", "slow", "done"), events)
    }
}
