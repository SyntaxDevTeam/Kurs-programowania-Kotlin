package pl.nauka.powitanie

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import java.util.UUID

class GraczListener(
    private val plugin: Powitanie
) : Listener {

    private val odwiedzajacy = mutableSetOf<UUID>()

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        val gracz = event.player
        val pierwszaWizyta = odwiedzajacy.add(gracz.uniqueId)

        if (plugin.config.getBoolean("settings.send-private-welcome", true)) {
            val key = if (pierwszaWizyta) "first-join" else "join-again"
            gracz.sendMessage(plugin.message(key, mapOf("player" to gracz.name)))
        }

        event.joinMessage = if (
            plugin.config.getBoolean("settings.broadcast-join-quit", true)
        ) {
            plugin.message("join-broadcast", mapOf("player" to gracz.name))
        } else {
            null
        }
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        event.quitMessage = if (
            plugin.config.getBoolean("settings.broadcast-join-quit", true)
        ) {
            plugin.message("quit-broadcast", mapOf("player" to event.player.name))
        } else {
            null
        }
    }
}
