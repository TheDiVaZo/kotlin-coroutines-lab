package lab.lesson03

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileSessionTest {
    @Test
    fun completedRequestPublishesThenReleases() = runTest {
        val events = mutableListOf<String>()
        val lookup = startLookup(
            request = {
                delay(30)
                "gold"
            },
            publish = { events += it },
            release = { events += "released" }
        )
        lookup.join()
        assertEquals(listOf("gold", "released"), events)
    }

    @Test
    fun closingTheSessionCancelsTheLookup() = runTest {
        val session = Job()
        val owner = CoroutineScope(coroutineContext + session)
        val events = mutableListOf<String>()
        try {
            val lookup = owner.startLookup(
                {
                    events += "started"
                    delay(5_000)
                    "stale profile"
                },
                { events += it },
                { events += "released" }
            )
            runCurrent()
            assertEquals(listOf("started"), events)
            session.cancelAndJoin()
            assertTrue(lookup.isCancelled)
            assertEquals(listOf("started", "released"), events)
            assertEquals(0L, currentTime)
        } finally {
            session.cancel()
        }
    }

    @Test
    fun deadlineStopsTheRequestEarly() = runTest {
        val fast = lookupBeforeDeadline(100) {
            delay(10)
            "ok"
        }
        val slow = lookupBeforeDeadline(100) {
            delay(500)
            "too late"
        }
        assertEquals("ok", fast)
        assertNull(slow)
        assertEquals(110L, currentTime)
    }

    @Test
    fun anOuterDeadlineStillCancelsTheCaller() = runTest {
        var resumedAfterLookup = false
        withTimeoutOrNull(20) {
            lookupBeforeDeadline(100) {
                delay(50)
                "late"
            }
            resumedAfterLookup = true
        }
        assertEquals(false, resumedAfterLookup)
        assertEquals(20L, currentTime)
    }
}
