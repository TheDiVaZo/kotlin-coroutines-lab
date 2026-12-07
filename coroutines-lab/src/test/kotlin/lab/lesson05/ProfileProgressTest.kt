package lab.lesson05

import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ProfileProgressTest {
    @Test
    fun everyCollectorStartsANewLoad() = runTest {
        val calls = mutableListOf<String>()
        val progress = profileProgress(listOf("a", "b")) { calls += it }
        assertTrue(calls.isEmpty())

        val expected = listOf(Progress(0, 2), Progress(1, 2), Progress(2, 2))
        assertEquals(expected, progress.toList())
        assertEquals(expected, progress.toList())
        assertEquals(listOf("a", "b", "a", "b"), calls)
    }

    @Test
    fun emptyBatchReportsZeroOnce() = runTest {
        val values = profileProgress(emptyList()) { error("nothing to load") }.toList()
        assertEquals(listOf(Progress(0, 0)), values)
    }

    @Test
    fun anEarlyCollectorDoesNotStartUnneededLoads() = runTest {
        val calls = mutableListOf<String>()
        val values = profileProgress(listOf("a", "b")) { calls += it }.take(2).toList()
        assertEquals(listOf(Progress(0, 2), Progress(1, 2)), values)
        assertEquals(listOf("a"), calls)
    }

    @Test
    fun failingLoadDoesNotAdvanceProgress() = runTest {
        val seen = mutableListOf<Progress>()
        assertFailsWith<IOException> {
            profileProgress(listOf("a", "b")) { if (it == "b") throw IOException("load failed") }
                .collect { seen += it }
        }
        assertEquals(listOf(Progress(0, 2), Progress(1, 2)), seen)
    }
}
