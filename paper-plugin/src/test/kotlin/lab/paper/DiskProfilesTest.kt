package lab.paper

import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID
import kotlin.coroutines.CoroutineContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import lab.profile.ChatProfile
import lab.profile.ProfileFormats
import lab.profile.ProfileSnapshot
import org.junit.jupiter.api.io.TempDir

class DiskProfilesTest {
    @TempDir
    lateinit var directory: Path

    private val id = UUID.fromString("00000000-0000-0000-0000-000000000001")

    @Test
    fun missingPersonalFileUsesYamlAndDispatchesReading() = runTest {
        Files.writeString(directory.resolve("profile.yml"), "style: river")
        val delegate = StandardTestDispatcher(testScheduler)
        var dispatched = false
        val io = object : CoroutineDispatcher() {
            override fun dispatch(context: CoroutineContext, block: Runnable) {
                dispatched = true
                delegate.dispatch(context, block)
            }
        }
        assertEquals(ChatProfile(id, "river"), DiskProfiles(directory, io).load(id))
        assertTrue(dispatched, "Для чтения должен использоваться переданный диспетчер io")
    }

    @Test
    fun personalCborTakesPrecedence() = runTest {
        Files.writeString(directory.resolve("profile.yml"), "style: river")
        val bytes = ProfileFormats.encode(ProfileSnapshot(id.toString(), "lava"))
        Files.write(directory.resolve("$id.cbor"), bytes)
        val disk = DiskProfiles(directory, StandardTestDispatcher(testScheduler))
        assertEquals(ChatProfile(id, "lava"), disk.load(id))
    }
}
