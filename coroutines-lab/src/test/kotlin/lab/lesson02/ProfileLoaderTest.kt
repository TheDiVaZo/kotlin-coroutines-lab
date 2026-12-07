package lab.lesson02

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileLoaderTest {
    @Test
    fun sequentialRequestsTakeTheSumOfTheirDelays() = runTest {
        val starts = mutableListOf<Pair<String, Long>>()
        val profile = loadSequentially(
            loadNickname = {
                starts += "name" to currentTime
                delay(300)
                "Alex"
            },
            loadStyle = {
                starts += "style" to currentTime
                delay(500)
                "gold"
            }
        )

        assertEquals(ProfilePreview("Alex", "gold"), profile)
        assertEquals(listOf("name" to 0L, "style" to 300L), starts)
        assertEquals(800L, currentTime)
    }

    @Test
    fun concurrentRequestsStartTogetherAndTakeTheLongerDelay() = runTest {
        val starts = mutableMapOf<String, Long>()
        val profile = loadConcurrently(
            loadNickname = {
                starts["name"] = currentTime
                delay(300)
                "Alex"
            },
            loadStyle = {
                starts["style"] = currentTime
                delay(500)
                "gold"
            }
        )

        assertEquals(ProfilePreview("Alex", "gold"), profile)
        assertEquals(mapOf("name" to 0L, "style" to 0L), starts)
        assertEquals(500L, currentTime)
    }
}
