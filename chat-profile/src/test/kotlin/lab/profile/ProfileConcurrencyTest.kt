package lab.profile

import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileConcurrencyTest {
    @Test
    fun eachCompletedWriteGetsItsOwnNumber() = runTest {
        val counter = LoadCounter()
        val written = mutableListOf<Int>()
        val results = List(12) {
            async {
                counter.record { next ->
                    delay(1)
                    written += next
                }
            }
        }.awaitAll()
        assertEquals((1..12).toList(), written)
        assertEquals((1..12).toList(), results.sorted())
    }

    @Test
    fun failedWriteDoesNotAdvanceTheCounter() = runTest {
        val counter = LoadCounter()
        assertFailsWith<IOException> { counter.record { throw IOException("disk") } }
        assertEquals(1, counter.record { })
    }

    @Test
    fun threeLoadsCanStartAndTheFourthWaits() = runTest {
        val gate = LoadGate(3)
        val release = CompletableDeferred<Unit>()
        var started = 0
        val jobs = List(8) { index ->
            async {
                gate.run {
                    started++
                    release.await()
                    index
                }
            }
        }
        runCurrent()
        assertEquals(3, started)
        release.complete(Unit)
        assertEquals((0..7).toList(), jobs.awaitAll())
    }

    @Test
    fun cancellingAnActiveLoadReleasesItsPermit() = runTest {
        val gate = LoadGate(1)
        val active = async { gate.run { awaitCancellation() } }
        runCurrent()
        val queued = async { gate.run { "готово" } }
        active.cancelAndJoin()
        assertEquals("готово", queued.await())
    }
}
