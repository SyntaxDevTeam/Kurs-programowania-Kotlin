package pl.nauka.powitanie

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryDragEvent

class PowitanieMenuListener(
    private val plugin: Powitanie,
    private val menu: PowitanieMenu
) : Listener {

    @EventHandler
    fun onInventoryClick(event: InventoryClickEvent) {
        val topInventory = event.view.topInventory
        if (!menu.isMenu(topInventory)) return

        event.isCancelled = true
        if (event.clickedInventory != topInventory) return

        val player = event.whoClicked as? Player ?: return
        val item = event.currentItem ?: return

        when (menu.getAction(item)) {
            "info" -> {
                player.sendMessage(plugin.message("info-name", mapOf("player" to player.name)))
                player.sendMessage(plugin.message("info-uuid", mapOf("uuid" to player.uniqueId.toString())))
                player.sendMessage(plugin.message("info-world", mapOf("world" to player.world.name)))
            }
            "welcome" -> {
                player.sendMessage(
                    plugin.message("menu-welcome-message", mapOf("player" to player.name))
                )
            }
        }
    }

    @EventHandler
    fun onInventoryDrag(event: InventoryDragEvent) {
        if (menu.isMenu(event.view.topInventory)) {
            event.isCancelled = true
        }
    }
}
