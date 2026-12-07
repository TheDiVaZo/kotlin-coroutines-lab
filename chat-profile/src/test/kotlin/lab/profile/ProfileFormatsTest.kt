package lab.profile

import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.cbor.Cbor

class ProfileFormatsTest {
    private val playerId = UUID.fromString("95a0df7f-301e-4c08-92ae-2825546cda55")

    @Test
    fun yamlSuppliesTheRequestedStyleAndFallsBackToItsDeclaredDefault() {
        assertEquals(ChatDefaults("violet"), ProfileFormats.readDefaults("style: violet"))
        assertEquals(ChatDefaults("classic"), ProfileFormats.readDefaults("{}"))
    }

    @Test
    fun snapshotPreservesIdentityAndStyle() {
        val profile = ChatProfile(playerId, "лаванда")
        assertEquals(ProfileSnapshot(playerId.toString(), "лаванда"), profile.toSnapshot())
        assertEquals(profile, profile.toSnapshot().toProfile())
    }

    @OptIn(ExperimentalSerializationApi::class)
    @Test
    fun bytesAreInteroperableCbor() {
        val snapshot = ProfileSnapshot(playerId.toString(), "лаванда")
        val bytes = ProfileFormats.encode(snapshot)
        assertEquals(snapshot, Cbor.decodeFromByteArray(ProfileSnapshot.serializer(), bytes))
        val independentBytes = Cbor.encodeToByteArray(ProfileSnapshot.serializer(), snapshot)
        assertEquals(snapshot, ProfileFormats.decode(independentBytes))
    }

    @Test
    fun invalidCborReportsASerializationError() {
        assertFailsWith<SerializationException> { ProfileFormats.decode(byteArrayOf()) }
    }
}
