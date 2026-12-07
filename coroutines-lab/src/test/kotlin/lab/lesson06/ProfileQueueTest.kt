package lab.lesson06

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileQueueTest {
    @Test
    fun twoWorkersOverlapAndDrainTheClosedQueue() = runTest {
        val queue = Channel<String>(1)
        val ids = listOf("a", "b", "c", "d")
        val sender = launch {
            try {
                for (id in ids) queue.send(id)
            } finally {
                queue.close()
            }
        }
        val processed = mutableListOf<String>()
        try {
            withTimeout(1_000) {
                processQueue(queue, workerCount = 2) {
                    delay(100)
                    processed += it
                }
            }
            assertEquals(ids.sorted(), processed.sorted())
            assertEquals(200L, currentTime)
        } finally {
            sender.cancel()
            queue.cancel()
        }
    }

    @Test
    fun zeroWorkersAreRejected() = runTest {
        val queue = Channel<String>()
        queue.close()
        assertFailsWith<IllegalArgumentException> { processQueue(queue, 0) {} }
    }

    @Test
    fun eitherChannelCanProvideTheNextValue() = runTest {
        val first = Channel<String>(1)
        val second = Channel<String>(1)
        try {
            second.send("from second")
            assertEquals("from second", withTimeout(500) { receiveReady(first, second) })
            first.send("from first")
            assertEquals("from first", withTimeout(500) { receiveReady(first, second) })
            assertTrue(first.tryReceive().isFailure)
            assertTrue(second.tryReceive().isFailure)
        } finally {
            first.cancel()
            second.cancel()
        }
    }
}
