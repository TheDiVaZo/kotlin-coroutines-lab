package lab.paper

import com.github.shynixn.mccoroutine.bukkit.launch
import java.util.logging.Level
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.java.JavaPlugin

class ChatProfilePlugin : JavaPlugin(), Listener {
    private lateinit var requests: ProfileRequests

    override fun onEnable() {
        if (!dataFolder.resolve("profile.yml").exists()) {
            saveResource("profile.yml", false)
        }
        val profiles = DiskProfiles(dataFolder.toPath())
        requests = ProfileRequests(
            newLazyJob = { action -> launch(start = CoroutineStart.LAZY, block = action) },
            load = { id ->
                // Пауза даёт время выйти с сервера во время учебного эксперимента.
                delay(2_000)
                profiles.load(id)
            },
            display = { id, profile -> server.getPlayer(id)?.sendMessage("Стиль чата: ${profile.style}") },
            reportFailure = { id, error ->
                logger.log(Level.WARNING, "Не удалось загрузить профиль игрока $id", error)
                server.getPlayer(id)?.sendMessage("Профиль не загружен. Подробности в журнале сервера.")
            },
        )
        server.pluginManager.registerEvents(this, this)
        requireNotNull(getCommand("chatprofile")).setExecutor { sender, _, _, _ ->
            if (sender is Player) {
                requests.request(sender.uniqueId)
            } else {
                sender.sendMessage("Эта команда загружает профиль игрока. Выполни её в игре.")
            }
            true
        }
    }

    @EventHandler
    fun onPlayerQuit(event: PlayerQuitEvent) {
        requests.leave(event.player.uniqueId)
    }

    override fun onDisable() {
        if (::requests.isInitialized) requests.stop()
    }
}
