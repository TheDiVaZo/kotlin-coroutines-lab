package lab.paper

import java.io.IOException
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import lab.profile.ChatProfile

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileRequestsTest {
    private val first = UUID.fromString("00000000-0000-0000-0000-000000000001")
    private val second = UUID.fromString("00000000-0000-0000-0000-000000000002")

    private class Fixture(
        scope: TestScope,
        load: suspend (UUID) -> ChatProfile = { id -> delay(200); ChatProfile(id, "night") },
    ) {
        val shown = mutableListOf<UUID>()
        val failures = mutableListOf<Exception>()
        val requests = ProfileRequests(
            newLazyJob = { action -> scope.launch(start = CoroutineStart.LAZY, block = action) },
            load = load,
            display = { id, profile ->
                assertEquals(id, profile.playerId)
                shown += id
            },
            reportFailure = { _, error -> failures += error },
        )
    }

    @Test
    fun completedRequestIsDelivered() = runTest(timeout = 5.seconds) {
        val f = Fixture(this)
        val job = f.requests.request(first)
        advanceUntilIdle()
        assertEquals(listOf(first), f.shown)
        assertTrue(job.isCompleted)
        assertFalse(job.isCancelled)
    }

    @Test
    fun quitAndRejoinWithSameUuidCancelsOnlyTheOldSession() = runTest(timeout = 5.seconds) {
        val f = Fixture(this)
        val old = f.requests.request(first)
        val other = f.requests.request(second)
        runCurrent()
        f.requests.leave(first)
        val fresh = f.requests.request(first)
        advanceUntilIdle()
        assertTrue(old.isCancelled)
        assertFalse(fresh.isCancelled)
        assertFalse(other.isCancelled)
        assertEquals(setOf(first, second), f.shown.toSet())
        assertEquals(2, f.shown.size)
        assertTrue(f.failures.isEmpty())
    }

    @Test
    fun repeatedCommandReplacesInFlightRequest() = runTest(timeout = 5.seconds) {
        val f = Fixture(this)
        val old = f.requests.request(first)
        runCurrent()
        f.requests.request(first)
        advanceUntilIdle()
        assertTrue(old.isCancelled)
        assertEquals(listOf(first), f.shown)
    }

    @Test
    fun lateCleanupCannotRemoveNewSessionsJob() = runTest(timeout = 5.seconds) {
        val f = Fixture(this)
        f.requests.request(first)
        runCurrent()
        val next = f.requests.request(first)
        runCurrent() // Старый finally уже отработал, новый запрос всё ещё читает профиль.
        f.requests.leave(first)
        advanceUntilIdle()
        assertTrue(next.isCancelled)
        assertTrue(f.shown.isEmpty())
        assertTrue(f.failures.isEmpty())
    }

    @Test
    fun stopCancelsAllRequests() = runTest(timeout = 5.seconds) {
        val f = Fixture(this)
        val jobs = listOf(f.requests.request(first), f.requests.request(second))
        runCurrent()
        f.requests.stop()
        advanceUntilIdle()
        assertTrue(jobs.all { it.isCancelled })
        assertTrue(f.shown.isEmpty())
        assertTrue(f.failures.isEmpty())
    }

    @Test
    fun readFailureIsReportedOnce() = runTest(timeout = 5.seconds) {
        val error = IOException("disk")
        val f = Fixture(this) { throw error }
        f.requests.request(first)
        advanceUntilIdle()
        assertEquals(listOf<Exception>(error), f.failures)
        assertTrue(f.shown.isEmpty())
    }
}
