package lab.paper

import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.util.UUID
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import lab.profile.ChatProfile
import lab.profile.ProfileFormats
import lab.profile.toProfile

class DiskProfiles(private val directory: Path, private val io: CoroutineDispatcher = Dispatchers.IO) {
    suspend fun load(id: UUID): ChatProfile =
        TODO("8.3. Выполни readBlocking(id) в io и верни профиль в вызывающий контекст")

    private fun readBlocking(id: UUID): ChatProfile {
        val bytes = try {
            Files.readAllBytes(directory.resolve("$id.cbor"))
        } catch (_: NoSuchFileException) {
            val defaults = ProfileFormats.readDefaults(Files.readString(directory.resolve("profile.yml")))
            return ChatProfile(id, defaults.style)
        }
        return ProfileFormats.decode(bytes).toProfile().also { profile ->
            require(profile.playerId == id) { "UUID внутри снимка отличается от имени файла" }
        }
    }
}
