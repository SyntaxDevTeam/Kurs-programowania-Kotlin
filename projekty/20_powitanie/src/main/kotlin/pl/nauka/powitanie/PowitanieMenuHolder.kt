package pl.nauka.powitanie

import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder

class PowitanieMenuHolder : InventoryHolder {
    private lateinit var ownedInventory: Inventory

    fun attach(inventory: Inventory) {
        ownedInventory = inventory
    }

    override fun getInventory(): Inventory = ownedInventory
}
