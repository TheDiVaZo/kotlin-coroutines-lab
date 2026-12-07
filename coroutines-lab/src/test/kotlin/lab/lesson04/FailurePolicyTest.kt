package lab.lesson04

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import lab.lesson02.ProfilePreview
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FailurePolicyTest {
    @Test
    fun strictFailureStopsTheOtherRequest() = runTest {
        var nicknameReleased = false
        assertFailsWith<IOException> {
            loadStrictProfile(
                loadNickname = {
                    try {
                        delay(300)
                        "Alex"
                    } finally {
                        nicknameReleased = true
                    }
                },
                loadStyle = {
                    delay(50)
                    throw IOException("style unavailable")
                }
            )
        }
        assertTrue(nicknameReleased)
        assertEquals(50L, currentTime)
    }

    @Test
    fun optionalStyleFailureAllowsTheNicknameToFinish() = runTest {
        val profile = loadWithDefaultStyle(
            defaultStyle = "plain",
            loadNickname = {
                delay(300)
                "Alex"
            },
            loadStyle = {
                delay(50)
                throw IOException("style unavailable")
            }
        )
        assertEquals(ProfilePreview("Alex", "plain"), profile)
        assertEquals(300L, currentTime)
    }

    @Test
    fun healthySourcesReturnTheirActualValues() = runTest {
        assertEquals(ProfilePreview("Alex", "gold"), loadStrictProfile({ "Alex" }, { "gold" }))
        assertEquals(ProfilePreview("Alex", "gold"), loadWithDefaultStyle("plain", { "Alex" }, { "gold" }))
    }

    @Test
    fun cancellationAndUnrelatedErrorsArePreserved() = runTest {
        assertFailsWith<CancellationException> {
            loadWithDefaultStyle("plain", { "Alex" }, { throw CancellationException("player left") })
        }
        assertFailsWith<IllegalStateException> {
            loadWithDefaultStyle("plain", { "Alex" }, { error("bad format") })
        }
        assertFailsWith<IOException> {
            loadWithDefaultStyle("plain", { throw IOException("nickname unavailable") }, { "gold" })
        }
    }
}
