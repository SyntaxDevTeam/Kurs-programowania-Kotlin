package pl.nauka.powitanie

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.persistence.PersistentDataType

class PowitanieMenu(
    private val plugin: Powitanie
) {
    private val actionKey = NamespacedKey(plugin, "menu_action")

    fun open(player: Player) {
        val holder = PowitanieMenuHolder()
        val inventory = Bukkit.createInventory(holder, 27, plugin.message("menu-title"))
        holder.attach(inventory)

        for (slot in 0 until inventory.size) {
            inventory.setItem(slot, createFiller())
        }

        inventory.setItem(
            11,
            createButton(Material.BOOK, "menu-info-name", "menu-info-lore", "info")
        )
        inventory.setItem(
            15,
            createButton(Material.EMERALD, "menu-welcome-name", "menu-welcome-lore", "welcome")
        )

        player.openInventory(inventory)
    }

    fun isMenu(inventory: Inventory): Boolean {
        return inventory.holder is PowitanieMenuHolder
    }

    fun getAction(item: ItemStack): String? {
        val meta = item.itemMeta ?: return null
        return meta.persistentDataContainer.get(actionKey, PersistentDataType.STRING)
    }

    private fun createButton(
        material: Material,
        nameKey: String,
        loreKey: String,
        action: String
    ): ItemStack {
        val item = ItemStack(material)
        val meta: ItemMeta = item.itemMeta ?: return item

        meta.setDisplayName(plugin.message(nameKey))
        meta.lore = listOf(plugin.message(loreKey))
        meta.persistentDataContainer.set(actionKey, PersistentDataType.STRING, action)
        item.itemMeta = meta
        return item
    }

    private fun createFiller(): ItemStack {
        val item = ItemStack(Material.GRAY_STAINED_GLASS_PANE)
        val meta = item.itemMeta ?: return item
        meta.setDisplayName(" ")
        item.itemMeta = meta
        return item
    }
}
