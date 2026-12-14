package pl.nauka.powitanie

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import java.util.UUID

class GraczListener : Listener {
    private val odwiedzajacy = mutableSetOf<UUID>()

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        val gracz = event.player
        val pierwszaWizyta = odwiedzajacy.add(gracz.uniqueId)

        if (pierwszaWizyta) {
            gracz.sendMessage("Witaj, ${gracz.name}! To Twoja pierwsza wizyta w tej sesji serwera.")
        } else {
            gracz.sendMessage("Witaj ponownie, ${gracz.name}!")
        }

        event.joinMessage = "[+] ${gracz.name} dolaczyl do gry."
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        event.quitMessage = "[-] ${event.player.name} opuscil gre."
    }
}
