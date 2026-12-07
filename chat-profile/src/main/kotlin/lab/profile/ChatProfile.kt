package lab.profile

import java.util.UUID
import kotlinx.serialization.Serializable

data class ChatProfile(val playerId: UUID, val style: String)

@Serializable
data class ChatDefaults(val style: String = "classic")

@Serializable
data class ProfileSnapshot(val playerId: String, val style: String)

fun ChatProfile.toSnapshot(): ProfileSnapshot =
    TODO("7.1. Перенеси поля профиля в снимок с текстовым UUID")

fun ProfileSnapshot.toProfile(): ChatProfile =
    ChatProfile(UUID.fromString(playerId), style)

object ProfileFormats {
    fun readDefaults(yaml: String): ChatDefaults =
        TODO("7.2. Прочитай типизированный YAML через Kaml")

    fun encode(snapshot: ProfileSnapshot): ByteArray =
        TODO("7.3. Закодируй снимок в CBOR")

    fun decode(bytes: ByteArray): ProfileSnapshot =
        TODO("7.4. Восстанови снимок из CBOR")
}
