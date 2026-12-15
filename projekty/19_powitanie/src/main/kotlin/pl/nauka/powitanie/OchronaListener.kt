package pl.nauka.powitanie

import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent

class OchronaListener(
    private val plugin: Powitanie
) : Listener {

    @EventHandler(ignoreCancelled = true)
    fun onBreak(event: BlockBreakEvent) {
        if (!plugin.config.getBoolean("settings.protect-gold-blocks", true)) {
            return
        }

        if (event.block.type == Material.GOLD_BLOCK) {
            event.isCancelled = true
            event.player.sendMessage(plugin.message("gold-block-protected"))
        }
    }
}
