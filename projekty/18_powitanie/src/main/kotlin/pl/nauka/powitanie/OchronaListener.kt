package pl.nauka.powitanie

import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent

class OchronaListener : Listener {
    @EventHandler(ignoreCancelled = true)
    fun onBreak(event: BlockBreakEvent) {
        if (event.block.type == Material.GOLD_BLOCK) {
            event.isCancelled = true
            event.player.sendMessage("Tego bloku zlota nie mozesz zniszczyc.")
        }
    }
}
